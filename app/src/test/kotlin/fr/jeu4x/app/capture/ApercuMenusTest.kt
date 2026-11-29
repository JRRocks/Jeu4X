package fr.jeu4x.app.capture

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.jeu4x.app.plateau.Habillage
import fr.jeu4x.app.plateau.Icone
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.LocalTheme
import fr.jeu4x.app.plateau.ThemeJeu
import fr.jeu4x.app.plateau.biseau
import fr.jeu4x.app.plateau.forme
import fr.jeu4x.app.plateau.formeHaut
import fr.jeu4x.app.plateau.libelle
import fr.jeu4x.app.plateau.rememberIcones
import fr.jeu4x.app.plateau.rememberSprites
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Aperçus de D-43 (navigation des menus, menus en jeu, icônes à la place des mots), à faire valider
 * avant tout code. Maquettes de test seulement : rien n'entre dans l'application.
 * Une icône pas encore dessinée par S6 ou S6.2 apparaît en pointillé, avec son nom en abrégé.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class ApercuMenusTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    // ---------- Briques ----------

    /** L'icône du thème, ou un cadre en pointillé tant qu'elle n'est pas dessinée. */
    @Composable
    private fun Ic(nom: String, taille: Dp = 22.dp) {
        if (rememberIcones().avecOrigine(nom) != null) { Icone(nom, taille); return }
        val c = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        Box(
            Modifier.size(taille).padding(1.dp).androidx_dashed(c),
            contentAlignment = Alignment.Center,
        ) {
            Text(nom.removePrefix("icone_").take(3), fontSize = (taille.value * 0.32f).sp, color = c, maxLines = 1)
        }
    }

    private fun Modifier.androidx_dashed(c: Color) = this.drawBehind {
        drawRect(c, style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))))
    }

    /** « +1 [icône] » : un nombre suivi d'une icône. */
    @Composable
    private fun Val(valeur: String, icone: String, taille: Dp = 20.dp, couleur: Color = MaterialTheme.colorScheme.onSurface, gros: Boolean = false) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(valeur, fontSize = if (gros) 20.sp else 15.sp, fontWeight = FontWeight.SemiBold, color = couleur, fontFamily = LocalHabillage.current.policeTitre)
            Ic(icone, taille)
        }
    }

    @Composable
    private fun Bloc(modifier: Modifier = Modifier, fond: Color = MaterialTheme.colorScheme.surface, contenu: @Composable ColumnScope.() -> Unit) {
        val h = LocalHabillage.current
        val c = h.couleurs(false)
        Column(
            modifier.background(fond, forme(16.dp)).biseau(h.biseau, c.panneauClair, c.panneauSombre, contour = forme(16.dp)).padding(12.dp),
            content = contenu,
        )
    }

    /** Bouton principal (accent) ou secondaire, avec une icône devant. */
    @Composable
    private fun Bouton(texte: String, icone: String?, principal: Boolean = false, modifier: Modifier = Modifier, hauteur: Dp = 52.dp, danger: Boolean = false) {
        val h = LocalHabillage.current
        val c = h.couleurs(false)
        val fond = when { danger -> c.attaque; principal -> c.accent; else -> c.bouton }
        val encre = when { danger -> c.surAttaque; principal -> c.surAccent; else -> c.texte }
        Row(
            modifier.height(hauteur).background(fond, forme(14.dp))
                .biseau(h.biseau, if (principal) c.accentClair else c.boutonClair, if (principal) c.accentSombre else c.boutonSombre, contour = forme(14.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
        ) {
            if (icone != null) { Ic(icone, 26.dp); Spacer(Modifier.width(8.dp)) }
            Text(libelle(texte), color = encre, fontSize = if (principal) 19.sp else 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                fontFamily = if (principal) LocalHabillage.current.policeTitre else null)
        }
    }

    /** Bouton carré : icône, et le mot en petit dessous (appui long : le nom entier, TalkBack le lit). */
    @Composable
    private fun BoutonIcone(icone: String, mot: String, modifier: Modifier = Modifier, actif: Boolean = true) {
        val h = LocalHabillage.current
        val c = h.couleurs(false)
        Column(
            modifier.height(64.dp).background(if (actif) c.bouton else c.boutonInactif, forme(14.dp))
                .biseau(h.biseau && actif, c.boutonClair, c.boutonSombre, contour = forme(14.dp)).padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Ic(icone, 30.dp)
            Text(libelle(mot), fontSize = 11.sp, color = if (actif) c.texte else c.texteInactif, maxLines = 1)
        }
    }

    @Composable
    private fun Fond(contenu: @Composable BoxScope.() -> Unit) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.fondHaut, c.fondBas))), content = contenu)
    }

    /** Le plateau en fond, pour les panneaux en jeu (capture d'une vraie partie dans le thème). */
    @Composable
    private fun FondPlateau(theme: String, contenu: @Composable BoxScope.() -> Unit) {
        val img = remember(theme) {
            javaClass.getResourceAsStream("/apercu-menus/plateau-$theme.png")?.use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }
        Box(Modifier.fillMaxSize()) {
            val c = LocalHabillage.current.couleurs(false)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.fondHaut, c.fondBas))))
            if (img != null) Image(img, null, Modifier.fillMaxWidth().padding(top = 70.dp), contentScale = ContentScale.FillWidth)
            contenu()
        }
    }

    @Composable
    private fun Titre(t: String) {
        Text(t, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = LocalHabillage.current.couleurs(false).texteSurFond)
    }

    @Composable
    private fun Tiroir(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
        val c = LocalHabillage.current.couleurs(false)
        Column(
            modifier.fillMaxWidth().background(c.panneau, formeHaut(22.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(40.dp, 4.dp).background(c.secondaire.copy(alpha = 0.5f), forme(2.dp)))
            contenu()
        }
    }

    // ---------- Accueil ----------

    @Composable
    private fun AccueilA() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(24.dp))
            Text("Jeu4X", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = c.texteSurFond, modifier = Modifier.align(Alignment.CenterHorizontally),
                fontFamily = LocalHabillage.current.policeTitre)
            Decor(Modifier.align(Alignment.CenterHorizontally).size(200.dp))
            Spacer(Modifier.weight(1f))
            Bloc(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Ic("clan_mur", 30.dp)
                    Val("12", "icone_tour"); Val("18/63", "icone_points"); Val("26", "icone_vivres")
                }
                Spacer(Modifier.height(8.dp))
                Bouton("Continuer", "icone_jouer", principal = true, modifier = Modifier.fillMaxWidth())
            }
            Bouton("Nouvelle partie", "icone_nouvelle_partie", modifier = Modifier.fillMaxWidth())
            Bouton("Défi du jour", "icone_defi", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonIcone("icone_carnet", "Carnet", Modifier.weight(1f))
                BoutonIcone("icone_aide", "Aide", Modifier.weight(1f))
                BoutonIcone("icone_reglages", "Réglages", Modifier.weight(1f))
            }
        }
    }

    @Composable
    private fun AccueilB() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(16.dp))
                Text("Jeu4X", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = c.texteSurFond, fontFamily = LocalHabillage.current.policeTitre)
                Decor(Modifier.align(Alignment.CenterHorizontally).size(170.dp))
                Spacer(Modifier.weight(1f))
                Bouton("Continuer", "icone_jouer", principal = true, modifier = Modifier.fillMaxWidth())
                Bouton("Nouvelle partie", "icone_nouvelle_partie", modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Bouton("Défi", "icone_defi", modifier = Modifier.weight(1f))
                    Bouton("Regarder", "icone_spectateur", modifier = Modifier.weight(1f))
                }
            }
            // Barre de navigation Material, quatre destinations.
            Row(Modifier.fillMaxWidth().height(80.dp).background(c.panneau), verticalAlignment = Alignment.CenterVertically) {
                for ((ic, mot, choisi) in listOf(Triple("icone_jouer", "Jouer", true), Triple("icone_carnet", "Carnet", false), Triple("icone_aide", "Apprendre", false), Triple("icone_reglages", "Réglages", false))) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(64.dp, 32.dp).background(if (choisi) c.accent.copy(alpha = 0.35f) else Color.Transparent, forme(16.dp)), contentAlignment = Alignment.Center) { Ic(ic, 26.dp) }
                        Text(libelle(mot), fontSize = 12.sp, color = c.texte, fontWeight = if (choisi) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }

    @Composable
    private fun AccueilC(ouvert: Boolean) = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(Modifier.weight(1f))
                BoutonIcone("icone_carnet", "Carnet", Modifier.width(64.dp))
                BoutonIcone("icone_reglages", "Réglages", Modifier.width(64.dp))
            }
            Text("Jeu4X", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = c.texteSurFond, modifier = Modifier.align(Alignment.CenterHorizontally),
                fontFamily = LocalHabillage.current.policeTitre)
            Decor(Modifier.align(Alignment.CenterHorizontally).size(240.dp))
            Spacer(Modifier.weight(1f))
            Bouton("Jouer", "icone_jouer", principal = true, modifier = Modifier.fillMaxWidth(), hauteur = 64.dp)
        }
        if (ouvert) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
            Tiroir(Modifier.align(Alignment.BottomCenter)) {
                Ligne("icone_jouer", "Continuer", "tour 12")
                Ligne("icone_nouvelle_partie", "Partie libre", "carte, clan, adversaires")
                Ligne("icone_defi", "Défi du jour", "même carte pour tous")
                Ligne("icone_aide", "Partie guidée", "apprendre en jouant")
                Ligne("icone_spectateur", "Regarder l'ordinateur", "quatre ordinateurs")
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    @Composable
    private fun Ligne(icone: String, titre: String, detail: String?, droite: @Composable (() -> Unit)? = null, couleur: Color? = null) {
        val c = LocalHabillage.current.couleurs(false)
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).background(c.bouton, forme(12.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Ic(icone, 28.dp)
            Column(Modifier.weight(1f)) {
                Text(titre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = couleur ?: c.texte)
                if (detail != null) Text(detail, fontSize = 12.sp, color = c.secondaire)
            }
            droite?.invoke()
        }
    }

    @Composable
    private fun Decor(modifier: Modifier) {
        val ctx = LocalContext.current
        val img = remember { ctx.assets.open("decor/accueil_jour.webp").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
        Image(img, null, modifier, contentScale = ContentScale.Fit)
    }

    // ---------- Nouvelle partie, Réglages, Carnet ----------

    @Composable
    private fun Choix(textes: List<@Composable () -> Unit>, choisi: Int) {
        val c = LocalHabillage.current.couleurs(false)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            textes.forEachIndexed { i, t ->
                Box(
                    Modifier.heightIn(min = 48.dp).widthIn(min = 56.dp).background(if (i == choisi) c.accent else c.bouton, forme(12.dp))
                        .border(if (i == choisi) 0.dp else 1.dp, c.boutonClair, forme(12.dp)).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides (if (i == choisi) c.surAccent else c.texte)) { t() } }
            }
        }
    }

    @Composable
    private fun TexteC(t: String) = Text(t, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = androidx.compose.material3.LocalContentColor.current)

    @Composable
    private fun NouvellePartie() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Ic("icone_retour", 30.dp); Spacer(Modifier.width(10.dp)); Titre("Nouvelle partie") }
            Bloc(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Ic("icone_joueurs", 28.dp); Choix(listOf({ TexteC("2") }, { TexteC("3") }, { TexteC("4") }), 1)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Ic("icone_telephone", 28.dp); Choix(listOf({ TexteC("1") }, { TexteC("2") }, { TexteC("3") }), 0)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Ic("icone_difficulte", 28.dp)
                    Choix(listOf({ Row { Ic("icone_difficulte", 18.dp) } }, { Row { repeat(2) { Ic("icone_difficulte", 18.dp) } } }, { Row { repeat(3) { Ic("icone_difficulte", 18.dp) } } }), 1)
                }
                Text("Normal", fontSize = 12.sp, color = c.secondaire, modifier = Modifier.padding(start = 38.dp))
            }
            for ((clan, nom, effets, choisi) in listOf(
                Quad("clan_crocs", "Crocs-Rouges", listOf("+2" to "icone_vivres", "par" to "", "1" to "icone_detruit"), false),
                Quad("clan_mur", "Murailliers", listOf("3" to "icone_vivres", "" to "batiment_walls", "+1" to "icone_defense"), true),
                Quad("clan_veil", "Veilleurs d'Astres", listOf("-1" to "icone_vivres", "" to "icone_savoir", "+1" to "icone_lunette"), false),
            )) {
                Bloc(Modifier.fillMaxWidth().then(if (choisi) Modifier.border(3.dp, c.accent, forme(16.dp)) else Modifier)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Ic(clan, 34.dp)
                        Text(nom, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = c.texte, modifier = Modifier.weight(1f))
                        for ((v, ic) in effets) if (ic.isEmpty()) Text(v, fontSize = 13.sp, color = c.secondaire) else Val(v, ic)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Bouton("Commencer", "icone_jouer", principal = true, modifier = Modifier.fillMaxWidth(), hauteur = 60.dp)
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    @Composable
    private fun Reglages() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Ic("icone_retour", 30.dp); Spacer(Modifier.width(10.dp)); Titre("Réglages") }
            Bloc(Modifier.fillMaxWidth()) {
                for ((ic, mot) in listOf("icone_bruitages" to "Bruitages", "icone_musique" to "Musique", "icone_animations" to "Animations")) {
                    Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Ic(ic, 28.dp); Text(mot, fontSize = 16.sp, color = c.texte, modifier = Modifier.weight(1f)); Switch(true, {})
                    }
                }
                Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Ic("icone_vitesse", 28.dp)
                    Choix(listOf({ Ic("icone_vitesse", 18.dp) }, { Row { repeat(2) { Ic("icone_vitesse", 18.dp) } } }, { Row { repeat(3) { Ic("icone_vitesse", 18.dp) } } }), 1)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) { Ic("icone_theme", 26.dp); Text("Thème", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = c.texteSurFond) }
            Text("(grille des cinq vignettes, inchangée)", fontSize = 13.sp, color = c.texteSurFond)
        }
    }

    @Composable
    private fun Carnet() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Ic("icone_retour", 30.dp); Spacer(Modifier.width(10.dp)); Titre("Carnet"); Spacer(Modifier.weight(1f))
                BoutonIcone("icone_exporter", "Exporter", Modifier.width(72.dp)); Spacer(Modifier.width(8.dp)); BoutonIcone("icone_importer", "Importer", Modifier.width(72.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(4.dp)) {
                Val("7", "icone_victoire", couleur = c.texteSurFond); Val("4", "icone_defaite", couleur = c.texteSurFond); Val("1", "icone_nulle", couleur = c.texteSurFond); Val("48", "icone_record", couleur = c.texteSurFond)
            }
            for ((res, tours, clans, defi) in listOf(
                Quad("icone_defaite", "23", listOf("clan_crocs", "clan_mur", "clan_veil"), false),
                Quad("icone_victoire", "19", listOf("clan_mur", "clan_vents"), true),
                Quad("icone_victoire", "27", listOf("clan_veil", "clan_crocs", "clan_mur", "clan_vents"), false),
            )) {
                Bloc(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Ic(res, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Val(tours, "icone_tour"); if (defi) Ic("icone_defi", 20.dp)
                                Row { clans.forEach { Ic(it, 20.dp) } }
                            }
                            Text("29 nov. · 2222-22X6", fontSize = 12.sp, color = c.secondaire)
                        }
                        Ic("icone_revoir", 30.dp)
                    }
                }
            }
        }
    }

    // ---------- En jeu ----------

    @Composable
    private fun BarreHaut() {
        val c = LocalHabillage.current.couleurs(false)
        Row(
            Modifier.fillMaxWidth().padding(12.dp).background(c.panneau, forme(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Ic("clan_mur", 34.dp)
            Val("16", "icone_tour", gros = true)
            Spacer(Modifier.weight(1f))
            Val("26", "icone_vivres", gros = true); Text("+26", fontSize = 12.sp, color = c.secondaire)
            Val("19/63", "icone_points", gros = true)
            Ic("icone_menu", 30.dp)
        }
    }

    @Composable
    private fun PanneauUnite(theme: String) = FondPlateau(theme) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        Column(Modifier.fillMaxSize()) {
            BarreHaut()
            Spacer(Modifier.weight(1f))
            Tiroir {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    s["unite_mur_lancier"]?.let { Image(it, null, Modifier.size(56.dp, 70.dp)) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Lancier", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = c.texte)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Val("10/10", "icone_vie"); Val("3", "icone_force"); Val("3", "icone_defense")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Val("1", "icone_deplacer"); Val("1", "icone_portee"); Val("1", "icone_lunette")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoutonIcone("icone_fortifier", "Fortifier", Modifier.weight(1f))
                    BoutonIcone("icone_renvoyer", "Renvoyer", Modifier.weight(1f))
                    BoutonIcone("icone_evolution", "Évolution", Modifier.weight(1f))
                    BoutonIcone("icone_annuler", "Défaire", Modifier.weight(1f), actif = false)
                }
                Bouton("Fin du tour", "icone_fin_tour", principal = true, modifier = Modifier.fillMaxWidth(), hauteur = 58.dp)
            }
        }
    }

    @Composable
    private fun PanneauVille(theme: String) = FondPlateau(theme) {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize()) {
            BarreHaut()
            Spacer(Modifier.weight(1f))
            Tiroir {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Ic("icone_capitale", 30.dp)
                    Text("Capitale", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = c.texte, modifier = Modifier.weight(1f))
                    Val("3", "icone_niveau"); Val("+12", "icone_revenu"); Val("2/3", "icone_unites")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((img, effet, cout) in listOf(Triple("unite_mur_lancier", "Lancier", "3"), Triple("unite_mur_archer", "Archer", "5"), Triple("icone_agrandir", "+2 rev", "20"))) {
                        val s = rememberSprites(false)
                        Column(
                            Modifier.weight(1f).height(124.dp).background(c.bouton, forme(14.dp)).padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (img.startsWith("unite")) s[img]?.let { Image(it, null, Modifier.size(44.dp, 55.dp)) } else Ic(img, 44.dp)
                            if (effet == "+2 rev") Val("+2", "icone_revenu") else Text(effet, fontSize = 13.sp, color = c.texte)
                            Val(cout, "icone_vivres")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoutonIcone("icone_capitale", "Capitale", Modifier.weight(1f))
                    BoutonIcone("icone_evolution", "Évolution", Modifier.weight(1f))
                    BoutonIcone("icone_annuler", "Défaire", Modifier.weight(1f), actif = false)
                }
                Bouton("Fin du tour", "icone_fin_tour", principal = true, modifier = Modifier.fillMaxWidth(), hauteur = 58.dp)
            }
        }
    }

    @Composable
    private fun Combat(theme: String) = FondPlateau(theme) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        Column(Modifier.fillMaxSize()) {
            BarreHaut()
            Spacer(Modifier.weight(1f))
            Tiroir {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    for ((img, pv, apres, force) in listOf(Quad("unite_mur_lancier", "7", "6", "3"), Quad("unite_crocs_lancier", "9", "4", "3"))) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            s[img]?.let { Image(it, null, Modifier.size(60.dp, 75.dp)) }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Val(pv, "icone_vie"); Ic("icone_fleche", 14.dp); Text(apres, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.texte)
                            }
                            Val(force, if (img.contains("mur")) "icone_force" else "icone_defense")
                        }
                        if (img.contains("mur")) Column(horizontalAlignment = Alignment.CenterHorizontally) { Ic("icone_attaquer", 32.dp); Ic("icone_riposte", 22.dp) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BoutonIcone("icone_fermer", "Renoncer", Modifier.width(90.dp))
                    Bouton("Attaquer", "icone_attaquer", modifier = Modifier.weight(1f), hauteur = 64.dp, danger = true)
                }
            }
        }
    }

    @Composable
    private fun MenuEnJeu(theme: String) = FondPlateau(theme) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        Column(Modifier.fillMaxSize()) {
            BarreHaut()
            Spacer(Modifier.weight(1f))
            Tiroir {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoutonIcone("icone_bruitages", "Bruitages", Modifier.weight(1f))
                    BoutonIcone("icone_musique", "Musique", Modifier.weight(1f))
                    BoutonIcone("icone_vitesse", "Vitesse", Modifier.weight(1f))
                    BoutonIcone("icone_aide", "Aide", Modifier.weight(1f))
                }
                Ligne("icone_annuler", "Recommencer mon tour", "une fois par partie")
                Ligne("icone_recommencer", "Recommencer la partie", "même carte : 2222-22X6", droite = { Ic("icone_copier", 24.dp) })
                Ligne("icone_reglages", "Réglages", null)
                Ligne("icone_accueil", "Accueil", "la partie est gardée")
                Ligne("icone_abandon", "Abandonner", "la partie est perdue")
                Bouton("Reprendre", "icone_jouer", principal = true, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    @Composable
    private fun Fin() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Ic("icone_defaite", 96.dp)
            Text("Défaite", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = c.texteSurFond, fontFamily = LocalHabillage.current.policeTitre)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Ic("clan_crocs", 22.dp); Text("au tour", fontSize = 15.sp, color = c.texteSurFond); Val("23", "icone_tour", couleur = c.texteSurFond)
            }
            Bloc(Modifier.fillMaxWidth()) {
                for ((clan, nom, v, a, p) in listOf(Q5("clan_crocs", "Crocs-Rouges", "3", "12", "64"), Q5("clan_veil", "Veilleurs", "4", "10", "48"), Q5("clan_mur", "Murailliers (vous)", "5", "12", "33"))) {
                    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Ic(clan, 30.dp); Text(nom, fontSize = 15.sp, color = c.texte, modifier = Modifier.weight(1f), maxLines = 1)
                        Val(v, "icone_ville"); Val(a, "icone_savoir"); Val(p, "icone_points")
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Bouton("Rejouer", "icone_recommencer", principal = true, modifier = Modifier.fillMaxWidth(), hauteur = 60.dp)
            Bouton("Nouvelle carte", "icone_nouvelle_partie", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BoutonIcone("icone_revoir", "Revoir", Modifier.weight(1f))
                BoutonIcone("icone_copier", "Code", Modifier.weight(1f))
                BoutonIcone("icone_accueil", "Accueil", Modifier.weight(1f))
            }
        }
    }

    private data class Q5(val a: String, val b: String, val c: String, val d: String, val e: String)

    // ---------- Arbre d'évolution ----------

    private val branches = listOf(
        "icone_fer" to listOf(Av("avancee_arcs", "Arcs", "unite_mur_archer", null, "5", 0), Av("avancee_dressage", "Dressage", "unite_mur_cavalier", null, "7", 1),
            Av("avancee_walls_tech", "Remparts", "batiment_walls", null, "9", 2), Av("avancee_forge", "Forge", null, "+1" to "icone_force", "9", 2), Av("avancee_arena", "Arène", null, "+2" to "icone_vie", "12", 2)),
        "icone_terre" to listOf(Av("avancee_fields", "Champs", "exploitation_field", null, "5", 0), Av("avancee_quarries", "Carrières", "exploitation_quarry", null, "7", 1),
            Av("avancee_markets", "Marchés", "batiment_market", null, "9", 1), Av("avancee_granaries", "Greniers", null, "-2" to "icone_agrandir", "9", 2), Av("avancee_great_orchard", "Verger", null, "+4" to "icone_revenu", "12", 2)),
        "icone_souffle" to listOf(Av("avancee_trails", "Sentiers", null, "1" to "icone_deplacer", "5", 0), Av("avancee_mechanics", "Mécanique", "unite_mur_catapulte", null, "7", 1),
            Av("avancee_cartographers", "Cartographes", null, "+1" to "icone_lunette", "9", 1), Av("avancee_schools", "Écoles", null, "-2" to "icone_savoir", "9", 2), Av("avancee_mist_tower", "Tour des Brumes", null, "" to "icone_carte", "12", 2)),
    )

    /** Une avancée : état 0 acquise, 1 possible, 2 fermée. */
    private data class Av(val icone: String, val nom: String, val ouvre: String?, val effet: Pair<String, String>?, val cout: String, val etat: Int)

    @Composable
    private fun CarteAvancee(a: Av, large: Boolean) {
        val c = LocalHabillage.current.couleurs(false)
        val s = rememberSprites(false)
        val fond = when (a.etat) { 0 -> c.accent.copy(alpha = 0.85f); 1 -> c.bouton; else -> c.boutonInactif }
        val encre = when (a.etat) { 0 -> c.surAccent; 1 -> c.texte; else -> c.texteInactif }
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (large) 64.dp else 86.dp).background(fond, forme(12.dp)).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (large) Ic(a.icone, 40.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = if (large) Alignment.Start else Alignment.CenterHorizontally) {
                if (!large) Ic(a.icone, 30.dp)
                Text(a.nom, fontSize = if (large) 16.sp else 12.sp, fontWeight = FontWeight.SemiBold, color = encre, maxLines = 1, textAlign = TextAlign.Center)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (a.ouvre != null) { Text("+", fontSize = 14.sp, color = encre); if (a.ouvre.startsWith("unite")) s[a.ouvre]?.let { Image(it, null, Modifier.size(20.dp, 25.dp)) } else Ic(a.ouvre, 20.dp) }
                    a.effet?.let { (v, ic) -> Val(v, ic, 18.dp, encre) }
                }
            }
            when (a.etat) {
                0 -> Ic("icone_coche", 22.dp)
                1 -> Val(a.cout, "icone_vivres", 18.dp, encre)
                else -> Ic("icone_verrou", 20.dp)
            }
        }
    }

    @Composable
    private fun ArbreA() = Fond {
        val c = LocalHabillage.current.couleurs(false)
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Ic("icone_evolution", 30.dp); Spacer(Modifier.width(8.dp)); Val("7", "icone_vivres", couleur = c.texteSurFond, gros = true)
                Spacer(Modifier.weight(1f)); BoutonIcone("icone_fermer", "Fermer", Modifier.width(64.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((br, avs) in branches) Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Ic(br, 30.dp)
                    avs.forEach { CarteAvancee(it, large = false) }
                }
            }
        }
    }

    @Composable
    private fun ArbreB(theme: String) = FondPlateau(theme) {
        val c = LocalHabillage.current.couleurs(false)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(90.dp))
            Tiroir(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ic("icone_evolution", 30.dp); Spacer(Modifier.width(8.dp)); Val("7", "icone_vivres", gros = true)
                    Spacer(Modifier.weight(1f)); Ic("icone_fermer", 30.dp)
                }
                // Onglets des trois branches.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    branches.forEachIndexed { i, (br, _) ->
                        Box(Modifier.weight(1f).height(48.dp).background(if (i == 1) c.accent else c.bouton, forme(12.dp)), contentAlignment = Alignment.Center) { Ic(br, 30.dp) }
                    }
                }
                branches[1].second.forEach { CarteAvancee(it, large = true) }
            }
        }
    }

    // ---------- Captures ----------

    private fun capturer(nom: String) {
        compose.waitForIdle()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        val dossier = File("build/apercus-menus").apply { mkdirs() }
        File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun apercus() {
        var theme by mutableStateOf("voxel")
        var ecran by mutableStateOf("accueil-A")
        compose.setContent {
            val ctx = LocalContext.current
            val h = remember(theme) { Habillage.lire(ctx.assets, theme) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHabillage provides h) {
                ThemeJeu {
                    when (ecran) {
                        "accueil-A" -> AccueilA()
                        "accueil-B" -> AccueilB()
                        "accueil-C" -> AccueilC(false)
                        "accueil-C-tiroir" -> AccueilC(true)
                        "nouvelle-partie" -> NouvellePartie()
                        "reglages" -> Reglages()
                        "carnet" -> Carnet()
                        "unite" -> PanneauUnite(theme)
                        "ville" -> PanneauVille(theme)
                        "combat" -> Combat(theme)
                        "menu-en-jeu" -> MenuEnJeu(theme)
                        "fin" -> Fin()
                        "arbre-A" -> ArbreA()
                        else -> ArbreB(theme)
                    }
                }
            }
        }
        for (t in listOf("voxel", "art-deco", "faience", "jouet-bois", "miniature-doree")) {
            theme = t
            for (e in listOf("accueil-A", "accueil-B", "accueil-C", "accueil-C-tiroir", "nouvelle-partie", "reglages", "carnet", "unite", "ville", "combat", "menu-en-jeu", "fin", "arbre-A", "arbre-B")) {
                ecran = e
                capturer("$t-$e")
            }
        }
    }
}
