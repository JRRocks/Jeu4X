package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.FicheType
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** D-55 : les unités trop chères sont grisées dans la ville, avec leur prix ; appui long = fiche ; pas de recrutement. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi", application = android.app.Application::class)
class TropChersTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `unite trop chere grisee, fiche par appui long, pas de recrutement`() {
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        compose.waitForIdle()
        val h = vm.affichage.humain
        val cap = vm.affichage.etat.villes.first { it.joueur == h && it.capitale }.case
        // Des vivres dépensés en recherche, jusqu'à ce qu'une unité ne soit plus abordable.
        var k = 0
        while (vm.tropChers(cap).isEmpty() && k++ < 5) {
            val r = vm.affichage.permises.firstOrNull { it.genre == ActionPermise.RECHERCHER } ?: break
            vm.rechercher(r.a)
        }
        val chers = vm.tropChers(cap)
        assertTrue("une unité doit être trop chère (vivres ${vm.affichage.etat.vivres})", chers.isNotEmpty())
        for (t in chers) assertTrue("$t", FicheType.de(t).cout > vm.affichage.etat.vivres)
        for (theme in listOf("art-deco", "voxel")) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            vm.toucherCase(cap); if (vm.affichage.villeChoisie != cap) vm.toucherCase(cap)
            compose.waitForIdle()
            val t = chers.first()
            val tag = "trop-chere-${t.name.lowercase()}"
            compose.onNodeWithTag(tag).assertExists()
            capturer("$theme-ville-grisee")
            val avant = vm.affichage.etat.unites.size
            val vivres = vm.affichage.etat.vivres
            compose.onNodeWithTag(tag).performClick()
            compose.waitForIdle()
            assertEquals(avant, vm.affichage.etat.unites.size)
            assertEquals(vivres, vm.affichage.etat.vivres)
            compose.onNodeWithTag(tag).performTouchInput { longClick() }
            compose.waitForIdle()
            assertEquals(t, vm.affichage.fiche?.first)
            capturer("$theme-fiche-grisee")
            vm.ouvrirFiche(null)
            vm.toucherCase(cap)
        }
    }

    private fun capturer(nom: String) {
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures/d55").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
