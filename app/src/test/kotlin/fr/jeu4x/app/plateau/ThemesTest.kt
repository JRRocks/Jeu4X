package fr.jeu4x.app.plateau

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Thèmes visuels (D-41) : lus dans l'APK, sprites WebP sans perte, repli sur le thème de secours. */
@RunWith(AndroidJUnit4::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class ThemesTest {
    private val assets = ApplicationProvider.getApplicationContext<Context>().assets

    @Test
    fun `le theme de secours est dans l'APK et ses sprites se decodent`() {
        val ids = Themes.disponibles(assets).map { it.id }
        assertTrue(ids.toString(), Themes.SECOURS in ids)
        for (palette in listOf("jour", "nuit")) {
            val s = Sprites(assets, palette, Themes.SECOURS)
            val img = s["terrain_P"]
            assertNotNull(img)
            assertEquals(192, img!!.width)
            assertEquals(240, img.height)
        }
    }

    @Test
    fun `un theme absent ou incomplet reprend les sprites du theme de secours`() {
        val s = Sprites(assets, "jour", "theme-qui-n-existe-pas")
        assertNotNull(s["unite_crocs_lancier"])
    }

    @Test
    fun `les cinq themes sont complets dans l'ordre des reglages`() {
        val ids = Themes.disponibles(assets).map { it.id }
        assertEquals(Themes.ORDRE, ids)
        val reference = assets.list("themes/voxel/jour").orEmpty().map { it.substringAfterLast('/') }.toSet()
        val icones = iconesDuCode()
        for (id in ids) {
            for (m in listOf("jour", "nuit")) assertTrue("$id/$m", assets.list("themes/$id/$m").orEmpty().map { it.substringAfterLast('/') }.toSet().containsAll(reference))
            val presentes = assets.list("themes/$id/icones").orEmpty().map { it.substringAfterLast('/').substringBefore('.') }.toSet()
            // « Précédent » peut manquer : l'icône « suivant » sert alors, en miroir.
            val manquantes = icones.filter { it !in presentes && !(it.endsWith("_precedent") && it.replace("_precedent", "_suivant") in presentes) }
            assertTrue("$id : icônes absentes du thème ${manquantes}", manquantes.isEmpty())
            assets.open("themes/$id/vignette.webp").close()
            val h = Habillage.lire(assets, id)
            assertEquals(id, h.id)
            assertNotNull("$id : police", h.police)
        }
        // Ce qui distingue chaque thème au-delà des couleurs (D-41) : titres, cadrage, bords flous, vignette.
        assertNotNull(Habillage.lire(assets, "art-deco").policeTitre)
        assertNotNull(Habillage.lire(assets, "faience").policeTitre)
        assertEquals(4.4f, Habillage.lire(assets, "jouet-bois").casesParLargeur!!, 0.001f)
        val m = Habillage.lire(assets, "miniature-doree")
        assertNotNull(m.flouBords)
        for (palette in listOf("jour", "nuit")) {
            val s = Sprites(assets, palette, "miniature-doree")
            assertNotNull(s["ecran_vignette"])
            assertNotNull(s["terrain_P_flou"])
            kotlin.test.assertNull(Sprites(assets, palette, "voxel")["ecran_vignette"])
        }
    }

    /**
     * Les icônes que le code affiche (PE-09 de S7) : il n'y a plus de dossier de repli, chaque thème
     * doit donc les porter toutes. Lues dans les sources : les noms écrits en clair, plus ceux
     * qu'on compose (avancées, clans).
     */
    private fun iconesDuCode(): Set<String> {
        val sources = java.io.File("src/main/kotlin").walk().filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        val ecrits = Regex("\"((?:icone|batiment|exploitation)_[a-z0-9_]+)\"").findAll(sources).map { it.groupValues[1] }
            .filter { it != "icone_mise_a_jour" } // repli sur icone_importer prévu dans le code
            .filter { it != "icone_deplacement" } // écart D-51 : repli sur icone_deplacer prévu dans le code (thèmes de S6)
        val avancees = listOf("arcs", "dressage", "walls_tech", "forge", "arena", "fields", "quarries", "markets", "granaries", "great_orchard",
            "trails", "mechanics", "cartographers", "schools", "mist_tower").map { "avancee_$it" }
        val clans = listOf("crocs", "mur", "veil", "vents").map { "clan_$it" }
        return (ecrits + avancees + clans).toSet().also { assertTrue("noms trouvés : ${it.size}", it.size > 60) }
    }

    @Test
    fun `les neuf logos de specialite sont dans chaque theme`() {
        for (id in Themes.ORDRE) {
            val presentes = assets.list("themes/$id/icones").orEmpty().map { it.substringAfterLast('/').substringBefore('.') }.toSet()
            val manquants = fr.jeu4x.app.moteur.TypeUnite.entries.map { it.logo }.filter { it !in presentes }
            assertTrue("$id : logos absents $manquants", manquants.isEmpty())
            assertTrue("$id : déplacement", "icone_deplacement" in presentes || "icone_deplacer" in presentes)
        }
    }

    @Test
    fun `l'icone de mise a jour est dans chaque theme`() {
        for (id in Themes.ORDRE) assertTrue(id, assets.list("themes/$id/icones").orEmpty().any { it.endsWith("icone_mise_a_jour.webp") })
    }

    @Test
    fun `le reglage du theme se garde`() {
        val p = Preferences(theme = "voxel")
        assertEquals("voxel", Preferences.depuisTexte(p.versTexte()).theme)
    }
}
