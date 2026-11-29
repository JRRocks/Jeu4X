package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.TypeUnite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Les animations se lisent dans la différence entre deux états du vrai moteur. */
class AnimationsTest {
    @Test
    fun `un deplacement est vu comme tel`() {
        val vm = PartieViewModel({ 7L }, immediat = true).apply { commencer() }
        val avant = vm.affichage.etat
        val u = avant.unites.first { it.joueur == vm.affichage.humain && it.type == TypeUnite.LANCIER }
        vm.toucherCase(u.case)
        val vers = vm.affichage.portee.first()
        vm.toucherCase(vers)
        val ev = evenements(avant, vm.affichage.etat)
        assertEquals(u.case, ev.mouvements[vers])
    }

    @Test
    fun `une partie entiere donne des degats et des prises de ville`() {
        val vm = PartieViewModel({ 7L }, immediat = true).apply { commencer() }
        val genres = HashSet<GenreEffet>()
        var n = 0
        while (!vm.affichage.etat.finie && n++ < 200) {
            val avant = vm.affichage.etat
            val att = vm.affichage.permises.firstOrNull { it.genre == ActionPermise.ATTAQUER }
            if (att != null) { vm.toucherCase(att.a); vm.toucherCase(att.b); vm.confirmerAttaque() }
            else vm.jouerAMaPlace()
            evenements(avant, vm.affichage.etat).effets.forEach { genres.add(it.genre) }
        }
        assertTrue(genres.toString(), GenreEffet.DEGATS in genres || GenreEffet.DETRUITE in genres)
        assertTrue(genres.toString(), GenreEffet.CAPTURE in genres || GenreEffet.CROISSANCE in genres)
    }
}
