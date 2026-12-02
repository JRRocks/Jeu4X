package fr.jeu4x.app.plateau

import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

/**
 * Les animations d'attaque rendues dans Blender (D-56), au format fixé par S7 et S6.2
 * (`docs/performances/animations.md` de s7-performances, accord du 2026-12-01) :
 * une bande WebP par thème, clan et type, `themes/<thème>/animations/attaque_<clan>_<unité>.webp`,
 * images de 192 × 240 côte à côte (12 au plus), même ancre que les sprites, couleur du clan peinte,
 * de jour. Coup reçu, mort, déplacement, miroir (cible à gauche) et teinte de nuit restent au code.
 *
 * Une bande se décode hors du fil d'affichage dès que l'attaque est choisie ([precharger]) ; les
 * douze dernières restent en mémoire (13 Mio au plus) ; changer de thème vide le cache. Sans bande
 * livrée, rien ne change : le geste dessiné par le code reste.
 */
internal class Bandes(
    private val theme: String,
    /** Ouvre un fichier des assets, ou null s'il n'existe pas. */
    private val ouvrir: (String) -> InputStream?,
    private val capacite: Int = 12,
) {
    companion object {
        const val LARGEUR = 192
        const val HAUTEUR = 240
        const val IMAGES_MAX = 12
    }

    /** Ce que `animations.json` du thème dit d'une bande (S6.2, D-57). */
    data class Info(
        val images: Int,
        /** L'élan de chaque image : avance vers la cible et hauteur, en cases (retiré de la bande, rejoué par le code). */
        val elan: List<Pair<Float, Float>>,
        val imageDuCoup: Int,
        val imageDuTir: Int = -1,
        val projectile: Projectile? = null,
    )

    data class Projectile(val nom: String, val imagesDeVol: Int, val cloche: Float, val hauteurDepart: Float, val hauteurArrivee: Float,
        /** Nombre de caps dessinés (S6 : 8, tous les 45° dans le sens des aiguilles d'une montre) ; 1 : à tourner. */
        val caps: Int = 1)

    /** Images par seconde des bandes (16). */
    var imagesParSeconde = 16
        private set

    private val infos: Map<String, Info> by lazy {
        runCatching {
            val o = org.json.JSONObject(ouvrir("themes/$theme/animations/animations.json")!!.bufferedReader().use { it.readText() })
            imagesParSeconde = o.optInt("images_par_seconde", 16)
            // Deux écritures du même format : S6.2 (« animations », « image_du_coup ») et S6 (« bandes », « coup »).
            val pj = o.optJSONObject("projectiles")
            val projectiles = pj?.keys()?.asSequence()?.associate { k ->
                val p = pj.getJSONObject(k)
                val fleche = "fleche" in k
                k to Projectile(
                    p.getString("fichier").removeSuffix(".webp"),
                    p.optInt("images_de_vol", if (fleche) 5 else 6),
                    p.optDouble("cloche", if (fleche) 0.12 else 0.33).toFloat(),
                    p.optDouble("hauteur_depart", if (fleche) 0.45 else 0.9).toFloat(),
                    p.optDouble("hauteur_arrivee", if (fleche) 0.4 else 0.3).toFloat(),
                    p.optInt("caps", 1),
                )
            }.orEmpty()
            val a = o.optJSONObject("animations") ?: o.getJSONObject("bandes")
            a.keys().asSequence().associateWith { k ->
                val b = a.getJSONObject(k)
                val n = b.optInt("images", 1)
                val tir = entier(b, "image_du_tir", "tir")
                val projectile = b.optString("projectile").takeIf { it.isNotEmpty() && it != "null" }?.let { projectiles[it] }
                // Sans image du coup (tir), le coup porte à l'arrivée du projectile.
                val coup = entier(b, "image_du_coup", "coup").takeIf { it >= 0 }
                    ?: if (tir >= 0) tir + (projectile?.imagesDeVol ?: 5) else n / 2
                val e = b.optJSONArray("elan_cases")
                val elan = if (e != null) (0 until e.length()).map { i -> e.getJSONArray(i).let { it.getDouble(0).toFloat() to it.getDouble(1).toFloat() } }
                else {
                    // S6 : une seule avance, au plus fort au moment du coup, sans hauteur.
                    val max = b.optDouble("elan_cases", 0.0).toFloat()
                    (0 until n).map { i -> max * (if (i <= coup) i.toFloat() / coup.coerceAtLeast(1) else ((n - 1 - i).toFloat() / (n - 1 - coup).coerceAtLeast(1))).coerceIn(0f, 1f) to 0f }
                }
                Info(n, elan, coup, tir, projectile)
            }
        }.getOrElse { emptyMap() }
    }

    private fun entier(b: org.json.JSONObject, vararg noms: String): Int =
        noms.firstNotNullOfOrNull { k -> if (b.has(k) && !b.isNull(k)) b.optInt(k, -1) else null } ?: -1

    /** Ce que le thème dit de la bande d'attaque de ce clan et ce type, ou null. */
    fun info(clan: String, unite: String): Info? = infos["attaque_${clan}_$unite"]

    /** Un projectile (48 × 48, centré), décodé avec les bandes. */
    fun imageProjectile(nom: String): ImageBitmap? = synchronized(cache) { cache["themes/$theme/animations/$nom.webp"] }

    private val absentes = HashSet<String>()
    private val cache = object : LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > capacite
    }

    fun chemin(clan: String, unite: String) = "themes/$theme/animations/attaque_${clan}_$unite.webp"

    /** La bande déjà décodée, ou null (pas encore chargée, ou pas livrée pour ce thème). */
    fun bande(clan: String, unite: String): ImageBitmap? = synchronized(cache) { cache[chemin(clan, unite)] }

    /** Décode la bande hors du fil d'affichage ; ne fait rien si elle est déjà là ou n'existe pas. */
    suspend fun precharger(clan: String, unite: String) {
        info(clan, unite)?.projectile?.let { charger("themes/$theme/animations/${it.nom}.webp") }
        charger(chemin(clan, unite))
    }

    private suspend fun charger(c: String) {
        synchronized(cache) { if (c in cache || c in absentes) return }
        val image = withContext(Dispatchers.IO) {
            runCatching { ouvrir(c)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
        synchronized(cache) { if (image == null) absentes += c else cache[c] = image }
    }

    fun taille(): Int = synchronized(cache) { cache.size }
}

/** Pour les tests : la dernière image de bande dessinée (bande, image). */
internal object SuiviBandes {
    @Volatile var dernier: Pair<Int, Int>? = null
}

/** Teinte des bandes la nuit du jeu : bleu froid, comme le voile de nuit. */
internal val TEINTE_NUIT = androidx.compose.ui.graphics.Color(0xFF8C97C8)

/** Nombre d'images d'une bande (192 px chacune, 12 au plus). */
internal fun ImageBitmap.nbImages(): Int = (width / Bandes.LARGEUR).coerceIn(1, Bandes.IMAGES_MAX)

/** Dessine l'image `i` d'une bande à la place du sprite, même ancre ; `miroir` pour une cible à gauche. */
internal fun DrawScope.imageDeBande(b: ImageBitmap, i: Int, cx: Float, cy: Float, dl: Float, miroir: Boolean, alpha: Float = 1f, nuit: Boolean = false) {
    val k = 2 * dl / Sprites.LARGEUR
    val n = b.nbImages()
    SuiviBandes.dernier = b.width to i
    val src = IntOffset(i.coerceIn(0, n - 1) * Bandes.LARGEUR, 0)
    withTransform({
        translate(cx, cy)
        scale(if (miroir) -k else k, k, Offset.Zero)
        translate(-Sprites.ANCRE_X, -Sprites.ANCRE_Y)
    }) {
        drawImage(b, srcOffset = src, srcSize = IntSize(Bandes.LARGEUR, minOf(Bandes.HAUTEUR, b.height)), dstSize = IntSize(Bandes.LARGEUR, minOf(Bandes.HAUTEUR, b.height)), alpha = alpha, filterQuality = FilterQuality.Medium,
            // Pas de bande de nuit (S6.2) : la teinte du voile de nuit.
            colorFilter = if (nuit) androidx.compose.ui.graphics.ColorFilter.tint(TEINTE_NUIT, androidx.compose.ui.graphics.BlendMode.Modulate) else null)
    }
}
