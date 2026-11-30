package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.R
import fr.jeu4x.app.plateau.BoutonPicto
import fr.jeu4x.app.plateau.EcranMenuPrincipal
import fr.jeu4x.app.plateau.EcranReglages
import fr.jeu4x.app.plateau.EntreeAccueil
import fr.jeu4x.app.plateau.Habillage
import fr.jeu4x.app.plateau.Icone
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.LocalTheme
import fr.jeu4x.app.plateau.Preferences
import fr.jeu4x.app.plateau.ThemeJeu
import fr.jeu4x.app.plateau.forme
import fr.jeu4x.app.plateau.libelle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus de D-47 (mise à jour depuis le jeu), à faire valider avant tout code : où la trouver,
 * et à quoi ressemble la proposition. Maquettes de test seulement, posées sur les vrais écrans.
 * L'icône de mise à jour est provisoire (`icone_importer`), en attendant celle de S6.2 et S6.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class ApercuMajTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val entrees = listOf(
        EntreeAccueil(R.string.accueil_nouvelle, "nouvelle-partie", {}, icone = "icone_nouvelle_partie"),
        EntreeAccueil(R.string.accueil_defi, "defi", {}, icone = "icone_defi"),
        EntreeAccueil(R.string.accueil_carnet_court, "carnet", {}, icone = "icone_carnet", rangee = true),
        EntreeAccueil(R.string.accueil_aide_court, "aide", {}, icone = "icone_aide", rangee = true),
        EntreeAccueil(R.string.accueil_reglages, "reglages", {}, icone = "icone_reglages", rangee = true),
    )

    /** La ligne d'état : icône, nouvelle version, et deux boutons (ou la progression, ou l'explication). */
    @Composable
    private fun Ligne(etat: String) {
        val c = LocalHabillage.current.couleurs(false)
        Column(
            Modifier.fillMaxWidth().background(c.panneau, forme(16.dp)).border(2.dp, c.accent, forme(16.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icone("icone_importer", 32.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        when (etat) { "telechargement" -> "Téléchargement de la version 0.1.66"; "autoriser" -> "Une étape avant d'installer"; else -> "Nouvelle version : 0.1.66" },
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = c.texte,
                    )
                    Text(
                        when (etat) {
                            "telechargement" -> "4,1 Mo sur 24,6 Mo"
                            "autoriser" -> "Android va demander d'autoriser Jeu4X à installer ses mises à jour. Autorisez, puis revenez ici."
                            else -> "24,6 Mo · votre partie et vos réglages sont gardés"
                        },
                        fontSize = 12.sp, color = c.secondaire,
                    )
                }
            }
            when (etat) {
                "telechargement" -> LinearProgressIndicator(progress = { 0.17f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = c.accent, trackColor = c.bouton)
                "autoriser" -> Bouton("Ouvrir l'autorisation", true, Modifier.fillMaxWidth())
                else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Bouton("Plus tard", false, Modifier.weight(1f))
                    Bouton("Mettre à jour", true, Modifier.weight(1.4f))
                }
            }
        }
    }

    @Composable
    private fun Bouton(texte: String, principal: Boolean, modifier: Modifier) {
        val c = LocalHabillage.current.couleurs(false)
        Box(
            modifier.height(48.dp).background(if (principal) c.accent else c.bouton, forme(14.dp)),
            contentAlignment = Alignment.Center,
        ) { Text(libelle(texte), color = if (principal) c.surAccent else c.texte, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }

    /** A : une ligne d'état en haut de l'accueil, à chaque ouverture ; et dans les Réglages. */
    @Composable
    private fun AccueilA(etat: String) {
        Box(Modifier.fillMaxSize()) {
            EcranMenuPrincipal(true, {}, entrees)
            Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp)) { Ligne(etat) }
        }
    }

    /** B : une pastille sur « Réglages » à l'accueil ; la proposition est dans les Réglages. */
    @Composable
    private fun AccueilB() {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize()) {
            EcranMenuPrincipal(true, {}, entrees)
            // Pastille posée sur le coin du bouton Réglages (troisième de la rangée).
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 222.dp).size(22.dp).background(c.attaque, androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                Text("1", color = c.surAttaque, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    @Composable
    private fun ReglagesMaj(etat: String) {
        Box(Modifier.fillMaxSize()) {
            EcranReglages(Preferences(), {}, {})
            Box(Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Application · version 0.1.64 installée", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                    Ligne(etat)
                }
            }
        }
    }

    /** C : une fenêtre à l'ouverture, avec ce qui change ; et une ligne dans le menu en jeu. */
    @Composable
    private fun AccueilC() {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize()) {
            EcranMenuPrincipal(true, {}, entrees)
            Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
                Column(Modifier.padding(24.dp).background(c.panneau, forme(20.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icone("icone_importer", 64.dp)
                    Text("Nouvelle version : 0.1.66", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.texte)
                    Text("Ce qui change :\n· animations du combat\n· mise à jour depuis le jeu", fontSize = 14.sp, color = c.texte)
                    Text("24,6 Mo · votre partie et vos réglages sont gardés", fontSize = 12.sp, color = c.secondaire)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Bouton("Plus tard", false, Modifier.weight(1f))
                        Bouton("Mettre à jour", true, Modifier.weight(1.4f))
                    }
                }
            }
        }
    }

    private fun capturer(nom: String) {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/apercus-maj").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun apercus() {
        var theme by mutableStateOf("voxel")
        var ecran by mutableStateOf("A-accueil")
        compose.setContent {
            val ctx = LocalContext.current
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    when (ecran) {
                        "A-accueil" -> AccueilA("disponible")
                        "A-telechargement" -> AccueilA("telechargement")
                        "A-autoriser" -> AccueilA("autoriser")
                        "B-accueil" -> AccueilB()
                        "B-reglages" -> ReglagesMaj("disponible")
                        else -> AccueilC()
                    }
                }
            }
        }
        for (t in listOf("voxel", "art-deco")) {
            theme = t
            for (e in listOf("A-accueil", "A-telechargement", "A-autoriser", "B-accueil", "B-reglages", "C-fenetre")) {
                ecran = e
                capturer("$t-$e")
            }
        }
    }
}
