package fr.jeu4x.banc

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Debug
import kotlin.math.abs

/** Relevés pendant une mesure : temps d'image, courant de la batterie, température, mémoire. */
class Mesures(private val ctx: Context, val nom: String) {
    private val tempsImage = ArrayList<Double>()   // coût d'une image (ms)
    private val intervalles = ArrayList<Double>()  // écart entre deux images affichées (ms)
    private val courants = ArrayList<Double>()     // mA
    private val puissances = ArrayList<Double>()   // mW
    var images = 0; private set
    var chargementMs = 0.0
    private var debut = System.nanoTime()
    private var derniere = 0L
    private var tempDebut = temperature()
    private var tempFin = 0.0
    private var memoire = ""

    @Synchronized fun image(coutMs: Double, t: Long = System.nanoTime()) {
        images++
        tempsImage.add(coutMs)
        if (derniere != 0L) intervalles.add((t - derniere) / 1e6)
        derniere = t
    }

    /** Appelé chaque seconde. */
    fun releverBatterie() {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val ua = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        if (ua == Int.MIN_VALUE || ua == 0) return
        // selon le fabricant, la valeur est en µA ou en mA : au-delà de 20 000, ce sont des µA
        val ma = if (abs(ua) > 20_000) abs(ua) / 1000.0 else abs(ua).toDouble()
        courants.add(ma)
        val mv = etatBatterie()?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        if (mv > 0) puissances.add(ma * mv / 1000.0)
    }

    fun terminer() {
        tempFin = temperature()
        val mi = Debug.MemoryInfo(); Debug.getMemoryInfo(mi)
        fun stat(c: String) = (mi.getMemoryStat(c)?.toIntOrNull() ?: 0) / 1024
        memoire = "mémoire Mo : totale ${stat("summary.total-pss")}, graphique ${stat("summary.graphics")}, " +
            "native ${stat("summary.native-heap")}, java ${stat("summary.java-heap")}"
    }

    fun enCharge(): Boolean {
        val p = etatBatterie()?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        return p != 0
    }

    private fun etatBatterie(): Intent? = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    private fun temperature() = (etatBatterie()?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0

    @Synchronized fun resume(): String {
        val duree = (System.nanoTime() - debut) / 1e9
        fun q(l: List<Double>, p: Double) = if (l.isEmpty()) 0.0 else l.sorted()[((l.size - 1) * p).toInt()]
        val lentes = intervalles.count { it > 17.5 }
        return buildString {
            append("== $nom ==\n")
            append("images/s %.1f ; coût d'une image ms : médiane %.2f, 95 %% %.2f, max %.2f\n".format(
                images / duree, q(tempsImage, 0.5), q(tempsImage, 0.95), q(tempsImage, 1.0)))
            if (intervalles.size > 10) append("écart entre images ms : médiane %.1f, 95 %% %.1f ; au-delà de 17,5 ms : %d sur %d\n".format(
                q(intervalles, 0.5), q(intervalles, 0.95), lentes, intervalles.size))
            if (chargementMs > 0) append("chargement ms : %.0f\n".format(chargementMs))
            if (courants.isNotEmpty()) append("courant mA : moyenne %.0f (%d relevés)".format(courants.average(), courants.size) +
                (if (puissances.isNotEmpty()) " ; puissance mW : %.0f".format(puissances.average()) else "") + "\n")
            else append("courant : non disponible sur ce téléphone\n")
            append("température batterie °C : %.1f -> %.1f\n".format(tempDebut, tempFin))
            append(memoire).append('\n')
        }
    }
}
