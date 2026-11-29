package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Clan
import java.io.File

/**
 * Ce qu'il faut pour rejouer une partie à l'identique : graine, clans, qui tient chaque place
 * ([niveaux] : -1 pour un joueur humain, sinon le niveau de l'ordinateur) et le journal des actions.
 * [regles] : version des règles du moteur ; une sauvegarde d'une autre version n'est pas reprise.
 */
data class Sauvegarde(
    val graine: Long,
    val clans: List<Clan>,
    val niveaux: List<Int>,
    val coups: List<Int>,
    val regles: Int,
    /** Places humaines qui ont déjà recommencé leur tour (une fois par partie). */
    val recommencements: Set<Int> = emptySet(),
    /** Défi du jour (date « AAAA-MM-JJ ») si la partie en est un. */
    val defi: String? = null,
    /** Partie guidée : étapes du guide déjà faites (`null` : partie ordinaire). */
    val guide: Set<Int>? = null,
    /** Nuits du jeu (D-32) activées. */
    val nuits: Boolean = true,
) {
    /** Texte simple, une clé par ligne (« clé=valeur », listes séparées par des virgules). */
    fun versTexte(): String = buildString {
        appendLine("format=$FORMAT")
        appendLine("regles=$regles")
        appendLine("graine=$graine")
        appendLine("clans=" + clans.joinToString(",") { it.ordinal.toString() })
        appendLine("niveaux=" + niveaux.joinToString(","))
        appendLine("recommencements=" + recommencements.sorted().joinToString(","))
        if (defi != null) appendLine("defi=$defi")
        if (guide != null) appendLine("guide=" + guide.sorted().joinToString(","))
        appendLine("nuits=$nuits")
        appendLine("coups=" + coups.joinToString(","))
    }

    companion object {
        const val FORMAT = 1

        /** Lecture tolérante : `null` si le texte est abîmé ou d'un autre format. */
        fun depuisTexte(texte: String): Sauvegarde? = try {
            val m = texte.lineSequence().filter { '=' in it }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
            fun liste(nom: String): List<Int> = m[nom].orEmpty().split(',').filter { it.isNotBlank() }.map { it.trim().toInt() }
            val clans = liste("clans").map { Clan.entries[it] }
            val niveaux = liste("niveaux")
            if (m["format"]?.toInt() != FORMAT || clans.size !in 2..4 || niveaux.size != clans.size) null
            else Sauvegarde(
                graine = m.getValue("graine").toLong(), clans = clans, niveaux = niveaux, coups = liste("coups"),
                regles = m.getValue("regles").toInt(), recommencements = liste("recommencements").toSet(), defi = m["defi"],
                guide = if (m.containsKey("guide")) liste("guide").toSet() else null,
                nuits = m["nuits"]?.toBooleanStrictOrNull() ?: true,
            )
        } catch (e: Exception) {
            null
        }
    }
}

/** La partie en cours, dans un fichier de l'application ; écriture par fichier temporaire puis renommage. */
class Stockage(private val fichier: File?) {
    fun lire(): Sauvegarde? = fichier?.takeIf { it.exists() }?.let { f -> runCatching { Sauvegarde.depuisTexte(f.readText()) }.getOrNull() }

    fun ecrire(s: Sauvegarde) {
        val f = fichier ?: return
        runCatching {
            f.parentFile?.mkdirs()
            val tmp = File(f.parentFile, f.name + ".tmp")
            tmp.writeText(s.versTexte())
            if (!tmp.renameTo(f)) {
                f.delete()
                tmp.renameTo(f)
            }
        }
    }

    fun effacer() {
        fichier?.delete()
    }
}

/** Meilleurs résultats du défi du jour : « date=tours » (victoire la plus rapide), une ligne par jour. */
class Records(private val fichier: File?) {
    fun lire(): Map<String, Int> = fichier?.takeIf { it.exists() }?.let { f ->
        runCatching {
            f.readLines().filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=').trim().toInt() }
        }.getOrNull()
    } ?: emptyMap()

    /** Garde le meilleur (le plus petit nombre de tours) ; rend vrai si c'est un nouveau record. */
    fun noter(date: String, tours: Int): Boolean {
        val f = fichier ?: return false
        val m = lire().toMutableMap()
        val avant = m[date]
        if (avant != null && avant <= tours) return false
        m[date] = tours
        runCatching {
            f.parentFile?.mkdirs()
            f.writeText(m.entries.sortedBy { it.key }.takeLast(400).joinToString("\n") { "${it.key}=${it.value}" })
        }
        return true
    }
}
