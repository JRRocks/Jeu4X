package fr.jeu4x.banc

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * APK de mesure de S7 : six mesures de 30 s chacune, le même plateau de 16 × 16 cases.
 * Résultats à copier et à envoyer à la session maître.
 */
class Banc : Activity() {
    private data class Essai(val nom: String, val vue: (Mesures) -> View)

    private val main = Handler(Looper.getMainLooper())
    private lateinit var texte: TextView
    private lateinit var cadre: FrameLayout
    private lateinit var etat: TextView
    private val resultats = StringBuilder()
    private var rendu3d = ""
    // essai automatique (CI) : am start -n fr.jeu4x.banc/.Banc --ez auto true --ei duree 10
    private var duree = 30

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        cadre = FrameLayout(this)
        etat = TextView(this).apply { setBackgroundColor(0xCC000000.toInt()); setTextColor(-1); setPadding(20, 70, 20, 16); gravity = Gravity.CENTER }
        accueil(getString(R.string.intro))
        setContentView(cadre)
        if (intent.getBooleanExtra("auto", false)) {
            duree = intent.getIntExtra("duree", 30)
            main.postDelayed({ lancer() }, 1000)
        }
    }

    // Si le système recrée l'activité pendant une mesure, l'ancienne s'arrête : ses vues ne sont plus à l'écran
    // (CI n° 1 et 3 : une série de mesures à zéro image). L'essai automatique repart dans la nouvelle.
    override fun onDestroy() {
        main.removeCallbacksAndMessages(null)
        (cadre.getChildAt(0) as? Vue3D)?.onPause()
        android.util.Log.i("JEU4X_BANC_VIE", "activité détruite")
        super.onDestroy()
    }

    private fun accueil(contenu: String) {
        cadre.removeAllViews()
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40) }
        texte = TextView(this).apply { text = getString(R.string.intro); textSize = 15f; setTextIsSelectable(true) }
        val lancer = Button(this).apply { text = getString(R.string.lancer); setOnClickListener { lancer() } }
        val copier = Button(this).apply {
            text = getString(R.string.copier)
            setOnClickListener {
                (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("banc", resultats.toString()))
                Toast.makeText(this@Banc, R.string.copie, Toast.LENGTH_SHORT).show()
            }
        }
        col.addView(lancer); col.addView(copier); col.addView(texte)
        texte.text = contenu
        cadre.addView(ScrollView(this).apply { addView(col) })
    }

    private fun lancer() {
        resultats.clear()
        val modeles = Vue3D.lireModeles(this)
        val noms = assets.list("sprites")!!.map { it.removeSuffix(".png") }.toSet()
        val plateau = Plateau(16, Plateau.objetsParmi(modeles.keys.intersect(noms)))
        resultats.append("Jeu4X banc ${packageManager.getPackageInfo(packageName, 0).versionName}\n")
        resultats.append("${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        val dm = resources.displayMetrics
        resultats.append("écran ${dm.widthPixels} × ${dm.heightPixels} px, densité ${dm.density}, " +
            "rafraîchissement ${"%.0f".format(display?.refreshRate ?: 0f)} Hz\n")
        resultats.append("plateau 16 × 16, ${plateau.objet.count { it != null }} objets ; " +
            "triangles du plateau 3D : ${(0 until 256).sumOf { k -> (modeles[plateau.terrain[k]]?.size ?: 0) / 27 + (plateau.objet[k]?.let { modeles[it]?.size ?: 0 } ?: 0) / 27 }}\n")
        val essais = listOf(
            Essai("1. repos : images, écran fixe") { m -> VueImages(this, plateau, m, continu = false, teinte = false, fixe = true) },
            Essai("2. images, en continu") { m -> VueImages(this, plateau, m, continu = true, teinte = false, fixe = false) },
            Essai("3. images + teinte du moment, en continu") { m -> VueImages(this, plateau, m, continu = true, teinte = true, fixe = false) },
            Essai("4. images, une par seconde") { m -> VueImages(this, plateau, m, continu = false, teinte = false, fixe = false) },
            Essai("5. 3D OpenGL ES, en continu") { m -> Vue3D(this, plateau, m, modeles, continu = true) },
            Essai("6. 3D OpenGL ES, une par seconde") { m -> Vue3D(this, plateau, m, modeles, continu = false) },
        )
        if (Mesures(this, "").enCharge()) resultats.append(getString(R.string.secteur)).append('\n')
        suivant(essais, 0)
    }

    private fun suivant(essais: List<Essai>, i: Int) {
        if (i >= essais.size) {
            if (rendu3d.isNotEmpty()) resultats.append("carte graphique : $rendu3d\n")
            accueil(resultats.toString() + "\n" + getString(R.string.fini))
            resultats.lines().forEach { android.util.Log.i("JEU4X_BANC", it) }
            android.util.Log.i("JEU4X_BANC", "FIN")
            return
        }
        val e = essais[i]
        val m = Mesures(this, e.nom)
        val vue = e.vue(m)
        cadre.removeAllViews(); cadre.addView(vue)
        cadre.addView(etat, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        // temps d'image vu par le système (vues Android seulement, pas OpenGL)
        val metriques = android.view.Window.OnFrameMetricsAvailableListener { _, f, _ ->
            if (f.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0L) totalSysteme.add(f.getMetric(FrameMetrics.TOTAL_DURATION) / 1e6)
        }
        totalSysteme.clear()
        if (vue is VueImages) window.addOnFrameMetricsAvailableListener(metriques, main)
        var restant = duree
        val tic = object : Runnable {
            override fun run() {
                etat.text = getString(R.string.en_cours, i + 1, essais.size, e.nom, restant)
                if (restant < duree - 3) m.releverBatterie()   // 3 s pour laisser le courant se stabiliser
                if (restant-- > 0) { main.postDelayed(this, 1000); return }
                m.terminer()
                if (vue is VueImages) {
                    window.removeOnFrameMetricsAvailableListener(metriques)
                    resultats.append(m.resume())
                    resultats.append("sprites décodés : %.1f Mo".format(vue.octetsDecodes() / 1048576.0))
                    if (totalSysteme.size > 5) resultats.append(" ; durée système d'une image ms : médiane %.2f, 95 %% %.2f".format(
                        totalSysteme.sorted()[totalSysteme.size / 2], totalSysteme.sorted()[(totalSysteme.size * 95) / 100]))
                    resultats.append('\n')
                } else if (vue is Vue3D) {
                    rendu3d = vue.rendu; vue.onPause(); resultats.append(m.resume())
                }
                suivant(essais, i + 1)
            }
        }
        main.post(tic)
    }

    private val totalSysteme = ArrayList<Double>()
}
