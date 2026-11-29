package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Etat
import fr.jeu4x.app.moteur.Partie
import java.io.File

/**
 * Une partie finie, gardée au carnet : la sauvegarde complète (de quoi la rejouer coup par coup)
 * et son résultat. [gagnant] : -1 pour une nulle. [mode] : « partie » ou « defi ».
 */
data class FichePartie(
    val id: String,
    val date: String,
    val sauvegarde: Sauvegarde,
    val gagnant: Int,
    val tours: Int,
    val mode: String,
) {
    /** Texte du fichier : celui de la sauvegarde, plus le résultat. Format lisible, à exporter tel quel. */
    fun versTexte(): String = buildString {
        appendLine("# Jeu4X : partie du carnet (format ${Sauvegarde.FORMAT})")
        appendLine("id=$id")
        appendLine("date=$date")
        appendLine("mode=$mode")
        appendLine("gagnant=$gagnant")
        appendLine("tours=$tours")
        append(sauvegarde.versTexte())
    }

    companion object {
        fun depuisTexte(texte: String): FichePartie? = try {
            val m = texte.lineSequence().filter { '=' in it && !it.startsWith("#") }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
            Sauvegarde.depuisTexte(texte)?.let { s ->
                FichePartie(m.getValue("id"), m.getValue("date"), s, m.getValue("gagnant").toInt(), m.getValue("tours").toInt(), m["mode"] ?: "partie")
            }
        } catch (e: Exception) {
            null
        }
    }
}

/** Le carnet : un fichier par partie finie dans un dossier de l'application, les 100 dernières. */
class Carnet(private val dossier: File?) {
    fun fiches(): List<FichePartie> = dossier?.listFiles { f -> f.name.endsWith(".txt") }.orEmpty()
        .mapNotNull { f -> runCatching { FichePartie.depuisTexte(f.readText()) }.getOrNull() }
        .sortedByDescending { it.id }

    fun ajouter(f: FichePartie) {
        val d = dossier ?: return
        runCatching {
            d.mkdirs()
            File(d, "${f.id}.txt").writeText(f.versTexte())
            d.listFiles { x -> x.name.endsWith(".txt") }.orEmpty().sortedByDescending { it.name }.drop(MAX).forEach { it.delete() }
        }
    }

    fun effacer(id: String) {
        dossier?.let { File(it, "$id.txt").delete() }
    }

    companion object {
        const val MAX = 100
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
        val p = Partie(s.graine, s.clans.size, s.clans)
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
