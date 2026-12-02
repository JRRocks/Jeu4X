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

    @Test
    fun `une unite tuee par un monstre de nuit meurt a l'ecran, meme si sa vision disparait avec elle`() {
        val vm = PartieViewModel({ 7L }, immediat = true).apply { commencer() }
        val e = vm.affichage.etat
        val u = e.unites.first { it.joueur == vm.affichage.humain }
        val voisine = (0 until e.taille * e.taille).first { k -> e.distance(k, u.case) == 1 && e.uniteSur(k) == null && e.villeSur(k) == null }
        val monstre = fr.jeu4x.app.moteur.Monstre(voisine, 0, 4, 4)
        val avant = e.copy(monstres = listOf(monstre))
        // Après : l'unité a disparu, et sa case n'est plus vue (c'est elle qui la voyait).
        val vis = e.visibilite.toMutableList().also { it[u.case] = fr.jeu4x.app.moteur.Visibilite.VUE_AUTREFOIS }
        val apres = e.copy(unites = e.unites - u, monstres = listOf(monstre), visibilite = vis)
        val ev = evenements(avant, apres)
        assertTrue(ev.effets.toString(), ev.effets.any { it.case == u.case && it.genre == GenreEffet.DETRUITE })
        assertTrue("le monstre frappe : ${ev.attaques}", ev.attaques.contains(voisine to u.case))
    }
}
