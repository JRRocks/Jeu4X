package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithContentDescription
import fr.jeu4x.app.EcranAccueil
import fr.jeu4x.app.EtatAccueil
import fr.jeu4x.app.EtatMoteur
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.TypeUnite
import fr.jeu4x.app.plateau.EcranNouvellePartie
import fr.jeu4x.app.plateau.Reglage
import fr.jeu4x.app.plateau.EcranPartie
import fr.jeu4x.app.plateau.PartieViewModel
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Écrans en PNG sous app/build/captures/, pour les voir sans téléphone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi", application = android.app.Application::class)
class CapturesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun accueil() {
        compose.setContent { MaterialTheme { EcranAccueil(EtatAccueil("0.1.1", EtatMoteur.Ok(1))) } }
        compose.onNodeWithText("Moteur de règles 1 : contrôle réussi", ignoreCase = true).assertExists()
        capturer("accueil")
    }

    @Test
    fun partie() {
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.plateau.ThemeJeu { fr.jeu4x.app.Jeu(vm) } }
        compose.waitForIdle()
        capturer("menu-principal")
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        compose.waitForIdle()
        capturer("reglage")
        vm.commencer()
        compose.onNodeWithText("Fin du tour", ignoreCase = true).assertExists()
        // Ce que l'essai à l'émulateur lit dans la barre du haut.
        compose.onNodeWithContentDescription("Tour 1 · Votre tour").assertExists()
        capturer("plateau")
        vm.ouvrirMenu(true)
        compose.waitForIdle()
        capturer("menu-en-jeu")
        vm.ouvrirMenu(false)
        // Une unité choisie : pastilles blanches pour aller.
        val h = vm.affichage.humain
        vm.toucherCase(vm.affichage.etat.unites.first { it.joueur == h && it.type == TypeUnite.LANCIER }.case)
        capturer("plateau-choix")
        // Sa capitale : produire, grandir, bâtir.
        val cap = vm.affichage.etat.villes.first { it.joueur == h && it.capitale }.case
        vm.toucherCase(cap)
        if (vm.affichage.villeChoisie != cap) vm.toucherCase(cap)
        capturer("ville")
        vm.ouvrirArbre(true)
        capturer("arbre")
        vm.ouvrirArbre(false)
        // L'ordinateur joue à notre place jusqu'à ce qu'une attaque soit possible : annonce du combat.
        var n = 0
        while (!vm.affichage.etat.finie && n++ < 60) {
            val att = vm.affichage.permises.firstOrNull { it.genre == ActionPermise.ATTAQUER }
            if (att != null) {
                vm.toucherCase(att.a)
                vm.toucherCase(att.b)
                capturer("combat")
                vm.annulerAttaque()
                break
            }
            vm.jouerAMaPlace()
        }
        // Plus tard dans la partie : une ville qui peut produire, grandir ou bâtir.
        val h2 = vm.affichage.humain
        vm.affichage.etat.villes.firstOrNull { v -> v.joueur == h2 && vm.affichage.permises.any { it.a == v.case && it.genre in setOf(ActionPermise.PRODUIRE, ActionPermise.AGRANDIR, ActionPermise.BATIR) } }?.let { v ->
            vm.toucherCase(v.case)
            if (vm.affichage.villeChoisie != v.case) vm.toucherCase(v.case)
            capturer("ville-tard")
        }
        n = 0
        while (!vm.affichage.etat.finie && n++ < 200) vm.jouerAMaPlace()
        capturer("fin")
        vm.ouvrirCarnet()
        capturer("carnet")
        vm.revoir(vm.fiches.first())
        vm.revueAller(vm.revueNbCoups() / 2)
        capturer("revue")
        // La nuit du jeu, revue sans brouillard : premier tour de nuit (tour 7).
        vm.revueAller(0)
        var k = 0
        while (vm.revueEtat?.nuit != true && k++ < 40) vm.revueTour(1)
        vm.revueTour(1)
        capturer("revue-nuit")
    }

    @Test
    fun aideEtGuide() {
        val vm = PartieViewModel({ 7L }, immediat = true)
        compose.setContent { fr.jeu4x.app.plateau.ThemeJeu { fr.jeu4x.app.Jeu(vm) } }
        vm.ouvrirEcran(fr.jeu4x.app.plateau.Ecran.AIDE)
        capturer("aide")
        vm.partieGuidee()
        compose.waitForIdle()
        capturer("guide")
        vm.ouvrirEcran(fr.jeu4x.app.plateau.Ecran.REGLAGES)
        capturer("reglages")
    }

    @Test
    fun deuxJoueursSurUnTelephone() {
        val vm = PartieViewModel({ 12L }, immediat = true)
        compose.setContent { fr.jeu4x.app.plateau.ThemeJeu { fr.jeu4x.app.Jeu(vm) } }
        vm.choisirReglage(Reglage(2, Clan.VEILLEURS, 1, humains = 2))
        vm.commencer()
        vm.finDuTour()
        compose.onNodeWithText("À moi de jouer", ignoreCase = true).assertExists()
        capturer("passation")
        vm.pret()
        compose.waitForIdle()
        capturer("passation-apres")
    }

    /** Chaque thème (D-42) : le plateau au premier tour, puis pendant la nuit du jeu, et la rubrique des Réglages. */
    @Test
    fun themes() {
        val vm = PartieViewModel({ 7L }, immediat = true)
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        for (id in fr.jeu4x.app.plateau.Themes.ORDRE) {
            vm.changerPreferences(vm.preferences.copy(theme = id))
            vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
            vm.commencer()
            compose.onNodeWithText("Fin du tour", ignoreCase = true).assertExists()
            capturer("theme-$id-jour")
            vm.avancerJusquALaNuit()
            compose.waitForIdle()
            kotlin.test.assertTrue(vm.affichage.etat.nuit, "$id : la nuit du jeu n'est pas venue")
            capturer("theme-$id-nuit")
            // Les écrans clés dans chaque thème (D-45) : ville, arbre, menu en jeu, combat, fin, accueil.
            val h = vm.affichage.humain
            vm.affichage.etat.villes.firstOrNull { it.joueur == h && it.capitale }?.case?.let { cap ->
                vm.toucherCase(cap); if (vm.affichage.villeChoisie != cap) vm.toucherCase(cap)
                capturer("theme-$id-ville")
            }
            vm.ouvrirArbre(true); capturer("theme-$id-arbre"); vm.ouvrirArbre(false)
            vm.ouvrirMenu(true); capturer("theme-$id-menu"); vm.ouvrirMenu(false)
            var n = 0
            while (!vm.affichage.etat.finie && n++ < 60) {
                val att = vm.affichage.permises.firstOrNull { it.genre == ActionPermise.ATTAQUER }
                if (att != null) {
                    vm.toucherCase(att.a); vm.toucherCase(att.b)
                    if (vm.affichage.attaque != null) { capturer("theme-$id-combat"); vm.annulerAttaque(); break }
                }
                vm.jouerAMaPlace()
            }
            vm.finirAMaPlace()
            compose.waitForIdle()
            if (vm.affichage.etat.finie) capturer("theme-$id-fin")
            vm.retourAccueil()
            capturer("theme-$id-accueil")
        }
        vm.ouvrirEcran(fr.jeu4x.app.plateau.Ecran.REGLAGES)
        compose.onNodeWithTag("theme-art-deco").performScrollTo().performClick()
        compose.waitForIdle()
        kotlin.test.assertEquals("art-deco", vm.preferences.theme)
        capturer("reglages-theme")
    }

    /** Le plateau en mode sombre du téléphone : sprites de Nuit (D-33). */
    @Test
    @Config(qualifiers = "+night")
    fun plateauDeNuit() {
        val vm = PartieViewModel({ 7L }, immediat = true)
        compose.setContent { fr.jeu4x.app.plateau.ThemeJeu { fr.jeu4x.app.Jeu(vm) } }
        vm.choisirReglage(Reglage(2, Clan.VEILLEURS))
        vm.commencer()
        compose.waitForIdle()
        capturer("plateau-nuit")
    }

    private fun capturer(nom: String) {
        compose.waitForIdle()
        // captureToImage() attend un rafraîchissement que Robolectric ne donne pas : on dessine la vue.
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
