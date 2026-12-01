package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.BuildConfig
import fr.jeu4x.app.R
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding

/**
 * Une entrée de l'accueil : texte, étiquette de test, action, icône (D-43). `rangee` : petite entrée
 * de la rangée du bas (carnet, aide, réglages), une icône et un mot.
 */
data class EntreeAccueil(
    val texte: Int, val etiquette: String, val action: () -> Unit, val variante: Pair<Int, Int>? = null,
    val icone: String = "icone_jouer", val rangee: Boolean = false,
)

/**
 * Accueil du jeu (D-44, navigation A) : « Continuer » si une partie est sauvegardée, « Nouvelle partie »,
 * « Défi du jour », puis une rangée d'icônes : carnet, aide, réglages.
 */
@Composable
fun EcranMenuPrincipal(reprise: Boolean, surContinuer: () -> Unit, entrees: List<EntreeAccueil>) {
    val nuit = isSystemInDarkTheme()
    val h = LocalHabillage.current
    val c = h.couleurs(nuit)
    val encre = c.texteSurFond
    // Le décor rapetisse sur un petit écran ou avec un texte agrandi, pour que tout l'accueil, jusqu'à
    // la version, tienne sans défiler entre les barres d'Android (défaut vu en Faïence, 360 dp).
    // Le fond du thème passe sous les barres d'Android (sinon elles prennent la couleur de la fenêtre).
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.fondHaut, c.fondBas))).windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
    val echelleTexte = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val hauteurDecor = (maxHeight - 480.dp * echelleTexte - (if (reprise) 70.dp else 0.dp)).coerceIn(90.dp, 220.dp)
    Column(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.fondHaut, c.fondBas)))
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.app_name), fontSize = 40.sp, fontWeight = FontWeight.SemiBold, color = encre, fontFamily = h.policeTitre)
        Text(stringResource(R.string.accueil_sous_titre), fontSize = 14.sp, color = encre)
        val contexte = androidx.compose.ui.platform.LocalContext.current
        val decor = androidx.compose.runtime.remember(nuit) {
            runCatching {
                contexte.assets.open("decor/accueil_${if (nuit) "nuit" else "jour"}.webp").use { android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
        if (decor != null) androidx.compose.foundation.Image(
            decor, contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(hauteurDecor),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        )
        val grandes = entrees.filter { !it.rangee }
        if (reprise) Grand(stringResource(R.string.accueil_continuer), "icone_jouer", true, "continuer", surContinuer)
        grandes.forEachIndexed { k, e ->
            Grand(e.variante?.let { (r, n) -> stringResource(r, n) } ?: stringResource(e.texte), e.icone, k == 0 && !reprise, e.etiquette, e.action)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (e in entrees.filter { it.rangee }) BoutonPicto(e.icone, stringResource(e.texte), Modifier.weight(1f).height(72.dp), etiquette = e.etiquette, surToucher = e.action)
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.accueil_version, BuildConfig.VERSION_NAME), fontSize = 12.sp, color = encre.copy(alpha = 0.7f))
    }
    }
}

/** Grande entrée de l'accueil : une icône et le mot ; la première est à la couleur d'accent. */
@Composable
internal fun Grand(texte: String, icone: String, principal: Boolean, etiquette: String, action: () -> Unit) {
    val c = LocalHabillage.current.couleurs(isSystemInDarkTheme())
    Button(
        onClick = action,
        modifier = Modifier.fillMaxWidth().height(if (principal) 58.dp else 52.dp).testTag(etiquette),
        shape = forme(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (principal) c.accent else c.bouton, contentColor = if (principal) c.surAccent else c.texte),
    ) {
        Icone(icone, 26.dp)
        Spacer(Modifier.width(10.dp))
        NomEntier(libelle(texte), if (principal) 19.sp else 16.sp, androidx.compose.material3.LocalContentColor.current)
    }
}
