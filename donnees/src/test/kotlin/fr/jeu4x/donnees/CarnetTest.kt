package fr.jeu4x.donnees

import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CarnetTest {
    @get:Rule val tmp = TemporaryFolder()

    private val replayMoteur = """
        jeu4x-replay 3
        regles 3
        codage 3
        graine 42
        reglages 2 11 6 80 0 1 2 3
        actions 0 245 0 17
        controle
        fin 9876543210
    """.trimIndent() + "\n"

    private fun partie(
        id: String = PartieJouee.nouvelId(),
        gagnant: Int? = 0,
        fin: Fin = Fin.VICTOIRE_CAPITALE,
        clanHumain: Int = 2,
        ia: String = "utilite-r3-v1",
        humain: Boolean = true,
        replay: String? = null,
    ) = PartieJouee(
        id = id, jour = "2026-11-29", versionRegles = 3, versionCodage = 3, graine = 42L,
        taille = 11, limiteTours = 80,
        joueurs = listOf(Joueur(0, humain, clanHumain, if (humain) null else "simple-r3"), Joueur(1, false, 1, ia)),
        actions = intArrayOf(0, 245, 0, 17), gagnant = gagnant, scores = listOf(58, 30), tours = 27,
        fin = fin, dureeSecondes = 912, replay = replay,
    )

    private fun carnet() = Carnet(File(tmp.root, "carnet"))

    @Test fun `une partie ecrite se relit a l'identique`() {
        val p = partie(replay = replayMoteur).copie(numero = 7)
        val relue = FormatCarnet.lire(FormatCarnet.ecrire(p)).single()
        assertEquals(p, relue)
        assertEquals(replayMoteur, relue.replay)
    }

    @Test fun `partie sans action, sans gagnant et sans score`() {
        val p = PartieJouee("a", "2026-01-01", 3, 3, -5L, 11, 80, listOf(Joueur(0, true, 0)), IntArray(0),
            null, emptyList(), 0, Fin.ABANDON, 0)
        assertEquals(p, FormatCarnet.lire(FormatCarnet.ecrire(p)).single())
    }

    @Test fun `enregistrer donne un rang et la liste met la plus recente en tete`() {
        val c = carnet()
        val a = c.enregistrer(partie(id = "a"))
        val b = c.enregistrer(partie(id = "b"))
        assertEquals(1, a.numero)
        assertEquals(2, b.numero)
        assertEquals(listOf("b", "a"), c.liste().map { it.id })
        assertEquals(a, c.lire("a"))
    }

    @Test fun `reenregistrer remplace en gardant le rang`() {
        val c = carnet()
        c.enregistrer(partie(id = "a"))
        c.enregistrer(partie(id = "b"))
        val a2 = c.enregistrer(partie(id = "a", gagnant = 1))
        assertEquals(1, a2.numero)
        assertEquals(2, c.liste().size)
        assertEquals(1, c.lire("a")?.gagnant)
    }

    @Test fun `effacer et tout effacer`() {
        val c = carnet()
        c.enregistrer(partie(id = "a"))
        c.enregistrer(partie(id = "b"))
        assertTrue(c.effacer("a"))
        assertFalse(c.effacer("a"))
        assertNull(c.lire("a"))
        assertEquals(1, c.toutEffacer())
        assertTrue(c.liste().isEmpty())
    }

    @Test fun `aucun fichier temporaire ne reste apres une ecriture`() {
        val c = carnet()
        c.enregistrer(partie(id = "a"))
        val noms = File(tmp.root, "carnet").list()!!.toList()
        assertEquals(listOf("a.partie"), noms)
    }

    @Test fun `un fichier abime est saute sans casser la liste`() {
        val c = carnet()
        c.enregistrer(partie(id = "a"))
        File(tmp.root, "carnet/abime.partie").writeText("partie 1\nid abime\n")
        assertEquals(listOf("a"), c.liste().map { it.id })
        assertNull(c.lire("abime"))
    }

    @Test fun `export puis import dans un carnet neuf rend les memes parties`() {
        val c = carnet()
        c.enregistrer(partie(id = "a", replay = replayMoteur))
        c.enregistrer(partie(id = "b", fin = Fin.NULLE, gagnant = null))
        val sortie = ByteArrayOutputStream()
        c.exporter(sortie)
        val texte = sortie.toString("UTF-8")
        assertTrue(texte.startsWith("jeu4x-carnet 1\nparties 2\n"))

        val autre = Carnet(File(tmp.root, "autre"))
        assertEquals(2, autre.importer(ByteArrayInputStream(sortie.toByteArray())))
        assertEquals(c.liste(), autre.liste())
        // Un second import n'ajoute rien.
        assertEquals(0, autre.importer(ByteArrayInputStream(sortie.toByteArray())))
    }

    @Test fun `import a la suite d'un carnet existant`() {
        val source = carnet()
        source.enregistrer(partie(id = "x"))
        val sortie = ByteArrayOutputStream()
        source.exporter(sortie)
        val cible = Carnet(File(tmp.root, "cible"))
        cible.enregistrer(partie(id = "a"))
        cible.enregistrer(partie(id = "b"))
        assertEquals(1, cible.importer(ByteArrayInputStream(sortie.toByteArray())))
        assertEquals(listOf("x", "b", "a"), cible.liste().map { it.id })
        assertEquals(3, cible.lire("x")?.numero)
    }

    @Test fun `version future refusee, cles inconnues ignorees`() {
        assertFailsWith<FormatCarnet.ErreurFormat> { FormatCarnet.lire("jeu4x-carnet 2\n") }
        val p = partie(id = "a")
        val texte = FormatCarnet.ecrire(p).replace("fin-partie\n", "couleur bleue\nfin-partie\n")
        assertEquals(p, FormatCarnet.lire(texte).single())
    }

    @Test fun `fichier tronque refuse`() {
        val texte = FormatCarnet.ecrire(partie(id = "a")).removeSuffix("fin-partie\n")
        assertFailsWith<FormatCarnet.ErreurFormat> { FormatCarnet.lire(texte) }
    }

    @Test fun `identifiants dangereux refuses`() {
        assertFailsWith<IllegalArgumentException> { partie(id = "../hors") }
        assertFailsWith<IllegalArgumentException> { partie(id = "avec espace") }
        assertFailsWith<IllegalArgumentException> { partie(ia = "nom avec espace") }
        assertFailsWith<IllegalArgumentException> { partie(gagnant = 5) }
    }

    @Test fun `statistiques du cote des humains`() {
        val c = carnet()
        c.enregistrer(partie(id = "1", gagnant = 0, clanHumain = 2))                    // victoire
        c.enregistrer(partie(id = "2", gagnant = 1, clanHumain = 2))                    // défaite
        c.enregistrer(partie(id = "3", gagnant = 0, clanHumain = 0, ia = "simple-r3"))   // victoire
        c.enregistrer(partie(id = "4", gagnant = 0, clanHumain = 0))                    // victoire
        c.enregistrer(partie(id = "5", gagnant = null, fin = Fin.NULLE))                // nulle
        c.enregistrer(partie(id = "6", gagnant = null, fin = Fin.ABANDON))              // abandon
        c.enregistrer(partie(id = "7", humain = false))                                 // spectateur
        val s = c.statistiques()
        assertEquals(6, s.parties)
        assertEquals(3, s.victoires)
        assertEquals(1, s.nulles)
        assertEquals(2, s.defaites)
        assertEquals(1, s.abandons)
        assertEquals(1, s.spectateur)
        assertEquals(Bilan(4, 1), s.parClan[2])
        assertEquals(Bilan(2, 2), s.parClan[0])
        assertEquals(Bilan(1, 1), s.parIa["simple-r3"])
        assertEquals(Bilan(5, 2), s.parIa["utilite-r3-v1"])
        assertEquals(0, s.serieEnCours)
        assertEquals(2, s.meilleureSerie)
        assertEquals(0.5, s.tauxVictoire)
        assertEquals(27.0, s.toursMoyens)
    }

    @Test fun `statistiques d'un carnet vide`() {
        val s = carnet().statistiques()
        assertEquals(0, s.parties)
        assertEquals(0.0, s.tauxVictoire)
        assertEquals(0.0, s.dureeMoyenneSecondes)
    }

    @Test fun `mille parties de mille actions restent rapides`() {
        val c = carnet()
        val actions = IntArray(1000) { it * 7 % 900 }
        repeat(1000) { i ->
            c.enregistrer(PartieJouee("p$i", "2026-11-29", 3, 3, i.toLong(), 11, 80,
                listOf(Joueur(0, true, 0), Joueur(1, false, 1, "utilite-r3-v1")), actions, 0, listOf(1, 2), 30,
                Fin.VICTOIRE_POINTS, 600))
        }
        val debut = System.nanoTime()
        val s = c.statistiques()
        val ms = (System.nanoTime() - debut) / 1_000_000
        assertEquals(1000, s.parties)
        assertTrue(ms < 5000, "statistiques en $ms ms")
    }
}
