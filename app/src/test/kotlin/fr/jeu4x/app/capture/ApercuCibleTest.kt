package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.plateau.ApercuCible
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus de D-56 (la case de la cible en rouge, à la place de l'anneau), à faire valider avant de
 * coder : la vraie partie, une unité choisie avec ses cibles, puis une cible annoncée. Le dessin des
 * variantes ne vit que pour ces aperçus (`ApercuCible`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi", application = android.app.Application::class)
class ApercuCibleTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @After fun apres() { ApercuCible.variante = -1; ApercuCible.phase = 0.5f }

    @Test
    fun apercus() {
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(kotlin.io.path.createTempDirectory("carnet").toFile()), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        var n = 0
        while (vm.affichage.permises.none { it.genre == ActionPermise.ATTAQUER } && n++ < 60 && !vm.affichage.etat.finie) vm.jouerAMaPlace()
        val att = vm.affichage.permises.first { it.genre == ActionPermise.ATTAQUER }
        for (theme in listOf("voxel", "art-deco")) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            if (vm.affichage.choisie != att.a) vm.toucherCase(att.a)
            assertTrue(vm.affichage.cibles.isNotEmpty())
            for ((v, nom) in listOf(-1 to "avant", 0 to "A-case-pleine", 1 to "B-bord-epais", 2 to "C-pulsation")) {
                ApercuCible.variante = v
                if (v == 2) {
                    ApercuCible.phase = 0f; capturer("$theme-$nom-creux")
                    ApercuCible.phase = 1f; capturer("$theme-$nom-plein")
                } else capturer("$theme-$nom")
            }
            // La cible annoncée (premier toucher) : le panneau du combat est ouvert.
            vm.toucherCase(att.b)
            for ((v, nom) in listOf(-1 to "avant", 0 to "A-case-pleine", 1 to "B-bord-epais")) {
                ApercuCible.variante = v; ApercuCible.phase = 1f
                capturer("$theme-annonce-$nom")
            }
            vm.annulerAttaque()
            ApercuCible.variante = -1
        }
    }

    private fun capturer(nom: String) {
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        vue.invalidate()
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/apercus-d56").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
