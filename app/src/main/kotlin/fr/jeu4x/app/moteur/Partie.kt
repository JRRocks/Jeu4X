package fr.jeu4x.app.moteur

/** Terrains, dans l'ordre du moteur (`regles::plateau::Terrain`). */
enum class Terrain { PLAINE, FORET, COLLINE, MONTAGNE, EAU }

/** État d'une case pour le joueur qui regarde (`regles::partie::Visibilite`). */
enum class Visibilite { INCONNUE, VUE_AUTREFOIS, VISIBLE }

/** Types d'unités, dans l'ordre du moteur (`regles::donnees::TypeUnite`). */
enum class TypeUnite(val id: String) {
    ECLAIREUR("scout"), LANCIER("spearman"), ARCHER("archer"), CAVALIER("rider"), CATAPULTE("catapult"),
    COUREUR("ridge_runner"), PORTE_PAVOIS("shield_bearer"), ASTRONOME("astronomer"), PLANEUR("glider_scout");

    /** Logo de spécialité du thème (D-51) : `logo_<id>`, l'id de `specialites.json` de S2. */
    val logo: String get() = "logo_$id"
}

/** Clans, dans l'ordre du moteur (`regles::donnees::Clan`). */
enum class Clan { CROCS_ROUGES, MURAILLIERS, VEILLEURS, VENTS_ERRANTS }

/** Avancées, dans l'ordre du moteur (`regles::donnees::Avancee`) : trois branches de cinq. */
enum class Avancee { ARCS, DRESSAGE, REMPARTS, FORGE, ARENE, CHAMPS, CARRIERES, MARCHES, GRENIERS, VERGER, SENTIERS, MECANIQUE, CARTOGRAPHES, ECOLES, TOUR }

/** Bâtiments, dans l'ordre du moteur (`regles::donnees::Batiment`). */
enum class Batiment { REMPARTS, MARCHE, ARENE, VERGER, TOUR }

/** Exploitations, dans l'ordre du moteur. */
enum class Exploitation { CUEILLETTE, CHAMP, CARRIERE }

/** Coût de production de chaque type d'unité (§ 12.3). */
val COUT_UNITE = mapOf(
    TypeUnite.ECLAIREUR to 3, TypeUnite.LANCIER to 4, TypeUnite.ARCHER to 5, TypeUnite.CAVALIER to 6, TypeUnite.CATAPULTE to 8,
    TypeUnite.COUREUR to 4, TypeUnite.PORTE_PAVOIS to 4, TypeUnite.ASTRONOME to 4, TypeUnite.PLANEUR to 4,
)

/** Écarts de spécialité, dans l'ordre du moteur (`regles::donnees::Ecart`) ; [icone] est le nom du thème. */
enum class Ecart(val icone: String) {
    DEPLACEMENT("icone_deplacement"), VISION("icone_spectateur"), PORTEE("icone_portee"), PORTEE_MIN("icone_portee_min"),
    CONTRE_CAVALIER("icone_contre_cavalier"), CONTRE_ARCHER("icone_contre_archer"), CONTRE_LANCIER("icone_contre_lancier"),
    SIEGE("icone_siege"), FRAPPE_REPLI("icone_frappe_repli"), GARDE("icone_garde"), SANS_ATTAQUE("icone_sans_attaque"),
    LUNETTE("icone_lunette"), MONTAGNE("icone_montagne"),
}

/**
 * La fiche d'un type d'unité (D-51), lue dans le moteur : rien n'est recopié ici.
 * [ecarts] : seulement ce qui s'écarte de l'unité classique, avec la valeur du moteur.
 */
data class FicheType(val type: TypeUnite, val cout: Int, val vie: Int, val attaque: Int, val defense: Int, val ecarts: List<Pair<Ecart, Int>>) {
    companion object {
        private val cache = java.util.concurrent.ConcurrentHashMap<TypeUnite, FicheType>()

        fun de(t: TypeUnite): FicheType = cache.getOrPut(t) { lire(t, Moteur.fiche(t.ordinal)) }

        internal fun lire(t: TypeUnite, v: IntArray): FicheType {
            val n = v[4]
            return FicheType(t, v[0], v[1], v[2], v[3], (0 until n).map { i -> Ecart.entries[v[5 + 2 * i]] to v[6 + 2 * i] })
        }
    }
}

/** Unité classique de S2 (`specialites.json`) : les écarts se lisent par rapport à elle. */
private val CLASSIQUE = mapOf(Ecart.DEPLACEMENT to 1, Ecart.VISION to 2, Ecart.PORTEE to 1)

/** L'écart en chiffres, tel que la fiche l'affiche : « +2 », « −1 », « 2 », ou rien pour une capacité. */
fun libelleEcart(e: Ecart, valeur: Int): String = when (e) {
    Ecart.DEPLACEMENT, Ecart.VISION, Ecart.PORTEE -> {
        val d = valeur - CLASSIQUE.getValue(e)
        if (d >= 0) "+$d" else "−${-d}"
    }
    Ecart.PORTEE_MIN, Ecart.LUNETTE -> "$valeur"
    Ecart.CONTRE_CAVALIER, Ecart.CONTRE_ARCHER, Ecart.CONTRE_LANCIER, Ecart.SIEGE, Ecart.GARDE -> "+$valeur"
    Ecart.FRAPPE_REPLI, Ecart.SANS_ATTAQUE, Ecart.MONTAGNE -> ""
}

data class Unite(
    val joueur: Int,
    val case: Int,
    val pointsRestants: Int,
    val type: TypeUnite = TypeUnite.LANCIER,
    val pv: Int = 10,
    val pvMax: Int = 10,
    val aBouge: Boolean = false,
    val aAttaque: Boolean = false,
    val peutAgir: Boolean = true,
)

/** Ville ou village connu ; `joueur` = -1 pour un village neutre. Revenu et prix : les siennes seulement. */
data class Ville(
    val case: Int,
    val joueur: Int,
    val capitale: Boolean,
    val niveau: Int = 1,
    val revenu: Int = 0,
    val prixCroissance: Int = 0,
    val batiments: Int = 0,
    val rayon: Int = 1,
) {
    fun a(b: Batiment) = batiments and (1 shl b.ordinal) != 0
}

/** Informations publiques d'un joueur. */
data class InfoJoueur(val clan: Clan, val score: Int, val avancees: Int, val annonce: Boolean, val elimine: Boolean) {
    fun possede(a: Avancee) = avancees and (1 shl a.ordinal) != 0
}

/** Une action permise, telle que le moteur la décrit (`moteur/android`, `decrire`). */
data class ActionPermise(val numero: Int, val genre: Int, val a: Int, val b: Int) {
    companion object {
        const val FIN = 0
        const val DEPLACER = 1
        const val ATTAQUER = 2
        const val LUNETTE = 3
        const val RALLIER = 4
        const val RENVOYER = 5
        const val PRODUIRE = 6
        const val AGRANDIR = 7
        const val EXPLOITER = 8
        const val BATIR = 9
        const val RECHERCHER = 10
        const val COMBLER = 11

        fun depuisBloc(b: IntArray) = (0 until b.size / 4).map { ActionPermise(b[4 * it], b[4 * it + 1], b[4 * it + 2], b[4 * it + 3]) }
    }
}

/** Monstre de nuit visible (D-32, `nuit.md` § 4.4) : 0 Rôdeur de brume, 1 Hurle-marée, 2 Mange-lueur. */
data class Monstre(val case: Int, val id: Int, val pv: Int, val pvMax: Int)

data class Annonce(val degats: Int, val riposte: Int, val cibleDetruite: Boolean, val attaquantDetruit: Boolean)

/**
 * Ce que voit un joueur, lu en un seul appel au moteur : rien de ce qu'il ne sait pas
 * (brouillard). Les cases sont des numéros : jamais d'adresse à l'écran (D-16).
 */
data class Etat(
    val taille: Int,
    val tour: Int,
    val joueurCourant: Int,
    val finie: Boolean,
    val limiteTours: Int,
    /** Terrain de chaque case ; `null` pour une case inconnue. */
    val terrains: List<Terrain?>,
    val unites: List<Unite>,
    val nbJoueurs: Int = 2,
    val visibilite: List<Visibilite> = terrains.map { if (it == null) Visibilite.INCONNUE else Visibilite.VISIBLE },
    val villes: List<Ville> = emptyList(),
    val gagnant: Int = -1,
    val seuil: Int = 45,
    val joueur: Int = 0,
    val vivres: Int = 0,
    val revenu: Int = 0,
    val entretien: Int = 0,
    val nbMesUnites: Int = 0,
    val joueurs: List<InfoJoueur> = emptyList(),
    /** Joueur dont la ville tient la case (-1 : aucun), cases connues seulement. */
    val territoire: List<Int> = List(terrains.size) { -1 },
    val exploitations: List<Exploitation?> = List(terrains.size) { null },
    val ruines: List<Boolean> = List(terrains.size) { false },
    /** Prix de chaque avancée pour ce joueur, et si elle lui est ouverte. */
    val prixAvancees: List<Int> = List(15) { 0 },
    val avanceesOuvertes: List<Boolean> = List(15) { false },
    val merveillesPrises: List<Boolean> = List(3) { false },
    /** Monstres de nuit visibles (camp « la nuit », à part des joueurs). */
    val monstres: List<Monstre> = emptyList(),
    /** Nuit du jeu (D-32) : vrai pendant les tours de nuit. */
    val nuit: Boolean = false,
    /** Tours avant le prochain changement de phase (0 si la partie est sans nuits). */
    val toursAvantChangement: Int = 0,
    /** Antres connus du joueur (cases). */
    val antres: Set<Int> = emptySet(),
) {
    fun monstreSur(case: Int) = monstres.firstOrNull { it.case == case }
    fun colonne(case: Int) = case % taille
    fun rangee(case: Int) = case / taille
    fun uniteSur(case: Int) = unites.firstOrNull { it.case == case }
    fun villeSur(case: Int) = villes.firstOrNull { it.case == case }
    fun distance(a: Int, b: Int) = maxOf(kotlin.math.abs(colonne(a) - colonne(b)), kotlin.math.abs(rangee(a) - rangee(b)))

    companion object {
        fun depuisBloc(b: IntArray): Etat {
            var k = 0
            fun lire() = b[k++]
            val taille = lire(); val tour = lire(); val courant = lire(); val finie = lire() != 0
            val gagnant = lire(); val limite = lire(); val seuil = lire(); val nb = lire()
            val joueur = lire(); val vivres = lire(); val revenu = lire(); val entretien = lire(); val nbMiennes = lire()
            val joueurs = List(nb) { InfoJoueur(Clan.entries[lire()], lire(), lire(), lire() != 0, lire() != 0) }
            val n = taille * taille
            val terrains = List(n) { lire().let { t -> if (t < 0) null else Terrain.entries[t] } }
            val visibilite = List(n) { Visibilite.entries[lire()] }
            val territoire = List(n) { lire() }
            val exploitations = List(n) { lire().let { e -> if (e < 0) null else Exploitation.entries[e] } }
            val ruines = List(n) { lire() != 0 }
            // Les monstres visibles arrivent dans la même liste : joueur -2, type 100 + id du monstre.
            val unites = ArrayList<Unite>()
            val monstres = ArrayList<Monstre>()
            repeat(lire()) {
                val j = lire(); val c = lire(); val t = lire(); val pv = lire(); val pvMax = lire()
                val pts = lire(); val bouge = lire() != 0; val attaque = lire() != 0; val agir = lire() != 0
                if (j < 0 || t >= 100) monstres.add(Monstre(c, (t - 100).coerceIn(0, 2), pv, pvMax))
                else unites.add(Unite(joueur = j, case = c, type = TypeUnite.entries[t], pv = pv, pvMax = pvMax, pointsRestants = pts, aBouge = bouge, aAttaque = attaque, peutAgir = agir))
            }
            val villes = List(lire()) {
                Ville(case = lire(), joueur = lire(), capitale = lire() != 0, niveau = lire(), revenu = lire(), prixCroissance = lire(), batiments = lire(), rayon = lire())
            }
            val prix = ArrayList<Int>(); val ouvertes = ArrayList<Boolean>()
            repeat(15) { prix.add(lire()); ouvertes.add(lire() != 0) }
            val merveilles = List(3) { lire() != 0 }
            val nuit = k < b.size && lire() == 1
            val avant = if (k < b.size) lire() else 0
            val antres = if (k < b.size) List(lire()) { lire() }.toSet() else emptySet()
            return Etat(
                taille = taille, tour = tour, joueurCourant = courant, finie = finie, limiteTours = limite,
                terrains = terrains, unites = unites, nbJoueurs = nb, visibilite = visibilite, villes = villes,
                gagnant = gagnant, seuil = seuil, joueur = joueur, vivres = vivres, revenu = revenu, entretien = entretien,
                nbMesUnites = nbMiennes, joueurs = joueurs, territoire = territoire, exploitations = exploitations, ruines = ruines,
                prixAvancees = prix, avanceesOuvertes = ouvertes, merveillesPrises = merveilles,
                monstres = monstres, nuit = nuit, toursAvantChangement = avant, antres = antres,
            )
        }
    }
}

/**
 * Une partie tenue par le moteur Rust. À fermer par [fermer].
 * Elle tient le journal des actions appliquées : graine, clans et journal suffisent à la
 * rejouer à l'identique (sauvegarde, annulation, carnet).
 */
class Partie(val graine: Long, val nbJoueurs: Int = 2, val clans: List<Clan> = Clan.entries.take(nbJoueurs), val nuits: Boolean = true) {
    private var poignee: Long = Moteur.nouvellePartieNuits(graine, nbJoueurs, clans.map { it.ordinal }.toIntArray(), nuits)
    private val journal = ArrayList<Int>()

    /** Numéros des actions appliquées depuis le début, dans l'ordre. */
    val coups: List<Int> get() = journal

    fun etat(joueur: Int): Etat = Etat.depuisBloc(Moteur.etat(vivante(), joueur))
    fun permises(): List<ActionPermise> = ActionPermise.depuisBloc(Moteur.permises(vivante()))
    fun appliquer(numero: Int): Boolean {
        val ok = Moteur.appliquer(vivante(), numero) == 0
        if (ok) journal.add(numero)
        return ok
    }

    /** Applique une suite d'actions d'un seul appel ; rend le nombre appliqué (arrêt au premier refus). */
    fun appliquerSuite(numeros: List<Int>): Int {
        val k = Moteur.appliquerSuite(vivante(), numeros.toIntArray())
        journal.addAll(numeros.subList(0, k))
        return k
    }

    fun annonce(depart: Int, cible: Int): Annonce? =
        Moteur.annonce(vivante(), depart, cible).takeIf { it.size == 4 }?.let { Annonce(it[0], it[1], it[2] != 0, it[3] != 0) }

    /** Chemin de l'unité de [depart] vers [arrivee] : (case, coût d'entrée) de chaque case traversée (D-49). */
    fun chemin(depart: Int, arrivee: Int): List<Pair<Int, Int>> =
        Moteur.chemin(vivante(), depart, arrivee).toList().chunked(2).filter { it.size == 2 }.map { it[0] to it[1] }

    /** Types que la ville sur [case] produirait avec assez de vivres (D-55 : cartes grisées). */
    fun tropChers(case: Int): List<TypeUnite> = Moteur.tropChers(vivante(), case).map { TypeUnite.entries[it] }

    /** Tour entier de l'ordinateur pour le joueur courant, au niveau donné (0 facile, 1 normal, 2 difficile). */
    fun tourIa(niveau: Int = 1): IntArray = Moteur.tourIa(vivante(), niveau)

    fun fermer() {
        if (poignee != 0L) {
            Moteur.liberer(poignee)
            poignee = 0L
        }
    }

    private fun vivante(): Long {
        check(poignee != 0L) { "partie déjà fermée" }
        return poignee
    }
}
