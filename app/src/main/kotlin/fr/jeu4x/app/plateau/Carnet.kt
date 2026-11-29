package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Etat
import fr.jeu4x.app.moteur.Partie
import java.io.File

/**
 * Une partie du carnet, telle que l'écran la montre. Le carnet lui-même est le module `:donnees`
 * de S4 ([fr.jeu4x.donnees.Carnet]) ; ceci n'en est que la lecture pour le jeu.
 * [gagnant] : -1 pour une nulle, -2 pour un abandon. [mode] : « partie » ou « defi ».
 */
data class FichePartie(
    val id: String,
    val date: String,
    val sauvegarde: Sauvegarde,
    val gagnant: Int,
    val tours: Int,
    val mode: String,
)

/** Nom de l'IA au carnet : l'IA en service de S3, avec son niveau (« utilite-r3-v3_n1 »). */
const val NOM_IA = "utilite-r5-v1"

/**
 * Le carnet des parties : passe par le module `:donnees` de S4 (un fichier par partie,
 * export et import au format `.jeu4x`, statistiques).
 */
class Carnet(dossier: File?) {
    private val d = dossier?.let { fr.jeu4x.donnees.Carnet(it) }

    fun fiches(): List<FichePartie> = runCatching { d?.liste().orEmpty().mapNotNull { versFiche(it) } }.getOrDefault(emptyList())

    /** Range une partie finie (ou abandonnée). [scores] : points de chaque joueur à la fin. */
    fun ajouter(f: FichePartie, scores: List<Int>, fin: fr.jeu4x.donnees.Fin, dureeSecondes: Int, taille: Int, limiteTours: Int) {
        val carnet = d ?: return
        val s = f.sauvegarde
        runCatching {
            carnet.enregistrer(
                fr.jeu4x.donnees.PartieJouee(
                    id = f.id, jour = f.date.take(10), versionRegles = s.regles, versionCodage = 3,
                    graine = s.graine, taille = taille, limiteTours = limiteTours,
                    joueurs = s.clans.indices.map { j ->
                        val n = s.niveaux[j]
                        fr.jeu4x.donnees.Joueur(place = j, humain = n < 0, clan = s.clans[j].ordinal, ia = if (n < 0) null else "${NOM_IA}_n$n")
                    },
                    actions = s.coups.toIntArray(), gagnant = f.gagnant.takeIf { it >= 0 }, scores = scores, tours = f.tours,
                    fin = fin, dureeSecondes = dureeSecondes,
                ),
            )
        }
    }

    fun effacer(id: String) {
        d?.effacer(id)
    }

    fun exporter(sortie: java.io.OutputStream) {
        d?.exporter(sortie)
    }

    fun importer(entree: java.io.InputStream): Int = d?.importer(entree) ?: 0

    private fun versFiche(p: fr.jeu4x.donnees.PartieJouee): FichePartie? {
        val clans = p.joueurs.sortedBy { it.place }.map { fr.jeu4x.app.moteur.Clan.entries.getOrNull(it.clan) ?: return null }
        val niveaux = p.joueurs.sortedBy { it.place }.map { j -> if (j.humain) -1 else j.ia?.substringAfterLast("_n", "1")?.toIntOrNull() ?: 1 }
        val s = Sauvegarde(p.graine, clans, niveaux, p.actions.toList(), p.versionRegles, nuits = !p.id.endsWith("_sn"))
        val gagnant = when (p.fin) {
            fr.jeu4x.donnees.Fin.ABANDON -> -2
            else -> p.gagnant ?: -1
        }
        return FichePartie(p.id, p.jour, s, gagnant, p.tours, if (p.id.startsWith("defi")) "defi" else "partie")
    }
}

/**
 * Revoir une partie du carnet coup par coup, sans brouillard. On rejoue le journal jusqu'au coup
 * voulu (le moteur est reproductible : même graine, mêmes coups, même partie).
 */
class Revue(val fiche: FichePartie) {
    private val s = fiche.sauvegarde
    val nbCoups get() = s.coups.size
    /** Index des coups qui finissent un tour (action 0), pour sauter de tour en tour. */
    private val fins = s.coups.indices.filter { s.coups[it] == 0 }.map { it + 1 }
    var index = 0
        private set
    var etat: Etat = calculer(0)
        private set

    private fun calculer(k: Int): Etat {
        val p = Partie(s.graine, s.clans.size, s.clans, s.nuits)
        try {
            if (k > 0) p.appliquerSuite(s.coups.subList(0, k))
            return p.etat(-1)
        } finally {
            p.fermer()
        }
    }

    fun aller(k: Int) {
        index = k.coerceIn(0, nbCoups)
        etat = calculer(index)
    }

    fun coupSuivant() = aller(index + 1)
    fun coupPrecedent() = aller(index - 1)
    fun tourSuivant() = aller(fins.firstOrNull { it > index } ?: nbCoups)
    fun tourPrecedent() = aller(fins.lastOrNull { it < index } ?: 0)
}
