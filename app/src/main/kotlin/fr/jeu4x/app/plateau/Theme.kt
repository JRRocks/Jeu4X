package fr.jeu4x.app.plateau

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import fr.jeu4x.app.R

/** Police Fredoka (SIL OFL, `docs/environnement/licences/`), fichier variable : 400 et 600 (guide § 10). */
@OptIn(ExperimentalTextApi::class)
val Fredoka = FontFamily(
    Font(R.font.fredoka, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.fredoka, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.fredoka, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.fredoka, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

private fun Typography.enFredoka() = Typography(
    displayLarge = displayLarge.copy(fontFamily = Fredoka), displayMedium = displayMedium.copy(fontFamily = Fredoka),
    displaySmall = displaySmall.copy(fontFamily = Fredoka), headlineLarge = headlineLarge.copy(fontFamily = Fredoka),
    headlineMedium = headlineMedium.copy(fontFamily = Fredoka), headlineSmall = headlineSmall.copy(fontFamily = Fredoka),
    titleLarge = titleLarge.copy(fontFamily = Fredoka), titleMedium = titleMedium.copy(fontFamily = Fredoka),
    titleSmall = titleSmall.copy(fontFamily = Fredoka), bodyLarge = bodyLarge.copy(fontFamily = Fredoka),
    bodyMedium = bodyMedium.copy(fontFamily = Fredoka), bodySmall = bodySmall.copy(fontFamily = Fredoka),
    labelLarge = labelLarge.copy(fontFamily = Fredoka), labelMedium = labelMedium.copy(fontFamily = Fredoka),
    labelSmall = labelSmall.copy(fontFamily = Fredoka),
)

/** Thème du jeu : couleurs du guide de S6 (Jour franc, Nuit) et police Fredoka. */
@Composable
fun ThemeJeu(contenu: @Composable () -> Unit) {
    val nuit = isSystemInDarkTheme()
    val couleurs = if (nuit) darkColorScheme(
        primary = Color(0xFF7CC4FF), onPrimary = Color(0xFF0B1220), surface = Color(0xFF1C212A), onSurface = Color(0xFFEEF1F5),
        background = Color(0xFF0C1018), onBackground = Color(0xFFEEF1F5), outline = Color(0xFF2C3440),
    ) else lightColorScheme(
        primary = Color(0xFF1F5FBF), onPrimary = Color.White, surface = Color.White, onSurface = Color(0xFF1C1E24),
        background = Color(0xFFE2C9A0), onBackground = Color(0xFF1C1E24), outline = Color(0xFFD9D3C4),
    )
    MaterialTheme(colorScheme = couleurs, typography = Typography().enFredoka(), content = contenu)
}

/** Fond d'une avancée acquise dans l'arbre (texte blanc dessus : 4,5:1 au moins, `ContrastesTest`). */
internal const val VERT_ACQUISE: Long = 0x1F7A4D
