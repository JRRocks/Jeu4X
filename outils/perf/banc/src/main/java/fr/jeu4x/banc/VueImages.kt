package fr.jeu4x.banc

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.sin

/**
 * Plateau dessiné avec les sprites PNG du jeu (192 px), comme l'application aujourd'hui.
 * [teinte] : le moment de la journée obtenu par un filtre de couleur sur chaque sprite (le « mélange »).
 * [continu] : une image à chaque rafraîchissement de l'écran, sinon une par seconde (jeu au tour par tour).
 */
class VueImages(ctx: Context, private val plateau: Plateau, private val mesures: Mesures,
                private val continu: Boolean, private val teinte: Boolean, private val fixe: Boolean) : View(ctx) {
    private val sprites = HashMap<String, Bitmap>()
    private val pinceau = Paint(Paint.FILTER_BITMAP_FLAG)
    private val rect = RectF()
    private val t0 = System.nanoTime()
    private var etape = 0

    init {
        val debut = System.nanoTime()
        val noms = (plateau.terrain.toSet() + plateau.objet.filterNotNull().toSet())
        for (nom in noms) ctx.assets.open("sprites/$nom.png").use { sprites[nom] = BitmapFactory.decodeStream(it) }
        mesures.chargementMs = (System.nanoTime() - debut) / 1e6
        if (!continu && !fixe) postDelayed(object : Runnable {
            override fun run() { etape++; invalidate(); postDelayed(this, 1000) }
        }, 1000)
    }

    override fun onDraw(c: Canvas) {
        val debut = System.nanoTime()
        val t = if (continu) (debut - t0) / 1e9 else etape.toDouble()
        c.drawColor(Color.rgb(24, 28, 36))
        val hw = width / 16f                      // demi-largeur d'une case : environ 8 cases dans la largeur
        val ox = width / 2f + (sin(t * 0.7) * hw * 3).toFloat()
        val oy = height / 2f - plateau.n * hw / 2f + (sin(t * 0.5) * hw * 2).toFloat()
        if (teinte) {
            // matin, midi, soir, nuit : multiplication des canaux, comme un voile de couleur
            val k = ((sin(t * 0.4) + 1) / 2).toFloat()
            val m = ColorMatrix(); m.setScale(0.55f + 0.45f * k, 0.6f + 0.4f * k, 0.85f + 0.15f * k, 1f)
            pinceau.colorFilter = ColorMatrixColorFilter(m)
        }
        val s = 2 * hw / 192f
        val n = plateau.n
        for (somme in 0..2 * (n - 1)) for (i in 0 until n) {
            val j = somme - i
            if (j < 0 || j >= n) continue
            val cx = ox + (i - j) * hw
            val cy = oy + (i + j) * hw / 2
            if (cx < -2 * hw || cx > width + 2 * hw || cy < -2 * hw || cy > height + 3 * hw) continue
            rect.set(cx - 96 * s, cy - 163.2f * s, cx + 96 * s, cy + 76.8f * s)
            c.drawBitmap(sprites.getValue(plateau.terrain[i * n + j]), null, rect, pinceau)
            plateau.objet[i * n + j]?.let { c.drawBitmap(sprites.getValue(it), null, rect, pinceau) }
        }
        mesures.image((System.nanoTime() - debut) / 1e6)
        if (continu) postInvalidateOnAnimation()
    }

    /** Mémoire des sprites décodés (ARGB_8888). */
    fun octetsDecodes() = sprites.values.sumOf { it.allocationByteCount.toLong() }
}
