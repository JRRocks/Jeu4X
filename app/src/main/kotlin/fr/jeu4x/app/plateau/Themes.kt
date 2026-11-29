package fr.jeu4x.app.plateau

import android.content.res.AssetManager
import androidx.compose.runtime.staticCompositionLocalOf
import org.json.JSONObject

/**
 * Un thème visuel (D-41) : un jeu de sprites jour et nuit dans `assets/themes/<id>/<jour|nuit>/`
 * (192 px, WebP sans perte, format PE-04 de S7, même contrat que `art/README.md`) et un `theme.json`
 * (palette, police, formes de l'interface). Un sprite absent d'un thème est pris dans le thème de
 * secours, pour qu'un thème encore incomplet reste jouable.
 */
data class ThemeVisuel(val id: String, val nom: String)

object Themes {
    /** Thème de secours : là où l'on prend un sprite qui manquerait au thème choisi. */
    const val SECOURS = "voxel"

    /** Ordre de la rubrique « Thème » des Réglages (D-42) ; un thème inconnu vient après. */
    val ORDRE = listOf("voxel", "art-deco", "faience", "jouet-bois", "miniature-doree")

    /** Thème de l'application quand le joueur n'en a pas choisi (D-41 : le Voxel, dès qu'il est livré). */
    const val PAR_DEFAUT = "voxel"

    /** Thèmes présents dans l'APK, lus dans le `theme.json` de chaque dossier de `assets/themes`. */
    fun disponibles(assets: AssetManager): List<ThemeVisuel> =
        // Sur le téléphone, `list` rend les dossiers ; Robolectric rend les chemins complets : on garde le premier segment.
        assets.list("themes").orEmpty().map { it.substringBefore('/') }.distinct()
            .sortedWith(compareBy<String> { ORDRE.indexOf(it).let { i -> if (i < 0) ORDRE.size else i } }.thenBy { it }).mapNotNull { id ->
            runCatching {
                val o = JSONObject(assets.open("themes/$id/theme.json").bufferedReader().use { it.readText() })
                ThemeVisuel(id, o.optString("nom", id))
            }.getOrNull()
        }
}

/** Le thème en cours, fourni par l'écran principal (réglage du joueur). */
val LocalTheme = staticCompositionLocalOf { Themes.SECOURS }
