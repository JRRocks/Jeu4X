package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.plateau.GenreEffet
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import fr.jeu4x.app.plateau.dureeAnimation
import fr.jeu4x.app.plateau.evenements
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Animations du plateau dans le vrai jeu (D-49) : une attaque du joueur, image par image, pour
 * chaque variante du combat et de la mort ; un déplacement avec le chemin du moteur.
 * Les images vont dans build/animations-jeu/ ; le test vérifie aussi ce que le moteur rend.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi", application = android.app.Application::class)
class AnimationsJeuTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capturer(dossier: File, nom: String) {
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val petit = Bitmap.createScaledBitmap(image, image.width / 2, image.height / 2, true)
        File(dossier.apply { mkdirs() }, "$nom.png").outputStream().use { petit.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Joue à la place de l'humain jusqu'à ce qu'il puisse attaquer ; rend l'attaque, ou null. */
    private fun jusquAUneAttaque(vm: PartieViewModel): ActionPermise? {
        var n = 0
        while (!vm.affichage.etat.finie && n++ < 80) {
            vm.affichage.permises.firstOrNull { it.genre == ActionPermise.ATTAQUER }?.let { return it }
            vm.jouerAMaPlace()
        }
        return null
    }

    @Test
    fun combatMortEtTrajet() {
        var vm = PartieViewModel({ 7L }, immediat = true)
        var courant by androidx.compose.runtime.mutableStateOf(vm)
        compose.setContent { androidx.compose.runtime.key(courant) { fr.jeu4x.app.Jeu(courant) } }
        val racine = File("build/animations-jeu")
        // D-57 : les combats A, B et C n'existent plus ; l'attaque Voxel joue sa bande rendue (S6.2).
        for (variante in 0..0) {
            vm = PartieViewModel({ 7L }, immediat = true)
            vm.changerPreferences(vm.preferences.copy(theme = "voxel", anMort = variante))
            courant = vm
            vm.choisirReglage(Reglage(2, Clan.MURAILLIERS))
            vm.commencer()
            compose.waitForIdle()
            val att = jusquAUneAttaque(vm) ?: error("aucune attaque possible")
            vm.toucherCase(att.a); vm.toucherCase(att.b)
            compose.waitForIdle()
            // La bande se décode hors du fil d'affichage pendant l'annonce.
            Thread.sleep(600)
            compose.waitForIdle()
            val avant = vm.affichage.etat
            compose.mainClock.autoAdvance = false
            vm.confirmerAttaque()
            val ev = evenements(avant, vm.affichage.etat)
            assertEquals("l'attaque est reconnue", 1, ev.attaques.size)
            assertTrue(ev.effets.any { it.genre == GenreEffet.DEGATS || it.genre == GenreEffet.DETRUITE })
            val duree = dureeAnimation(ev, 0, vm.preferences.vitesse)
            assertEquals(900L, duree)
            val d = File(racine, "combat-bande")
            fr.jeu4x.app.plateau.SuiviBandes.dernier = null
            for (i in 0 until 19) { compose.mainClock.advanceTimeBy(50); capturer(d, "%02d".format(i)) }
            compose.mainClock.autoAdvance = true
            // L'attaquant a joué sa bande rendue, jusqu'à ses dernières images.
            val vu = fr.jeu4x.app.plateau.SuiviBandes.dernier
            assertTrue("bande jouée : $vu", vu != null && vu.second >= 8)
        }
        // Un déplacement de plusieurs cases : le chemin vient du moteur, avec le coût de chaque case.
        vm = PartieViewModel({ 11L }, immediat = true)
        vm.changerPreferences(vm.preferences.copy(theme = "voxel"))
        courant = vm
        vm.choisirReglage(Reglage(2, Clan.VENTS_ERRANTS))
        vm.commencer()
        compose.waitForIdle()
        val h = vm.affichage.humain
        val u = vm.affichage.etat.unites.filter { it.joueur == h }.maxByOrNull { it.pointsRestants } ?: error("pas d'unité")
        vm.toucherCase(u.case)
        compose.waitForIdle()
        capturer(File(racine, "cases"), "cases")
        val loin = vm.affichage.portee.maxByOrNull { vm.affichage.etat.distance(it, u.case) } ?: error("rien d'atteignable")
        compose.mainClock.autoAdvance = false
        vm.toucherCase(loin)
        val chemin = vm.affichage.chemin
        assertTrue("le chemin du moteur arrive à la case touchée", chemin != null && chemin.first == loin && chemin.second.last().first == loin)
        assertTrue(chemin!!.second.all { it.second in 1..2 })
        val d = File(racine, "trajet-C")
        for (i in 0 until 14) { compose.mainClock.advanceTimeBy(60); capturer(d, "%02d".format(i)) }
        compose.mainClock.autoAdvance = true
    }
}
