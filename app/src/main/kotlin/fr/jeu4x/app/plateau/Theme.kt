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

private fun Typography.enPolice(f: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f), headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f), bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)

/**
 * Thème du jeu : couleurs et police de l'habillage en cours (D-41 ; par défaut celui de « facettes »,
 * guide de S6 : Jour franc, Nuit, Fredoka).
 */
@Composable
fun ThemeJeu(contenu: @Composable () -> Unit) {
    val nuit = isSystemInDarkTheme()
    val h = LocalHabillage.current
    val c = h.couleurs(nuit)
    val base = if (nuit) darkColorScheme() else lightColorScheme()
    val couleurs = base.copy(
        primary = c.accent, onPrimary = c.surAccent, surface = c.panneau, onSurface = c.texte,
        background = c.fondBas, onBackground = c.texteSurFond, outline = c.panneauSombre,
        surfaceVariant = c.bouton, onSurfaceVariant = c.texte,
        // Puces choisies (vitesse de l'ordinateur…) : la couleur d'accent du thème, pas le mauve de Material.
        secondaryContainer = c.accent, onSecondaryContainer = c.surAccent,
    )
    MaterialTheme(colorScheme = couleurs, typography = Typography().enPolice(h.police ?: Fredoka), content = contenu)
}

/** Fond d'une avancée acquise dans l'arbre (texte blanc dessus : 4,5:1 au moins, `ContrastesTest`). */
internal const val VERT_ACQUISE: Long = 0x1F7A4D
