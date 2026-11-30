package fr.jeu4x.app.plateau

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Aucun nom d'unité ne se coupe au milieu d'un mot (défaut « Porte-pav / ois », D-48), dans les
 * cinq thèmes : sur la carte de recrutement de la ville (80 dp utiles) et dans le combat (150 dp).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class NomsUnitesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `aucun nom d'unite ne se coupe au milieu d'un mot`() {
        var theme by mutableStateOf("voxel")
        val fautes = mutableListOf<String>()
        val vus = mutableSetOf<String>()
        compose.setContent {
            val ctx = LocalContext.current
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    val noms = stringArrayResource(R.array.noms_unites)
                    androidx.compose.runtime.key(theme) { Column {
                        for (n in noms) for ((largeur, taille) in listOf(80 to 12, 150 to 15)) {
                            NomEntier(n, taille.sp, Color.Black, Modifier.width(largeur.dp)) { r ->
                                vus += "$theme/$n/$largeur"
                                if (coupeUnMot(n, r)) fautes += "$theme : « $n » coupé sur $largeur dp"
                                if (r.hasVisualOverflow) fautes += "$theme : « $n » déborde sur $largeur dp"
                            }
                        }
                    } }
                }
            }
        }
        for (t in Themes.ORDRE) { theme = t; compose.waitForIdle() }
        assertTrue("noms mesurés : ${vus.size}", vus.size >= Themes.ORDRE.size * 9 * 2)
        assertTrue(fautes.distinct().joinToString("\n"), fautes.isEmpty())
    }
}
