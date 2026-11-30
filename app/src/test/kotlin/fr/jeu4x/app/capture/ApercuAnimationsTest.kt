package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.plateau.Habillage
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.LocalTheme
import fr.jeu4x.app.plateau.Perspective
import fr.jeu4x.app.plateau.Sprites
import fr.jeu4x.app.plateau.ThemeJeu
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Aperçus animés de D-46 (combat, mort, déplacement), à faire valider avant tout code.
 * Maquettes de test seulement : une petite scène du plateau dessinée image par image, assemblée
 * ensuite en GIF. Tout est dessiné par le code, sur les sprites du thème (aucune image ajoutée).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class ApercuAnimationsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val taille = 6
    private val dl = 44f
    private val p = Perspective(taille, dl)
    private val terrains = mapOf((4 to 1) to "terrain_F", (5 to 2) to "terrain_F", (0 to 5) to "terrain_M", (1 to 0) to "terrain_C")

    private fun DrawScope.sprite(s: Sprites, nom: String, cx: Float, cy: Float, alpha: Float = 1f, sx: Float = 1f, sy: Float = 1f, angle: Float = 0f) {
        val img = s[nom] ?: return
        val k = 2 * dl / Sprites.LARGEUR
        withTransform({
            translate(cx, cy)
            rotate(angle, Offset.Zero)
            scale(sx, sy, Offset.Zero)
            translate(-Sprites.ANCRE_X * k, -Sprites.ANCRE_Y * k)
            scale(k, k, Offset.Zero)
        }) { drawImage(img, dstSize = IntSize(img.width, img.height), alpha = alpha.coerceIn(0f, 1f), filterQuality = FilterQuality.Medium) }
    }

    private fun losange(cx: Float, cy: Float, r: Float = 0f) = Path().apply {
        val dh = dl / 2f
        moveTo(cx, cy - dh + r); lineTo(cx + dl - 2 * r, cy); lineTo(cx, cy + dh - r); lineTo(cx - dl + 2 * r, cy); close()
    }

    private fun DrawScope.texte(t: String, x: Float, y: Float, couleur: Color) {
        drawContext.canvas.nativeCanvas.drawText(t, x, y, android.graphics.Paint().apply {
            color = android.graphics.Color.argb((couleur.alpha * 255).toInt(), (couleur.red * 255).toInt(), (couleur.green * 255).toInt(), (couleur.blue * 255).toInt())
            textSize = 22f; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true; isAntiAlias = true
            setShadowLayer(3f, 0f, 1f, android.graphics.Color.BLACK)
        })
    }

    private fun ease(t: Float) = 1f - (1f - t) * (1f - t)
    private fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)

    /** Une scène : le plateau, puis ce que la variante anime à l'instant t (0..1). */
    private fun DrawScope.scene(s: Sprites, theme: String, variante: String, t: Float) {
        val h = Habillage.lire(LocalContextHolder.ctx!!.assets, theme)
        val accent = h.jour.accent
        // Le plateau, centré.
        val (x0, y0) = p.centre(0, 0)
        // Cadrage serré sur l'action : la case visée au centre, à peu près comme une partie zoomée.
        val (fx, fy) = if (variante.startsWith("combat") || variante.startsWith("mort")) p.centre(3, 3).let { (x, y) -> (x - 22f) to (y - 20f) }
        else p.centre(2, 3).let { (x, y) -> (x + 10f) to (y - 10f) }
        val zoom = if (variante.startsWith("combat") || variante.startsWith("mort")) 3.2f else 2.2f
        withTransform({ translate(size.width / 2f - fx, size.height / 2f - fy); scale(zoom, zoom, Offset(fx, fy)) }) {
            for ((x, y) in p.ordreDeDessin()) {
                val (cx, cy) = p.centre(x, y)
                sprite(s, terrains[x to y] ?: "terrain_P", cx, cy)
            }
            val att = 2 to 3
            val def = 3 to 3
            fun c(x: Int, y: Int) = p.centre(x, y)
            when {
                variante.startsWith("combat") -> combat(s, variante, t, c(att.first, att.second), c(def.first, def.second), accent)
                variante.startsWith("mort") -> mort(s, variante, t, c(def.first, def.second), theme)
                variante.startsWith("cases") -> cases(s, variante, t, accent)
                else -> trajet(s, variante, t, accent)
            }
        }
    }

    private fun DrawScope.unite(s: Sprites, clan: String, type: String, x: Float, y: Float, alpha: Float = 1f, sx: Float = 1f, sy: Float = 1f, angle: Float = 0f, anneau: Boolean = true) {
        if (anneau) sprite(s, "anneau_$clan", x, y, alpha)
        sprite(s, "unite_${clan}_$type", x, y, alpha, sx, sy, angle)
    }

    /**
     * Combat, 0,9 s : élan (0–0,25), coup (0,25–0,4), dégâts sur la cible (0,4–0,6),
     * riposte de la cible (0,6–0,85), retour au calme.
     */
    private fun DrawScope.combat(s: Sprites, v: String, t: Float, a: Pair<Float, Float>, d: Pair<Float, Float>, accent: Color) {
        val (ax, ay) = a; val (dx, dy) = d
        val vx = dx - ax; val vy = dy - ay
        val rouge = Color(0xFFE53935)
        // Avancée de l'attaquant vers la cible, puis retour.
        val elan = when {
            t < 0.25f -> -0.12f * ease(seg(t, 0f, 0.25f))                 // recul d'élan
            t < 0.35f -> -0.12f + 0.62f * ease(seg(t, 0.25f, 0.35f))     // bond vers la cible
            t < 0.55f -> 0.5f * (1f - ease(seg(t, 0.35f, 0.55f)))        // retour
            else -> 0f
        }
        val saut = if (v == "combat-C") sin(PI * seg(t, 0.25f, 0.4f)).toFloat() * 22f else 0f
        // Riposte de la cible, plus courte.
        val riposte = when {
            t < 0.6f -> 0f
            t < 0.68f -> 0.35f * ease(seg(t, 0.6f, 0.68f))
            t < 0.85f -> 0.35f * (1f - ease(seg(t, 0.68f, 0.85f)))
            else -> 0f
        }
        val chocCible = seg(t, 0.35f, 0.6f)
        val chocAtt = seg(t, 0.68f, 0.85f)
        val trembleD = if (chocCible in 0.001f..0.999f) sin(chocCible * 6 * PI).toFloat() * 5f * (1f - chocCible) else 0f
        val trembleA = if (chocAtt in 0.001f..0.999f) sin(chocAtt * 6 * PI).toFloat() * 4f * (1f - chocAtt) else 0f
        // Écrasement de la cible au choc (variante C).
        val ecrase = if (v == "combat-C" && chocCible in 0.001f..0.6f) 1f - 0.18f * sin(chocCible / 0.6f * PI).toFloat() else 1f
        unite(s, "crocs", "lancier", dx + trembleD - vx * riposte, dy - vy * riposte, sx = 2f - ecrase, sy = ecrase)
        unite(s, "mur", "lancier", ax + vx * elan + trembleA, ay + vy * elan - saut)
        // Éclat rouge sur la cible, chiffre des dégâts qui monte.
        if (chocCible in 0.001f..0.999f) {
            drawCircle(rouge.copy(alpha = 0.45f * (1f - chocCible)), radius = 26f + 14f * chocCible, center = Offset(dx, dy - 24f))
            texte("-3", dx + 4f, dy - 58f - 26f * chocCible, rouge.copy(alpha = 1f - chocCible))
        }
        if (chocAtt in 0.001f..0.999f) texte("-1", ax, ay - 58f - 22f * chocAtt, rouge.copy(alpha = 1f - chocAtt))
        when (v) {
            // B : un trait d'arme qui balaie la cible, aux couleurs du thème.
            "combat-B" -> {
                val k = seg(t, 0.3f, 0.45f)
                if (k in 0.001f..0.999f) {
                    val path = Path().apply {
                        for (i in 0..12) {
                            val ang = (-60f + 120f * (i / 12f) * k) * PI.toFloat() / 180f
                            val px = dx + cos(ang - PI.toFloat() / 2) * 30f; val py = dy - 26f + sin(ang - PI.toFloat() / 2) * 30f
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                    }
                    drawPath(path, Color.White.copy(alpha = 1f - k * 0.5f), style = Stroke(6f))
                    drawPath(path, accent.copy(alpha = 1f - k * 0.5f), style = Stroke(3f))
                }
                val r = seg(t, 0.62f, 0.75f)
                if (r in 0.001f..0.999f) drawLine(Color.White.copy(alpha = 1f - r), Offset(dx - vx * 0.2f, dy - 30f), Offset(ax + vx * 0.3f, ay - 30f + 20f * r), 5f)
            }
            // A et C : étincelles au point de choc.
            else -> {
                val k = seg(t, 0.33f, 0.5f)
                if (k in 0.001f..0.999f) for (i in 0 until 8) {
                    val ang = i * PI / 4
                    val r = 10f + 26f * k
                    drawCircle(Color(0xFFFFE082).copy(alpha = 1f - k), radius = 4f * (1f - k) + 1f, center = Offset(dx - vx * 0.25f + (cos(ang) * r).toFloat(), dy - 26f + (sin(ang) * r).toFloat()))
                }
            }
        }
    }

    /** Mort, 0,7 s : A s'enfonce et s'efface ; B éclate en morceaux de la matière du thème ; C tombe sur le côté. */
    private fun DrawScope.mort(s: Sprites, v: String, t: Float, d: Pair<Float, Float>, theme: String) {
        val (dx, dy) = d
        val k = seg(t, 0.1f, 0.85f)
        val e = ease(k)
        when (v) {
            "mort-A" -> {
                unite(s, "crocs", "lancier", dx, dy + 10f * e, alpha = 1f - e, sy = 1f - 0.6f * e, anneau = false)
                sprite(s, "anneau_crocs", dx, dy, 1f - e)
                drawOval(Color.Black.copy(alpha = 0.25f * (1f - e)), topLeft = Offset(dx - 26f * (1f - e), dy - 6f), size = androidx.compose.ui.geometry.Size(52f * (1f - e), 12f))
            }
            "mort-B" -> {
                // Éclat : des carrés pour le Voxel, des ronds pour les autres matières.
                val carre = theme == "voxel"
                if (k < 0.15f) unite(s, "crocs", "lancier", dx, dy, alpha = 1f - k / 0.15f, anneau = false)
                sprite(s, "anneau_crocs", dx, dy, 1f - e)
                val couleurs = listOf(Color(0xFFC62828), Color(0xFFEF5350), Color(0xFF8D6E63), Color(0xFFFFCC80))
                for (i in 0 until 14) {
                    val ang = (i * 2 * PI / 14 + i * 0.3).toFloat()
                    val r = 6f + 44f * e * (0.6f + (i % 3) * 0.2f)
                    val px = dx + cos(ang) * r
                    val py = dy - 28f + sin(ang) * r * 0.7f + 70f * k * k
                    val c = couleurs[i % 4].copy(alpha = 1f - e)
                    val tt = 7f * (1f - 0.5f * e)
                    if (carre) drawRect(c, topLeft = Offset(px - tt / 2, py - tt / 2), size = androidx.compose.ui.geometry.Size(tt, tt))
                    else drawCircle(c, radius = tt / 2, center = Offset(px, py))
                }
            }
            else -> {
                val chute = ease(seg(t, 0.05f, 0.45f))
                val efface = seg(t, 0.5f, 0.95f)
                unite(s, "crocs", "lancier", dx, dy, alpha = 1f - efface, angle = 82f * chute, anneau = false)
                sprite(s, "anneau_crocs", dx, dy, 1f - efface)
                // Petit nuage de poussière à l'impact au sol.
                val p2 = seg(t, 0.4f, 0.8f)
                if (p2 in 0.001f..0.999f) for (i in 0 until 5) drawCircle(Color(0xFFD7CCC8).copy(alpha = 0.7f * (1f - p2)), radius = 6f + 8f * p2, center = Offset(dx + 18f + (i - 2) * 9f * (1f + p2), dy - 4f - 6f * p2))
            }
        }
    }

    private val depart = 1 to 4
    private val arrivee = 4 to 2
    private val chemin = listOf(1 to 4, 2 to 4, 3 to 3, 4 to 2)
    private val atteignables = (0 until taille).flatMap { x -> (0 until taille).map { y -> x to y } }
        .filter { (x, y) -> maxOf(abs(x - 1), abs(y - 4)) in 1..3 && terrains[x to y] != "terrain_M" }

    /** Cases où l'unité peut aller : A pastilles (actuel), B cases teintées, C contour de la zone et chemin vers la case visée. */
    private fun DrawScope.cases(s: Sprites, v: String, t: Float, accent: Color) {
        val apparition = ease(seg(t, 0f, 0.3f))
        val pulse = 0.5f + 0.5f * sin(t * 2 * PI.toFloat() * 2)
        for ((x, y) in atteignables) {
            val (cx, cy) = p.centre(x, y)
            when (v) {
                "cases-A" -> drawCircle(Color.White.copy(alpha = 0.93f * apparition), radius = 6f, center = Offset(cx, cy))
                "cases-B" -> {
                    drawPath(losange(cx, cy, 3f), accent.copy(alpha = (0.28f + 0.12f * pulse) * apparition))
                    drawPath(losange(cx, cy, 3f), Color.White.copy(alpha = 0.8f * apparition), style = Stroke(2f))
                }
                else -> drawPath(losange(cx, cy, 2f), Color.White.copy(alpha = 0.18f * apparition))
            }
        }
        if (v == "cases-C") {
            // Chemin pointillé vers la case visée, qui se trace.
            val k = ease(seg(t, 0.3f, 0.8f))
            val pts = chemin.map { p.centre(it.first, it.second) }
            val path = Path()
            pts.forEachIndexed { i, (x, y) -> if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
            val n = (k * (pts.size - 1)).toInt()
            val tr = Path(); pts.take(n + 1).forEachIndexed { i, (x, y) -> if (i == 0) tr.moveTo(x, y) else tr.lineTo(x, y) }
            if (n < pts.size - 1) {
                val f = k * (pts.size - 1) - n
                val (x1, y1) = pts[n]; val (x2, y2) = pts[n + 1]
                tr.lineTo(x1 + (x2 - x1) * f, y1 + (y2 - y1) * f)
            }
            drawPath(tr, Color.White, style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
            if (k > 0.95f) { val (fx, fy) = pts.last(); drawPath(losange(fx, fy, 2f), accent.copy(alpha = 0.6f)); drawPath(losange(fx, fy, 2f), Color.White, style = Stroke(3f)) }
        }
        val (ux, uy) = p.centre(depart.first, depart.second)
        unite(s, "mur", "lancier", ux, uy)
        drawOval(Color.White, topLeft = Offset(ux - dl * 0.5f, uy - dl * 0.2f), size = androidx.compose.ui.geometry.Size(dl, dl * 0.4f), style = Stroke(3.5f))
    }

    /** Façon d'aller : A glisse (actuel), B pas de case en case, C trace du chemin puis glisse le long. */
    private fun DrawScope.trajet(s: Sprites, v: String, t: Float, accent: Color) {
        val pts = chemin.map { p.centre(it.first, it.second) }
        var x: Float; var y: Float
        when (v) {
            "trajet-A" -> {
                val k = ease(seg(t, 0.1f, 0.7f))
                val (x0, y0) = pts.first(); val (x1, y1) = pts.last()
                x = x0 + (x1 - x0) * k; y = y0 + (y1 - y0) * k - sin(k * PI).toFloat() * 8f
            }
            "trajet-B" -> {
                val k = seg(t, 0.1f, 0.85f) * (pts.size - 1)
                val i = k.toInt().coerceAtMost(pts.size - 2); val f = ease(k - i)
                val (x0, y0) = pts[i]; val (x1, y1) = pts[i + 1]
                x = x0 + (x1 - x0) * f; y = y0 + (y1 - y0) * f - sin(f * PI).toFloat() * 16f
                // Petite poussière à chaque pose de pied.
                if (f > 0.85f || f < 0.1f) drawCircle(Color.White.copy(alpha = 0.4f), radius = 10f, center = Offset(x, y + 4f))
            }
            else -> {
                val trace = ease(seg(t, 0f, 0.3f))
                val k = ease(seg(t, 0.3f, 0.85f))
                val path = Path(); pts.forEachIndexed { i, (px, py) -> if (i == 0) path.moveTo(px, py) else path.lineTo(px, py) }
                drawPath(path, Color.White.copy(alpha = 0.9f * trace * (1f - seg(t, 0.85f, 1f))), style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
                val pos = k * (pts.size - 1)
                val i = pos.toInt().coerceAtMost(pts.size - 2); val f = pos - i
                val (x0, y0) = pts[i]; val (x1, y1) = pts[i + 1]
                x = x0 + (x1 - x0) * f; y = y0 + (y1 - y0) * f
                // Traînée à la couleur du thème.
                for (j in 1..4) {
                    val q = (pos - j * 0.12f).coerceAtLeast(0f); val ii = q.toInt().coerceAtMost(pts.size - 2); val ff = q - ii
                    val (a0, b0) = pts[ii]; val (a1, b1) = pts[ii + 1]
                    drawCircle(accent.copy(alpha = 0.35f * (1f - j / 5f) * (1f - seg(t, 0.85f, 1f))), radius = 12f - j * 2f, center = Offset(a0 + (a1 - a0) * ff, b0 + (b1 - b0) * ff))
                }
            }
        }
        unite(s, "mur", "lancier", x, y)
    }

    private object LocalContextHolder { var ctx: android.content.Context? = null }

    private fun capturer(): Bitmap {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        // La scène seule (le haut de l'écran), en 360 × 300 dp.
        return Bitmap.createBitmap(image, 0, 0, image.width, (image.width * 300 / 360).coerceAtMost(image.height))
    }

    @Test
    fun apercus() {
        var theme by mutableStateOf("voxel")
        var variante by mutableStateOf("combat-A")
        var t by mutableFloatStateOf(0f)
        compose.setContent {
            val ctx = LocalContext.current
            LocalContextHolder.ctx = ctx
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    val s = remember(theme) { Sprites(ctx.assets, "jour", theme) }
                    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(h.jour.fondHaut, h.jour.fondBas)))) {
                        Box(Modifier.fillMaxWidth().height(300.dp)) {
                            Canvas(Modifier.fillMaxSize()) { scene(s, theme, variante, t) }
                            Text(variante, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = h.jour.texteSurFond, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
        val dossier = File("build/apercus-animations").apply { mkdirs() }
        val variantes = listOf("combat-A", "combat-B", "combat-C", "mort-A", "mort-B", "mort-C", "cases-A", "cases-B", "cases-C", "trajet-A", "trajet-B", "trajet-C")
        for (th in listOf("voxel", "jouet-bois")) {
            theme = th
            for (v in variantes) {
                variante = v
                val n = if (v.startsWith("combat")) 27 else 21
                val d = File(dossier, "$th-$v").apply { mkdirs() }
                for (i in 0 until n) {
                    t = i / (n - 1f)
                    val img = capturer()
                    val petit = Bitmap.createScaledBitmap(img, img.width / 2, img.height / 2, true)
                    File(d, "%02d.png".format(i)).outputStream().use { petit.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
            }
        }
    }
}
