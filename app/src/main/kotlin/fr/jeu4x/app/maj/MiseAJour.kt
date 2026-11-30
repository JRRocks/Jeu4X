package fr.jeu4x.app.maj

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.cancellation.CancellationException

/**
 * La mise à jour du jeu par lui-même (D-47, D-50), reprise de la brique `maj-auto-github` de la
 * Library (`src/MiseAJour.kt`, correctif de l'annulation avalée compris), variantes « dépôt de
 * code public » et « à chaque ouverture » (Carnet de recette).
 *
 * - Le dépôt du jeu est public : les APK sont dans ses Releases, lus **sans jeton**.
 * - La version d'essai lit la **liste** des versions (`/releases` : `/releases/latest` ignore les
 *   pré-versions) et prend la plus récente dont la balise commence par `essai-` ; le vrai jeu,
 *   celles qui commencent par `apercu-`.
 * - Le `versionCode` est le dernier nombre du nom de l'APK (D-17 : `Jeu4X-essai.0.1.N.apk`
 *   donne N), proposé seulement s'il est **strictement** plus grand que celui installé.
 * - L'empreinte SHA-256 (champ `digest` de GitHub) est vérifiée avant l'installation.
 * - Le texte de la pré-version (`body`, tiré de `docs/NOUVEAUTES.md` par la CI) est la liste de
 *   ce qui change, montrée telle quelle.
 */
object MiseAJour {
    const val DEPOT = "JRRocks/Jeu4X"
    private const val URL_LISTE = "https://api.github.com/repos/$DEPOT/releases?per_page=30"

    /** Version d'essai seulement : l'essai à l'émulateur remplace l'adresse par un faux serveur local. */
    var urlListe: String = URL_LISTE

    private const val DELAI_CONNEXION_MS = 10_000
    private const val DELAI_LECTURE_MS = 10_000
    private const val DELAI_LECTURE_APK_MS = 60_000
    private const val DOSSIER = "maj"
    private const val SUFFIXE_PARTIEL = ".part"

    /** Deux ouvertures à moins d'une minute partagent la même réponse (60 requêtes par heure et par adresse). */
    internal const val INTERVALLE_MIN_MS = 60_000L

    /** `Jeu4X-essai.0.1.66.apk` ou `Jeu4X.0.1.66.apk` → code 66. */
    private val NOM_APK_ESSAI = Regex("""^Jeu4X-essai\.(\d+(?:\.\d+)*)\.apk$""")
    private val NOM_APK_JEU = Regex("""^Jeu4X\.(\d+(?:\.\d+)*)\.apk$""")

    data class Publication(
        val versionCode: Long,
        val versionNom: String,
        val nomFichier: String,
        val url: String,
        val octets: Long,
        /** Ce qui change, en français courant (texte de la pré-version). */
        val notes: String,
        /** Empreinte SHA-256 attendue, en hexadécimal minuscule ; vide si GitHub ne l'a pas donnée. */
        val sha256: String,
    )

    // ── Interrogation, à chaque ouverture ───────────────────────────────────────

    private val verrou = Mutex()
    private var derniereReponse = 0L
    private var retenue: Publication? = null

    /**
     * La version à proposer, ou `null`. Appelée à chaque ouverture du jeu. Une ouverture moins
     * d'une minute après la précédente réponse reprend celle-ci. Un échec (pas de réseau) n'est
     * pas retenu : l'ouverture suivante réessaie, et une version déjà trouvée reste proposée.
     */
    suspend fun aLOuverture(contexte: Context, essai: Boolean, maintenant: Long = System.currentTimeMillis()): Publication? =
        aLOuverture(maintenant, { interroger(essai) }, { versionInstallee(contexte) })

    /** Le cœur de [aLOuverture], sans réseau ni `PackageManager`, pour les tests. */
    internal suspend fun aLOuverture(maintenant: Long, interrogation: suspend () -> Publication?, installee: () -> Long): Publication? =
        verrou.withLock {
            if (derniereReponse == 0L || maintenant - derniereReponse >= INTERVALLE_MIN_MS) {
                try {
                    retenue = aProposer(interrogation(), installee())
                    derniereReponse = maintenant
                } catch (annulation: CancellationException) {
                    // Correctif de la Library : une annulation rend la main sans rien retenir.
                    throw annulation
                } catch (echec: Exception) {
                    // Pas de réseau, GitHub en panne : silence, et on réessaiera à la prochaine ouverture.
                }
            }
            retenue
        }

    /** Pour les tests seulement : comme un nouveau processus. */
    internal suspend fun oublier() = verrou.withLock { derniereReponse = 0L; retenue = null }

    fun versionInstallee(contexte: Context): Long =
        PackageInfoCompat.getLongVersionCode(contexte.packageManager.getPackageInfo(contexte.packageName, 0))

    private suspend fun interroger(essai: Boolean): Publication? = withContext(Dispatchers.IO) {
        val connexion = (URL(urlListe).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = DELAI_CONNEXION_MS
            readTimeout = DELAI_LECTURE_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            // GitHub refuse (403) les requêtes sans `User-Agent`, même anonymes.
            setRequestProperty("User-Agent", "jeu4x")
        }
        try {
            if (connexion.responseCode !in 200..299) throw IOException("réponse ${connexion.responseCode}")
            lireListe(connexion.inputStream.bufferedReader().use { it.readText() }, essai)
        } finally {
            connexion.disconnect()
        }
    }

    // ── Téléchargement et vérification ──────────────────────────────────────────

    /**
     * Télécharge l'APK dans le stockage privé, en `.part` renommé à la fin, puis vérifie son
     * empreinte SHA-256. Un fichier dont l'empreinte diffère est effacé et refusé.
     */
    suspend fun telecharger(contexte: Context, publication: Publication, onProgression: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dossier = File(contexte.filesDir, DOSSIER).apply { mkdirs() }
        dossier.listFiles()?.forEach { if (it.name != publication.nomFichier) it.delete() }
        val cible = File(dossier, publication.nomFichier)
        val partiel = File(dossier, publication.nomFichier + SUFFIXE_PARTIEL)
        val connexion = (URL(publication.url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = DELAI_CONNEXION_MS
            readTimeout = DELAI_LECTURE_APK_MS
            setRequestProperty("User-Agent", "jeu4x")
        }
        try {
            if (connexion.responseCode !in 200..299) throw IOException("Téléchargement refusé (code ${connexion.responseCode}).")
            val total = connexion.contentLengthLong.takeIf { it > 0 } ?: publication.octets
            var recus = 0L
            var dernierPalier = -1
            val empreinte = MessageDigest.getInstance("SHA-256")
            partiel.outputStream().use { sortie ->
                connexion.inputStream.use { entree ->
                    val tampon = ByteArray(64 * 1024)
                    while (true) {
                        val lus = entree.read(tampon)
                        if (lus < 0) break
                        sortie.write(tampon, 0, lus)
                        empreinte.update(tampon, 0, lus)
                        recus += lus
                        if (total > 0) {
                            val palier = (recus * 100 / total).toInt()
                            if (palier != dernierPalier) { dernierPalier = palier; onProgression((palier / 100f).coerceIn(0f, 1f)) }
                        }
                    }
                }
            }
            if (total > 0 && recus != total) throw IOException("Téléchargement incomplet ($recus sur $total octets).")
            if (!empreinteConforme(hex(empreinte.digest()), publication.sha256)) throw IOException("Empreinte du fichier différente : fichier refusé.")
            cible.delete()
            if (!partiel.renameTo(cible)) throw IOException("Fichier téléchargé impossible à ranger.")
            onProgression(1f)
            cible
        } catch (erreur: Throwable) {
            partiel.delete()
            throw erreur
        } finally {
            connexion.disconnect()
        }
    }

    // ── Installation ────────────────────────────────────────────────────────────

    /** Depuis Android 8, « installer des applis inconnues » est une autorisation propre à chaque appli. */
    fun peutInstaller(contexte: Context): Boolean = contexte.packageManager.canRequestPackageInstalls()

    fun ecranSourcesInconnues(contexte: Context): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${contexte.packageName}"))

    fun installer(contexte: Context, fichier: File) {
        val uri = FileProvider.getUriForFile(contexte, "${contexte.packageName}.fileprovider", fichier)
        contexte.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }

    // ── Parts pures, testées sans réseau ni téléphone ───────────────────────────

    /**
     * La plus récente version publiée de la bonne famille (`essai-` ou `apercu-`), d'après la
     * liste de `/releases`. On garde le plus grand `versionCode` portant un APK au bon nom.
     */
    internal fun lireListe(charge: String, essai: Boolean): Publication? {
        val liste = runCatching { JSONArray(charge) }.getOrNull() ?: return null
        val prefixe = if (essai) "essai-" else "apercu-"
        val nom = if (essai) NOM_APK_ESSAI else NOM_APK_JEU
        return (0 until liste.length()).mapNotNull { i ->
            val r = liste.optJSONObject(i) ?: return@mapNotNull null
            if (r.optBoolean("draft") || !r.optString("tag_name").startsWith(prefixe)) return@mapNotNull null
            lirePublication(r, nom)
        }.maxByOrNull { it.versionCode }
    }

    private fun lirePublication(r: JSONObject, nom: Regex): Publication? {
        val actifs = r.optJSONArray("assets") ?: return null
        val notes = r.optString("body").takeIf { !r.isNull("body") }.orEmpty().trim()
        for (i in 0 until actifs.length()) {
            val a = actifs.optJSONObject(i) ?: continue
            val n = a.optString("name")
            val m = nom.matchEntire(n) ?: continue
            val version = m.groupValues[1]
            val code = versionCodeDuNom(version) ?: continue
            val url = a.optString("browser_download_url").takeIf { it.isNotEmpty() } ?: continue
            val digest = a.optString("digest").takeIf { !a.isNull("digest") }.orEmpty()
            return Publication(code, version, n, url, a.optLong("size", 0L), notes, digest.removePrefix("sha256:").lowercase())
        }
        return null
    }

    /** Le `versionCode` : le dernier nombre de la version (`0.1.66` → 66). */
    internal fun versionCodeDuNom(version: String): Long? = version.substringAfterLast('.').toLongOrNull()

    internal fun aProposer(p: Publication?, installee: Long): Publication? = p?.takeIf { it.versionCode > installee }

    /** Sans empreinte annoncée, on refuse aussi : on ne propose pas un fichier qu'on ne peut pas vérifier. */
    internal fun empreinteConforme(calculee: String, attendue: String): Boolean = attendue.isNotEmpty() && calculee.equals(attendue, ignoreCase = true)

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }
}
