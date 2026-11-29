package fr.jeu4x.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.jeu4x.app.crash.CrashActivity
import fr.jeu4x.app.crash.CrashReporter
import fr.jeu4x.app.moteur.Moteur
import fr.jeu4x.app.plateau.EcranNouvellePartie
import fr.jeu4x.app.plateau.EcranMenuPrincipal
import fr.jeu4x.app.plateau.Ecran
import fr.jeu4x.app.plateau.EntreeAccueil
import fr.jeu4x.app.plateau.Stockage
import fr.jeu4x.app.plateau.Records
import fr.jeu4x.app.plateau.Carnet
import fr.jeu4x.app.plateau.EcranCarnet
import fr.jeu4x.app.plateau.EcranRevue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.File
import fr.jeu4x.app.plateau.EcranPartie
import fr.jeu4x.app.plateau.PartieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (CrashReporter.hasPending(this)) {
            startActivity(CrashActivity.intent(this))
            finish()
            return
        }
        if (BuildConfig.PLANTAGE_DE_TEST && intent.getBooleanExtra(EXTRA_PLANTAGE_DE_TEST, false)) {
            // Vérification du rapport de plantage à l'émulateur (version d'essai seulement).
            throw IllegalStateException("Plantage de test demandé")
        }
        val moteur = lireMoteur()
        setContent {
            fr.jeu4x.app.plateau.ThemeJeu {
                if (moteur is EtatMoteur.Ok) {
                    val dossier = filesDir
                    val vm: PartieViewModel = viewModel {
                        PartieViewModel(
                            stockage = Stockage(File(dossier, "partie-en-cours.json")), records = Records(File(dossier, "defis.txt")),
                            carnet = Carnet(File(dossier, "carnet")),
                        )
                    }
                    Jeu(vm)
                } else {
                    // Moteur absent ou faux : l'écran de contrôle dit pourquoi, plutôt qu'un plantage.
                    EcranAccueil(EtatAccueil(BuildConfig.VERSION_NAME, moteur))
                }
            }
        }
    }

    companion object {
        const val EXTRA_PLANTAGE_DE_TEST = "fr.jeu4x.app.PLANTAGE_DE_TEST"
    }

    private fun lireMoteur(): EtatMoteur = try {
        if (Moteur.controleReussi()) EtatMoteur.Ok(Moteur.versionRegles())
        else EtatMoteur.Erreur("empreinte différente du PC")
    } catch (e: UnsatisfiedLinkError) {
        EtatMoteur.Erreur("bibliothèque introuvable")
    }
}

/** Aiguillage entre les écrans du jeu ; le bouton retour du téléphone remonte d'un écran. */
@Composable
fun Jeu(vm: PartieViewModel) {
    when (vm.ecran) {
        Ecran.ACCUEIL -> EcranMenuPrincipal(
            vm.reprisePossible, vm::continuer,
            listOf(
                EntreeAccueil(R.string.accueil_nouvelle, "nouvelle-partie", vm::ouvrirReglage),
                EntreeAccueil(R.string.accueil_defi, "defi", vm::defiDuJour, vm.recordDuJour?.let { R.string.accueil_defi_record to it }),
                EntreeAccueil(R.string.accueil_spectateur, "spectateur", vm::regarder),
                EntreeAccueil(R.string.accueil_carnet, "carnet", vm::ouvrirCarnet),
            ),
        )
        Ecran.CARNET -> {
            BackHandler { vm.retourAccueil() }
            EcranCarnet(vm.fiches, vm::revoir, vm::retourAccueil)
        }
        Ecran.REVUE -> {
            BackHandler { vm.fermerRevue() }
            val contexte = LocalContext.current
            val fiche = vm.revueFiche
            // Export : l'utilisateur choisit où enregistrer le fichier texte de la partie.
            val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
                if (uri != null && fiche != null) runCatching {
                    contexte.contentResolver.openOutputStream(uri)?.use { it.write(fiche.versTexte().toByteArray()) }
                    Toast.makeText(contexte, R.string.revue_exportee, Toast.LENGTH_SHORT).show()
                }
            }
            EcranRevue(vm) { fiche?.let { exporter.launch("jeu4x-partie-${it.id}.txt") } }
        }
        Ecran.AIDE, Ecran.REGLAGES -> androidx.compose.runtime.LaunchedEffect(Unit) { vm.retourAccueil() }
        Ecran.REGLAGE -> {
            BackHandler { vm.retourAccueil() }
            EcranNouvellePartie(vm.reglage, vm::choisirReglage, vm::commencer)
        }
        Ecran.PARTIE -> {
            BackHandler { if (vm.affichage.menuOuvert) vm.ouvrirMenu(false) else vm.ouvrirMenu(true) }
            EcranPartie(vm.affichage, vm)
        }
    }
}

sealed interface EtatMoteur {
    data class Ok(val version: Int) : EtatMoteur
    data class Erreur(val raison: String) : EtatMoteur
}

data class EtatAccueil(val version: String, val moteur: EtatMoteur)

/** Écran provisoire de l'étape B : vérifie l'installation et le pont vers le moteur. */
@Composable
fun EcranAccueil(etat: EtatAccueil) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.accueil_version, etat.version))
            Text(
                when (val m = etat.moteur) {
                    is EtatMoteur.Ok -> stringResource(R.string.accueil_moteur_ok, m.version)
                    is EtatMoteur.Erreur -> stringResource(R.string.accueil_moteur_ko, m.raison)
                },
            )
        }
    }
}
