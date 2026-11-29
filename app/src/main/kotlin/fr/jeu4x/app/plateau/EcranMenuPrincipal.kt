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

/** Une entrée de l'accueil : texte, étiquette de test et action. */
data class EntreeAccueil(val texte: Int, val etiquette: String, val action: () -> Unit, val variante: Pair<Int, Int>? = null)

/**
 * Accueil du jeu : « Continuer » si une partie est sauvegardée, puis les autres entrées.
 * Fond kraft de jour, encre de nuit (guide de S6, § 2).
 */
@Composable
fun EcranMenuPrincipal(reprise: Boolean, surContinuer: () -> Unit, entrees: List<EntreeAccueil>) {
    val nuit = isSystemInDarkTheme()
    val fond = if (nuit) Color(0xFF0C1018) else Color(0xFFE2C9A0)
    val encre = if (nuit) Color(0xFFEEF1F5) else Color(0xFF1C1E24)
    val principal = if (nuit) Color(0xFF7CC4FF) else Color(0xFF1F5FBF)
    val surPrincipal = if (nuit) Color(0xFF0B1220) else Color.White
    val carte = if (nuit) Color(0xFF1C212A) else Color.White
    Column(
        Modifier.fillMaxSize().background(fond).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.app_name), fontSize = 40.sp, fontWeight = FontWeight.SemiBold, color = encre)
        Text(stringResource(R.string.accueil_sous_titre), fontSize = 14.sp, color = encre)
        // Décor de S6 (guide pouce-3d § 3), sur la couleur de table.
        val contexte = androidx.compose.ui.platform.LocalContext.current
        val decor = androidx.compose.runtime.remember(nuit) {
            runCatching {
                contexte.assets.open("decor/accueil_${if (nuit) "nuit" else "jour"}.webp").use { android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
        if (decor != null) androidx.compose.foundation.Image(
            decor, contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(260.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        )
        Spacer(Modifier.height(8.dp))
        if (reprise) {
            Button(
                onClick = surContinuer,
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("continuer"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = principal, contentColor = surPrincipal),
            ) { Text(stringResource(R.string.accueil_continuer), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }
        entrees.forEachIndexed { k, e ->
            if (k == 0 && !reprise) {
                Button(
                    onClick = e.action,
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag(e.etiquette),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = principal, contentColor = surPrincipal),
                ) { Text(stringResource(e.texte), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            } else {
                OutlinedButton(
                    onClick = e.action,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag(e.etiquette),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = carte, contentColor = encre),
                ) { Text(e.variante?.let { (r, n) -> stringResource(r, n) } ?: stringResource(e.texte), fontSize = 16.sp) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.accueil_version, BuildConfig.VERSION_NAME), fontSize = 12.sp, color = encre.copy(alpha = 0.7f))
    }
}
