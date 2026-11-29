package fr.jeu4x.donnees

/** Parties et victoires pour un clan ou un adversaire. */
data class Bilan(val parties: Int, val victoires: Int) {
    /** Part de victoires, de 0 à 1 ; 0 sans partie. */
    val taux: Double get() = if (parties == 0) 0.0 else victoires.toDouble() / parties
}

/**
 * Statistiques du carnet, vues du côté des joueurs humains.
 *
 * Seules comptent les parties où au moins un humain jouait (une partie regardée en spectateur,
 * IA contre IA, n'entre que dans [spectateur]). Une victoire, c'est un humain qui gagne ; une
 * défaite, tout le reste sauf les nulles (les abandons sont des défaites, comptés aussi à part).
 */
data class Statistiques(
    val parties: Int,
    val victoires: Int,
    val defaites: Int,
    val nulles: Int,
    val abandons: Int,
    /** Bilan selon le clan joué par l'humain. */
    val parClan: Map<Int, Bilan>,
    /** Bilan contre chaque IA adverse (par son nom). */
    val parIa: Map<String, Bilan>,
    val toursMoyens: Double,
    val dureeMoyenneSecondes: Double,
    /** Victoires d'affilée, en partant de la plus récente. */
    val serieEnCours: Int,
    val meilleureSerie: Int,
    /** Parties IA contre IA gardées au carnet. */
    val spectateur: Int,
) {
    val tauxVictoire: Double get() = if (parties == 0) 0.0 else victoires.toDouble() / parties

    companion object {
        fun de(toutes: List<PartieJouee>): Statistiques {
            val avecHumain = toutes.filter { p -> p.joueurs.any { it.humain } }.sortedBy { it.numero }
            val victoires = avecHumain.count { it.victoireHumaine }
            val nulles = avecHumain.count { it.fin == Fin.NULLE }

            val parClan = HashMap<Int, Bilan>()
            val parIa = HashMap<String, Bilan>()
            for (p in avecHumain) {
                val gagne = p.victoireHumaine
                for (clan in p.joueurs.filter { it.humain }.map { it.clan }.distinct()) {
                    val b = parClan[clan] ?: Bilan(0, 0)
                    parClan[clan] = Bilan(b.parties + 1, b.victoires + if (gagne) 1 else 0)
                }
                for (nom in p.joueurs.mapNotNull { it.ia }.distinct()) {
                    val b = parIa[nom] ?: Bilan(0, 0)
                    parIa[nom] = Bilan(b.parties + 1, b.victoires + if (gagne) 1 else 0)
                }
            }

            var meilleure = 0
            var courante = 0
            for (p in avecHumain) {
                courante = if (p.victoireHumaine) courante + 1 else 0
                meilleure = maxOf(meilleure, courante)
            }

            return Statistiques(
                parties = avecHumain.size,
                victoires = victoires,
                defaites = avecHumain.size - victoires - nulles,
                nulles = nulles,
                abandons = avecHumain.count { it.fin == Fin.ABANDON },
                parClan = parClan,
                parIa = parIa,
                toursMoyens = if (avecHumain.isEmpty()) 0.0 else avecHumain.map { it.tours }.average(),
                dureeMoyenneSecondes = if (avecHumain.isEmpty()) 0.0 else avecHumain.map { it.dureeSecondes }.average(),
                serieEnCours = courante,
                meilleureSerie = meilleure,
                spectateur = toutes.size - avecHumain.size,
            )
        }
    }
}
