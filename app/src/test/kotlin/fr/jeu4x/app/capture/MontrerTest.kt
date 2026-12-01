package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import fr.jeu4x.app.plateau.casesActives
import fr.jeu4x.app.plateau.signalees
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** D-54 : les portraits de la fenêtre de fin du tour et le signal sur le plateau, sans rien changer aux règles. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi", application = android.app.Application::class)
class MontrerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `toucher un portrait choisit l'unite, Retour ferme`() {
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        vm.jouerAMaPlace()
        compose.waitForIdle()
        for (theme in listOf("art-deco", "voxel")) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            val tour = vm.affichage.etat.tour
            vm.demanderFinDuTour()
            compose.waitForIdle()
            val actives = vm.affichage.casesActives()
            assertTrue("il faut plusieurs unités à montrer", actives.size >= 2)
            assertEquals(actives, vm.affichage.signalees)
            capturer("$theme-fenetre")
            compose.onNodeWithTag("portrait-${actives[1]}").performClick()
            compose.waitForIdle()
            // La fenêtre se ferme, l'unité touchée est choisie, plus de signal ni de pastille.
            assertNull(vm.affichage.confirmerFin)
            assertEquals(actives[1], vm.affichage.choisie)
            assertTrue(vm.affichage.signalees.isEmpty())
            compose.onAllNodesWithTag("pastille").assertCountEquals(0)
            compose.onAllNodesWithTag("unite-suivante").assertCountEquals(0)
            capturer("$theme-choisie")
            // Rien n'a changé dans la partie : même tour, mêmes unités.
            assertEquals(tour, vm.affichage.etat.tour)
            assertEquals(actives, vm.affichage.casesActives())
            // Retour ferme aussi la fenêtre, sans rien choisir.
            vm.toucherCase(actives[1])
            vm.demanderFinDuTour()
            vm.retourEnPartie()
            compose.waitForIdle()
            assertNull(vm.affichage.confirmerFin)
            assertTrue(vm.affichage.signalees.isEmpty())
            if (vm.affichage.choisie != null) vm.toucherCase(vm.affichage.choisie!!)
        }
        // Finir le tour depuis la fenêtre.
        vm.demanderFinDuTour()
        val avant = vm.affichage.etat.tour
        vm.finDuTour()
        compose.waitForIdle()
        assertNotEquals(avant, vm.affichage.etat.tour)
    }

    private fun capturer(nom: String) {
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures/d53").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
