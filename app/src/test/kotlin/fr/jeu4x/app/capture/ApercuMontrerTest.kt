package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Unite
import fr.jeu4x.app.plateau.CadrageVu
import fr.jeu4x.app.plateau.Icone
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.PartieViewModel
import fr.jeu4x.app.plateau.Reglage
import fr.jeu4x.app.plateau.forme
import fr.jeu4x.app.plateau.libelle
import fr.jeu4x.app.plateau.rememberSprites
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus de D-52 (montrer les unités qui peuvent encore agir), à faire valider avant tout code.
 * Le fond est la vraie partie ; la fenêtre et les marques des variantes sont des maquettes de test.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi", application = android.app.Application::class)
class ApercuMontrerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val codeUnite = listOf("eclaireur", "lancier", "archer", "cavalier", "catapulte", "coureur", "pavois", "astronome", "planeur")

    private fun actives(vm: PartieViewModel): List<Unite> {
        val a = vm.affichage
        return a.etat.unites.filter { u ->
            u.joueur == a.humain && u.peutAgir && a.permises.any { (it.genre == ActionPermise.DEPLACER || it.genre == ActionPermise.ATTAQUER) && it.a == u.case }
        }
    }

    @Composable
    private fun FenetreMaquette(enBas: Boolean = false, voile: Boolean = true, contenu: @Composable ColumnScope.() -> Unit) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().then(if (voile) Modifier.background(Color(0x99000000)) else Modifier), contentAlignment = if (enBas) Alignment.BottomCenter else Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = if (enBas) 120.dp else 24.dp).fillMaxWidth().background(c.panneau, forme(16.dp)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { contenu() }
        }
    }

    @Composable
    private fun Question(n: Int) {
        val c = LocalHabillage.current.couleurs(false)
        Text(if (n == 1) "Une unité peut encore agir. Finir le tour quand même ?" else "$n unités peuvent encore agir. Finir le tour quand même ?", fontSize = 16.sp, textAlign = TextAlign.Center, color = c.texte)
    }

    @Composable
    private fun Boutons() = Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = {}, Modifier.heightIn(min = 48.dp)) { Text(libelle("Retour")) }
        Button(onClick = {}, Modifier.heightIn(min = 48.dp)) { Text(libelle("Finir le tour")) }
    }

    /** A : un bouton « Montrer » en plus. */
    @Composable
    private fun VarianteA(n: Int) = FenetreMaquette {
        val c = LocalHabillage.current.couleurs(false)
        Question(n)
        Button(
            onClick = {}, Modifier.fillMaxWidth().heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.surAccent),
        ) {
            Icone("icone_spectateur", 26.dp); Spacer(Modifier.width(10.dp))
            Text(libelle(if (n == 1) "Montrer l'unité" else "Montrer les unités"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Boutons()
    }

    /** Après A (et B) : l'unité est choisie, la vue est sur elle ; « Suivante » passe à la prochaine. */
    @Composable
    private fun ApresA(i: Int, n: Int) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().padding(top = 196.dp), contentAlignment = Alignment.TopCenter) {
            Row(
                Modifier.background(c.panneau, forme(24.dp)).border(2.dp, c.accent, forme(24.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("$i / $n", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.texte, modifier = Modifier.padding(start = 8.dp))
                Row(Modifier.heightIn(min = 48.dp).background(c.bouton, forme(20.dp)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(libelle("Suivante"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.texte); Spacer(Modifier.width(6.dp)); Icone("icone_coup_suivant", 22.dp)
                }
            }
        }
    }

    /** B : les portraits des unités qui peuvent encore agir ; toucher un portrait y mène. */
    @Composable
    private fun VarianteB(u: List<Unite>, clan: String) = FenetreMaquette {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        Question(u.size)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.then(androidx.compose.ui.Modifier)) {
            for (x in u.take(6)) Column(
                Modifier.width(76.dp).background(c.bouton, forme(14.dp)).border(2.dp, c.accent, forme(14.dp)).padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                s.recadre("unite_${clan}_${codeUnite[x.type.ordinal]}")?.let { Image(it, null, Modifier.size(52.dp)) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${x.pointsRestants}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.texte); Icone("icone_deplacer", 18.dp)
                }
            }
        }
        Text("Touchez une unité pour y aller.", fontSize = 12.sp, color = c.secondaire)
        Boutons()
    }

    /** C : les unités se signalent sur le plateau, la fenêtre descend pour les laisser voir. */
    @Composable
    private fun VarianteC(u: List<Unite>, taille: Int, fenetre: Boolean) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().background(Color(0x33000000)))
        Canvas(Modifier.fillMaxSize()) {
            val r = 30f * CadrageVu.echelle
            for (x in u) {
                val p = CadrageVu.centre(x.case % taille, x.case / taille) ?: continue
                drawCircle(Color.White, r * 1.25f, p, style = Stroke(10f))
                drawCircle(c.accent, r * 1.25f, p, style = Stroke(6f))
                drawCircle(c.accent.copy(alpha = 0.35f), r * 1.6f, p, style = Stroke(4f))
                // Le point d'exclamation au-dessus de l'unité.
                val h = Offset(p.x, p.y - r * 2.4f)
                drawCircle(c.accent, 26f, h); drawCircle(Color.White, 26f, h, style = Stroke(4f))
                drawLine(Color.White, Offset(h.x, h.y - 13f), Offset(h.x, h.y + 4f), 7f)
                drawCircle(Color.White, 4f, Offset(h.x, h.y + 13f))
            }
        }
        if (fenetre) FenetreMaquette(enBas = true, voile = false) {
            Question(u.size)
            Text("Touchez une unité signalée pour la jouer.", fontSize = 12.sp, color = c.secondaire)
            Boutons()
        }
    }

    @Test
    fun apercus() {
        var maquette by mutableStateOf<(@Composable () -> Unit)?>(null)
        val dossierCarnet = kotlin.io.path.createTempDirectory("carnet").toFile()
        val vm = PartieViewModel({ 7L }, immediat = true, carnet = fr.jeu4x.app.plateau.Carnet(dossierCarnet), versionRegles = { 3 })
        compose.setContent {
            Box {
                fr.jeu4x.app.Jeu(vm)
                // Les maquettes prennent le thème du jeu, comme la vraie fenêtre.
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val t = vm.preferences.theme
                val h = androidx.compose.runtime.remember(t) { fr.jeu4x.app.plateau.Habillage.lire(ctx.assets, t) }
                androidx.compose.runtime.CompositionLocalProvider(fr.jeu4x.app.plateau.LocalTheme provides t, LocalHabillage provides h) {
                    fr.jeu4x.app.plateau.ThemeJeu { maquette?.invoke() }
                }
            }
        }
        vm.ouvrirReglage()
        vm.choisirReglage(Reglage(3, Clan.MURAILLIERS))
        vm.commencer()
        compose.waitForIdle()
        // Un tour joué à notre place, puis une unité bougée : il en reste qui peuvent agir.
        vm.jouerAMaPlace()
        compose.waitForIdle()
        for (theme in listOf("art-deco", "voxel")) {
            vm.changerPreferences(vm.preferences.copy(theme = theme))
            vm.annulerFinDuTour()
            maquette = null
            compose.waitForIdle()
            vm.demanderFinDuTour()
            val u = actives(vm)
            val n = vm.affichage.confirmerFin ?: 0
            capturer("$theme-avant")
            vm.annulerFinDuTour()
            maquette = { VarianteA(n) }
            capturer("$theme-A")
            maquette = { VarianteB(u, "mur") }
            capturer("$theme-B")
            val taille = vm.affichage.etat.taille
            maquette = { VarianteC(u, taille, true) }
            capturer("$theme-C")
            // Après : l'unité choisie par le jeu, comme si on l'avait touchée.
            vm.toucherCase(u.first().case)
            maquette = { ApresA(1, u.size) }
            capturer("$theme-A-apres")
            maquette = null
            capturer("$theme-B-apres")
            maquette = { VarianteC(u.drop(1), taille, false) }
            capturer("$theme-C-apres")
            maquette = null
            vm.toucherCase(u.first().case)
            if (vm.affichage.choisie != null) vm.toucherCase(u.first().case)
        }
    }

    private fun capturer(nom: String) {
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/apercus-d52").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
