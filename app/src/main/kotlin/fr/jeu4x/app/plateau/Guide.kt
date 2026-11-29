package fr.jeu4x.app.plateau

import fr.jeu4x.app.R
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Avancee
import fr.jeu4x.app.moteur.Exploitation
import fr.jeu4x.app.moteur.TypeUnite
import fr.jeu4x.app.moteur.Visibilite

/**
 * Première partie guidée (S2, `docs/game-design/aide/partie-guidee.json`) : 19 bulles, une à la
 * fois, la plus petite étape d'abord, aucune pendant le tour de l'ordinateur. Les étapes 14 à 17
 * sont facultatives et expirent au tour 10. Annuler un coup ne fait pas reculer le guide.
 * Graine 0 : la plus petite qui remplit les critères de S2 (`moteur/regles/examples/graine_guidee.rs`).
 */
class Guide(faites: Set<Int> = emptySet()) {
    private val faites = faites.toMutableSet()
    /** L'étape en cours, et ce qu'on avait au moment où elle s'est ouverte. */
    var etape: Int? = null
        private set
    private var debut: Affichage? = null
    private var tourDebut = 0
    private var vuRuine = false
    private var vuEnnemi = false
    private var vuCombat = false

    val etapesFaites: Set<Int> get() = faites
    val fini get() = 19 in faites

    /** Texte de la bulle de chaque étape. */
    fun texte(n: Int): Int = TEXTES[n - 1]

    /** Étapes qui se valident d'un toucher sur « Compris » (ou « À vous de jouer » pour la dernière). */
    fun parAccuse(n: Int) = n in setOf(1, 4, 7, 8, 15, 17, 18, 19)

    fun compris() {
        val n = etape ?: return
        if (parAccuse(n)) terminer(n)
    }

    fun passer() {
        faites.addAll(1..19)
        etape = null
    }

    private fun terminer(n: Int) {
        faites.add(n)
        etape = null
        debut = null
    }

    /** À appeler à chaque changement de l'écran de partie. */
    fun observer(a: Affichage) {
        if (fini) return
        val e = a.etat
        if (e.unites.any { it.joueur != a.humain && e.visibilite[it.case] == Visibilite.VISIBLE }) vuEnnemi = true
        if (e.ruines.any { it }) vuRuine = true
        if (a.attaque != null) vuCombat = true
        // Facultatives (14 à 17) : passées au tour 10.
        if (e.tour >= 10) for (k in 14..17) faites.add(k)
        val n = etape
        if (n != null) {
            if (terminee(n, a)) terminer(n) else return
        }
        if (!a.tourHumain) return
        val suivante = (1..19).firstOrNull { it !in faites && declenchee(it, a) } ?: return
        etape = suivante
        debut = a
        tourDebut = e.tour
    }

    private fun mes(a: Affichage) = a.etat.unites.filter { it.joueur == a.humain }
    private fun capitale(a: Affichage) = a.etat.villes.firstOrNull { it.joueur == a.humain && it.capitale }

    private fun declenchee(n: Int, a: Affichage): Boolean {
        val e = a.etat
        val f = faites
        return when (n) {
            1 -> true
            2 -> 1 in f
            3 -> 2 in f
            4 -> 3 in f
            5 -> 3 in f && e.tour == 1
            6 -> 5 in f || e.tour > 1
            7 -> 6 in f
            8 -> 7 in f
            9 -> e.vivres >= 2 && a.permises.any { it.genre == ActionPermise.EXPLOITER && e.terrains[it.a] == fr.jeu4x.app.moteur.Terrain.FORET }
            10 -> 9 in f && e.vivres >= 5
            11 -> 10 in f
            12 -> capitale(a)?.let { it.niveau < 2 && e.vivres >= it.prixCroissance && it.prixCroissance > 0 } == true
            13 -> capitale(a)?.let { c -> e.uniteSur(c.case) == null && e.vivres >= 4 && e.nbMesUnites < e.entretien } == true
            14 -> vuRuine
            15 -> vuEnnemi
            16 -> vuCombat
            17 -> 16 in f && mes(a).any { it.pv < it.pvMax }
            18 -> e.tour >= 6 || (1..13).all { it in f }
            19 -> 18 in f && ((14..17).all { it in f } || e.tour >= 10)
            else -> false
        }
    }

    private fun terminee(n: Int, a: Affichage): Boolean {
        val d = debut ?: return false
        val e = a.etat
        val avant = d.etat
        return when (n) {
            2 -> a.choisie?.let { e.uniteSur(it)?.type } == TypeUnite.ECLAIREUR
            3 -> mes(a).filter { it.type == TypeUnite.ECLAIREUR }.map { it.case } != mes(d).filter { it.type == TypeUnite.ECLAIREUR }.map { it.case }
            5 -> e.tour > tourDebut
            6 -> e.villes.count { it.joueur == a.humain } > avant.villes.count { it.joueur == a.humain } ||
                // Impossible pour l'instant (aucun village à rallier en vue) : l'étape est sautée.
                (e.tour > tourDebut + 2)
            9 -> e.exploitations.count { it == Exploitation.CUEILLETTE } > avant.exploitations.count { it == Exploitation.CUEILLETTE } ||
                e.tour > tourDebut + 2
            10 -> a.arbreOuvert
            11 -> e.joueurs.getOrNull(a.humain)?.possede(Avancee.CHAMPS) == true || !a.arbreOuvert && e.tour > tourDebut
            12 -> (capitale(a)?.niveau ?: 0) >= 2 || e.tour > tourDebut + 1
            13 -> mes(a).count { it.type == TypeUnite.LANCIER } > mes(d).count { it.type == TypeUnite.LANCIER } || e.tour > tourDebut + 1
            14 -> e.ruines.count { it } < avant.ruines.count { it } || e.tour >= tourDebut + 3
            16 -> a.attaque == null
            else -> false
        }
    }

    companion object {
        const val GRAINE = 0L

        private val TEXTES = listOf(
            R.string.guide_01_bienvenue, R.string.guide_02_choisir_unite, R.string.guide_03_deplacer, R.string.guide_04_brume,
            R.string.guide_05_fin_tour, R.string.guide_06_rallier, R.string.guide_07_ville_neuve, R.string.guide_08_vivres,
            R.string.guide_09_exploiter, R.string.guide_10_evolution, R.string.guide_11_avancee, R.string.guide_12_grandir,
            R.string.guide_13_produire, R.string.guide_14_ruine, R.string.guide_15_ennemi, R.string.guide_16_annonce,
            R.string.guide_17_soin, R.string.guide_18_score, R.string.guide_19_fin,
        )
    }
}
