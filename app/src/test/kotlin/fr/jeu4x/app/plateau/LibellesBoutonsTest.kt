package fr.jeu4x.app.plateau

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aucun libellé de bouton ne se coupe ni ne déborde (« RALLIER LE », D-53), dans les cinq thèmes,
 * sur un écran de 360 dp : chaque libellé trouvé dans le code, dans chaque sorte de bouton, à la
 * largeur la plus étroite où cette sorte de bouton se trouve.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class LibellesBoutonsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @After fun apres() { SurveillanceNoms.rapport = null }

    private val sources = File("src/main/kotlin").walk().filter { it.extension == "kt" }.associate { it.name to it.readText() }

    /** Les noms des chaînes passées à `appel(` dans le code (la première chaîne de l'appel). */
    private fun libelles(appel: String): Set<String> = sources.values.flatMap { s ->
        Regex("""(?<![A-Za-z])$appel\(""").findAll(s).mapNotNull { m ->
            Regex("""R\.string\.([a-z0-9_]+)""").find(s.substring(m.range.last, minOf(s.length, m.range.last + 260)))?.groupValues?.get(1)
        }.toList()
    }.toSet()

    @Test
    fun `aucun libelle de bouton ne se coupe`() {
        val carres = libelles("BoutonCarre") + "unite_rallier"
        val pictos = libelles("BoutonPicto") + listOf("accueil_carnet_court", "accueil_aide_court", "accueil_reglages")
        val grands = listOf("accueil_continuer", "accueil_nouvelle", "accueil_defi")
        val boutons = libelles("Bouton")
        assertTrue("libellés trouvés : $carres", carres.size >= 15 && pictos.size >= 6 && boutons.isNotEmpty())
        val res = compose.activity.resources
        fun texte(n: String) = res.getString(res.getIdentifier(n, "string", compose.activity.packageName))
        var theme by mutableStateOf("voxel")
        val fautes = mutableSetOf<String>()
        val vus = mutableSetOf<String>()
        SurveillanceNoms.rapport = { t, faute -> vus += "$theme/$t"; if (faute) fautes += "$theme : « $t »" }
        compose.setContent {
            val ctx = LocalContext.current
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    androidx.compose.runtime.key(theme) {
                        Column(Modifier.width(360.dp).verticalScroll(rememberScrollState())) {
                            // Panneau du bas et menu en jeu : quatre boutons carrés, 14 dp de marge.
                            for (l in carres.chunked(4)) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (n in l) BoutonCarre("icone_aide", texte(n), true, Modifier.weight(1f)) {}
                                repeat(4 - l.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                            }
                            // Rangée de l'accueil : trois boutons, 24 dp de marge.
                            for (l in pictos.chunked(3)) Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (n in l) BoutonPicto("icone_aide", texte(n), Modifier.weight(1f).height(72.dp)) {}
                                repeat(3 - l.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                            }
                            for (n in grands) Column(Modifier.padding(horizontal = 24.dp)) { Grand(texte(n), "icone_jouer", n == "accueil_continuer", n) {} }
                            for (n in boutons) Column(Modifier.padding(horizontal = 20.dp)) {
                                Bouton(texte(n), "icone_aide", principal = false) {}
                                Bouton(texte(n), "icone_aide", principal = true) {}
                            }
                        }
                    }
                }
            }
        }
        for (t in Themes.ORDRE) { theme = t; compose.waitForIdle() }
        assertTrue("libellés mesurés : ${vus.size}", vus.size >= Themes.ORDRE.size * (carres.size + pictos.size))
        assertTrue(fautes.joinToString("\n"), fautes.isEmpty())
    }
}
