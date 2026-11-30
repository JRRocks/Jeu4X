package fr.jeu4x.app

import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import fr.jeu4x.app.plateau.EcranAide
import fr.jeu4x.app.plateau.LocalSons
import fr.jeu4x.app.plateau.Sons
import fr.jeu4x.app.plateau.SonsAndroid
import fr.jeu4x.app.plateau.EcranReglages
import fr.jeu4x.app.plateau.FichierPreferences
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
    private var sons: Sons? = null

    override fun onStart() {
        super.onStart()
        sons?.reprise()
        maj.auPremierPlan()
    }

    override fun onStop() {
        sons?.pause()
        if (!isChangingConfigurations) maj.enArrierePlan()
        super.onStop()
    }

    override fun onDestroy() {
        sons?.liberer()
        super.onDestroy()
    }

    /** Mise à jour depuis le jeu (D-50) : demandée à chaque ouverture. */
    private val maj: fr.jeu4x.app.maj.MajViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bord à bord (Android 15, D-44) : les écrans posent eux-mêmes les marges des barres du système.
        enableEdgeToEdge()
        if (CrashReporter.hasPending(this)) {
            startActivity(CrashActivity.intent(this))
            finish()
            return
        }
        if (BuildConfig.PLANTAGE_DE_TEST && intent.getBooleanExtra(EXTRA_PLANTAGE_DE_TEST, false)) {
            // Vérification du rapport de plantage à l'émulateur (version d'essai seulement).
            throw IllegalStateException("Plantage de test demandé")
        }
        // Essai à l'émulateur (version d'essai seulement) : une fausse liste de versions, servie par la machine hôte.
        // La propriété `debug.jeu4x.maj_url` de l'émulateur remplace l'adresse de la liste des versions.
        if (BuildConfig.PLANTAGE_DE_TEST) runCatching {
            Class.forName("android.os.SystemProperties").getMethod("get", String::class.java).invoke(null, "debug.jeu4x.maj_url") as String
        }.getOrNull()?.takeIf { it.isNotBlank() }?.let { fr.jeu4x.app.maj.MiseAJour.urlListe = it }
        val moteur = lireMoteur()
        val sons = SonsAndroid(this)
        this.sons = sons
        setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalSons provides sons) { fr.jeu4x.app.plateau.ThemeJeu {
                if (moteur is EtatMoteur.Ok) {
                    val dossier = filesDir
                    val vm: PartieViewModel = viewModel {
                        PartieViewModel(
                            stockage = Stockage(File(dossier, "partie-en-cours.json")), records = Records(File(dossier, "defis.txt")),
                            carnet = Carnet(File(dossier, "carnet")), fichierPreferences = FichierPreferences(File(dossier, "reglages.txt")),
                        )
                    }
                    Jeu(vm, maj)
                } else {
                    // Moteur absent ou faux : l'écran de contrôle dit pourquoi, plutôt qu'un plantage.
                    EcranAccueil(EtatAccueil(BuildConfig.VERSION_NAME, moteur))
                }
            } }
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
fun Jeu(vm: PartieViewModel, maj: fr.jeu4x.app.maj.MajViewModel? = null) {
    val sons = LocalSons.current
    androidx.compose.runtime.LaunchedEffect(vm.preferences) { sons.preferences(vm.preferences) }
    // Musique de S5 : celle de l'accueil hors partie, celle de la partie en jeu (la fin a la sienne).
    val enJeu = vm.ecran == Ecran.PARTIE
    androidx.compose.runtime.LaunchedEffect(enJeu, vm.affichage.etat.finie) {
        if (!vm.affichage.etat.finie || !enJeu) sons.musique(if (enJeu) "musique_partie" else "musique_accueil")
    }
    // Thème visuel (D-41) : celui du réglage s'il est dans l'APK, sinon le thème par défaut.
    val contexteTheme = androidx.compose.ui.platform.LocalContext.current
    val themesVisuels = androidx.compose.runtime.remember { fr.jeu4x.app.plateau.Themes.disponibles(contexteTheme.assets) }
    val themes = themesVisuels.map { it.id }
    val theme = vm.preferences.theme.takeIf { it in themes } ?: fr.jeu4x.app.plateau.Themes.PAR_DEFAUT.takeIf { it in themes } ?: fr.jeu4x.app.plateau.Themes.SECOURS
    val habillage = androidx.compose.runtime.remember(theme) { fr.jeu4x.app.plateau.Habillage.lire(contexteTheme.assets, theme) }
    androidx.compose.runtime.CompositionLocalProvider(fr.jeu4x.app.plateau.LocalTheme provides theme, fr.jeu4x.app.plateau.LocalHabillage provides habillage) {
    fr.jeu4x.app.plateau.ThemeJeu {
    when (vm.ecran) {
        Ecran.ACCUEIL -> EcranMenuPrincipal(
            vm.reprisePossible, vm::continuer,
            listOf(
                // Navigation A (D-44) : deux grandes entrées, puis la rangée carnet, aide, réglages.
                EntreeAccueil(R.string.accueil_nouvelle, "nouvelle-partie", vm::ouvrirReglage, icone = "icone_nouvelle_partie"),
                EntreeAccueil(R.string.accueil_defi, "defi", vm::defiDuJour, vm.recordDuJour?.let { R.string.accueil_defi_record to it }, icone = "icone_defi"),
                EntreeAccueil(R.string.accueil_carnet_court, "carnet", vm::ouvrirCarnet, icone = "icone_carnet", rangee = true),
                EntreeAccueil(R.string.accueil_aide_court, "aide", { vm.ouvrirEcran(Ecran.AIDE) }, icone = "icone_aide", rangee = true),
                EntreeAccueil(R.string.accueil_reglages, "reglages", { vm.ouvrirEcran(Ecran.REGLAGES) }, icone = "icone_reglages", rangee = true),
            ),
        )
        Ecran.CARNET -> {
            BackHandler { vm.retourAccueil() }
            val contexte = LocalContext.current
            // Export et import du carnet entier (format .jeu4x de S4), par le sélecteur de documents.
            val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
                if (uri != null) runCatching {
                    contexte.contentResolver.openOutputStream(uri)?.use { vm.exporterCarnet(it) }
                    Toast.makeText(contexte, R.string.carnet_exporte, Toast.LENGTH_SHORT).show()
                }
            }
            val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) runCatching {
                    val n = contexte.contentResolver.openInputStream(uri)?.use { vm.importerCarnet(it) } ?: 0
                    Toast.makeText(contexte, contexte.getString(R.string.carnet_importees, n), Toast.LENGTH_SHORT).show()
                }
            }
            EcranCarnet(vm.fiches, vm::revoir, vm::retourAccueil, { exporter.launch("jeu4x-carnet.jeu4x") }, { importer.launch(arrayOf("*/*")) })
        }
        Ecran.REVUE -> {
            BackHandler { vm.fermerRevue() }
            EcranRevue(vm)
        }
        Ecran.REGLAGES -> {
            BackHandler { vm.retour() }
            EcranReglages(vm.preferences, vm::changerPreferences, vm::retour, themesVisuels, theme)
        }
        Ecran.AIDE -> {
            BackHandler { vm.retour() }
            EcranAide(vm::partieGuidee, vm::retour)
        }
        Ecran.REGLAGE -> {
            BackHandler { vm.retourAccueil() }
            EcranNouvellePartie(vm.reglage, vm::choisirReglage, vm::commencer, vm::retourAccueil, vm::regarder)
        }
        Ecran.PARTIE -> {
            BackHandler { vm.retourEnPartie() }
            androidx.compose.runtime.CompositionLocalProvider(fr.jeu4x.app.maj.LocalMaj provides maj) { EcranPartie(vm.affichage, vm) }
        }
    }
    // La fenêtre de mise à jour (D-50) : à l'ouverture sur l'accueil, ou demandée depuis le menu en jeu.
    if (maj != null && (vm.ecran == Ecran.ACCUEIL || maj.depuisMenu)) {
        if (maj.fenetre) BackHandler { maj.plusTard() }
        fr.jeu4x.app.maj.FenetreMaj(maj)
    }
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
