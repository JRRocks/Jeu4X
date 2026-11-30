package fr.jeu4x.app.maj

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Parties pures de la mise à jour (D-50), reprises de `MiseAJourTest` de la Library et adaptées à l'essai. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class MiseAJourTest {
    private fun version(tag: String, apk: String, digest: String? = "sha256:ABCDEF", body: String? = "- Animations du combat") = """
        {"tag_name":"$tag","draft":false,"prerelease":true,"body":${body?.let { "\"$it\"" } ?: "null"},
         "assets":[{"name":"$apk","size":24645655,"browser_download_url":"https://exemple/$apk","digest":${digest?.let { "\"$it\"" } ?: "null"}},
                   {"name":"Jeu4X-essai.x.emulateur-resume.txt","size":10,"browser_download_url":"https://exemple/r.txt"}]}
    """.trimIndent()

    @Before fun avant() = runBlocking { MiseAJour.oublier() }

    @Test
    fun `l'essai prend la plus recente balise essai et lit le numero dans le dernier nombre`() {
        val liste = "[" + listOf(
            version("essai-0.1.64", "Jeu4X-essai.0.1.64.apk"),
            version("essai-0.1.66", "Jeu4X-essai.0.1.66.apk"),
            version("apercu-0.1.70", "Jeu4X.0.1.70.apk"),
            version("essai-0.1.65", "Jeu4X-essai.0.1.65.apk"),
        ).joinToString(",") + "]"
        val p = MiseAJour.lireListe(liste, essai = true)!!
        assertEquals(66L, p.versionCode)
        assertEquals("0.1.66", p.versionNom)
        assertEquals("Jeu4X-essai.0.1.66.apk", p.nomFichier)
        assertEquals("abcdef", p.sha256)
        assertEquals("- Animations du combat", p.notes)
        // Le vrai jeu ne regarde que les aperçus.
        assertEquals(70L, MiseAJour.lireListe(liste, essai = false)!!.versionCode)
    }

    @Test
    fun `un apk mal nomme ou une liste illisible ne proposent rien`() {
        assertNull(MiseAJour.lireListe("[" + version("essai-0.1.66", "jeu.apk") + "]", true))
        assertNull(MiseAJour.lireListe("pas du json", true))
        assertNull(MiseAJour.lireListe("[]", true))
    }

    @Test
    fun `seulement strictement plus recent, et l'empreinte doit etre la bonne`() {
        val p = MiseAJour.lireListe("[" + version("essai-0.1.66", "Jeu4X-essai.0.1.66.apk") + "]", true)
        assertNull(MiseAJour.aProposer(p, 66))
        assertEquals(p, MiseAJour.aProposer(p, 65))
        assertTrue(MiseAJour.empreinteConforme("ABCDEF", "abcdef"))
        assertFalse(MiseAJour.empreinteConforme("abcdee", "abcdef"))
        // Sans empreinte annoncée, on refuse : on n'installe pas un fichier qu'on ne peut pas vérifier.
        assertFalse(MiseAJour.empreinteConforme("abcdef", ""))
    }

    @Test
    fun `a chaque ouverture sauf dans la minute, un echec n'est pas retenu`() = runBlocking {
        val p = MiseAJour.lireListe("[" + version("essai-0.1.66", "Jeu4X-essai.0.1.66.apk") + "]", true)
        var appels = 0
        assertEquals(p, MiseAJour.aLOuverture(1_000, { appels++; p }, { 64 }))
        assertEquals(p, MiseAJour.aLOuverture(30_000, { appels++; null }, { 64 }))
        assertEquals(1, appels)
        // Hors ligne une minute plus tard : la version trouvée reste proposée, et l'ouverture suivante réessaie.
        assertEquals(p, MiseAJour.aLOuverture(70_000, { appels++; throw java.io.IOException("hors ligne") }, { 64 }))
        assertEquals(p, MiseAJour.aLOuverture(71_000, { appels++; p }, { 64 }))
        assertEquals(3, appels)
    }

    @Test
    fun `une annulation ne laisse rien de retenu`() = runBlocking {
        val p = MiseAJour.lireListe("[" + version("essai-0.1.66", "Jeu4X-essai.0.1.66.apk") + "]", true)
        try { MiseAJour.aLOuverture(1_000, { throw CancellationException("écran quitté") }, { 64 }) } catch (e: CancellationException) {}
        assertEquals(p, MiseAJour.aLOuverture(2_000, { p }, { 64 }))
    }

    @Test
    fun `le texte de la pre-version s'affiche en texte simple`() {
        assertEquals("Les animations\n· combat\n· mort", texteSimple("## Les animations\n\n- combat\n* **mort**"))
    }
}
