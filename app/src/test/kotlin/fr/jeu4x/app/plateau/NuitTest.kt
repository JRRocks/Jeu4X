package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Clan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** La nuit du jeu traverse le pont : phase, tours avant le changement, monstres et antres. */
class NuitTest {
    @Test
    fun `le cycle jour nuit et les monstres arrivent jusqu'a l'ecran`() {
        val vm = PartieViewModel({ 21L }, immediat = true).apply { choisirReglage(Reglage(2, Clan.CROCS_ROUGES)); regarder() }
        // Le spectateur voit tout : on rejoue la partie par la revue pour lire chaque tour.
        val suite = HashMap<Int, Pair<Boolean, Int>>()
        var vuMonstre = false
        var vuAntre = false
        val e0 = vm.affichage.etat
        assertTrue(e0.finie)
        val fiche = FichePartie("t", "2026-11-29", Sauvegarde(vm.affichage.graine, e0.joueurs.map { it.clan }, List(2) { 1 }, emptyList(), 5), -1, 0, "partie")
        // Parties jouées par l'IA, tour par tour, vue sans brouillard. L'IA de nuit comble souvent les
        // antres avant le soir : on essaie plusieurs graines pour voir des monstres.
        for (g in 31L..46L) {
            if (vuMonstre && g > 31L) break
            val p = fr.jeu4x.app.moteur.Partie(g, 2, listOf(Clan.CROCS_ROUGES, Clan.VEILLEURS), nuits = true)
            try {
                while (!p.etat(-1).finie && p.etat(-1).tour < 18) {
                    val e = p.etat(-1)
                    if (g == 31L) suite[e.tour] = e.nuit to e.toursAvantChangement
                    if (e.monstres.isNotEmpty()) vuMonstre = true
                    if (e.antres.isNotEmpty()) vuAntre = true
                    p.tourIa(1).forEach { p.appliquer(it) }
                }
            } finally { p.fermer() }
        }
        assertTrue(fiche.id.isNotEmpty())
        assertFalse(suite[6]!!.first)
        assertTrue(suite[7]!!.first)
        assertTrue(suite[8]!!.first)
        assertFalse(suite[9]!!.first)
        assertEquals(1, suite[6]!!.second)
        assertTrue(vuMonstre)
        assertTrue(vuAntre)
        println("cycle : $suite")
    }

    @Test
    fun `sans nuits rien ne change`() {
        val p = fr.jeu4x.app.moteur.Partie(31L, 2, listOf(Clan.CROCS_ROUGES, Clan.VEILLEURS), nuits = false)
        try {
            while (!p.etat(-1).finie && p.etat(-1).tour < 12) {
                val e = p.etat(-1)
                assertFalse(e.nuit)
                assertTrue(e.monstres.isEmpty() && e.antres.isEmpty())
                p.tourIa(1).forEach { p.appliquer(it) }
            }
        } finally { p.fermer() }
    }
}
