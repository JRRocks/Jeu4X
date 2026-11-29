package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Visibilite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Plusieurs joueurs sur un téléphone, spectateur, défi du jour, code de carte. */
class ModesTest {
    @get:Rule val dossier = TemporaryFolder()

    private fun vm(graine: Long = 5L) = PartieViewModel(
        { graine }, immediat = true, stockage = Stockage(File(dossier.root, "p.txt")), versionRegles = { 3 },
        records = Records(File(dossier.root, "r.txt")), dateDuJour = { "2026-11-29" },
    )

    @Test
    fun `deux joueurs humains se passent le telephone`() {
        val v = vm().apply { choisirReglage(Reglage(2, Clan.MURAILLIERS, 1, humains = 2)); commencer() }
        val premier = v.affichage.humain
        assertTrue(v.affichage.tourHumain)
        v.finDuTour()
        val j = v.affichage.passation
        assertNotNull(j)
        assertFalse(v.affichage.tourHumain)
        v.pret()
        assertTrue(v.affichage.tourHumain)
        assertTrue(v.affichage.humain != premier)
        assertEquals(v.affichage.humain, v.affichage.etat.joueurCourant)
    }

    @Test
    fun `le spectateur voit toute la carte et compte les parties`() {
        val v = vm().apply { choisirReglage(Reglage(3)); regarder() }
        assertTrue(v.spectateur)
        assertTrue(v.affichage.etat.finie)
        assertTrue(v.affichage.etat.visibilite.all { it == Visibilite.VISIBLE })
        assertEquals(1, v.compteur.parties)
        v.partieSuivante()
        assertEquals(2, v.compteur.parties)
        // Le spectateur ne touche pas à la partie sauvegardée.
        assertFalse(v.reprisePossible)
    }

    @Test
    fun `le defi du jour est la meme carte pour tous, et le record se garde`() {
        val v = vm(1L).apply { defiDuJour() }
        val w = vm(2L).apply { defiDuJour() }
        assertEquals(v.affichage.etat.terrains, w.affichage.etat.terrains)
        assertEquals("2026-11-29", v.defiEnCours)
        var n = 0
        while (!v.affichage.etat.finie && n++ < 200) v.jouerAMaPlace()
        assertTrue(v.affichage.etat.finie)
        val e = v.affichage.etat
        if (e.gagnant == v.affichage.humain) {
            assertTrue(v.nouveauRecord)
            assertEquals(e.tour, Records(File(dossier.root, "r.txt")).lire()["2026-11-29"])
        }
    }

    @Test
    fun `un code de carte redonne la meme carte`() {
        val v = vm(77L).apply { choisirReglage(Reglage(3)); commencer() }
        val code = v.codeCarte
        val w = vm(999L).apply { choisirReglage(Reglage(2, code = code)); commencer() }
        assertEquals(3, w.affichage.etat.nbJoueurs)
        assertEquals(v.affichage.etat.terrains.size, w.affichage.etat.terrains.size)
        assertEquals(code, w.codeCarte)
    }

    @Test
    fun `l'ordinateur peut finir la partie a la place du joueur, qui va au carnet`() {
        val carnet = Carnet(File(dossier.root, "carnet"))
        val v = PartieViewModel({ 9L }, immediat = true, stockage = Stockage(File(dossier.root, "q.txt")), versionRegles = { 3 }, carnet = carnet)
        v.choisirReglage(Reglage(2)); v.commencer()
        v.finirAMaPlace()
        assertTrue(v.affichage.etat.finie)
        assertFalse(v.reprisePossible)
        assertEquals(1, carnet.fiches().size)
    }

    @Test
    fun `deux joueurs humains jouent une partie entiere sur le meme telephone`() {
        val carnet = Carnet(File(dossier.root, "carnet2"))
        val v = PartieViewModel({ 12L }, immediat = true, stockage = Stockage(File(dossier.root, "h.txt")), versionRegles = { 6 }, carnet = carnet)
        v.choisirReglage(Reglage(2, Clan.VEILLEURS, 1, humains = 2)); v.commencer()
        var passations = 0
        var n = 0
        while (!v.affichage.etat.finie && n++ < 400) {
            if (v.affichage.passation != null) { passations++; v.pret() }
            else v.jouerAMaPlace()
        }
        assertTrue(v.affichage.etat.finie)
        assertTrue(passations >= 2)
        assertTrue(v.plusieursHumains)
        assertEquals(1, carnet.fiches().size)
        assertEquals(2, carnet.fiches()[0].sauvegarde.niveaux.count { it < 0 })
    }
}
