package fr.jeu4x.donnees

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Le carnet des parties jouées sur ce téléphone (DO-002) : un fichier texte par partie dans
 * [dossier] (par exemple `filesDir/carnet`). Rien ne part du téléphone.
 *
 * Chaque écriture passe par un fichier temporaire renommé ensuite : une coupure au mauvais
 * moment laisse l'ancienne version ou la nouvelle, jamais un fichier à moitié écrit.
 * Les méthodes sont synchronisées : on peut appeler le carnet depuis plusieurs fils.
 */
class Carnet(private val dossier: File) {

    private fun fichier(id: String) = File(dossier, "$id$EXTENSION")

    /**
     * Range une partie. Une partie de même identifiant est remplacée, en gardant son rang.
     * Rend la partie telle qu'elle est rangée (avec son [PartieJouee.numero]).
     */
    /** Rang de chaque partie rangée, lu une fois puis tenu à jour (évite de relire tout le dossier). */
    private var rangs: HashMap<String, Long>? = null

    private fun rangs(): HashMap<String, Long> =
        rangs ?: HashMap<String, Long>().also { m -> toutes().forEach { m[it.id] = it.numero }; rangs = m }

    @Synchronized
    fun enregistrer(p: PartieJouee): PartieJouee {
        if (!dossier.isDirectory && !dossier.mkdirs()) throw IOException("dossier impossible à créer : $dossier")
        val r = rangs()
        val numero = r[p.id]
            ?: if (p.numero > 0 && p.numero !in r.values) p.numero else (r.values.maxOrNull() ?: 0) + 1
        val rangee = p.copie(numero = numero)
        ecrireAtomique(fichier(p.id), FormatCarnet.ecrire(rangee))
        r[p.id] = numero
        return rangee
    }

    /** Toutes les parties, la plus récente en premier. Un fichier illisible est sauté. */
    @Synchronized
    fun liste(): List<PartieJouee> = toutes().sortedByDescending { it.numero }

    @Synchronized
    fun lire(id: String): PartieJouee? {
        val f = fichier(id)
        if (!f.isFile) return null
        return try { FormatCarnet.lire(f.readText()).firstOrNull() } catch (e: FormatCarnet.ErreurFormat) { null }
    }

    @Synchronized
    fun effacer(id: String): Boolean = fichier(id).delete().also { if (it) rangs?.remove(id) }

    /** Efface tout le carnet. Rend le nombre de parties effacées. */
    @Synchronized
    fun toutEffacer(): Int = fichiers().count { it.delete() }.also { rangs = null }

    @Synchronized
    fun statistiques(): Statistiques = Statistiques.de(toutes())

    /** Écrit tout le carnet dans un fichier `.jeu4x` (DO-003), de la plus ancienne à la plus récente. */
    @Synchronized
    fun exporter(sortie: OutputStream) {
        val texte = FormatCarnet.ecrireExport(toutes().sortedBy { it.numero })
        sortie.write(texte.toByteArray(Charsets.UTF_8))
        sortie.flush()
    }

    /**
     * Relit un export (sauvegarde, autre téléphone). Les parties déjà présentes (même
     * identifiant) sont laissées telles quelles ; les nouvelles prennent rang après les autres.
     * Rend le nombre de parties ajoutées.
     */
    @Synchronized
    fun importer(entree: InputStream): Int {
        val parties = FormatCarnet.lire(entree.readBytes().toString(Charsets.UTF_8))
        var ajoutees = 0
        for (p in parties.sortedBy { it.numero }) {
            if (p.id in rangs()) continue
            enregistrer(p.copie(numero = 0))
            ajoutees++
        }
        return ajoutees
    }

    private fun fichiers(): List<File> =
        dossier.listFiles { f -> f.isFile && f.name.endsWith(EXTENSION) }?.toList() ?: emptyList()

    private fun toutes(): List<PartieJouee> = fichiers().mapNotNull { f ->
        try { FormatCarnet.lire(f.readText()).firstOrNull() } catch (e: FormatCarnet.ErreurFormat) { null }
    }

    private fun ecrireAtomique(cible: File, texte: String) {
        val tmp = File(cible.parentFile, cible.name + ".tmp")
        tmp.writeText(texte)
        try {
            Files.move(tmp.toPath(), cible.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: AtomicMoveNotSupportedException) {
            Files.move(tmp.toPath(), cible.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    companion object {
        const val EXTENSION = ".partie"
        /** Extension conseillée pour un fichier exporté. */
        const val EXTENSION_EXPORT = ".jeu4x"
    }
}
