package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.plateau.Preferences
import fr.jeu4x.app.plateau.EcranReglages
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.ThemeJeu
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus du choix du thème (D-41, à faire valider avant tout code) : trois variantes, avant et après.
 * Maquettes de test seulement, rien n'entre dans l'application. Les vignettes viennent des planches
 * de S6 et S6.2 (DB-006 Voxel, DB-007 Art déco, DB-008 Faïence, DA-039 Jouet de bois, DA-034 Miniature dorée).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class ApercuThemesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val themes = listOf("voxel" to "Voxel", "art-deco" to "Art déco", "faience" to "Faïence", "jouet-de-bois" to "Jouet de bois", "miniature-doree" to "Miniature dorée")

    private fun vignette(id: String): ImageBitmap =
        javaClass.getResourceAsStream("/apercu-themes/$id.png")!!.use { BitmapFactory.decodeStream(it).asImageBitmap() }

    @Composable
    private fun Carte(id: String, nom: String, choisi: Boolean, largeur: Int = 150, hauteur: Int = 130) {
        val cs = MaterialTheme.colorScheme
        Column(
            Modifier.width(largeur.dp).background(cs.surface, RoundedCornerShape(16.dp))
                .border(if (choisi) 3.dp else 1.dp, if (choisi) cs.primary else cs.outline, RoundedCornerShape(16.dp)).padding(8.dp),
        ) {
            Box {
                Image(vignette(id), null, Modifier.fillMaxWidth().height(hauteur.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                if (choisi) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(26.dp).background(cs.primary, CircleShape), contentAlignment = Alignment.Center) {
                    Text("✓", color = cs.onPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(nom, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
        }
    }

    /** Variante A : une section « Thème » dans les Réglages, grille de vignettes. */
    @Composable
    private fun VarianteReglages() {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxSize().background(cs.background).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Réglages", fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = {}, colors = ButtonDefaults.outlinedButtonColors(containerColor = cs.surface)) { Text("Accueil") }
            }
            Text("Thème", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            for (ligne in themes.chunked(2)) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for ((id, nom) in ligne) Carte(id, nom, id == "voxel", largeur = 158, hauteur = 110)
            }
            Text("Le thème change l'allure du plateau et de l'interface. Les règles ne changent pas.", fontSize = 13.sp, color = cs.onBackground)
        }
    }

    /** Variante B : sur l'accueil, un bouton « Thème » qui ouvre un défilé en grand. */
    @Composable
    private fun VarianteAccueil() {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxSize().background(cs.background).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(24.dp))
            Text("Jeu4X", fontSize = 40.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Image(vignette("voxel"), null, Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(20.dp)), contentScale = ContentScale.Crop)
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(28.dp)) { Text("Nouvelle partie", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = cs.surface)) { Text("Défi du jour") }
            OutlinedButton(
                onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = cs.surface), border = BorderStroke(2.dp, cs.primary),
            ) { Text("Thème : Voxel  ▸", fontWeight = FontWeight.SemiBold) }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = cs.surface)) { Text("Carnet des parties") }
        }
    }

    /** Variante B, écran ouvert : un thème à la fois en grand, à faire défiler. */
    @Composable
    private fun VarianteAccueilOuvert() {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxSize().background(cs.background).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Choisir le thème", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for ((id, nom) in themes) Carte(id, nom, id == "voxel", largeur = 300, hauteur = 420)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                for ((id, _) in themes) Box(Modifier.padding(4.dp).size(10.dp).background(if (id == "voxel") cs.primary else cs.outline, CircleShape))
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(29.dp)) { Text("Prendre « Voxel »", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
        }
    }

    /** Variante C : le thème se choisit à chaque nouvelle partie, sous le choix du clan. */
    @Composable
    private fun VarianteNouvellePartie() {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxSize().background(cs.background).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Nouvelle partie", fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Text("… nombre de joueurs, niveau, clan …", fontSize = 13.sp, color = cs.onBackground.copy(alpha = 0.7f))
            Text("Thème de la partie", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for ((id, nom) in themes) Carte(id, nom, id == "voxel", largeur = 120, hauteur = 120)
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(29.dp)) { Text("Commencer", fontSize = 20.sp, fontWeight = FontWeight.SemiBold) }
        }
    }

    private fun capturer(nom: String) {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/captures/apercu-themes").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun apercus() {
        var ecran by androidx.compose.runtime.mutableStateOf("avant-reglages")
        val vm = PartieViewModel({ 7L }, immediat = true)
        compose.setContent {
            ThemeJeu {
                when (ecran) {
                    "avant-reglages" -> EcranReglages(Preferences(), {}, {})
                    "avant-accueil" -> fr.jeu4x.app.Jeu(vm)
                    "A-reglages" -> VarianteReglages()
                    "B-accueil" -> VarianteAccueil()
                    "B-choix" -> VarianteAccueilOuvert()
                    else -> VarianteNouvellePartie()
                }
            }
        }
        for (e in listOf("avant-reglages", "avant-accueil", "A-reglages", "B-accueil", "B-choix", "C-nouvelle-partie")) {
            ecran = e
            capturer(e)
        }
    }
}
