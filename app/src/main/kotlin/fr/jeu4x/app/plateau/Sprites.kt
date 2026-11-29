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
import java.io.IOException

/**
 * Sprites 3D low poly de S6 (D-36, D-37), variante « dalles épaisses, facettes, trapus »,
 * rangés dans `assets/sprites/<jour|nuit>/` en 192 px. Chargés à la demande, gardés en mémoire.
 * Contrat (`art/README.md` sur `s6-direction-artistique`) : image 192 × 240, ancre au centre
 * du dessus de la case en (96 ; 163,2), losange de la case sur toute la largeur.
 */
class Sprites(private val assets: AssetManager, val palette: String) {
    private val cache = HashMap<String, ImageBitmap?>()

    operator fun get(nom: String): ImageBitmap? = cache.getOrPut(nom) {
        try {
            assets.open("sprites/$palette/$nom.png").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }
    }

    private val effets = HashMap<String, ImageBitmap?>()

    /** Bande de 8 images d'un effet de S6 (`assets/effets/effet_<nom>.png`, 192 × 240 chacune). */
    fun effet(nom: String): ImageBitmap? = effets.getOrPut(nom) {
        try {
            assets.open("effets/effet_$nom.png").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }
    }

    private val recadres = HashMap<String, ImageBitmap?>()

    /** Le même sprite recadré sur ce qui est dessiné (portrait d'une unité dans les panneaux). */
    fun recadre(nom: String): ImageBitmap? = recadres.getOrPut(nom) {
        try {
            assets.open("sprites/$palette/$nom.png").use { flux ->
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
    return remember(nuit) { Sprites(contexte.assets, if (nuit) "nuit" else "jour") }
}

/** Icônes 3D de l'interface (S6, `assets/icones/<nom>.png`, 96 px), une seule série pour le jour et la nuit. */
class Icones(private val assets: AssetManager) {
    private val cache = HashMap<String, ImageBitmap?>()

    operator fun get(nom: String): ImageBitmap? = cache.getOrPut(nom) {
        try {
            assets.open("icones/$nom.png").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }
    }
}

@Composable
fun rememberIcones(): Icones {
    val contexte = LocalContext.current
    return remember { Icones(contexte.assets) }
}

/** Une icône de S6 à la taille voulue ; rien si elle manque. */
@Composable
fun Icone(nom: String, taille: androidx.compose.ui.unit.Dp, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val img = rememberIcones()[nom]
    if (img != null) androidx.compose.foundation.Image(img, contentDescription = null, modifier = modifier.then(androidx.compose.ui.Modifier.size(taille)))
}
