package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.plateau.Habillage
import fr.jeu4x.app.plateau.Icone
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.LocalTheme
import fr.jeu4x.app.plateau.NomEntier
import fr.jeu4x.app.plateau.ThemeJeu
import fr.jeu4x.app.plateau.forme
import fr.jeu4x.app.plateau.formeHaut
import fr.jeu4x.app.plateau.rememberIcones
import fr.jeu4x.app.plateau.rememberSprites
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus de D-48 (logo de spécialité, fiche des spécialités), à faire valider avant tout code.
 * Maquettes de test seulement ; les écarts viennent de `specialites.json` de S2. Une icône pas
 * encore livrée apparaît en pointillé.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class ApercuSpecialitesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private data class Ecart(val icone: String, val valeur: String)
    private data class Type(val sprite: String, val nom: String, val logo: String, val prix: Int, val vie: Int, val force: Int, val defense: Int, val ecarts: List<Ecart>)

    private val types = listOf(
        Type("eclaireur", "Éclaireur", "logo_scout", 3, 10, 1, 1, listOf(Ecart("deplacement", "+2"), Ecart("vision", "+1"))),
        Type("lancier", "Lancier", "logo_spearman", 4, 10, 3, 3, listOf(Ecart("contre_cavalier", "+2"))),
        Type("pavois", "Porte-pavois", "logo_shield_bearer", 4, 10, 1, 4, listOf(Ecart("garde", "+1"))),
        Type("catapulte", "Catapulte", "logo_catapult", 8, 10, 5, 0, listOf(Ecart("portee", "+2"), Ecart("portee_min", "2"), Ecart("vision", "−1"), Ecart("siege", "+4"))),
    )

    /** L'icône d'écart : `icone_<x>` (S6) ou `ecart_<x>` (S6.2), sinon les icônes déjà là. */
    @Composable
    private fun nomEcart(x: String): String {
        val ic = rememberIcones()
        return listOf("icone_$x", "ecart_$x", when (x) { "deplacement" -> "icone_deplacer"; "vision" -> "icone_lunette"; else -> "icone_$x" })
            .firstOrNull { ic.avecOrigine(it) != null } ?: "icone_$x"
    }

    @Composable
    private fun Ic(nom: String, taille: Dp) {
        if (rememberIcones().avecOrigine(nom) != null) { Icone(nom, taille); return }
        Box(Modifier.size(taille).border(1.5.dp, Color(0xAA888888), forme(4.dp)), contentAlignment = Alignment.Center) {
            Text(nom.substringAfter('_').take(3), fontSize = (taille.value * 0.3f).sp, color = Color(0xFF888888))
        }
    }

    @Composable
    private fun Val(v: String, icone: String, taille: Dp = 20.dp, encre: Color) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(v, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = encre); Ic(icone, taille)
        }
    }

    @Composable
    private fun Fond(theme: String, contenu: @Composable BoxScope.() -> Unit) {
        val c = LocalHabillage.current.couleurs(false)
        val img = remember(theme) { javaClass.getResourceAsStream("/apercu-menus/plateau-$theme.png")?.use { BitmapFactory.decodeStream(it).asImageBitmap() } }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.fondHaut, c.fondBas)))) {
            if (img != null) Image(img, null, Modifier.fillMaxWidth().padding(top = 40.dp), contentScale = ContentScale.FillWidth)
            contenu()
        }
    }

    @Composable
    private fun Panneau(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
        val c = LocalHabillage.current.couleurs(false)
        Column(modifier.fillMaxWidth().background(c.panneau, formeHaut(22.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenu)
    }

    /** Une carte de recrutement : le logo dans le coin (A), et en C les écarts en petit sous le nom. */
    @Composable
    private fun Carte(t: Type, variante: String) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        Box(Modifier.width(100.dp).height(if (variante == "C") 150.dp else 128.dp).background(c.bouton, forme(14.dp))) {
            Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                s["unite_jouet_${t.sprite}"]
                s["unite_mur_${t.sprite}"]?.let { Image(it, null, Modifier.size(44.dp, 55.dp)) }
                NomEntier(t.nom, 12.sp, c.texte)
                if (variante == "C") Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (e in t.ecarts.take(3)) Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(e.valeur, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.texte); Ic(nomEcart(e.icone), 14.dp)
                    }
                }
                Val("${t.prix}", "icone_vivres", 16.dp, c.texte)
            }
            Box(Modifier.align(Alignment.TopStart).padding(4.dp)) { Ic(t.logo, 26.dp) }
        }
    }

    @Composable
    private fun Ville(theme: String, variante: String) = Fond(theme) {
        val c = LocalHabillage.current.couleurs(false)
        Panneau(Modifier.align(Alignment.BottomCenter)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Ic("icone_capitale", 28.dp); Text("Capitale", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = c.texte)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (t in types.take(3)) Carte(t, variante) }
            Text(
                if (variante == "C") "C : les écarts se lisent sur la carte ; toucher le logo ouvre la fiche."
                else "A : le logo dans le coin ; toucher le logo, ou appui long sur la carte, ouvre la fiche.",
                fontSize = 12.sp, color = c.secondaire,
            )
            Spacer(Modifier.height(40.dp))
        }
    }

    @Composable
    private fun Unite(theme: String) = Fond(theme) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        val t = types[3]
        Panneau(Modifier.align(Alignment.BottomCenter)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                s["unite_mur_${t.sprite}"]?.let { Image(it, null, Modifier.size(56.dp, 70.dp)) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Ic(t.logo, 26.dp); Text(t.nom, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = c.texte)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Val("10/10", "icone_vie", encre = c.texte); Val("${t.force}", "icone_force", encre = c.texte); Val("${t.defense}", "icone_defense", encre = c.texte) }
                }
            }
            Text("Toucher le logo ouvre la fiche de la spécialité.", fontSize = 12.sp, color = c.secondaire)
            Spacer(Modifier.height(60.dp))
        }
    }

    /** La fiche : seulement ce qui s'écarte de l'unité classique, une ligne par écart, sans phrase. */
    @Composable
    private fun Fiche(theme: String, t: Type) = Fond(theme) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        Box(Modifier.fillMaxSize().background(Color(0x66000000)))
        Panneau(Modifier.align(Alignment.BottomCenter)) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(40.dp, 4.dp).background(c.secondaire.copy(alpha = 0.5f), forme(2.dp)))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Ic(t.logo, 48.dp)
                s["unite_mur_${t.sprite}"]?.let { Image(it, null, Modifier.size(44.dp, 55.dp)) }
                Text(t.nom, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.texte, modifier = Modifier.weight(1f))
                Ic("icone_fermer", 30.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Val("${t.vie}", "icone_vie", encre = c.texte); Val("${t.force}", "icone_force", encre = c.texte)
                Val("${t.defense}", "icone_defense", encre = c.texte); Val("${t.prix}", "icone_vivres", encre = c.texte)
            }
            for (e in t.ecarts) Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).background(c.bouton, forme(12.dp)).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Ic(nomEcart(e.icone), 34.dp)
                Text(e.valeur, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.texte)
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    private fun capturer(nom: String) {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/apercus-specialites").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun apercus() {
        var theme by mutableStateOf("voxel")
        var ecran by mutableStateOf("ville-A")
        compose.setContent {
            val ctx = LocalContext.current
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    when (ecran) {
                        "ville-A" -> Ville(theme, "A")
                        "ville-C" -> Ville(theme, "C")
                        "unite" -> Unite(theme)
                        "fiche-catapulte" -> Fiche(theme, types[3])
                        else -> Fiche(theme, types[0])
                    }
                }
            }
        }
        for (t in listOf("jouet-bois", "voxel")) {
            theme = t
            for (e in listOf("ville-A", "ville-C", "unite", "fiche-catapulte", "fiche-eclaireur")) { ecran = e; capturer("$t-$e") }
        }
    }
}
