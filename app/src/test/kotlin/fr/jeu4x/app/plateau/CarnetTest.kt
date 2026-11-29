package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Visibilite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CarnetTest {
    @get:Rule val dossier = TemporaryFolder()

    @Test
    fun `une partie finie s'inscrit au carnet et se revoit coup par coup jusqu'a la fin`() {
        val carnet = Carnet(File(dossier.root, "carnet"))
        val vm = PartieViewModel({ 3L }, immediat = true, stockage = Stockage(File(dossier.root, "p.txt")), versionRegles = { 3 }, carnet = carnet)
        vm.choisirReglage(Reglage(2, Clan.VEILLEURS))
        vm.commencer()
        var n = 0
        while (!vm.affichage.etat.finie && n++ < 200) vm.jouerAMaPlace()
        val fin = vm.affichage.etat
        val fiches = carnet.fiches()
        assertEquals(1, fiches.size)
        val f = fiches[0]
        assertEquals(fin.gagnant, f.gagnant)
        assertEquals(fin.tour, f.tours)
        // Export puis import dans un autre carnet : la même partie, sans doublon.
        val flux = java.io.ByteArrayOutputStream()
        carnet.exporter(flux)
        val autre = Carnet(File(dossier.root, "autre"))
        assertEquals(1, autre.importer(flux.toByteArray().inputStream()))
        assertEquals(f.sauvegarde.coups, autre.fiches()[0].sauvegarde.coups)

        vm.ouvrirCarnet()
        vm.revoir(f)
        assertEquals(Ecran.REVUE, vm.ecran)
        assertEquals(0, vm.revueIndex)
        assertTrue(vm.revueEtat!!.visibilite.all { it == Visibilite.VISIBLE })
        vm.revueTour(1)
        assertTrue(vm.revueIndex > 0)
        vm.revueAller(vm.revueNbCoups())
        assertTrue(vm.revueEtat!!.finie)
        assertEquals(fin.gagnant, vm.revueEtat!!.gagnant)
        vm.fermerRevue()
        assertEquals(Ecran.CARNET, vm.ecran)
    }
}
