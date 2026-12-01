package fr.jeu4x.app.plateau

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Etat
import fr.jeu4x.app.moteur.Monstre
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

/** Le toucher sur le plateau (D-56, T1 à T5) : la case visée, les silhouettes, les panneaux qui absorbent. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi", application = android.app.Application::class)
class ToucherTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun partie(): PartieViewModel {
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = Carnet(kotlin.io.path.createTempDirectory("carnet").toFile()), versionRegles = { 3 })
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(2, Clan.MURAILLIERS))
        vm.commencer()
        return vm
    }

    private val p = { e: Etat -> Perspective(e.taille, demiLargeur = 44f) }

    /** La case juste derrière `case` à l'écran (au-dessus) : colonne − 1, rangée + 1. */
    private fun derriere(e: Etat, case: Int): Int? {
        val x = e.colonne(case) - 1
        val y = e.rangee(case) + 1
        return if (x in 0 until e.taille && y in 0 until e.taille) y * e.taille + x else null
    }

    @Test
    fun `T2 - le centre de la case de derriere l'emporte sur la silhouette de l'unite de devant`() {
        val e = partie().affichage.etat
        val u = e.unites.first { derriere(e, it.case) != null && e.uniteSur(derriere(e, it.case)!!) == null }
        val b = derriere(e, u.case)!!
        val pp = p(e)
        val (bx, by) = pp.centre(e.colonne(b), e.rangee(b))
        assertEquals(b, caseTouchee(pp, e, bx, by))
        // Le corps de l'unité, lui, reste à elle.
        val (ux, uy) = pp.centre(e.colonne(u.case), e.rangee(u.case))
        assertEquals(u.case, caseTouchee(pp, e, ux, uy - 10f))
    }

    @Test
    fun `T3 - le cercle rouge d'un monstre repond, meme au-dessus de sa case`() {
        val e0 = partie().affichage.etat
        val case = (0 until e0.taille * e0.taille).first { k -> e0.uniteSur(k) == null && e0.villeSur(k) == null && derriere(e0, k) != null }
        val e = e0.copy(monstres = listOf(Monstre(case, 0, 4, 4)))
        val pp = p(e)
        val (cx, cy) = pp.centre(e.colonne(case), e.rangee(case))
        // Le haut du cercle rouge, sur la case de derrière.
        assertEquals(case, caseTouchee(pp, e, cx, cy - SILHOUETTE_Y - SILHOUETTE_R + 3f, cibles = setOf(case)))
        // Sans être une cible, sa silhouette répond aussi hors du cœur des cases.
        assertEquals(case, caseTouchee(pp, e, cx + 15f, cy - 26f))
    }

    @Test
    fun `T4 - le mur arriere d'une ville ouvre la ville, pas la case de derriere`() {
        val e = partie().affichage.etat
        val v = e.villes.first()
        val pp = p(e)
        val (cx, cy) = pp.centre(e.colonne(v.case), e.rangee(v.case))
        assertEquals(v.case, caseTouchee(pp, e, cx + 18f, cy - 26f))
    }

    @Test
    fun `T5 - retoucher la cible annoncee attaque`() {
        val vm = partie()
        var n = 0
        while (vm.affichage.permises.none { it.genre == ActionPermise.ATTAQUER } && n++ < 60 && !vm.affichage.etat.finie) vm.jouerAMaPlace()
        val att = vm.affichage.permises.first { it.genre == ActionPermise.ATTAQUER }
        vm.toucherCase(att.a)
        vm.toucherCase(att.b)
        assertEquals(att.b, vm.affichage.attaque?.first)
        val avant = vm.affichage.etat
        vm.toucherCase(att.b)
        assertNull(vm.affichage.attaque)
        assertNotEquals("l'attaque a eu lieu", avant, vm.affichage.etat)
    }

    @Test
    fun `T1 - le panneau et la barre absorbent le toucher`() {
        val vm = partie()
        compose.setContent { fr.jeu4x.app.Jeu(vm) }
        compose.waitForIdle()
        val h = vm.affichage.humain
        val u = vm.affichage.etat.unites.first { it.joueur == h && vm.affichage.permises.any { a -> a.genre == ActionPermise.DEPLACER && a.a == it.case } }
        vm.toucherCase(u.case)
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        // Des points du panneau du bas et de la barre du haut sous lesquels se trouve une case du plateau :
        // sans absorption, le toucher irait à cette case (l'unité partirait, ou serait lâchée).
        val racine = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val taille = vm.affichage.etat.taille
        val nom = compose.onNodeWithText(compose.activity.resources.getStringArray(fr.jeu4x.app.R.array.noms_unites)[u.type.ordinal]).fetchSemanticsNode().boundsInRoot
        val barre = compose.onAllNodesWithContentDescription("Tour", substring = true)[0].fetchSemanticsNode().boundsInRoot
        // Le plateau glissé vers le bas, pour qu'il passe sous le panneau ; puis l'unité choisie à nouveau.
        compose.onNodeWithTag("plateau").performTouchInput { swipe(center, center + androidx.compose.ui.geometry.Offset(0f, height * 0.25f), 400) }
        compose.mainClock.advanceTimeBy(500); compose.waitForIdle()
        if (vm.affichage.choisie != u.case) vm.toucherCase(u.case)
        compose.mainClock.advanceTimeBy(800); compose.waitForIdle()
        // Le cadrage est relevé au dessin : on dessine l'écran une fois.
        compose.activity.window.decorView.let { v -> v.draw(android.graphics.Canvas(android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888))) }
        val points = buildList {
            var x = 30f
            while (x < racine.width - 30f) {
                for (y in listOf(nom.top - 20f, nom.center.y, barre.center.y)) add(androidx.compose.ui.geometry.Offset(x, y))
                x += 40f
            }
        }.filter { CadrageVu.caseSous(it.x, it.y, taille) != null }.let { l -> l.filterIndexed { i, _ -> i % maxOf(1, l.size / 6) == 0 } }
        assertTrue("au moins un point au-dessus d'une case", points.isNotEmpty())
        val etat = vm.affichage.etat
        for (pt in points) {
            compose.onRoot().performTouchInput { click(pt) }
            compose.mainClock.advanceTimeBy(500)
            compose.waitForIdle()
            assertEquals("toucher en $pt", u.case, vm.affichage.choisie)
            assertEquals("toucher en $pt", etat, vm.affichage.etat)
        }
        assertTrue(vm.affichage.portee.isNotEmpty())
    }
}
