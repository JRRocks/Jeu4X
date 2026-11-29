package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.TypeUnite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Partie guidée de S2 sur le vrai moteur : les premières étapes s'enchaînent, puis le guide se finit. */
class GuideTest {
    @get:Rule val dossier = TemporaryFolder()

    @Test
    fun `les premieres etapes suivent les gestes du joueur`() {
        val vm = PartieViewModel({ 1L }, immediat = true, stockage = Stockage(File(dossier.root, "p.txt")), versionRegles = { 3 })
        vm.partieGuidee()
        val e = vm.affichage.etat
        assertEquals(Clan.MURAILLIERS, e.joueurs[vm.affichage.humain].clan)
        assertEquals(0, vm.affichage.humain)
        assertEquals(1, vm.guideEtape)
        vm.guideCompris()
        assertEquals(2, vm.guideEtape)
        val eclaireur = e.unites.first { it.joueur == 0 && it.type == TypeUnite.ECLAIREUR }
        vm.toucherCase(eclaireur.case)
        assertEquals(3, vm.guideEtape)
        vm.toucherCase(vm.affichage.portee.first())
        assertEquals(4, vm.guideEtape)
        vm.guideCompris()
        assertEquals(5, vm.guideEtape)
        // La sauvegarde garde où en est le guide.
        val s = Stockage(File(dossier.root, "p.txt")).lire()
        assertTrue(s?.guide?.containsAll(setOf(1, 2, 3, 4)) == true)
        vm.finDuTour()
        assertTrue(vm.guideEtape != 5)
        // On joue jusqu'au bout en validant les bulles : le guide se termine par « À vous de jouer ».
        var n = 0
        while (!vm.affichage.etat.finie && vm.guideEtape != 19 && n++ < 60) {
            val g = vm.guideEtape
            when {
                g != null && vm.guideParAccuse(g) -> vm.guideCompris()
                // Étape 10 : ouvrir l'évolution ; étape 11 : prendre « Champs » si on peut.
                g == 10 -> vm.ouvrirArbre(true)
                g == 11 -> { vm.rechercher(fr.jeu4x.app.moteur.Avancee.CHAMPS.ordinal); vm.ouvrirArbre(false); vm.jouerAMaPlace() }
                else -> { vm.ouvrirArbre(false); vm.jouerAMaPlace() }
            }
        }
        if (!vm.affichage.etat.finie) {
            assertEquals(19, vm.guideEtape)
            vm.guideCompris()
            assertNull(vm.guideEtape)
        }
    }

    @Test
    fun `fin du tour avec des unites actives demande confirmation`() {
        val vm = PartieViewModel({ 1L }, immediat = true).apply { choisirReglage(Reglage(2)); commencer() }
        val tour = vm.affichage.etat.tour
        vm.demanderFinDuTour()
        assertTrue((vm.affichage.confirmerFin ?: 0) > 0)
        assertEquals(tour, vm.affichage.etat.tour)
        vm.finDuTour()
        assertNull(vm.affichage.confirmerFin)
        assertTrue(vm.affichage.etat.tour > tour || vm.affichage.etat.finie)
        assertTrue(vm.affichage.permises.any { it.genre == ActionPermise.FIN } || vm.affichage.etat.finie)
    }
}
