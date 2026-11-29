package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Sauvegarde et reprise, annulation d'un coup, recommencement d'un tour, plusieurs joueurs sur un téléphone. */
class SauvegardeTest {
    @get:Rule val dossier = TemporaryFolder()

    private fun fichier() = File(dossier.root, "partie.json")
    private fun vm(graine: Long = 11L) = PartieViewModel({ graine }, immediat = true, stockage = Stockage(fichier()), versionRegles = { 3 })

    /** Un déplacement qui ne découvre rien, s'il en existe un. */
    private fun deplacementSansSurprise(v: PartieViewModel): ActionPermise? {
        val a = v.affichage
        return a.permises.filter { it.genre == ActionPermise.DEPLACER }.firstOrNull { d ->
            // Une case déjà visible, entourée de cases visibles : rien à découvrir.
            val e = a.etat
            val (x, y) = e.colonne(d.b) to e.rangee(d.b)
            (-2..2).all { dx -> (-2..2).all { dy ->
                val cx = x + dx; val cy = y + dy
                cx !in 0 until e.taille || cy !in 0 until e.taille || e.visibilite[cy * e.taille + cx] == fr.jeu4x.app.moteur.Visibilite.VISIBLE
            } } && !e.ruines[d.b]
        }
    }

    @Test
    fun `le format se relit a l'identique`() {
        val s = Sauvegarde(42L, listOf(Clan.MURAILLIERS, Clan.VEILLEURS), listOf(-1, 2), listOf(3, 1, 4, 1, 5), 3, setOf(0), "2026-11-29")
        assertEquals(s, Sauvegarde.depuisTexte(s.versTexte()))
        assertNull(Sauvegarde.depuisTexte("pas une sauvegarde"))
    }

    @Test
    fun `une partie quittee se reprend au meme etat`() {
        val v = vm().apply { choisirReglage(Reglage(3, Clan.VEILLEURS, 1)); commencer() }
        repeat(3) { v.jouerAMaPlace() }
        val avant = v.affichage.etat
        v.retourAccueil()
        val w = vm()
        assertTrue(w.reprisePossible)
        w.continuer()
        assertTrue(w.enPartie)
        assertEquals(avant, w.affichage.etat)
        assertTrue(w.affichage.tourHumain)
    }

    @Test
    fun `une autre version des regles n'est pas reprise`() {
        vm().apply { commencer(); retourAccueil() }
        val w = PartieViewModel({ 11L }, immediat = true, stockage = Stockage(fichier()), versionRegles = { 99 })
        assertFalse(w.reprisePossible)
    }

    @Test
    fun `annuler un deplacement qui ne revele rien, puis recommencer son tour une seule fois`() {
        val v = vm().apply { commencer() }
        val depart = v.affichage.etat
        assertFalse(v.affichage.peutAnnuler)
        val d = deplacementSansSurprise(v)
        if (d != null) {
            v.toucherCase(d.a)
            v.toucherCase(d.b)
            assertTrue(v.affichage.peutAnnuler)
            v.annuler()
            assertEquals(depart, v.affichage.etat)
            assertFalse(v.affichage.peutAnnuler)
        }
        // Un coup quelconque, puis on recommence le tour : retour au début, et plus de deuxième fois.
        val m = v.affichage.permises.first { it.genre == ActionPermise.DEPLACER }
        v.toucherCase(m.a)
        v.toucherCase(m.b)
        assertTrue(v.affichage.peutRecommencer)
        v.recommencerTour()
        assertEquals(depart, v.affichage.etat)
        v.toucherCase(m.a)
        v.toucherCase(m.b)
        assertFalse(v.affichage.peutRecommencer)
    }

    @Test
    fun `une case decouverte interdit l'annulation`() {
        val v = vm().apply { commencer() }
        val a = v.affichage
        val e = a.etat
        val d = a.permises.filter { it.genre == ActionPermise.DEPLACER }.firstOrNull { p ->
            val apres = run { v.toucherCase(p.a); v.toucherCase(p.b); v.affichage.etat }
            val revele = e.visibilite.indices.any { e.visibilite[it] != fr.jeu4x.app.moteur.Visibilite.VISIBLE && apres.visibilite[it] == fr.jeu4x.app.moteur.Visibilite.VISIBLE }
            if (revele) true else { if (v.affichage.peutAnnuler) v.annuler(); false }
        }
        assertNotNull(d)
        assertFalse(v.affichage.peutAnnuler)
    }

    @Test
    fun `abandonner efface la sauvegarde`() {
        val v = vm().apply { commencer() }
        assertTrue(fichier().exists())
        v.abandonner()
        assertFalse(fichier().exists())
        assertFalse(v.reprisePossible)
    }
}
