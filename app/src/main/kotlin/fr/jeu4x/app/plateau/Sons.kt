package fr.jeu4x.app.plateau

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf

/** Ce que l'écran demande au son : un bruitage, ou la musique d'un moment du jeu. */
interface Sons {
    fun jouer(nom: String) {}
    fun musique(nom: String?) {}
    fun preferences(p: Preferences) {}
    fun pause() {}
    fun reprise() {}
    fun liberer() {}

    /** Silence : tests et captures. */
    object Muet : Sons
}

val LocalSons = staticCompositionLocalOf<Sons> { Sons.Muet }

/**
 * Sons de S5 (`audio/`, faits par nous, LICENCES.md) : bruitages en SoundPool chargés au démarrage,
 * musiques en boucle par MediaPlayer. Volumes conseillés de `audio/sons.json`, multipliés par les
 * réglages du joueur.
 */
class SonsAndroid(private val contexte: Context) : Sons {
    private val volumes = mapOf(
        "bouton" to 0.5f, "bouton_retour" to 0.5f, "bouton_refus" to 0.6f, "unite_selection" to 0.7f,
        "unite_deplacement" to 0.6f, "unite_attaque" to 0.8f, "unite_degats" to 0.8f, "unite_detruite" to 0.85f,
        "ville_prise" to 0.9f, "village_pris" to 0.8f, "construction" to 0.7f, "ville_grandit" to 0.8f,
        "ruine_decouverte" to 0.8f, "recherche" to 0.75f, "fin_tour" to 0.7f, "victoire" to 1f, "defaite" to 1f,
    )
    private val volumesMusique = mapOf("musique_accueil" to 0.6f, "musique_partie" to 0.45f, "musique_fin" to 0.55f)
    private val pool = SoundPool.Builder().setMaxStreams(6)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val ids = HashMap<String, Int>()
    private var prefs = Preferences()
    private var lecteur: MediaPlayer? = null
    private var morceau: String? = null
    private var enPause = false

    init {
        for (nom in volumes.keys) runCatching {
            contexte.assets.openFd("audio/sons/$nom.ogg").use { ids[nom] = pool.load(it, 1) }
        }
    }

    override fun jouer(nom: String) {
        if (!prefs.bruitages) return
        val id = ids[nom] ?: return
        val v = volumes[nom] ?: 0.7f
        pool.play(id, v, v, 1, 0, 1f)
    }

    override fun musique(nom: String?) {
        if (nom == morceau && lecteur != null) return
        arreterMusique()
        morceau = nom
        if (nom == null || !prefs.musique || enPause) return
        runCatching {
            val fd = contexte.assets.openFd("audio/musique/$nom.ogg")
            lecteur = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                fd.close()
                isLooping = true
                val v = volumesMusique[nom] ?: 0.5f
                setVolume(v, v)
                prepare()
                start()
            }
        }
    }

    private fun arreterMusique() {
        lecteur?.runCatching { stop(); release() }
        lecteur = null
    }

    override fun preferences(p: Preferences) {
        val avant = prefs
        prefs = p
        if (avant.musique != p.musique) {
            val m = morceau
            morceau = null
            if (p.musique) musique(m) else { arreterMusique(); morceau = m }
        }
    }

    override fun pause() {
        enPause = true
        lecteur?.runCatching { if (isPlaying) pause() }
    }

    override fun reprise() {
        enPause = false
        val l = lecteur
        if (l != null) l.runCatching { start() } else { val m = morceau; morceau = null; musique(m) }
    }

    override fun liberer() {
        arreterMusique()
        pool.release()
    }
}
