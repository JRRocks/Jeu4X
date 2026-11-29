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
