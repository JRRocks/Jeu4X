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

    private val absentes = HashSet<String>()
    private val cache = object : LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > capacite
    }

    fun chemin(clan: String, unite: String) = "themes/$theme/animations/attaque_${clan}_$unite.webp"

    /** La bande déjà décodée, ou null (pas encore chargée, ou pas livrée pour ce thème). */
    fun bande(clan: String, unite: String): ImageBitmap? = synchronized(cache) { cache[chemin(clan, unite)] }

    /** Décode la bande hors du fil d'affichage ; ne fait rien si elle est déjà là ou n'existe pas. */
    suspend fun precharger(clan: String, unite: String) {
        val c = chemin(clan, unite)
        synchronized(cache) { if (c in cache || c in absentes) return }
        val image = withContext(Dispatchers.IO) {
            runCatching { ouvrir(c)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
        synchronized(cache) { if (image == null) absentes += c else cache[c] = image }
    }

    fun taille(): Int = synchronized(cache) { cache.size }
}

/** Nombre d'images d'une bande (192 px chacune, 12 au plus). */
internal fun ImageBitmap.nbImages(): Int = (width / Bandes.LARGEUR).coerceIn(1, Bandes.IMAGES_MAX)

/** Dessine l'image `i` d'une bande à la place du sprite, même ancre ; `miroir` pour une cible à gauche. */
internal fun DrawScope.imageDeBande(b: ImageBitmap, i: Int, cx: Float, cy: Float, dl: Float, miroir: Boolean, alpha: Float = 1f) {
    val k = 2 * dl / Sprites.LARGEUR
    val n = b.nbImages()
    val src = IntOffset(i.coerceIn(0, n - 1) * Bandes.LARGEUR, 0)
    withTransform({
        translate(cx, cy)
        scale(if (miroir) -k else k, k, Offset.Zero)
        translate(-Sprites.ANCRE_X, -Sprites.ANCRE_Y)
    }) {
        drawImage(b, srcOffset = src, srcSize = IntSize(Bandes.LARGEUR, minOf(Bandes.HAUTEUR, b.height)), dstSize = IntSize(Bandes.LARGEUR, minOf(Bandes.HAUTEUR, b.height)), alpha = alpha, filterQuality = FilterQuality.Medium)
    }
}
