package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.plateau.Ecran
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import fr.jeu4x.app.plateau.Themes
import fr.jeu4x.app.plateau.coupeUnMot
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aucun texte coupé, rogné ou débordant sur un téléphone de 360 dp (Galaxy S25 de l'utilisateur),
 * dans les cinq thèmes, de jour et la nuit du jeu, sur les vrais écrans : chaque texte de l'arbre
 * est mesuré (débordement, mot coupé), et rien ne doit sortir de l'écran ni de son cadre, hors
 * des listes qui défilent. Les captures vont dans `build/captures/360`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi", application = android.app.Application::class)
class TextesCoupesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val fautes = linkedSetOf<String>()

    private fun controler(ecran: String) {
        compose.mainClock.advanceTimeBy(1200)
        compose.waitForIdle()
        capturer(ecran)
        val racine = compose.onRoot(useUnmergedTree = true).fetchSemanticsNode()
        val cadre = racine.boundsInRoot
        fun visite(n: SemanticsNode, defile: Boolean, cadreParent: androidx.compose.ui.geometry.Rect?) {
            val d = defile || n.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null ||
                n.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) != null
            val textes = n.config.getOrNull(SemanticsProperties.Text)
            val action = n.config.getOrNull(SemanticsActions.GetTextLayoutResult)
            if (textes != null && action != null) {
                val t = textes.joinToString("") { it.text }
                val l = mutableListOf<TextLayoutResult>()
                action.action?.invoke(l)
                val r = l.firstOrNull()
                if (t.isNotBlank() && r != null) {
                    // Coupé par le nombre de lignes, ou plus large que sa place.
                    if (r.lineCount > 0 && r.getLineEnd(r.lineCount - 1, visibleEnd = true) < t.trimEnd().length) fautes += "$ecran : « $t » tronqué"
                    // Une ligne plus large que la place du texte (le texte sort de son cadre).
                    if ((0 until r.lineCount).any { r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1f }) fautes += "$ecran : « $t » trop large"
                    if (coupeUnMot(t, r)) fautes += "$ecran : « $t » coupé au milieu d'un mot"
                }
                if (t.isNotBlank() && !d) {
                    val b = n.boundsInRoot
                    // Le texte dépasse du bouton ou de la carte qui le porte (prix rogné sous la carte).
                    if (cadreParent != null && (b.bottom > cadreParent.bottom + 2f || b.top < cadreParent.top - 2f || b.right > cadreParent.right + 2f || b.left < cadreParent.left - 2f))
                        fautes += "$ecran : « $t » dépasse de son bouton ou de sa carte"
                    // Rogné : la partie visible n'a plus les proportions du texte (une réduction à l'échelle, elle,
                    // les garde : c'est la barre du haut qui rapetisse pour tenir) ; ou réduit sous 55 %.
                    if (n.size.width > 0 && n.size.height > 0) {
                        val rl = b.width / n.size.width
                        val rh = b.height / n.size.height
                        if (kotlin.math.abs(rl - rh) > 0.04f) fautes += "$ecran : « $t » rogné"
                        else if (rl < 0.55f) fautes += "$ecran : « $t » réduit sous 55 %"
                    }
                    if (b.bottom > cadre.bottom + 1f || b.right > cadre.right + 1f) fautes += "$ecran : « $t » sort de l'écran"
                }
            }
            // Un bouton qui sort de l'écran ne répond plus (bouton Menu poussé à droite par la barre du haut).
            if (!d && n.config.getOrNull(SemanticsActions.OnClick) != null) {
                val b = n.boundsInRoot
                if (n.size.width > 0 && (b.width < n.size.width - 2f || b.right > cadre.right + 1f))
                    fautes += "$ecran : bouton « ${n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: n.config.getOrNull(SemanticsProperties.TestTag) ?: "?"} » hors de l'écran"
            }
            val cadreEnfants = if (n.config.getOrNull(SemanticsActions.OnClick) != null) n.boundsInRoot else cadreParent
            for (c in n.children) visite(c, d, cadreEnfants)
        }
        visite(racine, false, null)
    }

    @Test
    fun `aucun texte coupe a 360 dp dans les cinq themes`() = parcourir("")

    /** Taille du texte agrandie dans les réglages d'Android (courante sur les Galaxy). */
    @Test @Config(fontScale = 1.15f)
    fun `aucun texte coupe a 360 dp avec le texte agrandi`() = parcourir("x115-")

    @Test @Config(fontScale = 1.3f)
    fun `aucun texte coupe a 360 dp avec le texte tres agrandi`() = parcourir("x130-")

    private fun parcourir(prefixe: String) {
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        // Une partie jouée jusqu'à un tour de nuit tardif : grands nombres dans la barre du haut.
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        // Au premier tour, la capitale peut recruter : cartes des unités (nom sur deux lignes, prix).
        for (theme in Themes.ORDRE) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            val cap = vm.affichage.etat.villes.first { it.joueur == vm.affichage.humain && it.capitale }.case
            vm.toucherCase(cap); if (vm.affichage.villeChoisie != cap) vm.toucherCase(cap)
            controler("$prefixe$theme-ville-recruter")
            vm.toucherCase(cap)
        }
        var k = 0
        while (k++ < 40 && !(vm.affichage.etat.tour >= 15 && vm.affichage.etat.nuit) && !vm.affichage.etat.finie) vm.jouerAMaPlace()
        for (theme in Themes.ORDRE) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            assertTrue("en partie", vm.ecran == Ecran.PARTIE)
            vm.ouvrirEcran(Ecran.REGLAGES)
            controler("$prefixe$theme-reglages")
            vm.retour()
            vm.ouvrirEcran(Ecran.AIDE)
            controler("$prefixe$theme-aide")
            vm.retour()
            controler("$prefixe$theme-plateau-nuit")
            // Le bouton Menu reste entier et à l'écran, même la nuit avec de grands nombres.
            val menu = compose.onNodeWithTag("menu").fetchSemanticsNode()
            val ecranL = compose.onRoot().fetchSemanticsNode().boundsInRoot.right
            if (menu.boundsInRoot.width < menu.size.width - 2f || menu.size.width < 100 || menu.boundsInRoot.right > ecranL + 1f)
                fautes += "$prefixe$theme-plateau-nuit : bouton Menu écrasé ou hors de l'écran (${menu.boundsInRoot})"
            val a = vm.affichage
            val h = a.humain
            a.etat.villes.firstOrNull { it.joueur == h }?.let { v ->
                vm.toucherCase(v.case); if (vm.affichage.villeChoisie != v.case) vm.toucherCase(v.case)
                controler("$prefixe$theme-ville")
                vm.toucherCase(v.case)
            }
            a.etat.unites.firstOrNull { it.joueur == h }?.let { u ->
                vm.toucherCase(u.case)
                controler("$prefixe$theme-unite")
                vm.toucherCase(u.case)
            }
            vm.affichage.permises.firstOrNull { it.genre == ActionPermise.ATTAQUER }?.let { att ->
                vm.toucherCase(att.a); vm.toucherCase(att.b)
                controler("$prefixe$theme-combat")
                vm.annulerAttaque()
            }
            vm.ouvrirArbre(true); controler("$prefixe$theme-arbre"); vm.ouvrirArbre(false)
            vm.ouvrirMenu(true); controler("$prefixe$theme-menu"); vm.ouvrirMenu(false)
            vm.demanderFinDuTour(); controler("$prefixe$theme-fin-du-tour"); vm.annulerFinDuTour()
        }
        // Les écrans hors partie : accueil, nouvelle partie, carnet.
        vm.retourAccueil()
        for (theme in Themes.ORDRE) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            vm.retourAccueil()
            controler("$prefixe$theme-accueil")
            // Tout l'accueil tient sans défiler, avec 56 dp réservés aux barres d'Android.
            val version = compose.onNodeWithText("Version", substring = true).fetchSemanticsNode()
            val bas = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
            val reserve = 56f * compose.activity.resources.displayMetrics.density
            if (version.boundsInRoot.bottom > bas - reserve) fautes += "$prefixe$theme-accueil : la version passe sous les barres d'Android"
            vm.ouvrirReglage()
            controler("$prefixe$theme-nouvelle-partie")
            vm.ouvrirCarnet()
            controler("$prefixe$theme-carnet")
        }
        assertTrue("captures : ${File("build/captures/360").list()?.size}", (File("build/captures/360").list()?.size ?: 0) >= Themes.ORDRE.size * 8)
        if (fautes.isNotEmpty()) File("build/captures/360/${prefixe}fautes.txt").writeText(fautes.joinToString("\n"))
        assertTrue(fautes.joinToString("\n"), fautes.isEmpty())
    }

    private fun capturer(nom: String) {
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures/360").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
