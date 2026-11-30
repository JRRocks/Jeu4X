package fr.jeu4x.app.maj

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.jeu4x.app.BuildConfig
import kotlinx.coroutines.launch
import java.io.IOException

/** Où en est la mise à jour proposée (D-50). */
sealed interface EtatMaj {
    data object Aucune : EtatMaj
    data class Proposee(val p: MiseAJour.Publication) : EtatMaj
    data class AAutoriser(val p: MiseAJour.Publication) : EtatMaj
    data class Telechargement(val p: MiseAJour.Publication, val fraction: Float) : EtatMaj
    data class Echec(val p: MiseAJour.Publication, val motif: Int) : EtatMaj
}

/**
 * La mise à jour depuis le jeu (D-50, variante C) : à chaque ouverture, une fenêtre propose la
 * nouvelle version avec ce qui change ; « Plus tard » tient jusqu'à la prochaine ouverture ; le
 * menu en jeu la propose encore. L'état vit ici, pas dans l'écran : une rotation ne le perd pas.
 */
class MajViewModel(application: Application) : AndroidViewModel(application) {
    var etat by mutableStateOf<EtatMaj>(EtatMaj.Aucune)
        internal set

    /** La fenêtre est ouverte (à l'ouverture du jeu, ou depuis le menu en jeu). */
    var fenetre by mutableStateOf(false)
        internal set

    /** La version trouvée, même écartée par « Plus tard » : le menu en jeu la propose encore. */
    val disponible: MiseAJour.Publication?
        get() = when (val e = etat) {
            is EtatMaj.Proposee -> e.p; is EtatMaj.AAutoriser -> e.p; is EtatMaj.Telechargement -> e.p; is EtatMaj.Echec -> e.p
            EtatMaj.Aucune -> null
        }

    private var ecartee: Long = -1

    /** Le jeu passe au premier plan : on demande s'il y a plus récent (au plus une fois par minute). */
    fun auPremierPlan() {
        val ctx = getApplication<Application>()
        // Au retour de l'écran d'autorisation d'Android : si c'est accordé, le téléchargement part.
        (etat as? EtatMaj.AAutoriser)?.let { if (MiseAJour.peutInstaller(ctx)) { telecharger(it.p); return } }
        if (etat is EtatMaj.Telechargement) return
        viewModelScope.launch {
            val p = MiseAJour.aLOuverture(ctx, BuildConfig.PLANTAGE_DE_TEST) ?: return@launch
            if (etat is EtatMaj.Telechargement || etat is EtatMaj.AAutoriser) return@launch
            etat = EtatMaj.Proposee(p)
            if (p.versionCode != ecartee) fenetre = true
        }
    }

    /** Le jeu passe en arrière-plan (pas une simple rotation) : « Plus tard » ne tient plus. */
    fun enArrierePlan() {
        if (etat is EtatMaj.Proposee) ecartee = -1
    }

    fun plusTard() {
        disponible?.let { ecartee = it.versionCode }
        if (etat is EtatMaj.Echec) etat = EtatMaj.Proposee((etat as EtatMaj.Echec).p)
        fenetre = false
        depuisMenu = false
    }

    /** Vrai quand la fenêtre a été demandée depuis le menu en jeu : elle s'affiche alors sur la partie. */
    var depuisMenu by mutableStateOf(false)
        private set

    fun ouvrirFenetre() { if (disponible != null) { depuisMenu = true; fenetre = true } }

    /** « Mettre à jour » : l'autorisation d'Android d'abord s'il le faut, puis le téléchargement. */
    fun mettreAJour(ouvrirAutorisation: () -> Unit) {
        val p = disponible ?: return
        val ctx = getApplication<Application>()
        if (!MiseAJour.peutInstaller(ctx)) {
            if (etat is EtatMaj.AAutoriser) ouvrirAutorisation() else etat = EtatMaj.AAutoriser(p)
            return
        }
        telecharger(p)
    }

    private fun telecharger(p: MiseAJour.Publication) {
        val ctx = getApplication<Application>()
        fenetre = true
        etat = EtatMaj.Telechargement(p, 0f)
        viewModelScope.launch {
            try {
                val f = MiseAJour.telecharger(ctx, p) { x -> etat = EtatMaj.Telechargement(p, x) }
                etat = EtatMaj.Proposee(p)
                MiseAJour.installer(ctx, f)
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Exception) {
                etat = EtatMaj.Echec(p, motif(e))
            }
        }
    }

    private fun motif(e: Exception): Int = when {
        e.message?.contains("Empreinte") == true -> fr.jeu4x.app.R.string.maj_echec_empreinte
        e is IOException -> fr.jeu4x.app.R.string.maj_echec_reseau
        else -> fr.jeu4x.app.R.string.maj_echec_autre
    }
}

/** La mise à jour, pour le menu en jeu (D-50). */
val LocalMaj = androidx.compose.runtime.staticCompositionLocalOf<MajViewModel?> { null }
