package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performClick
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Ecart
import fr.jeu4x.app.moteur.FicheType
import fr.jeu4x.app.moteur.TypeUnite
import fr.jeu4x.app.moteur.libelleEcart
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** La fiche des spécialités (D-51) : valeurs du moteur, appui long, fermeture. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi", application = android.app.Application::class)
class FichesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /**
     * Les neuf types, lus par le pont : vie, attaque, défense, coût du moteur (§ 12.3) et écarts
     * comme `specialites.json` de S2. L'Éclaireur et la Catapulte ont 6 de vie, pas 10.
     */
    @Test
    fun `les neuf fiches viennent du moteur`() {
        data class Attendu(val vie: Int, val attaque: Int, val defense: Int, val cout: Int, val ecarts: List<Pair<Ecart, String>>)
        val attendu = mapOf(
            TypeUnite.ECLAIREUR to Attendu(6, 1, 1, 3, listOf(Ecart.DEPLACEMENT to "+2", Ecart.VISION to "+1")),
            TypeUnite.LANCIER to Attendu(10, 3, 3, 4, listOf(Ecart.CONTRE_CAVALIER to "+2")),
            TypeUnite.ARCHER to Attendu(8, 3, 1, 5, listOf(Ecart.PORTEE to "+1", Ecart.CONTRE_LANCIER to "+2")),
            TypeUnite.CAVALIER to Attendu(10, 4, 2, 6, listOf(Ecart.DEPLACEMENT to "+1", Ecart.CONTRE_ARCHER to "+2")),
            TypeUnite.CATAPULTE to Attendu(6, 5, 0, 8, listOf(Ecart.PORTEE to "+2", Ecart.PORTEE_MIN to "2", Ecart.VISION to "−1", Ecart.SIEGE to "+4")),
            TypeUnite.COUREUR to Attendu(8, 3, 1, 4, listOf(Ecart.DEPLACEMENT to "+1", Ecart.FRAPPE_REPLI to "")),
            TypeUnite.PORTE_PAVOIS to Attendu(12, 1, 4, 4, listOf(Ecart.GARDE to "+1")),
            TypeUnite.ASTRONOME to Attendu(6, 0, 1, 4, listOf(Ecart.SANS_ATTAQUE to "", Ecart.DEPLACEMENT to "+1", Ecart.VISION to "+1", Ecart.LUNETTE to "4")),
            TypeUnite.PLANEUR to Attendu(6, 2, 1, 4, listOf(Ecart.DEPLACEMENT to "+2", Ecart.VISION to "+1", Ecart.MONTAGNE to "")),
        )
        assertEquals(TypeUnite.entries.toSet(), attendu.keys)
        for ((t, a) in attendu) {
            val f = FicheType.de(t)
            assertEquals("$t", Attendu(f.vie, f.attaque, f.defense, f.cout, f.ecarts.map { (e, v) -> e to libelleEcart(e, v) }), a)
            assertEquals("$t", fr.jeu4x.app.moteur.COUT_UNITE[t], f.cout)
        }
    }

    @Test
    fun `appui long sur la tuile ou le portrait ouvre la fiche, Retour la ferme`() {
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.plateau.ThemeJeu { fr.jeu4x.app.Jeu(vm) } }
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        compose.waitForIdle()
        val h = vm.affichage.humain
        val cap = vm.affichage.etat.villes.first { it.joueur == h && it.capitale }.case
        vm.toucherCase(cap)
        if (vm.affichage.villeChoisie != cap) vm.toucherCase(cap)
        compose.waitForIdle()
        capturer("ville-logos")
        // L'appui long ne produit pas : il ouvre la fiche.
        val avant = vm.affichage.etat.unites.size
        compose.onNodeWithTag("produire-eclaireur").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(TypeUnite.ECLAIREUR, vm.affichage.fiche?.first)
        assertEquals(avant, vm.affichage.etat.unites.size)
        compose.onNodeWithTag("fiche").assertExists()
        compose.onAllNodesWithTag("ecart-deplacement", useUnmergedTree = true).assertCountEquals(1)
        capturer("fiche-eclaireur")
        vm.retourEnPartie()
        compose.waitForIdle()
        assertNull(vm.affichage.fiche)
        compose.onAllNodesWithTag("fiche").assertCountEquals(0)
        // Le portrait d'une unité choisie.
        vm.toucherCase(vm.affichage.etat.unites.first { it.joueur == h && it.type == TypeUnite.LANCIER }.case)
        compose.waitForIdle()
        capturer("unite-logo")
        compose.onNodeWithTag("portrait").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(TypeUnite.LANCIER, vm.affichage.fiche?.first)
        compose.onNodeWithTag("fiche-fermer").performClick()
        compose.waitForIdle()
        assertNull(vm.affichage.fiche)
        // Les neuf fiches, pour la session maître.
        for (t in TypeUnite.entries) {
            vm.ouvrirFiche(t to Clan.MURAILLIERS)
            capturer("fiche-${t.name.lowercase()}")
        }
        vm.ouvrirFiche(null)
    }

    private fun capturer(nom: String) {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures/d51").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
