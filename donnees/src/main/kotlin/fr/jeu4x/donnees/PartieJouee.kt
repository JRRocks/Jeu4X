package fr.jeu4x.donnees

import java.util.UUID

/** Comment une partie s'est terminée. */
enum class Fin {
    VICTOIRE_CAPITALE,
    VICTOIRE_POINTS,
    DERNIER_DEBOUT,
    NULLE,
    ABANDON,
}

/**
 * Une place autour de la table.
 * [ia] : nom et version de l'IA (par exemple « utilite-r3-v1 »), `null` pour un humain.
 * Le nom ne doit contenir aucun espace : il est écrit tel quel dans le format texte.
 */
data class Joueur(
    val place: Int,
    val humain: Boolean,
    val clan: Int,
    val ia: String? = null,
)

/**
 * Une partie terminée, telle que le carnet la garde (DO-001, DO-002).
 *
 * C'est la recette pour la rejouer, pas un film : la graine, les réglages et la suite des
 * numéros d'actions suffisent au moteur pour retrouver chaque coup. [replay] peut porter en plus
 * le texte `jeu4x-replay` du moteur (avec ses empreintes de contrôle), quand l'application l'a.
 *
 * Minimisation : la date est gardée au jour près ; aucun nom, compte, appareil ni position.
 */
class PartieJouee(
    val id: String,
    val jour: String,
    val versionRegles: Int,
    val versionCodage: Int,
    val graine: Long,
    val taille: Int,
    val limiteTours: Int,
    val joueurs: List<Joueur>,
    val actions: IntArray,
    /** Place du gagnant, `null` pour une partie nulle ou abandonnée sans vainqueur. */
    val gagnant: Int?,
    val scores: List<Int>,
    val tours: Int,
    val fin: Fin,
    val dureeSecondes: Int,
    val replay: String? = null,
    /** Rang d'arrivée dans le carnet, donné par [Carnet.enregistrer] ; 0 tant qu'il n'est pas rangé. */
    val numero: Long = 0,
) {
    init {
        require(ID.matches(id)) { "identifiant attendu en lettres, chiffres, « - » ou « _ » (64 au plus) : « $id »" }
        require(JOUR.matches(jour)) { "jour attendu au format AAAA-MM-JJ : « $jour »" }
        require(joueurs.isNotEmpty()) { "aucun joueur" }
        joueurs.forEach { j ->
            require(j.ia == null || (j.ia.isNotEmpty() && j.ia.none { it.isWhitespace() })) {
                "nom d'IA vide ou avec des espaces : « ${j.ia} »"
            }
        }
        require(gagnant == null || joueurs.any { it.place == gagnant }) { "gagnant $gagnant absent des joueurs" }
        require(tours >= 0 && dureeSecondes >= 0) { "tours ou durée négatifs" }
    }

    /** Vrai si un humain a gagné cette partie. */
    val victoireHumaine: Boolean
        get() = gagnant != null && joueurs.any { it.place == gagnant && it.humain }

    fun copie(numero: Long = this.numero, replay: String? = this.replay) = PartieJouee(
        id, jour, versionRegles, versionCodage, graine, taille, limiteTours, joueurs,
        actions.copyOf(), gagnant, scores, tours, fin, dureeSecondes, replay, numero,
    )

    override fun equals(other: Any?): Boolean =
        other is PartieJouee && id == other.id && jour == other.jour &&
            versionRegles == other.versionRegles && versionCodage == other.versionCodage &&
            graine == other.graine && taille == other.taille && limiteTours == other.limiteTours &&
            joueurs == other.joueurs && actions.contentEquals(other.actions) &&
            gagnant == other.gagnant && scores == other.scores && tours == other.tours &&
            fin == other.fin && dureeSecondes == other.dureeSecondes && replay == other.replay &&
            numero == other.numero

    override fun hashCode(): Int = id.hashCode() * 31 + actions.contentHashCode()

    override fun toString(): String =
        "PartieJouee(id=$id, jour=$jour, graine=$graine, actions=${actions.size}, gagnant=$gagnant, fin=$fin)"

    companion object {
        private val JOUR = Regex("""\d{4}-\d{2}-\d{2}""")
        private val ID = Regex("""[A-Za-z0-9_-]{1,64}""")

        /** Identifiant aléatoire, sans lien avec le téléphone ni le compte. */
        fun nouvelId(): String = UUID.randomUUID().toString()
    }
}
