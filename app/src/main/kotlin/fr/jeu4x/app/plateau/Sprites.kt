package fr.jeu4x.app.plateau

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.graphicsLayer
import java.io.IOException

/**
 * Sprites du plateau d'un thème (D-41) : `assets/themes/<thème>/<jour|nuit>/<nom>.webp`, 192 px,
 * WebP sans perte (PE-04 de S7). Un sprite absent du thème est pris dans le thème de secours.
 * Chargés à la demande, gardés en mémoire ; seul le thème choisi est chargé.
 * Contrat (`art/README.md` sur `s6-direction-artistique`) : image 192 × 240, ancre au centre
 * du dessus de la case en (96 ; 163,2), losange de la case sur toute la largeur.
 */
class Sprites(private val assets: AssetManager, val palette: String, val theme: String = Themes.SECOURS) {
    // Rempli aussi par le préchargement, hors du fil d'affichage : accès synchronisés.
    private val cache = java.util.Collections.synchronizedMap(HashMap<String, ImageBitmap?>())

    /**
     * Préchargement (avis de S7) : décode d'avance tous les sprites du plateau, les terrains d'abord,
     * pour éviter les à-coups au premier dessin. À lancer hors du fil d'affichage. ARGB_8888 gardé
     * pour la transparence ; environ 16 Mio par palette, sans plafond de cache.
     */
    fun precharger() {
        val noms = (listOf(theme, Themes.SECOURS).distinct().flatMap { t ->
            assets.list("themes/$t/$palette").orEmpty().map { it.substringAfterLast('/').substringBeforeLast('.') }
        }).distinct().sortedBy { if (it.startsWith("terrain_") || it == "nuage") 0 else 1 }
        for (n in noms) get(n)
    }

    /** Le fichier d'un sprite : dans le thème, sinon dans le thème de secours ; WebP, sinon PNG. */
    private fun ouvrir(nom0: String): java.io.InputStream? {
        // PE-11 de S7 : « merveille_veil » a les mêmes pixels que « merveille_tour_veil » ; un seul fichier.
        val nom = nom0.replace("merveille_veil", "merveille_tour_veil")
        for (t in listOf(theme, Themes.SECOURS).distinct()) for (ext in listOf("webp", "png")) {
            try { return assets.open("themes/$t/$palette/$nom.$ext") } catch (e: IOException) { /* suivant */ }
        }
        return null
    }

    operator fun get(nom: String): ImageBitmap? {
        if (cache.containsKey(nom)) return cache[nom]
        val img = ouvrir(nom)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        cache[nom] = img
        return img
    }

    private val effets = HashMap<String, ImageBitmap?>()

    /** Bande de 8 images d'un effet de S6 (`assets/effets/effet_<nom>.png`, 192 × 240 chacune). */
    fun effet(nom: String): ImageBitmap? = effets.getOrPut(nom) {
        try {
            assets.open("effets/effet_$nom.webp").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }
    }

    private val recadres = HashMap<String, ImageBitmap?>()

    /** Le même sprite recadré sur ce qui est dessiné (portrait d'une unité dans les panneaux). */
    fun recadre(nom: String): ImageBitmap? = recadres.getOrPut(nom) {
        try {
            (ouvrir(nom) ?: throw IOException(nom)).use { flux ->
                val b = BitmapFactory.decodeStream(flux) ?: return@use null
                val w = b.width; val h = b.height
                val px = IntArray(w * h)
                b.getPixels(px, 0, w, 0, 0, w, h)
                var x0 = w; var y0 = h; var x1 = -1; var y1 = -1
                for (y in 0 until h) for (x in 0 until w) if ((px[y * w + x] ushr 24) > 16) {
                    if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y
                }
                if (x1 < x0) b.asImageBitmap()
                else Bitmap.createBitmap(b, x0, y0, x1 - x0 + 1, y1 - y0 + 1).asImageBitmap()
            }
        } catch (e: IOException) {
            null
        }
    }

    companion object {
        const val LARGEUR = 192f
        const val ANCRE_X = 96f
        const val ANCRE_Y = 163.2f
    }
}

@Composable
fun rememberSprites(nuit: Boolean): Sprites {
    val contexte = LocalContext.current
    val theme = LocalTheme.current
    val s = remember(nuit, theme) { Sprites(contexte.assets, if (nuit) "nuit" else "jour", theme) }
    androidx.compose.runtime.LaunchedEffect(s) { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { s.precharger() } } }
    return s
}

/** Icônes 3D de l'interface (S6, `assets/icones/<nom>.png`, 96 px), une seule série pour le jour et la nuit. */
class Icones(private val assets: AssetManager, private val theme: String) {
    /** Image et origine : vrai si elle vient du thème (déjà dans sa matière, jamais teintée). */
    private val cache = HashMap<String, Pair<ImageBitmap, Boolean>?>()

    private fun decoder(chemin: String): ImageBitmap? = try {
        assets.open(chemin).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
    } catch (e: IOException) {
        null
    }

    fun avecOrigine(nom: String): Pair<ImageBitmap, Boolean>? = cache.getOrPut(nom) {
        decoder("themes/$theme/icones/$nom.webp")?.let { it to true }
            ?: decoder("icones/$nom.png")?.let { it to false }
    }

    operator fun get(nom: String): ImageBitmap? = avecOrigine(nom)?.first
}

@Composable
fun rememberIcones(): Icones {
    val contexte = LocalContext.current
    val theme = LocalTheme.current
    return remember(theme) { Icones(contexte.assets, theme) }
}

/** Une icône de S6 à la taille voulue ; rien si elle manque. */
@Composable
fun Icone(nom: String, taille: androidx.compose.ui.unit.Dp, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val icones = rememberIcones()
    // « Précédent » absent d'un thème (S6) : l'icône « suivant », retournée en miroir.
    val miroir = nom.endsWith("_precedent") && icones.avecOrigine(nom) == null
    val trouvee = icones.avecOrigine(if (miroir) nom.replace("_precedent", "_suivant") else nom)
    val img = trouvee?.first
    // Les icônes communes peuvent être teintées d'une couleur du thème ; celles du thème restent telles quelles.
    val teinte = LocalHabillage.current.couleurs(androidx.compose.foundation.isSystemInDarkTheme()).icone
        ?.takeIf { nom.startsWith("icone_") && trouvee?.second == false }
    if (img != null) androidx.compose.foundation.Image(
        img, contentDescription = null,
        modifier = modifier.then(androidx.compose.ui.Modifier.size(taille))
            .then(if (miroir) androidx.compose.ui.Modifier.graphicsLayer { scaleX = -1f } else androidx.compose.ui.Modifier),
        colorFilter = teinte?.let { androidx.compose.ui.graphics.ColorFilter.tint(it) },
    )
}
