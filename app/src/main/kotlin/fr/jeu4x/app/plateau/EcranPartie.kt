package fr.jeu4x.app.plateau

import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.IntOffset
import fr.jeu4x.app.moteur.Annonce
import fr.jeu4x.app.moteur.Unite
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.R
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Avancee
import fr.jeu4x.app.moteur.Batiment
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Ecart
import fr.jeu4x.app.moteur.FicheType
import fr.jeu4x.app.moteur.libelleEcart
import fr.jeu4x.app.moteur.Etat
import fr.jeu4x.app.moteur.Exploitation
import fr.jeu4x.app.moteur.Terrain
import fr.jeu4x.app.moteur.TypeUnite
import fr.jeu4x.app.moteur.Visibilite

/**
 * Couleurs provisoires, reprises de l'aperçu C et du guide de S6 quand ça ne coûte rien
 * (montagne en gris froid, colline ocre). Le style définitif revient à la session 6.
 */
private object Teintes {
    // Table sous le plateau (guide de S6, § 2) : papier kraft de jour, encre de nuit.
    val fond = Color(0xFFE2C9A0)
    val fondNuit = Color(0xFF0C1018)
    val barre = Color(0xFF2B2B2B)
    val plaine = Color(0xFFB9D98C)
    val foret = Color(0xFF5F9A55)
    val sapin = Color(0xFF3D6E3A)
    val colline = Color(0xFFD7B878)
    val collineBosse = Color(0xFFB8954F)
    val montagne = Color(0xFFA3A8AE)
    val montagneFlancG = Color(0xFF80868D)
    val montagneFlancD = Color(0xFF6A7077)
    val roche = Color(0xFF767C83)
    val neige = Color(0xFFF2F4F6)
    val eau = Color(0xFF6FA8D6)
    val vague = Color(0xFFE8F3FB)
    val bord = Color(0x22000000)
    val portee = Color(0xEEFFFFFF)
    val cible = Color(0xFFE53935)
    val choix = Color(0xFFFFD34D)
    val inconnue = Color(0xFF2A3A29)
    val souvenir = Color(0x66000000)
    val bleu = Color(0xFF2F6FD0)
    val rouge = Color(0xFFD0482F)
    val violet = Color(0xFF8E4FC0)
    val jaune = Color(0xFFD9A21B)
    val ombre = Color(0x33000000)
    val creme = Color(0xFFF6F3EC)
    val ruine = Color(0xFF8C8172)
    val champ = Color(0xFFE6C55A)
}

/**
 * Chaque joueur porte la couleur de son clan, celle de ses sprites (S6) : rouge, jaune,
 * indigo, turquoise. Les clans sont tous différents dans une partie.
 */
fun couleurClan(clan: Clan) = when (clan) {
    Clan.CROCS_ROUGES -> Color(0xFFE03A2A)
    Clan.MURAILLIERS -> Color(0xFFE8B820)
    Clan.VEILLEURS -> Color(0xFF5A5AF0)
    Clan.VENTS_ERRANTS -> Color(0xFF2FB8D0)
}

/** Encre posée sur la couleur d'un clan (guide de S6, § 2) : blanc, ou brun très foncé sur les clans clairs. */
private fun encreClan(clan: Clan?): Color = when (clan) {
    Clan.MURAILLIERS, Clan.VENTS_ERRANTS -> Color(0xFF2B2118)
    else -> Color.White
}

fun couleurJoueur(etat: Etat, joueur: Int): Color = etat.joueurs.getOrNull(joueur)?.let { couleurClan(it.clan) } ?: Color.White

@Composable
private fun nomJoueur(etat: Etat, joueur: Int): String =
    etat.joueurs.getOrNull(joueur)?.let { stringArrayResource(R.array.noms_clans)[it.clan.ordinal] } ?: ""

/** Codes des sprites de S6 (`art/README.md`). */
private val CODE_CLAN = listOf("crocs", "mur", "veil", "vents")
private val CODE_UNITE = listOf("eclaireur", "lancier", "archer", "cavalier", "catapulte", "coureur", "pavois", "astronome", "planeur")
private val CODE_TERRAIN = listOf("P", "F", "C", "M", "E")
private val CODE_EXPLOITATION = listOf("cueillette", "champ", "carriere")
private val CODE_MONSTRE = listOf("mist_prowler", "tide_howler", "glow_eater")


/** Couleurs des barres et panneaux (guide de S6, § 2, « Interface »), selon le mode du téléphone (D-33). */
private class Interface(val panneau: Color, val texte: Color, val secondaire: Color, val or: Color)

private val INTERFACE_JOUR = Interface(Color(0xFFFFFFFF), Color(0xFF1C1E24), Color(0xFF555B66), Color(0xFF8A5A00))
private val INTERFACE_NUIT = Interface(Color(0xFF1C212A), Color(0xFFEEF1F5), Color(0xFFA9B1BD), Color(0xFFFFE14A))

@Composable
private fun teintesInterface(): Interface {
    val c = LocalHabillage.current.couleurs(isSystemInDarkTheme())
    return Interface(c.panneau, c.texte, c.secondaire, c.vivres)
}

/**
 * Fond sous le plateau, du haut vers le bas. Facettes : table kraft ou encre, assombrie pendant la nuit
 * du jeu (#4A4A5E, #05070D, guide S6 § 7). Autres thèmes : ciel de jour, et ciel de nuit pendant la nuit du jeu.
 */
private fun fondTable(nuitDuJeu: Boolean, nuitTelephone: Boolean, h: Habillage): Pair<Color, Color> = when {
    h.id == "facettes" && nuitDuJeu -> (if (nuitTelephone) Color(0xFF05070D) else Color(0xFF4A4A5E)).let { it to it }
    nuitDuJeu -> h.nuit.fondHaut to h.nuit.fondBas
    else -> h.couleurs(nuitTelephone).let { it.fondHaut to it.fondBas }
}

/** Couleurs du thème en cours, pour la palette du téléphone (D-33, D-41). */
@Composable
private fun couleursTheme() = LocalHabillage.current.couleurs(isSystemInDarkTheme())

/** Forme d'un bloc d'interface : coins arrondis, ou carrés pour un thème sans rayon (Voxel). */
@Composable
internal fun forme(r: androidx.compose.ui.unit.Dp): androidx.compose.ui.graphics.Shape =
    if (LocalHabillage.current.rayon.value <= 0f) androidx.compose.ui.graphics.RectangleShape else RoundedCornerShape(r)

/** Pastilles et emblèmes : ronds, ou carrés pour un thème sans rayon (Voxel). */
@Composable
internal fun rond(): androidx.compose.ui.graphics.Shape =
    if (LocalHabillage.current.rayon.value <= 0f) androidx.compose.ui.graphics.RectangleShape else CircleShape

@Composable
internal fun formeHaut(r: androidx.compose.ui.unit.Dp): androidx.compose.ui.graphics.Shape =
    if (LocalHabillage.current.rayon.value <= 0f) androidx.compose.ui.graphics.RectangleShape else RoundedCornerShape(topStart = r, topEnd = r)

/** Libellé d'un bouton : en majuscules si le thème le veut (Voxel). */
@Composable
internal fun libelle(t: String) = if (LocalHabillage.current.majuscules) t.uppercase(java.util.Locale.FRENCH) else t

/** Biseau d'un bloc (Voxel) : liseré clair en haut et à gauche, sombre en bas et à droite. */
internal fun Modifier.biseau(
    actif: Boolean, clair: Color, sombre: Color, epaisseur: Float = 8f,
    contour: androidx.compose.ui.graphics.Shape = androidx.compose.ui.graphics.RectangleShape,
): Modifier =
    if (!actif) this else this.drawBehind {
        // Le liseré reste dans la forme du bloc : coins carrés (Voxel) ou arrondis (Jouet de bois).
        val chemin = androidx.compose.ui.graphics.Path().apply {
            addOutline(contour.createOutline(size, layoutDirection, this@drawBehind))
        }
        clipPath(chemin) {
            drawRect(clair, size = Size(size.width, epaisseur))
            drawRect(clair, size = Size(epaisseur, size.height))
            drawRect(sombre, topLeft = Offset(0f, size.height - epaisseur), size = Size(size.width, epaisseur))
            drawRect(sombre, topLeft = Offset(size.width - epaisseur, 0f), size = Size(epaisseur, size.height))
        }
    }

@Composable
fun EcranPartie(affichage: Affichage, vm: PartieViewModel) {
    val etat = affichage.etat
    val nuit = isSystemInDarkTheme()
    val densite = LocalDensity.current
    // Disposition « Pouce » (D-27, guide de S6 § 10) : le plateau occupe tout l'écran, l'interface flotte.
    var haut by remember { mutableFloatStateOf(0f) }
    var bas by remember { mutableFloatStateOf(0f) }
    // La hauteur du panneau du bas telle qu'elle est maintenant (il grandit quand une unité est choisie).
    var basVu by remember { mutableFloatStateOf(0f) }
    // La nuit du jeu (D-32, guide S6 § 7) assombrit la table en 0,5 s : #4A4A5E (Jour franc), #05070D (Nuit).
    val (fondHaut, fondBas) = fondTable(etat.nuit, nuit, LocalHabillage.current)
    val tableHaut by androidx.compose.animation.animateColorAsState(fondHaut, animationSpec = tween(500), label = "table-haut")
    val tableBas by androidx.compose.animation.animateColorAsState(fondBas, animationSpec = tween(500), label = "table-bas")
    run {
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(tableHaut, tableBas)))) {
            Plateau(affichage, vm::toucherCase, haut, bas, vm.preferences.animations, vm.preferences, basVu)
            Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).onSizeChanged { haut = it.height.toFloat() }) {
                BarreHaut(affichage, vm)
                Scores(affichage)
            }
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                vm.guideEtape?.let { BulleGuide(it, affichage, vm) }
                PanneauBas(affichage, vm, Modifier.onSizeChanged { basVu = it.height.toFloat(); if (bas == 0f || affichage.choisie == null) bas = it.height.toFloat() })
            }
            BandeauTour(affichage, Modifier.align(Alignment.TopCenter).padding(top = 124.dp))
            AnnonceNuit(affichage, Modifier.align(Alignment.Center))
            if (affichage.arbreOuvert) Arbre(affichage, vm)
            affichage.fiche?.let { (t, clan) -> FicheUnite(t, clan, vm) }
            if (etat.finie) Fin(affichage, vm)
            else if (affichage.passation != null) Passation(affichage, vm)
            else if (affichage.menuOuvert) MenuEnJeu(affichage, vm)
            else affichage.confirmerFin?.let { n ->
                Fenetre(enBas = true) {
                    Text(pluralStringResource(R.plurals.fin_unites_actives, n, n), fontSize = 16.sp, textAlign = TextAlign.Center)
                    // D-54 (choix de l'utilisateur, sur sa capture) : les portraits des unités qui peuvent encore agir,
                    // avec leurs pas ; toucher un portrait ferme la fenêtre, amène la vue sur l'unité et la choisit.
                    PortraitsActifs(affichage, vm)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Chacun sa moitié, et un libellé qui rapetisse plutôt que de passer sur deux lignes.
                        OutlinedButton(onClick = vm::annulerFinDuTour, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            NomEntier(stringResource(R.string.fin_tour_retour), 15.sp, androidx.compose.material3.LocalContentColor.current, lignes = 1)
                        }
                        Button(onClick = vm::finDuTour, modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("finir-tour")) {
                            NomEntier(stringResource(R.string.fin_tour_finir), 15.sp, androidx.compose.material3.LocalContentColor.current, lignes = 1)
                        }
                    }
                }
            }
        }
    }
}

/** Le dernier cadrage dessiné, pour les tests et les aperçus seulement : où tombe une case à l'écran. */
internal object CadrageVu {
    private var p: Perspective? = null
    private var e = 0f
    private var d = Offset.Zero
    fun vu(perspective: Perspective, echelle: Float, decalage: Offset) { p = perspective; e = echelle; d = decalage }
    /** Centre de la case à l'écran, en pixels, ou null avant le premier dessin. */
    fun centre(colonne: Int, rangee: Int): Offset? = p?.centre(colonne, rangee)?.let { (x, y) -> Offset(x * e + d.x, y * e + d.y) }
    val echelle get() = e
    /** La case sous un point de l'écran, en pixels, ou null hors du plateau. */
    fun caseSous(x: Float, y: Float, taille: Int): Int? = p?.caseSous((x - d.x) / e, (y - d.y) / e)?.let { (c, r) -> r * taille + c }
}

/**
 * Revoir une partie du carnet : le plateau sans brouillard, coup par coup ou tour par tour,
 * et l'export de la partie dans un fichier.
 */
@Composable
fun EcranRevue(vm: PartieViewModel) {
    val etat = vm.revueEtat ?: return
    val fiche = vm.revueFiche ?: return
    val ui = teintesInterface()
    val nuit = isSystemInDarkTheme()
    var haut by remember { mutableFloatStateOf(0f) }
    var bas by remember { mutableFloatStateOf(0f) }
    val a = Affichage(etat, numeroPartie = fiche.id.hashCode(), humain = -1)
    val (fondHaut, fondBas) = fondTable(etat.nuit, nuit, LocalHabillage.current)
    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(fondHaut, fondBas)))) {
        Plateau(a, {}, haut, bas)
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).onSizeChanged { haut = it.height.toFloat() }) {
            val forme = forme(20.dp)
            Row(
                Modifier.padding(start = 10.dp, end = 10.dp, top = 12.dp).fillMaxWidth().height(62.dp)
                    .shadow(6.dp, forme).background(ui.panneau, forme).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.revue_titre, etat.tour), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = ui.texte, modifier = Modifier.weight(1f))
                NomPastille(nomJoueur(etat, etat.joueurCourant), couleurJoueur(etat, etat.joueurCourant), ui.texte, 14.sp, FontWeight.Normal)
            }
            Scores(a)
        }
        val forme = formeHaut(24.dp)
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { bas = it.height.toFloat() }
                .shadow(10.dp, forme).background(ui.panneau, forme).windowInsetsPadding(WindowInsets.navigationBars).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.revue_coup, vm.revueIndex, vm.revueNbCoups()), fontSize = 14.sp, color = ui.texte)
            androidx.compose.material3.Slider(
                value = vm.revueIndex.toFloat(),
                onValueChange = { vm.revueAller(it.toInt()) },
                valueRange = 0f..maxOf(1, vm.revueNbCoups()).toFloat(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonCarre("icone_tour_precedent", stringResource(R.string.revue_tour_prec), true, Modifier.weight(1f)) { vm.revueTour(-1) }
                BoutonCarre("icone_coup_precedent", stringResource(R.string.revue_coup_prec), true, Modifier.weight(1f)) { vm.revueCoup(-1) }
                BoutonCarre("icone_coup_suivant", stringResource(R.string.revue_coup_suiv), true, Modifier.weight(1f).testTag("revue-suivant")) { vm.revueCoup(1) }
                BoutonCarre("icone_tour_suivant", stringResource(R.string.revue_tour_suiv), true, Modifier.weight(1f).testTag("revue-tour")) { vm.revueTour(1) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonCarre("icone_retour", stringResource(R.string.revue_retour), true, Modifier.weight(1f).testTag("revue-retour")) { vm.fermerRevue() }
            }
        }
    }
}

/** Bulle de la partie guidée (S2) : une consigne à la fois, au-dessus du panneau du bas. */
@Composable
private fun BulleGuide(n: Int, a: Affichage, vm: PartieViewModel) {
    val ui = teintesInterface()
    val cs = MaterialTheme.colorScheme
    val forme = forme(20.dp)
    Column(
        Modifier.padding(horizontal = 14.dp, vertical = 8.dp).fillMaxWidth().shadow(8.dp, forme)
            .background(ui.panneau, forme).border(2.dp, cs.primary, forme).padding(14.dp).testTag("guide-$n"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            if (n == 18) stringResource(vm.guideTexte(n), a.etat.seuil) else stringResource(vm.guideTexte(n)),
            fontSize = 15.sp, color = ui.texte,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            if (n < 19) TextButton(onClick = vm::guidePasser) { Text(stringResource(R.string.guide_passer)) }
            if (vm.guideParAccuse(n)) Button(onClick = vm::guideCompris, modifier = Modifier.testTag("guide-compris")) {
                Text(stringResource(if (n == 19) R.string.guide_fin_bouton else R.string.guide_compris))
            }
        }
    }
}

/** Annonces de la nuit (guide S6 § 7) : « Le soir tombe » un tour avant, « L'aube se lève » au premier tour de jour. */
@Composable
private fun AnnonceNuit(a: Affichage, modifier: Modifier) {
    val e = a.etat
    // Soir : dernier tour de jour avant la nuit. Aube : premier tour de jour après une nuit.
    val genre = when {
        e.toursAvantChangement == 0 || e.finie -> null
        !e.nuit && e.toursAvantChangement == 1 -> "soir"
        !e.nuit && e.toursAvantChangement == 6 && e.tour > 6 -> "aube"
        else -> null
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(a.numeroPartie, e.tour, genre) {
        if (genre == null || !a.tourHumain) return@LaunchedEffect
        visible = true
        kotlinx.coroutines.delay(2500)
        visible = false
    }
    androidx.compose.animation.AnimatedVisibility(visible = visible && genre != null, modifier = modifier, enter = androidx.compose.animation.fadeIn(), exit = androidx.compose.animation.fadeOut()) {
        val ui = teintesInterface()
        Column(
            Modifier.padding(32.dp).shadow(10.dp, forme(24.dp)).background(ui.panneau, forme(24.dp))
                .clickable { visible = false }.padding(24.dp).testTag("annonce-nuit"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icone(if (genre == "soir") "icone_soir" else "icone_aube", 96.dp)
            Text(stringResource(if (genre == "soir") R.string.nuit_soir_titre else R.string.nuit_aube_titre), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = ui.texte)
            Text(stringResource(if (genre == "soir") R.string.nuit_soir_texte else R.string.nuit_aube_texte), fontSize = 15.sp, color = ui.texte, textAlign = TextAlign.Center)
        }
    }
}

/** Changement de tour : un bandeau « Tour 7 · Votre tour » qui apparaît puis s'efface. */
@Composable
private fun BandeauTour(a: Affichage, modifier: Modifier) {
    val e = a.etat
    var visible by remember { mutableStateOf(false) }
    val texte = if (e.joueurCourant == a.humain) stringResource(R.string.partie_votre_tour) else nomJoueur(e, e.joueurCourant)
    LaunchedEffect(a.numeroPartie, e.tour, e.joueurCourant) {
        if (e.finie) return@LaunchedEffect
        visible = true
        kotlinx.coroutines.delay(1100)
        visible = false
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = visible && !e.finie, modifier = modifier,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.85f),
        exit = androidx.compose.animation.fadeOut(),
    ) {
        val ui = teintesInterface()
        Row(
            Modifier.shadow(8.dp, forme(24.dp)).background(ui.panneau, forme(24.dp)).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.partie_tour, e.tour) + " · ", fontSize = 18.sp, color = ui.secondaire)
            NomPastille(texte, couleurJoueur(e, e.joueurCourant), ui.texte, 18.sp, FontWeight.SemiBold)
        }
    }
}

/** Barre du haut (guide § 10) : emblème du clan, tour, vivres et points, menu. */
@Composable
private fun BarreHaut(a: Affichage, vm: PartieViewModel) {
    val e = a.etat
    val ui = teintesInterface()
    val info = e.joueurs.getOrNull(a.humain)
    val forme = forme(20.dp)
    // Lu par l'essai à l'émulateur et par les lecteurs d'écran : « Tour 2 · Votre tour ».
    val resume = (if (e.nuit) stringResource(R.string.nuit_barre, 3 - e.toursAvantChangement.coerceIn(1, 2)) + " · " else "") +
        stringResource(R.string.partie_tour, e.tour) + " · " +
        if (a.tourHumain) stringResource(R.string.partie_votre_tour) else stringResource(R.string.pouce_tour_de, nomJoueur(e, e.joueurCourant))
    Row(
        Modifier.padding(start = 10.dp, end = 10.dp, top = 12.dp).fillMaxWidth().height(62.dp)
            .shadow(6.dp, forme).background(ui.panneau, forme).absorbeToucher()
            .semantics { contentDescription = resume }.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).background(couleurJoueur(e, e.joueurCourant), rond()),
            contentAlignment = Alignment.Center,
        ) { e.joueurs.getOrNull(e.joueurCourant)?.clan?.let { Icone("clan_" + CODE_CLAN[it.ordinal], 28.dp) } }
        Spacer(Modifier.width(10.dp))
        // La barre ne pousse jamais le bouton Menu hors de l'écran : avec de grands nombres, la nuit ou
        // un texte agrandi, son contenu rapetisse pour tenir (défaut vu sur un téléphone de 360 dp).
        Ajuste(Modifier.weight(1f)) {
            // D-43 : le tour et la nuit en icônes (« 16 » et le sablier, « 1/2 » et la lune).
            ValeurIcone(if (e.tour >= 70) "${e.tour}/${e.limiteTours}" else "${e.tour}", "icone_tour", ui.texte, taille = 22.dp, police = 20.sp)
            if (e.nuit) {
                Spacer(Modifier.width(8.dp))
                ValeurIcone("${3 - e.toursAvantChangement.coerceIn(1, 2)}/2", "icone_soir", ui.texte, taille = 22.dp, police = 14.sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        Ajuste(Modifier.weight(1.6f), droite = true) {
            if (!a.tourHumain && !e.finie && a.passation == null) {
                Text(stringResource(R.string.pouce_tour_de, nomJoueur(e, e.joueurCourant)), fontSize = 13.sp, color = ui.texte, maxLines = 1, softWrap = false, modifier = Modifier.padding(end = 8.dp))
            } else {
                ValeurIcone("${e.vivres}", "icone_vivres", ui.texte, taille = 22.dp, police = 17.sp, apres = "+${e.revenu}", couleurApres = ui.secondaire)
                Spacer(Modifier.width(12.dp))
                ValeurIcone("${info?.score ?: 0}", "icone_points", ui.texte, taille = 22.dp, police = 17.sp, apres = "/${e.seuil}", couleurApres = ui.secondaire)
            }
        }
        Spacer(Modifier.width(4.dp))
        val nomMenu = nomIcone("icone_menu")
        Box(
            Modifier.size(48.dp).clickable(onClickLabel = nomMenu) { vm.ouvrirMenu(true) }.semantics { contentDescription = nomMenu }.testTag("menu"),
            contentAlignment = Alignment.Center,
        ) {
            Icone("icone_menu", 30.dp)
        }
    }
}

@Composable
private fun Valeur(icone: String, valeur: String, detail: String, ui: Interface) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icone(icone, 22.dp)
        Spacer(Modifier.width(3.dp))
        Text(valeur, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = ui.texte, fontFamily = LocalHabillage.current.policeTitre)
        Text(detail, fontSize = 12.sp, color = ui.secondaire, modifier = Modifier.padding(start = 2.dp))
    }
}

/** Sous la barre : les joueurs et leurs points, et l'annonce d'une victoire aux points. */
@Composable
private fun Scores(a: Affichage) {
    val e = a.etat
    val ui = teintesInterface()
    Row(
        Modifier.padding(horizontal = 14.dp, vertical = 6.dp).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        e.joueurs.forEachIndexed { j, info ->
            val nom = nomJoueur(e, j) + if (j == a.humain) " (" + stringResource(R.string.partie_vous) + ")" else ""
            Box(Modifier.background(ui.panneau.copy(alpha = 0.88f), forme(12.dp)).absorbeToucher().padding(horizontal = 8.dp, vertical = 3.dp)) {
                NomPastille(
                    "$nom ${info.score}/${e.seuil}" + if (info.annonce) " !" else "",
                    if (info.elimine) ui.secondaire else couleurJoueur(e, j),
                    if (info.elimine) ui.secondaire else ui.texte,
                    12.sp,
                    if (j == e.joueurCourant) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
    e.joueurs.indexOfFirst { it.annonce }.takeIf { it >= 0 }?.let { j ->
        Box(Modifier.padding(horizontal = 14.dp).background(ui.panneau.copy(alpha = 0.92f), forme(12.dp)).padding(8.dp)) {
            Text(stringResource(R.string.partie_annonce, nomJoueur(e, j)), color = ui.texte, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Nom à la couleur d'un clan : texte à l'encre de l'interface, précédé d'une pastille de la couleur
 * du clan, pour que le texte reste lisible (4,5:1) et que la couleur ne soit pas le seul repère.
 */
@Composable
private fun NomPastille(texte: String, couleur: Color, encre: Color, taille: TextUnit, graisse: FontWeight) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(if (taille.value >= 14f) 12.dp else 10.dp).background(couleur, rond()))
        Spacer(Modifier.width(4.dp))
        Text(texte, color = encre, fontSize = taille, fontWeight = graisse)
    }
}

/** Bouton carré du panneau (guide § 10) : 56 dp, rayon 16, une icône et un mot. */
@Composable
internal fun BoutonCarre(icone: String, mot: String, actif: Boolean, modifier: Modifier = Modifier, toujours: Boolean = false, nombre: Int = 1, surToucher: () -> Unit) {
    val h = LocalHabillage.current
    val c = couleursTheme()
    val fond = if (actif) c.bouton else c.boutonInactif
    val forme = forme(16.dp)
    Column(
        modifier.height(56.dp).background(fond, forme)
            .then(if (h.biseau) Modifier.biseau(true, c.boutonClair, c.boutonSombre, contour = forme) else Modifier.border(1.dp, c.boutonClair, forme))
            .clickable(enabled = actif || toujours, onClick = surToucher)
            .then(if (toujours) Modifier.semantics { stateDescription = if (actif) "activé" else "coupé" } else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val encre = if (actif) c.texte else c.texteInactif
        if (nombre > 1) Row(Modifier.alpha(if (actif) 1f else 0.4f)) { repeat(nombre) { Icone(icone, 22.dp) } }
        else if ('_' in icone) Icone(icone, 26.dp, Modifier.alpha(if (actif) 1f else 0.4f))
        else Text(icone, fontSize = 17.sp, color = encre, lineHeight = 18.sp)
        // Jamais coupé (« RALLIER LE », D-53) : deux lignes, ou plus petit.
        NomEntier(libelle(mot), 13.sp, encre, Modifier.padding(horizontal = 2.dp))
    }
}

/** Personnage d'une unité, à l'échelle de l'interface (sprite 3D de S6). */
@Composable
private fun Personnage(clan: Clan, type: TypeUnite, taille: androidx.compose.ui.unit.Dp) {
    val s = rememberSprites(isSystemInDarkTheme())
    val img = s.recadre("unite_${CODE_CLAN[clan.ordinal]}_${CODE_UNITE[type.ordinal]}")
    if (img != null) androidx.compose.foundation.Image(img, contentDescription = null, modifier = Modifier.size(taille), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
    else Box(Modifier.size(taille))
}

@Composable
private fun BarreVie(pv: Int, perte: Int, pvMax: Int, largeur: androidx.compose.ui.unit.Dp) {
    val reste = (pv - perte).coerceAtLeast(0)
    Box(Modifier.width(largeur).height(7.dp).background(Color(0x22000000), forme(4.dp))) {
        Row(Modifier.fillMaxSize()) {
            if (reste > 0) Box(Modifier.weight(reste.toFloat()).fillMaxHeight().background(Color(0xFF2E8B57), forme(4.dp)))
            if (pv - reste > 0) Box(Modifier.weight((pv - reste).toFloat()).fillMaxHeight().background(Color(0xFFF2B8B0)))
            if (pvMax - pv > 0) Spacer(Modifier.weight((pvMax - pv).toFloat()))
        }
    }
}

/** Fiche d'une unité : personnage, nom, caractéristiques et barre de vie. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun CarteUnite(a: Affichage, u: Unite, consigne: String?, vm: PartieViewModel) {
    val e = a.etat
    val ui = teintesInterface()
    val noms = stringArrayResource(R.array.noms_unites)
    // Attaque et défense lues dans le moteur (D-51), comme la fiche.
    val f = FicheType.de(u.type)
    val clan = e.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
    val ouvrirFiche = stringResource(R.string.fiche_ouvrir)
    Row(verticalAlignment = Alignment.CenterVertically) {
        // D-51 : l'appui long sur le portrait ouvre la fiche du type.
        Box(
            Modifier.combinedClickable(onClick = {}, onLongClick = { vm.ouvrirFiche(u.type to clan) }, onLongClickLabel = ouvrirFiche)
                .semantics { contentDescription = noms[u.type.ordinal] }.testTag("portrait"),
        ) { Personnage(clan, u.type, 64.dp) }
        Spacer(Modifier.width(8.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconeNommee(u.type.logo, 24.dp)
                Text(noms[u.type.ordinal], fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = ui.texte)
            }
            // D-43 : vie, attaque, défense et pas en icônes ; le nom de chacune se lit avec TalkBack.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ValeurIcone("${u.pv}/${u.pvMax}", "icone_vie", ui.texte)
                ValeurIcone("${f.attaque}", "icone_force", ui.texte)
                ValeurIcone("${f.defense}", "icone_defense", ui.texte)
                ValeurIcone("${u.pointsRestants}", "icone_deplacer", ui.texte)
                if (!u.peutAgir) IconeNommee("icone_repos", 20.dp)
            }
            Spacer(Modifier.height(3.dp))
            BarreVie(u.pv, 0, u.pvMax, 130.dp)
            if (consigne != null) Text(consigne, fontSize = 12.sp, color = ui.secondaire)
        }
    }
}

/** Panneau du combat (guide § 11) : face-à-face, PV avant et après, Annuler / Attaquer. */
@Composable
private fun PanneauCombat(a: Affichage, moi: Unite, cible: Int, an: Annonce, vm: PartieViewModel) {
    val sonsActuels = LocalSons.current
    val e = a.etat
    val ui = teintesInterface()
    val noms = stringArrayResource(R.array.noms_unites)
    val adverse = e.uniteSur(cible)
    val monstre = e.monstreSur(cible)
    val nomsMonstres = stringArrayResource(R.array.noms_monstres)
    val nuit = isSystemInDarkTheme()
    Text(
        stringResource(R.string.combat_titre, adverse?.let { noms[it.type.ordinal] } ?: monstre?.let { nomsMonstres[it.id] } ?: stringResource(R.string.pouce_ville)),
        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ui.texte, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
    )
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Combattant(e, moi, an.riposte, an.attaquantDetruit, stringResource(R.string.pouce_ton, noms[moi.type.ordinal]), Modifier.weight(1f))
        Icone("icone_attaquer", 28.dp)
        if (adverse != null) Combattant(e, adverse, an.degats, an.cibleDetruite, noms[adverse.type.ordinal], Modifier.weight(1f))
        else if (monstre != null) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            val img = rememberSprites(isSystemInDarkTheme()).recadre("monstre_" + CODE_MONSTRE[monstre.id])
            if (img != null) androidx.compose.foundation.Image(img, contentDescription = null, modifier = Modifier.size(56.dp))
            Text(nomsMonstres[monstre.id], fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = teintesInterface().texte, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvantApres(monstre.pv, (monstre.pv - an.degats).coerceAtLeast(0), "icone_vie", teintesInterface().texte)
                if (an.cibleDetruite) { Spacer(Modifier.width(4.dp)); IconeNommee("icone_detruit", 20.dp) }
            }
            BarreVie(monstre.pv, an.degats, monstre.pvMax, 110.dp)
        }
        else Spacer(Modifier.weight(1f))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        BoutonCarre("icone_fermer", stringResource(R.string.combat_annuler), true, Modifier.weight(1f).testTag("renoncer")) { vm.annulerAttaque() }
        Button(
            onClick = { sonsActuels.jouer("unite_attaque"); vm.confirmerAttaque() },
            modifier = Modifier.weight(2f).height(58.dp).testTag("attaquer"),
            shape = forme(29.dp),
            colors = ButtonDefaults.buttonColors(containerColor = couleursTheme().attaque, contentColor = couleursTheme().surAttaque),
        ) {
            Icone("icone_attaquer", 26.dp)
            Spacer(Modifier.width(8.dp))
            Text(libelle(stringResource(R.string.combat_attaquer)), fontSize = 21.sp, fontWeight = FontWeight.SemiBold, fontFamily = LocalHabillage.current.policeTitre)
        }
    }
}

@Composable
private fun Combattant(e: Etat, u: Unite, perte: Int, detruit: Boolean, nom: String, modifier: Modifier) {
    val ui = teintesInterface()
    val clan = e.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Personnage(clan, u.type, 56.dp)
        NomEntier(nom, 15.sp, ui.texte)
        val apres = (u.pv - perte).coerceAtLeast(0)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvantApres(u.pv, apres, "icone_vie", ui.texte)
            if (detruit) { Spacer(Modifier.width(4.dp)); IconeNommee("icone_detruit", 20.dp) }
        }
        BarreVie(u.pv, perte, u.pvMax, 110.dp)
    }
}

/**
 * Panneau du bas (guide § 10) : poignée, carte de l'unité (ou de la ville, ou de la case),
 * trois boutons carrés, puis « Fin du tour » sur toute la largeur.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PanneauBas(a: Affichage, vm: PartieViewModel, modifier: Modifier) {
    val sonsActuels = LocalSons.current
    val e = a.etat
    val ui = teintesInterface()
    val nuit = isSystemInDarkTheme()
    val forme = formeHaut(24.dp)
    val attaque = a.attaque
    val choisie = a.choisie?.let { e.uniteSur(it) }
    val ville = a.villeChoisie?.let { e.villeSur(it) }
    val nomsClans = stringArrayResource(R.array.noms_clans)
    Column(
        modifier.fillMaxWidth().shadow(10.dp, forme).background(ui.panneau, forme).absorbeToucher()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(5.dp).background(ui.secondaire.copy(alpha = 0.35f), forme(3.dp)))
        if (attaque != null && choisie != null) {
            PanneauCombat(a, choisie, attaque.first, attaque.second, vm)
            return@Column
        }
        Column(Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
            when {
                vm.spectateur -> {
                    val c = vm.compteur
                    Texte(stringResource(R.string.spectateur_titre))
                    Texte(stringResource(R.string.spectateur_compteur, c.parties, Clan.entries.joinToString(" · ") { "${nomsClans[it.ordinal]} ${c.victoires[it] ?: 0}" }, c.nulles))
                }
                !a.tourHumain && !e.finie -> Texte(stringResource(R.string.partie_ia_joue))
                choisie != null -> CarteUnite(
                    a, choisie,
                    when {
                        !choisie.peutAgir -> stringResource(R.string.partie_unite_attend)
                        a.portee.isEmpty() && a.cibles.isEmpty() -> stringResource(R.string.partie_unite_epuisee)
                        // La légende suit la façon de marquer les cases choisie dans les réglages (D-49).
                        else -> stringResource(listOf(R.string.partie_choisir_case, R.string.partie_choisir_case_b, R.string.partie_choisir_case_c)[vm.preferences.anCases.coerceIn(0, 2)])
                    },
                    vm,
                )
                ville != null -> PanneauVille(a, ville.case, vm)
                a.caseChoisie != null -> {
                    val c = a.caseChoisie
                    val ex = when (e.terrains[c]) {
                        Terrain.FORET -> Exploitation.CUEILLETTE
                        Terrain.PLAINE -> Exploitation.CHAMP
                        else -> Exploitation.CARRIERE
                    }
                    val noms = stringArrayResource(R.array.noms_exploitations)
                    Button(onClick = vm::exploiter, modifier = Modifier.heightIn(min = 52.dp).testTag("exploiter")) {
                        Icone(listOf("exploitation_gathering", "exploitation_field", "exploitation_quarry")[ex.ordinal], 30.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(noms[ex.ordinal], fontSize = 16.sp)
                        Spacer(Modifier.width(12.dp))
                        ValeurIcone("${listOf(2, 3, 5)[ex.ordinal]}", "icone_vivres", LocalContentColor.current)
                        Spacer(Modifier.width(10.dp))
                        ValeurIcone("+${listOf(1, 1, 2)[ex.ordinal]}", "icone_revenu", LocalContentColor.current)
                    }
                }
                else -> Texte(stringResource(R.string.partie_choisir_unite))
            }
        }
        if (vm.spectateur) {
            Button(
                onClick = vm::retourAccueil,
                modifier = Modifier.fillMaxWidth().height(58.dp).testTag("spectateur-accueil"),
                shape = forme(29.dp),
            ) { Text(stringResource(R.string.menu_accueil), fontSize = 21.sp, fontWeight = FontWeight.SemiBold) }
            return@Column
        }
        // Trois boutons carrés : l'action de l'unité (ou la ville), l'évolution, annuler.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val rallier = choisie?.let { a.permise(ActionPermise.RALLIER, it.case) }
            val villeSous = choisie?.let { e.villeSur(it.case) }
            val combler = choisie?.let { a.permise(ActionPermise.COMBLER, it.case) }
            when {
                combler != null -> BoutonCarre("icone_combler", stringResource(R.string.unite_combler), true, Modifier.weight(1f).testTag("combler")) { vm.combler() }
                rallier != null -> BoutonCarre(
                    if (villeSous?.joueur == -1) "icone_rallier" else "icone_prendre", stringResource(if (villeSous?.joueur == -1) R.string.unite_rallier else R.string.unite_prendre), true,
                    Modifier.weight(1f).testTag("rallier"),
                ) { vm.rallier() }
                choisie != null && villeSous?.joueur == a.humain -> BoutonCarre("icone_ville", stringResource(R.string.pouce_ville), true, Modifier.weight(1f)) { vm.toucherCase(choisie.case) }
                choisie != null -> BoutonCarre("icone_renvoyer", stringResource(R.string.unite_renvoyer), a.tourHumain && a.permise(ActionPermise.RENVOYER, choisie.case) != null, Modifier.weight(1f)) { vm.renvoyer() }
                else -> BoutonCarre("icone_capitale", stringResource(R.string.pouce_capitale), a.tourHumain, Modifier.weight(1f)) {
                    e.villes.firstOrNull { it.joueur == a.humain && it.capitale }?.let { vm.toucherCase(it.case) }
                }
            }
            BoutonCarre("icone_evolution", stringResource(R.string.partie_evolution), a.tourHumain, Modifier.weight(1f).testTag("evolution")) { vm.ouvrirArbre(true) }
            BoutonCarre("icone_annuler", stringResource(R.string.pouce_annuler), a.peutAnnuler, Modifier.weight(1f).testTag("annuler")) { vm.annuler() }
        }
        Button(
            onClick = { sonsActuels.jouer("fin_tour"); vm.demanderFinDuTour() },
            enabled = a.tourHumain,
            modifier = Modifier.fillMaxWidth().height(58.dp).testTag("bouton-tour")
                .biseau(LocalHabillage.current.biseau && a.tourHumain, couleursTheme().accentClair, couleursTheme().accentSombre, contour = forme(29.dp)),
            shape = forme(29.dp),
            colors = ButtonDefaults.buttonColors(containerColor = couleursTheme().accent, contentColor = couleursTheme().surAccent),
        ) {
            Icone("icone_fin_tour", 26.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                libelle(stringResource(R.string.partie_fin_du_tour)), fontSize = if (LocalHabillage.current.majuscules) 24.sp else 21.sp,
                fontWeight = FontWeight.SemiBold, fontFamily = LocalHabillage.current.policeTitre,
            )
        }
    }
}

/** Icône de S6 de chaque avancée (identifiants de regles-v1 § 12.6), dans l'ordre de [Avancee]. */
private val ICONE_AVANCEE = listOf(
    "arcs", "dressage", "walls_tech", "forge", "arena", "fields", "quarries", "markets", "granaries", "great_orchard",
    "trails", "mechanics", "cartographers", "schools", "mist_tower",
)

@Composable
private fun Texte(t: String) = Text(t, fontSize = 13.sp, color = teintesInterface().texte)

/**
 * Une tuile du panneau de la ville : image, légende (un nom, ou un nombre et une icône, D-43),
 * prix en vivres. `nom` est le texte entier, lu par TalkBack.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun Tuile(
    image: @Composable () -> Unit, nom: String, prix: Int?, etiquette: String, legende: (@Composable () -> Unit)? = null,
    /** D-51 : le logo de spécialité dans le coin, et l'appui long qui ouvre la fiche. */
    logo: String? = null, surAppuiLong: (() -> Unit)? = null,
    /** D-55 : trop chère ce tour : grisée, le prix reste lu, on ne peut pas la toucher pour recruter. */
    grisee: Boolean = false,
    surToucher: () -> Unit,
) {
    val ui = teintesInterface()
    val c = couleursTheme()
    val encre = if (grisee) c.secondaire else ui.texte
    val h = LocalHabillage.current
    val forme = forme(16.dp)
    val ouvrirFiche = stringResource(R.string.fiche_ouvrir)
    Box(
        Modifier.width(92.dp).heightIn(min = 112.dp).fillMaxHeight().background(c.bouton, forme)
            .then(if (h.biseau) Modifier.biseau(true, c.boutonClair, c.boutonSombre, contour = forme) else Modifier.border(1.dp, c.boutonClair, forme))
            .combinedClickable(onClick = { if (!grisee) surToucher() }, onLongClick = surAppuiLong, onLongClickLabel = surAppuiLong?.let { ouvrirFiche })
            .then(if (grisee) Modifier.semantics { stateDescription = "pas assez de vivres" } else Modifier)
            .semantics(mergeDescendants = true) { contentDescription = nom }.testTag(etiquette),
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(Modifier.height(46.dp).alpha(if (grisee) 0.4f else 1f), contentAlignment = Alignment.Center) { image() }
            if (legende != null) legende()
            else NomEntier(nom, 12.sp, encre)
            // Sur une tuile qui ouvre la fiche, l'appui long est à elle : pas de bulle du nom (D-43).
            if (prix != null) ValeurIcone("$prix", "icone_vivres", encre, Modifier.alpha(if (grisee) 0.9f else 1f), taille = 18.dp, police = 14.sp, bulle = surAppuiLong == null)
        }
        if (logo != null) Icone(logo, 24.dp, Modifier.align(Alignment.TopStart).padding(4.dp).alpha(if (grisee) 0.5f else 1f))
    }
}

/** Panneau de la ville (D-38, panneaux soignés) : en-tête, puis produire, grandir et bâtir en tuiles. */
@Composable
private fun PanneauVille(a: Affichage, case: Int, vm: PartieViewModel) {
    val e = a.etat
    val v = e.villeSur(case) ?: return
    val ui = teintesInterface()
    val nomsUnites = stringArrayResource(R.array.noms_unites)
    val nomsBat = stringArrayResource(R.array.noms_batiments)
    val cadeauxA = stringArrayResource(R.array.cadeaux_a)
    val cadeauxB = stringArrayResource(R.array.cadeaux_b)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // D-43 : niveau et revenu en icônes ; le village garde sa consigne en mots.
        when {
            v.joueur == -1 -> {
                Icone("icone_village", 28.dp)
                Text(stringResource(R.string.ville_village), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ui.texte)
            }
            else -> {
                Icone(if (v.capitale) "icone_capitale" else "icone_ville", 30.dp)
                Text(
                    if (v.joueur != a.humain) nomJoueur(e, v.joueur) else stringResource(if (v.capitale) R.string.pouce_capitale else R.string.pouce_ville),
                    fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = ui.texte, modifier = Modifier.weight(1f, fill = false),
                )
                ValeurIcone("${v.niveau}", "icone_niveau", ui.texte)
                if (v.joueur == a.humain) ValeurIcone("+${v.revenu}", "icone_revenu", ui.texte)
            }
        }
    }
    if (v.joueur != a.humain) return
    val clan = e.joueurs.getOrNull(a.humain)?.clan ?: Clan.CROCS_ROUGES
    val produire = a.permises.filter { it.genre == ActionPermise.PRODUIRE && it.a == case }
    val grandir = listOf(false, true).filter { a.permise(ActionPermise.AGRANDIR, case, if (it) 1 else 0) != null }
    val batir = a.permises.filter { it.genre == ActionPermise.BATIR && it.a == case }
    val tropChers = vm.tropChers(case)
    if (produire.isEmpty() && tropChers.isEmpty() && grandir.isEmpty() && batir.isEmpty()) {
        Texte(stringResource(R.string.ville_rien))
        return
    }
    Spacer(Modifier.height(6.dp))
    // Toutes les tuiles à la hauteur de la plus haute : un nom sur deux lignes ne rogne plus le prix.
    Row(Modifier.horizontalScroll(rememberScrollState()).height(androidx.compose.foundation.layout.IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (p in produire) {
            val t = TypeUnite.entries[p.b]
            Tuile(
                { Personnage(clan, t, 46.dp) }, nomsUnites[t.ordinal], FicheType.de(t).cout, "produire-${t.name.lowercase()}",
                logo = t.logo, surAppuiLong = { vm.ouvrirFiche(t to clan) },
            ) { vm.produire(p.b) }
        }
        // D-55 : les unités trop chères ce tour, grisées avec leur prix ; l'appui long ouvre leur fiche.
        for (t in tropChers) Tuile(
            { Personnage(clan, t, 46.dp) }, nomsUnites[t.ordinal], FicheType.de(t).cout, "trop-chere-${t.name.lowercase()}",
            logo = t.logo, surAppuiLong = { vm.ouvrirFiche(t to clan) }, grisee = true,
        ) {}
        for (b in grandir) {
            val n = (v.niveau - 1).coerceIn(0, 3)
            val cadeau = (if (b) cadeauxB else cadeauxA)[n]
            // Le cadeau de croissance en icônes (D-43) : « +1 » et le revenu, un Lancier offert…
            val legende: @Composable () -> Unit = {
                when {
                    !b && n == 1 -> IconeNommee("icone_territoire", 22.dp)
                    !b -> ValeurIcone(listOf("+1", "", "+2", "+2")[n], if (n == 3) "icone_points" else "icone_revenu", ui.texte)
                    n == 1 -> Row(verticalAlignment = Alignment.CenterVertically) { Text("+", color = ui.texte, fontSize = 15.sp, fontWeight = FontWeight.SemiBold); Icone("batiment_walls", 22.dp) }
                    n == 2 -> ValeurIcone("+2", "icone_unites", ui.texte)
                    else -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("+", color = ui.texte, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Personnage(clan, if (n == 0) TypeUnite.LANCIER else TypeUnite.CAVALIER, 24.dp)
                    }
                }
            }
            Tuile({ Icone(if (!b && n == 1) "icone_territoire" else "icone_agrandir", 40.dp) }, cadeau, v.prixCroissance, "grandir-$b", legende) { vm.agrandir(b) }
        }
        for (p in batir) {
            val bat = Batiment.entries[p.b]
            val prix = when (bat) {
                Batiment.REMPARTS -> if (clan == Clan.MURAILLIERS) 3 else 6
                Batiment.MARCHE -> 6
                else -> 15
            }
            val icone = when (bat) {
                Batiment.REMPARTS -> "batiment_walls"; Batiment.MARCHE -> "batiment_market"
                Batiment.ARENE -> "avancee_arena"; Batiment.VERGER -> "avancee_great_orchard"; Batiment.TOUR -> "avancee_mist_tower"
            }
            Tuile({ Icone(icone, 40.dp) }, nomsBat[p.b], prix, "batir-${bat.name.lowercase()}") { vm.batir(p.b) }
        }
    }
}

/**
 * La fiche d'un type d'unité (D-51), en tiroir du bas : logo, portrait et nom ; vie, attaque,
 * défense et prix ; puis seulement ce qui s'écarte de l'unité classique, une ligne par écart,
 * en icônes. Tout vient du moteur ([FicheType]).
 */
@Composable
private fun FicheUnite(t: TypeUnite, clan: Clan, vm: PartieViewModel) {
    val ui = teintesInterface()
    val c = couleursTheme()
    val f = FicheType.de(t)
    val noms = stringArrayResource(R.array.noms_unites)
    val icones = rememberIcones()
    Tiroir({ vm.ouvrirFiche(null) }, Modifier.testTag("fiche")) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconeNommee(t.logo, 48.dp)
            Personnage(clan, t, 52.dp)
            NomEntier(noms[t.ordinal], 20.sp, ui.texte, Modifier.weight(1f), centre = false)
            BoutonFermer({ vm.ouvrirFiche(null) }, "fiche-fermer")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ValeurIcone("${f.vie}", "icone_vie", ui.texte)
            ValeurIcone("${f.attaque}", "icone_force", ui.texte)
            ValeurIcone("${f.defense}", "icone_defense", ui.texte)
            ValeurIcone("${f.cout}", "icone_vivres", ui.texte)
        }
        for ((e, v) in f.ecarts) {
            // Le dessin du thème ; les thèmes de S6 nomment le déplacement `icone_deplacer`.
            val icone = e.icone.takeIf { icones.avecOrigine(it) != null } ?: if (e == Ecart.DEPLACEMENT) "icone_deplacer" else e.icone
            val libelle = libelleEcart(e, v)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).background(c.bouton, forme(12.dp)).padding(horizontal = 12.dp)
                    .testTag("ecart-${e.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // La vision a sa propre étiquette : l'icône de l'œil s'appelle « Spectateur » ailleurs.
                IconeNommee(icone, 34.dp, nom = if (e == Ecart.VISION) stringResource(R.string.ecart_vision) else null)
                if (libelle.isNotEmpty()) Text(libelle, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ui.texte)
            }
        }
    }
}

/**
 * Tiroir du bas (D-44) : tout ce qui s'ouvre sur le plateau suit la même règle. Il se ferme par
 * le bouton Retour du téléphone, par un toucher sur le voile, ou par son bouton « Fermer ».
 */
@Composable
private fun Tiroir(surFermer: () -> Unit, modifier: Modifier = Modifier, hautMin: androidx.compose.ui.unit.Dp = 0.dp, contenu: @Composable ColumnScope.() -> Unit) {
    val ui = teintesInterface()
    Box(Modifier.fillMaxSize().background(Color(0x66000000)).clickable(onClickLabel = nomIcone("icone_fermer"), onClick = surFermer)) {
        val forme = formeHaut(24.dp)
        Column(
            // La poignée ne passe jamais sous la barre d'état d'Android.
            modifier.align(Alignment.BottomCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(top = hautMin).shadow(12.dp, forme).background(ui.panneau, forme)
                .clickable(enabled = false) {}.windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(5.dp).background(ui.secondaire.copy(alpha = 0.35f), forme(3.dp)))
            CompositionLocalProvider(LocalContentColor provides ui.texte) { contenu() }
        }
    }
}

/** Bouton « Fermer » d'un tiroir : la croix, 48 dp, nommée pour TalkBack. */
@Composable
private fun BoutonFermer(surFermer: () -> Unit, etiquette: String = "fermer") {
    val nom = nomIcone("icone_fermer")
    Box(
        Modifier.size(48.dp).clickable(onClickLabel = nom, onClick = surFermer).semantics { contentDescription = nom }.testTag(etiquette),
        contentAlignment = Alignment.Center,
    ) { Icone("icone_fermer", 30.dp) }
}

/** Une ligne de menu : icône, titre, détail ; 52 dp au moins. */
@Composable
private fun LigneMenu(icone: String, titre: String, detail: String? = null, actif: Boolean = true, etiquette: String? = null, droite: (@Composable () -> Unit)? = null, surToucher: () -> Unit) {
    val c = couleursTheme()
    val h = LocalHabillage.current
    val forme = forme(14.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).background(if (actif) c.bouton else c.boutonInactif, forme)
            .then(if (h.biseau && actif) Modifier.biseau(true, c.boutonClair, c.boutonSombre, contour = forme) else Modifier)
            .clickable(enabled = actif, onClick = surToucher).then(if (etiquette != null) Modifier.testTag(etiquette) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icone(icone, 28.dp, Modifier.alpha(if (actif) 1f else 0.4f))
        Column(Modifier.weight(1f)) {
            Text(titre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (actif) c.texte else c.texteInactif)
            if (detail != null) Text(detail, fontSize = 12.sp, color = if (actif) c.secondaire else c.texteInactif)
        }
        droite?.invoke()
    }
}

/** Ce qu'apporte chaque avancée, en icônes (D-43) ; le texte entier reste lu par TalkBack. */
@Composable
private fun EffetAvancee(k: Int, clan: Clan, encre: Color) {
    val plus: @Composable () -> Unit = { Text("+", color = encre, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        when (k) {
            0 -> { plus(); Personnage(clan, TypeUnite.ARCHER, 26.dp) }
            1 -> { plus(); Personnage(clan, TypeUnite.CAVALIER, 26.dp) }
            2 -> { plus(); Icone("batiment_walls", 22.dp) }
            3 -> { ValeurIcone("+1", "icone_force", encre); IconeNommee("icone_contact", 20.dp) }
            4 -> { IconeNommee("icone_merveille", 20.dp); ValeurIcone("+2", "icone_vie", encre) }
            5 -> { plus(); Icone("exploitation_field", 22.dp) }
            6 -> { plus(); Icone("exploitation_quarry", 22.dp) }
            7 -> { plus(); Icone("batiment_market", 22.dp) }
            8 -> ValeurIcone("-2", "icone_agrandir", encre)
            9 -> { IconeNommee("icone_merveille", 20.dp); ValeurIcone("+4", "icone_revenu", encre) }
            10 -> { IconeNommee("icone_foret", 20.dp); ValeurIcone("1", "icone_deplacer", encre) }
            11 -> { plus(); Personnage(clan, TypeUnite.CATAPULTE, 26.dp) }
            12 -> ValeurIcone("+1", "icone_lunette", encre)
            13 -> ValeurIcone("-2", "icone_savoir", encre)
            else -> { IconeNommee("icone_merveille", 20.dp); IconeNommee("icone_carte", 22.dp) }
        }
        // Les avancées qui s'excluent (Remparts et Forge, Marchés et Greniers, Cartographes et Écoles).
        EXCLUT[k]?.let { autre ->
            Spacer(Modifier.width(6.dp))
            IconeNommee("icone_exclut", 18.dp)
            Icone("avancee_" + ICONE_AVANCEE[autre], 18.dp)
        }
    }
}

private val EXCLUT = mapOf(2 to 3, 3 to 2, 7 to 8, 8 to 7, 12 to 13, 13 to 12)

/** Arbre d'évolution (D-44, variante B) : un tiroir haut, un onglet par branche (Fer, Terre, Souffle). */
@Composable
private fun Arbre(a: Affichage, vm: PartieViewModel) {
    val sonsArbre = LocalSons.current
    val e = a.etat
    val noms = stringArrayResource(R.array.noms_avancees)
    val effets = stringArrayResource(R.array.effets_avancees)
    val branches = stringArrayResource(R.array.branches)
    val info = e.joueurs.getOrNull(a.humain)
    val clan = info?.clan ?: Clan.CROCS_ROUGES
    val c = couleursTheme()
    val ui = teintesInterface()
    // Onglet ouvert d'abord : la première branche où une avancée peut se rechercher.
    var onglet by remember(a.numeroPartie) {
        mutableStateOf((0 until 3).firstOrNull { b -> (0 until 5).any { a.permise(ActionPermise.RECHERCHER, b * 5 + it) != null } } ?: 0)
    }
    Tiroir({ vm.ouvrirArbre(false) }, hautMin = 72.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconeNommee("icone_evolution", 30.dp)
            Spacer(Modifier.width(10.dp))
            ValeurIcone("${e.vivres}", "icone_vivres", ui.texte, taille = 22.dp, police = 20.sp)
            Spacer(Modifier.weight(1f))
            BoutonFermer({ vm.ouvrirArbre(false) }, "arbre-fermer")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (b in 0 until 3) {
                val choisi = b == onglet
                Column(
                    Modifier.weight(1f).heightIn(min = 56.dp).background(if (choisi) c.accent else c.bouton, forme(12.dp))
                        .clickable { onglet = b }.semantics { contentDescription = branches[b] }.testTag("branche-$b").padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Icone(listOf("icone_fer", "icone_terre", "icone_souffle")[b], 28.dp)
                    Text(libelle(branches[b]), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (choisi) c.surAccent else c.texte)
                }
            }
        }
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (k in 0 until 5) {
                val av = Avancee.entries[onglet * 5 + k]
                val acquise = info?.possede(av) == true
                val permise = a.permise(ActionPermise.RECHERCHER, av.ordinal) != null
                val ouverte = e.avanceesOuvertes[av.ordinal]
                val fond = when { acquise -> Color(0xFF000000 or VERT_ACQUISE); permise -> c.bouton; else -> c.boutonInactif }
                val encre = when { acquise -> Color.White; permise -> c.texte; else -> c.texteInactif }
                val etat = when {
                    acquise -> stringResource(R.string.arbre_acquise)
                    !ouverte -> stringResource(R.string.arbre_fermee)
                    else -> stringResource(R.string.arbre_prix, e.prixAvancees[av.ordinal])
                }
                val forme = forme(14.dp)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 64.dp).background(fond, forme)
                        .then(if (permise && LocalHabillage.current.biseau) Modifier.biseau(true, c.boutonClair, c.boutonSombre, contour = forme) else Modifier)
                        .clickable(enabled = permise) { sonsArbre.jouer("recherche"); vm.rechercher(av.ordinal) }
                        .semantics(mergeDescendants = true) { contentDescription = "${noms[av.ordinal]} : ${effets[av.ordinal]}. $etat" }
                        .testTag("avancee-${av.ordinal}").padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icone("avancee_" + ICONE_AVANCEE[av.ordinal], 40.dp, Modifier.alpha(if (ouverte || acquise) 1f else 0.5f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(noms[av.ordinal], color = encre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        EffetAvancee(av.ordinal, clan, encre)
                    }
                    when {
                        acquise -> Icone("icone_coche", 26.dp)
                        !ouverte -> Icone("icone_verrou", 24.dp)
                        else -> ValeurIcone("${e.prixAvancees[av.ordinal]}", "icone_vivres", encre, taille = 20.dp, police = 17.sp)
                    }
                }
            }
        }
    }
}

/** Fin de partie (D-44) : un écran plein, classement en icônes, Rejouer et Nouvelle carte au pouce. */
@Composable
private fun Fin(a: Affichage, vm: PartieViewModel) {
    val e = a.etat
    val sons = LocalSons.current
    // Fin de partie (conseil de S5) : la musique se coupe, victoire ou défaite, puis la musique de fin.
    LaunchedEffect(a.numeroPartie) {
        sons.musique(null)
        sons.jouer(if (!vm.spectateur && e.gagnant >= 0 && e.gagnant == a.humain) "victoire" else "defaite")
        kotlinx.coroutines.delay(4000)
        sons.musique("musique_fin")
    }
    val ui = teintesInterface()
    val c = couleursTheme()
    val presse = androidx.compose.ui.platform.LocalClipboardManager.current
    val gagne = !vm.spectateur && !vm.plusieursHumains && e.gagnant >= 0 && e.gagnant == a.humain
    Column(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.fondHaut, c.fondBas)))
            .clickable(enabled = false) {}.windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()).padding(16.dp).testTag("fin"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icone(when { e.gagnant < 0 -> "icone_nulle"; gagne || vm.spectateur || vm.plusieursHumains -> "icone_victoire"; else -> "icone_defaite" }, 96.dp)
        Text(
            when {
                e.gagnant < 0 -> stringResource(R.string.fin_nulle)
                vm.spectateur || vm.plusieursHumains -> stringResource(R.string.fin_clan_gagne, nomJoueur(e, e.gagnant))
                e.gagnant == a.humain -> stringResource(R.string.fin_victoire)
                else -> stringResource(R.string.fin_defaite)
            },
            fontSize = 30.sp, fontWeight = FontWeight.Bold, color = c.texteSurFond, textAlign = TextAlign.Center, fontFamily = LocalHabillage.current.policeTitre,
        )
        Text(
            if (e.gagnant < 0) stringResource(R.string.fin_nulle_detail, e.limiteTours)
            else stringResource(R.string.fin_gagnant, nomJoueur(e, e.gagnant), e.tour),
            fontSize = 15.sp, color = c.texteSurFond, textAlign = TextAlign.Center,
        )
        if (vm.defiEnCours != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icone(if (vm.nouveauRecord) "icone_record" else "icone_defi", 26.dp)
                Text(
                    when {
                        vm.nouveauRecord -> stringResource(R.string.defi_record, e.tour)
                        vm.recordDuJour != null -> stringResource(R.string.defi_meilleur, vm.recordDuJour ?: 0)
                        else -> stringResource(R.string.defi_rate)
                    },
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.texteSurFond,
                )
            }
        }
        if (vm.spectateur) {
            val cpt = vm.compteur
            val noms = stringArrayResource(R.array.noms_clans)
            Text(stringResource(R.string.spectateur_compteur, cpt.parties, Clan.entries.joinToString(" · ") { "${noms[it.ordinal]} ${cpt.victoires[it] ?: 0}" }, cpt.nulles), fontSize = 13.sp, color = c.texteSurFond, textAlign = TextAlign.Center)
        }
        // Classement (guide de S6 § 3) : emblème, villes, avancées, points, en icônes (D-43).
        val tout = remember(a.numeroPartie, e.finie) { vm.etatFinal() } ?: e
        val ordre = tout.joueurs.indices.sortedWith(compareByDescending<Int> { it == tout.gagnant }.thenByDescending { tout.joueurs[it].score })
        Column(
            Modifier.fillMaxWidth().background(ui.panneau, forme(16.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (j in ordre) {
                val info = tout.joueurs[j]
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Box(Modifier.size(36.dp).background(couleurClan(info.clan), rond()), contentAlignment = Alignment.Center) {
                        Icone("clan_" + CODE_CLAN[info.clan.ordinal], 30.dp)
                    }
                    Spacer(Modifier.width(8.dp))
                    // Le nom au-dessus, les valeurs dessous : rien ne se coupe sur un petit écran.
                    Column(Modifier.weight(1f)) {
                        Text(
                            nomJoueur(tout, j) + if (j == a.humain) " (" + stringResource(R.string.partie_vous) + ")" else "",
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ui.texte, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ValeurIcone("${tout.villes.count { it.joueur == j }}", "icone_ville", ui.texte)
                            ValeurIcone("${Integer.bitCount(info.avancees)}", "icone_savoir", ui.texte)
                        }
                    }
                    ValeurIcone("${info.score}", "icone_points", ui.texte, police = 18.sp)
                }
            }
        }
        Text(stringResource(R.string.fin_code, vm.codeCarte), fontSize = 13.sp, color = c.texteSurFond)
        Spacer(Modifier.weight(1f))
        if (vm.spectateur) {
            Bouton(stringResource(R.string.spectateur_suivante), "icone_jouer", principal = true, etiquette = "partie-suivante", surToucher = vm::partieSuivante)
            Bouton(stringResource(R.string.menu_accueil), "icone_accueil", etiquette = "fin-accueil", surToucher = vm::retourAccueil)
            return@Column
        }
        Bouton(stringResource(R.string.fin_rejouer), "icone_recommencer", principal = true, etiquette = "fin-rejouer", surToucher = vm::recommencerPartie)
        if (vm.defiEnCours == null) Bouton(stringResource(R.string.fin_nouvelle_carte), "icone_nouvelle_partie", etiquette = "fin-nouvelle", surToucher = vm::nouvellePartie)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoutonCarre("icone_revoir", stringResource(R.string.fin_revoir), true, Modifier.weight(1f).testTag("fin-revoir")) { vm.revoirDerniere() }
            BoutonCarre("icone_copier", stringResource(R.string.fin_copier), true, Modifier.weight(1f).testTag("fin-copier")) {
                presse.setText(androidx.compose.ui.text.AnnotatedString(vm.codeCarte))
            }
            BoutonCarre("icone_accueil", stringResource(R.string.menu_accueil), true, Modifier.weight(1f).testTag("fin-accueil")) { vm.retourAccueil() }
        }
    }
}

/** Grand bouton d'écran plein : principal (couleur d'accent) ou ordinaire, une icône devant le mot. */
@Composable
internal fun Bouton(texte: String, icone: String, principal: Boolean = false, etiquette: String? = null, surToucher: () -> Unit) {
    val c = couleursTheme()
    val h = LocalHabillage.current
    val forme = forme(if (principal) 29.dp else 16.dp)
    Row(
        Modifier.fillMaxWidth().height(if (principal) 58.dp else 52.dp).background(if (principal) c.accent else c.bouton, forme)
            .then(
                if (h.biseau) Modifier.biseau(true, if (principal) c.accentClair else c.boutonClair, if (principal) c.accentSombre else c.boutonSombre, contour = forme)
                else if (principal) Modifier else Modifier.border(1.dp, c.boutonClair, forme),
            )
            .clickable(onClick = surToucher).then(if (etiquette != null) Modifier.testTag(etiquette) else Modifier).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        Icone(icone, 26.dp)
        Spacer(Modifier.width(8.dp))
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalTextStyle provides androidx.compose.material3.LocalTextStyle.current.let { it.copy(fontFamily = (if (principal) h.policeTitre else null) ?: it.fontFamily) },
        ) { NomEntier(libelle(texte), if (principal) 20.sp else 16.sp, if (principal) c.surAccent else c.texte, Modifier.weight(1f, fill = false)) }
    }
}

/** D-54 : les portraits des unités qui peuvent encore agir, dans la fenêtre de fin du tour. */
@Composable
private fun PortraitsActifs(a: Affichage, vm: PartieViewModel) {
    val c = couleursTheme()
    val e = a.etat
    val noms = stringArrayResource(R.array.noms_unites)
    val clan = e.joueurs.getOrNull(a.humain)?.clan ?: Clan.CROCS_ROUGES
    val unites = a.casesActives().mapNotNull { e.uniteSur(it) }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (u in unites) Column(
            Modifier.width(76.dp).background(c.bouton, forme(14.dp)).border(2.dp, c.accent, forme(14.dp))
                .clickable { vm.montrerUnite(u.case) }
                .semantics(mergeDescendants = true) { contentDescription = noms[u.type.ordinal] }
                .padding(6.dp).testTag("portrait-${u.case}"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Personnage(clan, u.type, 52.dp)
            ValeurIcone("${u.pointsRestants}", "icone_deplacer", c.texte, taille = 18.dp, police = 14.sp, bulle = false)
        }
    }
    Text(stringResource(R.string.fin_toucher_unite), fontSize = 12.sp, color = c.secondaire, textAlign = TextAlign.Center)
}

/** Fenêtre au milieu de l'écran, sur un voile sombre. */
@Composable
private fun Fenetre(
    /** D-54 : en bas, sur un voile léger, pour laisser voir les unités signalées sur le plateau. */
    enBas: Boolean = false,
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val ui = teintesInterface()
    Box(
        Modifier.fillMaxSize().background(Color(if (enBas) 0x33000000 else 0x99000000)).clickable(enabled = false) {},
        contentAlignment = if (enBas) Alignment.BottomCenter else Alignment.Center,
    ) {
        Column(
            Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 24.dp, vertical = if (enBas) 120.dp else 24.dp).fillMaxWidth().background(ui.panneau, forme(16.dp)).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompositionLocalProvider(LocalContentColor provides ui.texte) { contenu() }
        }
    }
}

/**
 * Menu en jeu (D-44) : un tiroir du bas. En haut, d'un toucher : bruitages, musique, vitesse, aide ;
 * puis défaire, recommencer, réglages, accueil, abandonner ; « Reprendre » au pouce.
 */
@Composable
private fun MenuEnJeu(a: Affichage, vm: PartieViewModel) {
    var confirmer by remember { mutableStateOf<String?>(null) }
    val p = vm.preferences
    val ui = teintesInterface()
    Tiroir({ vm.ouvrirMenu(false) }) {
        val c = confirmer
        if (c != null) {
            Text(stringResource(if (c == "partie") R.string.menu_confirmer_recommencer else R.string.menu_confirmer_abandon), fontSize = 16.sp, color = ui.texte)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonCarre("icone_retour", stringResource(R.string.menu_non), true, Modifier.weight(1f)) { confirmer = null }
                BoutonCarre(if (c == "partie") "icone_recommencer" else "icone_abandon", stringResource(R.string.menu_oui), true, Modifier.weight(1f).testTag("menu-oui")) {
                    confirmer = null; if (c == "partie") vm.recommencerPartie() else vm.abandonner()
                }
            }
            return@Tiroir
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BoutonCarre("icone_bruitages", stringResource(R.string.reglages_bruitages_court), p.bruitages, Modifier.weight(1f).testTag("menu-bruitages"), toujours = true) {
                vm.changerPreferences(p.copy(bruitages = !p.bruitages))
            }
            BoutonCarre("icone_musique", stringResource(R.string.reglages_musique), p.musique, Modifier.weight(1f).testTag("menu-musique"), toujours = true) {
                vm.changerPreferences(p.copy(musique = !p.musique))
            }
            BoutonCarre("icone_vitesse", stringResource(R.string.reglages_vitesse_court), true, Modifier.weight(1f).testTag("menu-vitesse"), nombre = p.vitesse + 1) {
                vm.changerPreferences(p.copy(vitesse = (p.vitesse + 1) % 3))
            }
            BoutonCarre("icone_aide", stringResource(R.string.accueil_aide_court), true, Modifier.weight(1f).testTag("menu-aide")) { vm.ouvrirEcran(Ecran.AIDE) }
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Version d'essai seulement, en tête pour rester visible : l'essai à l'émulateur va jusqu'à la nuit et jusqu'à la fin.
            if (fr.jeu4x.app.BuildConfig.PLANTAGE_DE_TEST && !vm.spectateur) {
                // Il fait déjà nuit : la ligne le dit, au lieu de ne rien faire sans un mot.
                LigneMenu("icone_soir", stringResource(R.string.menu_nuit_essai), detail = if (a.etat.nuit) stringResource(R.string.menu_nuit_deja) else null, actif = !a.etat.nuit) { vm.avancerJusquALaNuit() }
                LigneMenu("icone_tour_suivant", stringResource(R.string.menu_finir_essai)) { vm.finirAMaPlace() }
            }
            if (!vm.spectateur) {
                LigneMenu("icone_annuler", stringResource(R.string.menu_annuler), actif = a.peutAnnuler) { vm.annuler() }
                LigneMenu("icone_recommencer", stringResource(R.string.menu_recommencer_tour_court), stringResource(R.string.menu_une_fois), a.peutRecommencer, "menu-recommencer-tour") { vm.recommencerTour() }
                LigneMenu("icone_recommencer", stringResource(R.string.menu_recommencer_partie), stringResource(R.string.fin_code, vm.codeCarte)) { confirmer = "partie" }
            }
            // La mise à jour trouvée, même écartée par « Plus tard » (D-50).
            fr.jeu4x.app.maj.LocalMaj.current?.let { maj -> maj.disponible?.let { p ->
                LigneMenu(fr.jeu4x.app.maj.iconeMaj(), stringResource(R.string.menu_maj, p.versionNom), etiquette = "menu-maj") { vm.ouvrirMenu(false); maj.ouvrirFenetre() }
            } }
            LigneMenu("icone_reglages", stringResource(R.string.accueil_reglages), etiquette = "menu-reglages") { vm.ouvrirEcran(Ecran.REGLAGES) }
            LigneMenu("icone_accueil", stringResource(R.string.menu_accueil), if (vm.spectateur) null else stringResource(R.string.menu_partie_gardee), etiquette = "menu-accueil") { vm.retourAccueil() }
            if (!vm.spectateur) LigneMenu("icone_abandon", stringResource(R.string.menu_abandonner), stringResource(R.string.menu_partie_perdue), etiquette = "menu-abandonner") { confirmer = "abandon" }
        }
        Bouton(stringResource(R.string.menu_reprendre), "icone_jouer", principal = true, etiquette = "menu-reprendre") { vm.ouvrirMenu(false) }
    }
}

/** Plusieurs joueurs sur un téléphone : écran caché qui attend le joueur suivant. */
@Composable
private fun Passation(a: Affichage, vm: PartieViewModel) {
    val j = a.passation ?: return
    Box(Modifier.fillMaxSize().background(teintesInterface().panneau).clickable(enabled = false) {}, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(24.dp)) {
            NomPastille(nomJoueur(a.etat, j), couleurJoueur(a.etat, j), teintesInterface().texte, 22.sp, FontWeight.Bold)
            Text(stringResource(R.string.passation_texte), color = teintesInterface().texte, fontSize = 15.sp)
            Button(onClick = vm::pret, modifier = Modifier.testTag("pret")) { Text(stringResource(R.string.passation_pret)) }
        }
    }
}

@Composable
private fun Plateau(
    affichage: Affichage, surToucherCase: (Int) -> Unit, margeHaut: Float = 0f, margeBas: Float = 0f, animer: Boolean = true,
    preferences: Preferences = Preferences(),
    /** La hauteur actuelle du panneau du bas, en pixels (il grandit quand une unité est choisie). */
    margeBasVue: Float = margeBas,
) {
    val etat = affichage.etat
    // Mode sombre du téléphone : jeu de sprites de Nuit (D-33).
    val nuit = isSystemInDarkTheme()
    val sprites = rememberSprites(nuit)
    val contexteBandes = androidx.compose.ui.platform.LocalContext.current
    val themeBandes = LocalTheme.current
    val bandes = remember(themeBandes) { Bandes(themeBandes, { runCatching { contexteBandes.assets.open(it) }.getOrNull() }) }
    // L'attaque choisie par le joueur : sa bande se décode avant qu'il ne confirme.
    LaunchedEffect(affichage.attaque, affichage.choisie) {
        val u = affichage.choisie?.let { etat.uniteSur(it) } ?: return@LaunchedEffect
        if (affichage.attaque == null) return@LaunchedEffect
        val clanU = etat.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
        bandes.precharger(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal])
    }
    val signalees = affichage.signalees
    val accent = couleursTheme().accent
    val perspective = remember(etat.taille) { Perspective(etat.taille, demiLargeur = 44f) }
    val flouBords = LocalHabillage.current.flouBords
    val casesParLargeur = LocalHabillage.current.casesParLargeur
    // Remis à zéro à chaque nouvelle partie : le cadrage de lancement se refait.
    var echelle by remember(affichage.numeroPartie) { mutableFloatStateOf(0f) } // 0 : pas encore cadré
    var decalage by remember(affichage.numeroPartie) { mutableStateOf(Offset.Zero) }
    var tailleVue by remember { mutableStateOf(IntSize.Zero) }
    val miennes = { etat.unites.filter { it.joueur == affichage.humain }.map { etat.colonne(it.case) to etat.rangee(it.case) } }

    // Lancement d'une partie (D-20) : vue zoomée sur les unités du joueur humain.
    // Zone libre du plateau (guide § 10) : entre la barre du haut et le panneau du bas.
    val libre = { (tailleVue.height - margeHaut - margeBas).coerceAtLeast(tailleVue.height * 0.4f) }
    val pretACadrer = tailleVue.width > 0 && tailleVue.height > 0 && margeHaut > 0f && margeBas > 0f
    LaunchedEffect(affichage.numeroPartie, pretACadrer) {
        if (echelle == 0f && pretACadrer) {
            // Cadrage du thème (Jouet de bois : 4,4 cases sur la largeur), sinon deux fois la vue d'ensemble.
            val (e, dx, dy) = casesParLargeur?.let { n ->
                val e = tailleVue.width / (n * 2 * perspective.demiLargeur)
                val (dx, dy) = perspective.decalagePour(miennes(), tailleVue.width.toFloat(), libre(), e)
                Triple(e, dx, dy)
            } ?: perspective.cadrageSur(miennes(), tailleVue.width.toFloat(), libre())
            echelle = e
            decalage = Offset(dx, dy + margeHaut)
        }
    }

    // Début de son tour (D-21) : la vue glisse en une demi-seconde vers ses unités, au zoom choisi.
    val sonTour = etat.joueurCourant == affichage.humain && !affichage.iaJoue
    LaunchedEffect(affichage.numeroPartie, etat.tour, sonTour) {
        if (!sonTour || echelle == 0f || tailleVue.width == 0) return@LaunchedEffect
        val (cx, cy0) = perspective.decalagePour(miennes(), tailleVue.width.toFloat(), libre(), echelle)
        val cy = cy0 + margeHaut
        val depart = decalage
        animate(0f, 1f, animationSpec = tween(durationMillis = 500)) { t, _ ->
            decalage = Offset(depart.x + (cx - depart.x) * t, depart.y + (cy - depart.y) * t)
        }
    }

    // D-56 (T1) : une unité choisie fait grandir le panneau du bas ; la vue remonte pour que l'unité et
    // ses cases « aller » et cibles restent au-dessus du panneau (sans passer sous la barre du haut).
    val densite = LocalDensity.current.density
    LaunchedEffect(affichage.choisie, margeBasVue) {
        val c = affichage.choisie ?: return@LaunchedEffect
        if (echelle == 0f || tailleVue.height == 0) return@LaunchedEffect
        val ecranY = { k: Int -> perspective.centre(etat.colonne(k), etat.rangee(k)).second * echelle + decalage.y }
        val cases = listOf(c) + affichage.portee + affichage.cibles
        val limite = tailleVue.height - margeBasVue - 24f * densite
        val plusBas = cases.maxOf(ecranY)
        if (plusBas <= limite) return@LaunchedEffect
        val marge = ecranY(c) - (margeHaut + 60f * densite)
        val d = minOf(plusBas - limite, marge.coerceAtLeast(0f))
        if (d <= 1f) return@LaunchedEffect
        val depart = decalage
        animate(0f, 1f, animationSpec = tween(durationMillis = 300)) { t, _ -> decalage = Offset(depart.x, depart.y - d * t) }
    }

    // D-54 : toucher un portrait de la fenêtre de fin du tour amène la vue sur l'unité, en une demi-seconde.
    LaunchedEffect(affichage.centrerSur) {
        val case = affichage.centrerSur?.first ?: return@LaunchedEffect
        if (echelle == 0f || tailleVue.width == 0) return@LaunchedEffect
        val (cx, cy0) = perspective.decalagePour(listOf(etat.colonne(case) to etat.rangee(case)), tailleVue.width.toFloat(), libre(), echelle)
        val cy = cy0 + margeHaut
        val depart = decalage
        animate(0f, 1f, animationSpec = tween(durationMillis = 500)) { t, _ ->
            decalage = Offset(depart.x + (cx - depart.x) * t, depart.y + (cy - depart.y) * t)
        }
    }

    // Animations (VERSION-COMPLETE) : déplacement, attaque et dégâts, capture, croissance, construction.
    val sons = LocalSons.current
    LaunchedEffect(affichage.choisie) { if (affichage.choisie != null) sons.jouer("unite_selection") }
    var precedent by remember(affichage.numeroPartie) { mutableStateOf<Etat?>(null) }
    var evenementsVus by remember { mutableStateOf(Evenements()) }
    val progres = remember { Animatable(1f) }
    // L'option d'Android qui retire les animations (D-49) vaut le réglage « Animations du plateau » coupé.
    val contexteAnim = androidx.compose.ui.platform.LocalContext.current
    val androidAnime = remember {
        runCatching { android.provider.Settings.Global.getFloat(contexteAnim.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }.getOrDefault(1f) > 0f
    }
    val h = LocalHabillage.current
    // D-57 : sans bande rendue (autres thèmes), le geste A du code ; le réglage de combat n'existe plus.
    val style = StyleAnim(0, preferences.anMort, preferences.anCases, h.couleurs(nuit).accent, h.id == "voxel")
    var cheminVu by remember { mutableStateOf<Pair<Int, List<Pair<Int, Int>>>?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(etat) {
        val avant = precedent
        precedent = etat
        if (!animer || !androidAnime || avant == null || avant.joueur != etat.joueur) return@LaunchedEffect
        val ev = evenements(avant, etat)
        if (ev.vide) return@LaunchedEffect
        val chemin = affichage.chemin?.takeIf { it.first in ev.mouvements }
        val duree = dureeAnimation(ev, chemin?.second?.size ?: 0, preferences.vitesse).toInt()
        // Bruitages de S5, aussi pour les coups de l'ordinateur, calés sur l'animation (D-49).
        val genres = ev.effets.map { it.genre }.toSet()
        if (ev.attaques.isNotEmpty()) scope.launch {
            kotlinx.coroutines.delay((duree * 0.25f).toLong()); sons.jouer("unite_attaque")
            kotlinx.coroutines.delay((duree * 0.12f).toLong())
            sons.jouer(if (GenreEffet.DETRUITE in genres) "unite_detruite" else "unite_degats")
        } else if (chemin != null && chemin.second.size > 1) scope.launch {
            // Un bruit de pas à chaque case, au rythme du trajet.
            val total = chemin.second.sumOf { it.second }.coerceAtLeast(1)
            for ((_, cout) in chemin.second) { sons.jouer("unite_deplacement"); kotlinx.coroutines.delay((duree * 0.9f * cout / total).toLong()) }
        } else when {
            GenreEffet.DETRUITE in genres -> sons.jouer("unite_detruite")
            GenreEffet.CAPTURE in genres -> sons.jouer(if (ev.effets.any { f -> f.genre == GenreEffet.CAPTURE && avant.villeSur(f.case)?.joueur == -1 }) "village_pris" else "ville_prise")
            GenreEffet.DEGATS in genres -> sons.jouer("unite_degats")
            GenreEffet.CROISSANCE in genres -> sons.jouer("ville_grandit")
            GenreEffet.CONSTRUCTION in genres -> sons.jouer("construction")
            GenreEffet.RUINE in genres -> sons.jouer("ruine_decouverte")
            ev.mouvements.isNotEmpty() -> sons.jouer("unite_deplacement")
        }
        evenementsVus = ev
        // D-56 : les bandes Blender des attaquants, décodées hors du fil d'affichage (sans effet si absentes).
        for ((att, _) in ev.attaques) etat.uniteSur(att)?.let { u ->
            val clanU = etat.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
            scope.launch { bandes.precharger(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal]) }
        }
        cheminVu = chemin
        progres.snapTo(0f)
        progres.animateTo(1f, tween(durationMillis = duree, easing = androidx.compose.animation.core.LinearEasing))
    }

    Canvas(
        Modifier.fillMaxSize().testTag("plateau")
            .onSizeChanged { tailleVue = it }
            .pointerInput(perspective) {
                detectTransformGestures { centroide, deplacement, zoom, _ ->
                    val nouvelle = (echelle * zoom).coerceIn(0.4f, 4f)
                    // Le point sous les doigts reste sous les doigts.
                    decalage = centroide - (centroide - decalage) * (nouvelle / echelle) + deplacement
                    echelle = nouvelle
                }
            }
            .pointerInput(perspective, etat, affichage.cibles) {
                detectTapGestures { point ->
                    if (echelle == 0f) return@detectTapGestures
                    val p = (point - decalage) / echelle
                    // D-56 : le cœur de la case visée, puis les silhouettes (unités, monstres, villes).
                    caseTouchee(perspective, etat, p.x, p.y, affichage.cibles)?.let(surToucherCase)
                }
            },
    ) {
        if (echelle == 0f) return@Canvas
        CadrageVu.vu(perspective, echelle, decalage)
        val hauteurVue = size.height
        val flouA: (Float) -> Float = flou@{ yPlateau ->
            val f = flouBords ?: return@flou 0f
            val y = (yPlateau * echelle + decalage.y) / hauteurVue
            maxOf(((f.finHaut - y) / f.fondu).coerceIn(0f, 1f), ((y - f.debutBas) / f.fondu).coerceIn(0f, 1f))
        }
        withTransform({
            translate(decalage.x, decalage.y)
            scale(echelle, echelle, Offset.Zero)
        }) {
            dessinerPlateau(perspective, affichage, sprites, evenementsVus, progres.value, flouA, style, cheminVu, bandes)
            // D-54 : un anneau et un « ! » sur chaque unité qui peut encore agir.
            for (case in signalees) signaler(perspective.centre(etat.colonne(case), etat.rangee(case)), accent)
        }
        // Vignette du thème (Miniature dorée) : sur tout l'écran, au-dessus du plateau, sous l'interface.
        sprites["ecran_vignette"]?.let { v ->
            drawImage(v, dstSize = IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.Medium)
        }
    }
}

private fun losange(cx: Float, haut: Float, dl: Float, dh: Float, retrait: Float = 0f) = Path().apply {
    moveTo(cx, haut + retrait)
    lineTo(cx + dl - 2 * retrait, haut + dh)
    lineTo(cx, haut + 2 * dh - retrait)
    lineTo(cx - dl + 2 * retrait, haut + dh)
    close()
}


/** Dessine un sprite de S6, son ancre sur le point (cx, cy), à la largeur d'une case (2 × demi-largeur). */
private fun DrawScope.sprite(s: Sprites, nom: String, cx: Float, cy: Float, dl: Float, alpha: Float = 1f, flou: Float = 0f) {
    val img = s[nom] ?: return
    // Bords flous (Miniature dorée) : la copie « _flou » de la pièce, en fondu avec la pièce nette.
    val floue = if (flou > 0f) s["${nom}_flou"] else null
    val k = 2 * dl / Sprites.LARGEUR
    withTransform({
        translate(cx - Sprites.ANCRE_X * k, cy - Sprites.ANCRE_Y * k)
        scale(k, k, Offset.Zero)
    }) {
        if (floue == null || flou < 1f) drawImage(img, dstSize = IntSize(img.width, img.height), alpha = alpha, filterQuality = FilterQuality.Medium)
        if (floue != null) drawImage(floue, dstSize = IntSize(floue.width, floue.height), alpha = alpha * flou.coerceAtMost(1f), filterQuality = FilterQuality.Medium)
    }
}

/**
 * Plateau en sprites 3D (D-37), de l'arrière vers l'avant, chaque case dans l'ordre de
 * `art/README.md` : terrain (ou nuage), exploitation, remparts du fond, lieu, surcouches,
 * voile « vue autrefois », unité. Les repères de jeu (territoire, pastilles, points de vie)
 * restent dessinés en 2D par-dessus.
 */
/** D-53 : signal d'une unité qui peut encore agir (repère plateau) : anneau, puis « ! » au-dessus. */
private fun DrawScope.signaler(centre: Pair<Float, Float>, accent: Color) {
    val p = Offset(centre.first, centre.second)
    val r = 37f
    drawCircle(Color.White, r, p, style = Stroke(4f))
    drawCircle(accent, r, p, style = Stroke(2.4f))
    drawCircle(accent.copy(alpha = 0.35f), r * 1.28f, p, style = Stroke(1.6f))
    val h = Offset(p.x, p.y - 90f)
    drawCircle(accent, 10f, h)
    drawCircle(Color.White, 10f, h, style = Stroke(1.6f))
    drawLine(Color.White, Offset(h.x, h.y - 5.5f), Offset(h.x, h.y + 1.5f), 2.8f)
    drawCircle(Color.White, 1.6f, Offset(h.x, h.y + 5.2f))
}

private fun DrawScope.dessinerPlateau(
    p: Perspective, a: Affichage, s: Sprites, ev: Evenements = Evenements(), t: Float = 1f,
    flouA: (Float) -> Float = { 0f }, style: StyleAnim = StyleAnim(), chemin: Pair<Int, List<Pair<Int, Int>>>? = null,
    /** D-56 : les bandes Blender du thème (attaques, projectiles), décodées à l'avance. */
    bandes: Bandes? = null,
) {
    // Le moment du coup de chaque attaque jouée par une bande, en part de l'animation (sinon 0,36, D-49).
    val coupDe = HashMap<Int, Float>()
    if (t < 1f && bandes != null) for ((att, _) in ev.attaques) a.etat.uniteSur(att)?.let { u ->
        val clanU = a.etat.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
        val info = bandes.info(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal])
        if (info != null && bandes.bande(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal]) != null)
            coupDe[att] = info.imageDuCoup * (1000f / bandes.imagesParSeconde) / DUREE_COMBAT
    }
    val etat = a.etat
    val dl = p.demiLargeur
    val dh = p.demiHauteur
    for ((x, y) in p.ordreDeDessin()) {
        val case = y * etat.taille + x
        val (sx, sy) = p.sommet(x, y)
        val (cx, cy) = p.centre(x, y)
        val w = flouA(cy)
        val terrain = etat.terrains[case]
        if (terrain == null || etat.visibilite[case] == Visibilite.INCONNUE) {
            sprite(s, "nuage", cx, cy, dl, flou = w)
            if (etat.nuit) { sprite(s, "voile_nuit", cx, cy, dl); sprite(s, "voile_nuit", cx, cy, dl) }
            continue
        }
        val souvenir = etat.visibilite[case] == Visibilite.VUE_AUTREFOIS
        sprite(s, "terrain_" + CODE_TERRAIN[terrain.ordinal], cx, cy, dl, flou = w)
        // Territoire : un voile léger à la couleur du propriétaire, sur le dessus de la case.
        val proprio = etat.territoire[case]
        if (proprio >= 0) drawPath(losange(sx, sy, dl, dh, retrait = 3f), couleurJoueur(etat, proprio).copy(alpha = 0.18f))
        etat.exploitations[case]?.let { sprite(s, CODE_EXPLOITATION[it.ordinal], cx, cy, dl, flou = w) }
        val ville = etat.villeSur(case)
        val clanVille = ville?.joueur?.takeIf { it >= 0 }?.let { etat.joueurs.getOrNull(it)?.clan }
        if (etat.nuit && ville != null) sprite(s, "lueur_ville", cx, cy, dl, flou = w)
        if (ville != null && ville.a(Batiment.REMPARTS)) sprite(s, "remparts_arriere", cx, cy, dl, flou = w)
        when {
            ville != null && clanVille != null -> sprite(s, "ville_${CODE_CLAN[clanVille.ordinal]}_${ville.niveau.coerceIn(1, 5)}", cx, cy, dl)
            ville != null -> sprite(s, "village", cx, cy, dl, flou = w)
            etat.ruines[case] -> sprite(s, "ruine", cx, cy, dl, flou = w)
        }
        if (case in etat.antres) sprite(s, "antre", cx, cy, dl, flou = w)
        if (ville != null) {
            if (ville.a(Batiment.REMPARTS)) sprite(s, "remparts_avant", cx, cy, dl, flou = w)
            if (ville.a(Batiment.MARCHE)) sprite(s, "marche", cx, cy, dl, flou = w)
            // Chaque merveille a son sprite, aux couleurs du clan qui la tient.
            if (clanVille != null) {
                val c = CODE_CLAN[clanVille.ordinal]
                if (ville.a(Batiment.ARENE)) sprite(s, "merveille_arene_$c", cx, cy, dl, flou = w)
                if (ville.a(Batiment.VERGER)) sprite(s, "merveille_verger_$c", cx, cy, dl, flou = w)
                if (ville.a(Batiment.TOUR)) sprite(s, "merveille_tour_$c", cx, cy, dl, flou = w)
            }
            if (ville.capitale && clanVille != null) sprite(s, "capitale_${CODE_CLAN[clanVille.ordinal]}", cx, cy, dl, flou = w)
            if (clanVille != null) badgeNiveau(cx + dl * 0.55f, cy + dh * 0.35f, couleurClan(clanVille), ville.niveau)
        }
        // La nuit du jeu : voile bleu sur chaque case, deux fois hors de vue (à la place du calque).
        if (etat.nuit) {
            sprite(s, "voile_nuit", cx, cy, dl)
            if (souvenir) sprite(s, "voile_nuit", cx, cy, dl)
        } else if (souvenir) sprite(s, "calque", cx, cy, dl)
        if (case == a.villeChoisie || case == a.caseChoisie) drawPath(losange(sx, sy, dl, dh, retrait = 2f), Teintes.choix, style = Stroke(3f))
        // Pastilles (D-31) : blanches pour aller.
        if (case in a.portee) when (style.cases) {
            // D-49 : A pastilles, B cases teintées de l'accent du thème, C zone pâle bordée de blanc.
            0 -> drawCircle(Teintes.portee, radius = 6f, center = Offset(cx, cy))
            1 -> {
                drawPath(losange(sx, sy, dl, dh, retrait = 3f), style.accent.copy(alpha = 0.38f))
                drawPath(losange(sx, sy, dl, dh, retrait = 3f), Color.White.copy(alpha = 0.85f), style = Stroke(2f))
            }
            else -> {
                drawPath(losange(sx, sy, dl, dh, retrait = 1f), Color.White.copy(alpha = 0.22f))
                drawPath(losange(sx, sy, dl, dh, retrait = 1f), Color.White.copy(alpha = 0.55f), style = Stroke(1.5f))
            }
        }
        // D-57 (choix A) : la case de chaque cible devient rouge, plus soutenue pour la cible annoncée.
        if (case in a.cibles) {
            val annoncee = a.attaque?.first == case
            val l = losange(sx, sy, dl, dh, retrait = 2f)
            drawPath(l, Teintes.cible.copy(alpha = if (annoncee) 0.7f else 0.5f))
            drawPath(l, Color.White.copy(alpha = 0.8f), style = Stroke(1.5f))
        }
        etat.monstreSur(case)?.let { m ->
            // Monstre de nuit (ordre 8, sans anneau, contour clair compris).
            // Le monstre qui frappe, ou qui est frappé, fait le même geste qu'une unité.
            val gm = if (t < 1f) gesteCombat(p, etat, ev, case, t, style.combat, coupDe) else Geste()
            sprite(s, "monstre_" + CODE_MONSTRE[m.id], cx + gm.dx, cy + gm.dy, dl)
            barreVie(cx + gm.dx, cy + dh * 0.45f + gm.dy, m.pv, m.pvMax)
        }
        val u = etat.uniteSur(case) ?: continue
        // Déplacement animé : l'unité glisse de sa case de départ vers celle-ci.
        val trajet = chemin?.takeIf { it.first == case && t < 1f && ev.mouvements[case] != null }
        val (ux0, uy0) = when {
            // D-49, trajet C : l'unité suit le chemin du moteur, au rythme des pas (une case qui coûte 2 prend deux pas).
            trajet != null -> positionSurChemin(p, etat, ev.mouvements[case]!!, trajet.second, t)
            else -> ev.mouvements[case]?.takeIf { t < 1f }?.let { de ->
                val (x0, y0) = p.centre(etat.colonne(de), etat.rangee(de))
                val k = 1f - (1f - t) * (1f - t)
                (x0 + (cx - x0) * k) to (y0 + (cy - y0) * k) - (kotlin.math.sin(k * Math.PI).toFloat() * 8f)
            } ?: (cx to cy)
        }
        // Avec sa bande, l'attaquant ne fait pas le geste du code : l'élan de la bande le remplace.
        val geste = if (t < 1f && case !in coupDe) gesteCombat(p, etat, ev, case, t, style.combat, coupDe) else Geste()
        val ux = ux0 + geste.dx
        val uy = uy0 + geste.dy
        // Pâlie quand elle a fini son tour, mais pas pendant sa propre attaque (rapport du 2026-12-01).
        val epuisee = u.joueur == a.humain && (u.pointsRestants == 0 || !u.peutAgir) && !(t < 1f && ev.attaques.any { it.first == case })
        if (a.choisie == case) drawOval(Teintes.choix, topLeft = Offset(ux - dl * 0.5f, uy - dh * 0.4f), size = Size(dl, dh * 0.8f), style = Stroke(3.5f))
        val clanU = etat.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
        // Anneau 3D à la couleur du clan, sous les pieds, juste avant l'unité.
        sprite(s, "anneau_${CODE_CLAN[clanU.ordinal]}", ux, uy, dl)
        // D-56 : l'attaquant joue sa bande Blender si elle est livrée (miroir pour une cible à gauche).
        val attaqueDe = if (t < 1f) ev.attaques.firstOrNull { it.first == case } else null
        val bande = attaqueDe?.takeIf { it.first in coupDe }?.let { bandes?.bande(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal]) }
        if (bande != null && attaqueDe != null) {
            // D-57 : une image toutes les 62,5 ms (16 par seconde), l'élan rejoué vers la vraie cible.
            val info = bandes!!.info(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal])!!
            val n = minOf(bande.nbImages(), info.images)
            val i = (t * DUREE_COMBAT * bandes.imagesParSeconde / 1000f).toInt().coerceIn(0, n - 1)
            val (tx, ty) = p.centre(etat.colonne(attaqueDe.second), etat.rangee(attaqueDe.second))
            val pasCases = etat.distance(case, attaqueDe.second).coerceAtLeast(1)
            val (avance, hauteur) = info.elan.getOrElse(i) { 0f to 0f }
            val ex = (tx - cx) / pasCases * avance
            val ey = (ty - cy) / pasCases * avance - hauteur * HAUTEUR_CASE * dl
            imageDeBande(bande, i, ux + ex, uy + ey, dl, miroir = tx < cx, nuit = etat.nuit)
        } else if (geste.sx != 1f || geste.sy != 1f) withTransform({ scale(geste.sx, geste.sy, Offset(ux, uy)) }) {
            sprite(s, "unite_${CODE_CLAN[clanU.ordinal]}_${CODE_UNITE[u.type.ordinal]}", ux, uy, dl, alpha = if (epuisee) 0.6f else 1f)
        } else sprite(s, "unite_${CODE_CLAN[clanU.ordinal]}_${CODE_UNITE[u.type.ordinal]}", ux, uy, dl, alpha = if (epuisee) 0.6f else 1f)
        barreVie(ux, uy + dh * 0.45f, u.pv, u.pvMax)
        // Cibles : un anneau rouge autour de la silhouette.
    }
    if (t < 1f) {
        // D-49 : le chemin tracé, avec le coût de chaque case (traces de pas, terrain qui ralentit).
        chemin?.takeIf { ev.mouvements[it.first] != null }?.let { (arrivee, pas) -> traceChemin(p, etat, s, ev.mouvements[arrivee]!!, pas, t) }
        // Le trait d'arme (combat B) et les étincelles (A et C).
        for ((att, cib) in ev.attaques) effetsCombat(p, etat, att, cib, t, style, coupDe[att])
        // D-57 : la flèche ou la pierre de l'archer et de la catapulte, en cloche, tournée selon sa course.
        if (bandes != null) for ((att, cib) in ev.attaques) {
            if (att !in coupDe) continue
            val u = etat.uniteSur(att) ?: continue
            val clanU = etat.joueurs.getOrNull(u.joueur)?.clan ?: Clan.CROCS_ROUGES
            val info = bandes.info(CODE_CLAN[clanU.ordinal], CODE_UNITE[u.type.ordinal]) ?: continue
            val pj = info.projectile ?: continue
            val img = bandes.imageProjectile(pj.nom) ?: continue
            val q = (t * DUREE_COMBAT * bandes.imagesParSeconde / 1000f - info.imageDuTir) / pj.imagesDeVol
            if (q < 0f || q > 1f) continue
            projectile(p, etat, att, cib, q, pj, img)
        }
    }
    if (t < 1f) for (f0 in ev.effets) {
        // Dans un combat, dégâts et mort partent du choc (D-49) ; la riposte touche l'attaquant plus tard.
        val enCombat = ev.attaques.isNotEmpty()
        val riposte = ev.attaques.any { it.first == f0.case }
        val tf = if (!enCombat) t else if (riposte) ((t - 0.68f) / 0.32f) else ((t - 0.36f) / 0.64f)
        if (tf <= 0f) continue
        val f = f0
        val tt = tf.coerceIn(0f, 1f)
        val (cx, cy) = p.centre(etat.colonne(f.case), etat.rangee(f.case))
        if (f.genre == GenreEffet.DETRUITE && f.type >= 0) { mort(s, etat, f, cx, cy, dl, tt, style); continue }
        val alpha = (1f - tt).coerceIn(0f, 1f)
        // Effet de S6 : bande de 8 images, jouée une fois au-dessus de l'unité (ordre 9).
        val nomEffet = when (f.genre) {
            GenreEffet.DEGATS -> "degats"; GenreEffet.DETRUITE -> "detruit"; GenreEffet.CAPTURE -> "capture"
            GenreEffet.CROISSANCE -> "croissance"; GenreEffet.CONSTRUCTION -> "construction"; GenreEffet.RUINE -> null
        }
        val bande = nomEffet?.let { s.effet(it) }
        if (bande != null) {
            val image = (tt * 8).toInt().coerceIn(0, 7)
            val k = 2 * dl / Sprites.LARGEUR
            withTransform({ translate(cx - Sprites.ANCRE_X * k, cy - Sprites.ANCRE_Y * k); scale(k, k, Offset.Zero) }) {
                drawImage(bande, srcOffset = IntOffset(image * 192, 0), srcSize = IntSize(192, 240), dstSize = IntSize(192, 240), filterQuality = FilterQuality.Medium)
            }
            if (f.genre == GenreEffet.DEGATS) texte("-${f.valeur}", cx, cy - SILHOUETTE_Y - 26f - 22f * tt, 18f, Teintes.cible.copy(alpha = alpha))
            continue
        }
        when (f.genre) {
            GenreEffet.DEGATS -> {
                // Chiffre des dégâts qui monte et s'efface, et un éclair rouge sur l'unité.
                drawCircle(Teintes.cible.copy(alpha = 0.35f * alpha), radius = SILHOUETTE_R * (0.8f + 0.6f * tt), center = Offset(cx, cy - SILHOUETTE_Y))
                texte("-${f.valeur}", cx, cy - SILHOUETTE_Y - 26f - 22f * tt, 18f, Teintes.cible.copy(alpha = alpha))
            }
            GenreEffet.DETRUITE -> {
                for (k in 0 until 6) {
                    val ang = k * Math.PI / 3
                    val r = 8f + 26f * tt
                    drawCircle(Color(0xFF8C8A99).copy(alpha = alpha), radius = 6f * (1f - tt) + 2f, center = Offset(cx + (kotlin.math.cos(ang) * r).toFloat(), cy - 14f + (kotlin.math.sin(ang) * r * 0.6f).toFloat()))
                }
            }
            GenreEffet.RUINE -> {}
            GenreEffet.CAPTURE, GenreEffet.CROISSANCE, GenreEffet.CONSTRUCTION -> {
                val c = if (f.valeur >= 0) couleurJoueur(etat, f.valeur) else Color.White
                drawOval(c.copy(alpha = alpha), topLeft = Offset(cx - dl * (0.5f + 0.5f * tt), cy - dh * (0.5f + 0.5f * tt)), size = Size(dl * (1f + tt), dh * (1f + tt)), style = Stroke(4f))
                if (f.genre != GenreEffet.CAPTURE) texte(if (f.genre == GenreEffet.CROISSANCE) "▲" else "✦", cx, cy - 40f - 18f * tt, 16f, c.copy(alpha = alpha))
            }
        }
    }
}

/** Choix d'animation (D-49) : combat, mort et cases en variante A, B ou C ; couleur d'accent ; matière cubique. */
internal data class StyleAnim(val combat: Int = 0, val mort: Int = 1, val cases: Int = 1, val accent: Color = Color.White, val cubes: Boolean = false)

/** Décalage et écrasement d'une unité pendant un combat. */
private data class Geste(val dx: Float = 0f, val dy: Float = 0f, val sx: Float = 1f, val sy: Float = 1f)

private fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)
private fun adoucir(t: Float) = 1f - (1f - t) * (1f - t)

/**
 * Combat (D-49), 0,9 s : élan (0–0,25), coup (0,25–0,36), choc et dégâts (0,36–0,6),
 * riposte (0,6–0,85). A : bond et tremblement ; B : même geste, trait d'arme en plus ;
 * C : saut sur la cible, qui s'écrase un instant.
 */
private fun gesteCombat(p: Perspective, e: Etat, ev: Evenements, case: Int, t0: Float, variante: Int, coupDe: Map<Int, Float> = emptyMap()): Geste {
    for ((att, cib) in ev.attaques) {
        // Une attaque jouée par une bande : la cible réagit au moment du coup de la bande.
        val t = if (case == cib) coupDe[att]?.let { (t0 - (it - 0.36f)).coerceIn(0f, 1f) } ?: t0 else t0
        val (ax, ay) = p.centre(e.colonne(att), e.rangee(att))
        val (cx, cy) = p.centre(e.colonne(cib), e.rangee(cib))
        val vx = cx - ax; val vy = cy - ay
        if (case == att) {
            val elan = when {
                t < 0.25f -> -0.12f * adoucir(seg(t, 0f, 0.25f))
                t < 0.36f -> -0.12f + 0.62f * adoucir(seg(t, 0.25f, 0.36f))
                t < 0.55f -> 0.5f * (1f - adoucir(seg(t, 0.36f, 0.55f)))
                else -> 0f
            }
            val saut = if (variante == 2) kotlin.math.sin(Math.PI * seg(t, 0.25f, 0.4f)).toFloat() * 22f else 0f
            val choc = seg(t, 0.68f, 0.85f)
            val tremble = if (choc in 0.001f..0.999f) kotlin.math.sin(choc * 6 * Math.PI).toFloat() * 4f * (1f - choc) else 0f
            return Geste(vx * elan + tremble, vy * elan - saut)
        }
        if (case == cib) {
            val riposte = when {
                t < 0.6f -> 0f
                t < 0.68f -> 0.35f * adoucir(seg(t, 0.6f, 0.68f))
                t < 0.85f -> 0.35f * (1f - adoucir(seg(t, 0.68f, 0.85f)))
                else -> 0f
            }
            val choc = seg(t, 0.36f, 0.6f)
            val tremble = if (choc in 0.001f..0.999f) kotlin.math.sin(choc * 6 * Math.PI).toFloat() * 5f * (1f - choc) else 0f
            val ecrase = if (variante == 2 && choc in 0.001f..0.6f) 1f - 0.18f * kotlin.math.sin(choc / 0.6f * Math.PI).toFloat() else 1f
            return Geste(tremble - vx * riposte, -vy * riposte, 2f - ecrase, ecrase)
        }
    }
    return Geste()
}

/** D-57 : durée d'une attaque à vitesse normale, et d'une image de bande (16 par seconde). */
private const val DUREE_COMBAT = 900f
/** Une hauteur d'une case (bandes de S6.2) : taille × 0,612, soit 1,224 demi-largeur. */
private const val HAUTEUR_CASE = 1.224f

/** Le projectile d'une bande, à la part `q` de son vol, de l'attaquant `att` vers la cible `cib`. */
private fun DrawScope.projectile(p: Perspective, e: Etat, att: Int, cib: Int, q: Float, pj: Bandes.Projectile, img: androidx.compose.ui.graphics.ImageBitmap) {
    val dl = p.demiLargeur
    val (ax, ay) = p.centre(e.colonne(att), e.rangee(att))
    val (bx, by) = p.centre(e.colonne(cib), e.rangee(cib))
    val distance = e.distance(att, cib).toFloat()
    fun point(k: Float): Offset {
        val h = (pj.hauteurDepart + (pj.hauteurArrivee - pj.hauteurDepart) * k) + pj.cloche * distance * 4f * k * (1f - k)
        return Offset(ax + (bx - ax) * k, ay + (by - ay) * k - h * HAUTEUR_CASE * dl)
    }
    val ici = point(q)
    val apres = point((q + 0.02f).coerceAtMost(1f))
    val angle = Math.toDegrees(kotlin.math.atan2((apres.y - ici.y).toDouble(), (apres.x - ici.x).toDouble())).toFloat()
    val k = 2 * dl / Sprites.LARGEUR
    if (pj.caps > 1) {
        // Une flèche dessinée sous 8 caps (S6) : le cap le plus proche de la course, sans la tourner.
        val cote = img.height
        val cap = kotlin.math.round(((angle % 360f) + 360f) % 360f / (360f / pj.caps)).toInt() % pj.caps
        withTransform({ translate(ici.x, ici.y); scale(k, k, Offset.Zero); translate(-cote / 2f, -cote / 2f) }) {
            drawImage(img, srcOffset = androidx.compose.ui.unit.IntOffset(cap * cote, 0), srcSize = IntSize(cote, cote), dstSize = IntSize(cote, cote))
        }
        return
    }
    withTransform({
        translate(ici.x, ici.y)
        rotate(angle, Offset.Zero)
        scale(k, k, Offset.Zero)
        translate(-img.width / 2f, -img.height / 2f)
    }) { drawImage(img) }
}

/** Trait d'arme (B) ou étincelles (A, C) au choc, et l'éclat rouge sur la cible. */
private fun DrawScope.effetsCombat(p: Perspective, e: Etat, att: Int, cib: Int, t0: Float, style: StyleAnim, coup: Float? = null) {
    val t = coup?.let { (t0 - (it - 0.36f)).coerceIn(0f, 1f) } ?: t0
    val (ax, ay) = p.centre(e.colonne(att), e.rangee(att))
    val (dx, dy) = p.centre(e.colonne(cib), e.rangee(cib))
    val vx = dx - ax; val vy = dy - ay
    val choc = seg(t, 0.36f, 0.6f)
    if (choc in 0.001f..0.999f) drawCircle(Teintes.cible.copy(alpha = 0.4f * (1f - choc)), radius = SILHOUETTE_R + 14f * choc, center = Offset(dx, dy - SILHOUETTE_Y))
    if (style.combat == 1) {
        val k = seg(t, 0.3f, 0.45f)
        if (k in 0.001f..0.999f) {
            val trait = Path().apply {
                for (i in 0..12) {
                    val ang = (-60f + 120f * (i / 12f) * k) * Math.PI.toFloat() / 180f - Math.PI.toFloat() / 2
                    val px = dx + kotlin.math.cos(ang) * 30f; val py = dy - 26f + kotlin.math.sin(ang) * 30f
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
            }
            drawPath(trait, Color.White.copy(alpha = 1f - k * 0.5f), style = Stroke(6f))
            drawPath(trait, style.accent.copy(alpha = 1f - k * 0.5f), style = Stroke(3f))
        }
    } else {
        val k = seg(t, 0.33f, 0.5f)
        if (k in 0.001f..0.999f) for (i in 0 until 8) {
            val ang = i * Math.PI / 4
            val r = 10f + 26f * k
            drawCircle(Color(0xFFFFE082).copy(alpha = 1f - k), radius = 4f * (1f - k) + 1f, center = Offset(dx - vx * 0.25f + (kotlin.math.cos(ang) * r).toFloat(), dy - 26f + (kotlin.math.sin(ang) * r).toFloat()))
        }
    }
}

/** Position sur le chemin du moteur à l'instant t : chaque case prend autant de pas que son coût. */
private fun positionSurChemin(p: Perspective, e: Etat, depart: Int, pas: List<Pair<Int, Int>>, t: Float): Pair<Float, Float> {
    val points = listOf(depart) + pas.map { it.first }
    val couts = pas.map { it.second.coerceAtLeast(1) }
    val total = couts.sum().toFloat()
    var reste = t.coerceIn(0f, 1f) * total
    for (i in couts.indices) {
        val c = couts[i]
        if (reste <= c || i == couts.lastIndex) {
            val f = (reste / c).coerceIn(0f, 1f)
            val (x0, y0) = p.centre(e.colonne(points[i]), e.rangee(points[i]))
            val (x1, y1) = p.centre(e.colonne(points[i + 1]), e.rangee(points[i + 1]))
            // Un petit rebond par pas : deux sur une case qui coûte 2.
            val rebond = kotlin.math.abs(kotlin.math.sin(f * c * Math.PI)).toFloat() * 7f
            return (x0 + (x1 - x0) * f) to (y0 + (y1 - y0) * f - rebond)
        }
        reste -= c
    }
    return p.centre(e.colonne(points.last()), e.rangee(points.last()))
}

/**
 * Trace du chemin (D-49, trajet C) : un pointillé de case en case, puis, sur chaque case passée,
 * autant de traces de pas que son coût, et l'icône du terrain quand il ralentit (coût 2).
 */
private fun DrawScope.traceChemin(p: Perspective, e: Etat, s: Sprites, depart: Int, pas: List<Pair<Int, Int>>, t: Float) {
    val points = (listOf(depart) + pas.map { it.first }).map { p.centre(e.colonne(it), e.rangee(it)) }
    val efface = (1f - seg(t, 0.85f, 1f))
    val trait = Path()
    points.forEachIndexed { i, (x, y) -> if (i == 0) trait.moveTo(x, y) else trait.lineTo(x, y) }
    drawPath(trait, Color.White.copy(alpha = 0.85f * efface), style = Stroke(4f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(9f, 7f))))
    val total = pas.sumOf { it.second.coerceAtLeast(1) }.toFloat()
    var cumul = 0f
    for ((i, ps) in pas.withIndex()) {
        val (case, cout) = ps
        cumul += cout.coerceAtLeast(1)
        if (t * total + 0.01f < cumul - cout + 0.5f) break
        val (x, y) = points[i + 1]
        val a = 0.9f * efface
        for (k in 0 until cout.coerceIn(1, 3)) {
            val ox = if (cout == 1) 0f else (k - (cout - 1) / 2f) * 12f
            drawOval(Color.White.copy(alpha = a), topLeft = Offset(x + ox - 5f, y - 3f), size = Size(10f, 6f))
            drawOval(Color(0xFF2B2B2B).copy(alpha = a * 0.6f), topLeft = Offset(x + ox - 5f, y - 3f), size = Size(10f, 6f), style = Stroke(1f))
        }
        if (cout >= 2) {
            // Le terrain qui ralentit, en petit au-dessus de la case.
            val nom = when (e.terrains.getOrNull(case)) { Terrain.FORET -> "terrain_F"; Terrain.COLLINE -> "terrain_C"; Terrain.MONTAGNE -> "terrain_M"; else -> null }
            if (nom != null) withTransform({ scale(0.32f, 0.32f, Offset(x, y - 30f)) }) { sprite(s, nom, x, y - 30f, p.demiLargeur, alpha = a) }
        }
    }
}

/**
 * Mort d'une unité (D-49), 0,7 s : A s'enfonce et s'efface ; B éclate en morceaux de la matière
 * du thème (cubes en Voxel, éclats ronds ailleurs) ; C tombe sur le côté dans un peu de poussière.
 */
private fun DrawScope.mort(s: Sprites, e: Etat, f: Effet, cx: Float, cy: Float, dl: Float, t: Float, style: StyleAnim) {
    val nom = if (f.type >= 100) "monstre_" + CODE_MONSTRE[(f.type - 100).coerceIn(0, CODE_MONSTRE.lastIndex)]
    else "unite_${e.joueurs.getOrNull(f.valeur)?.clan?.let { CODE_CLAN[it.ordinal] } ?: CODE_CLAN[0]}_${CODE_UNITE[f.type.coerceIn(0, CODE_UNITE.lastIndex)]}"
    val k = adoucir(t)
    when (style.mort) {
        0 -> withTransform({ scale(1f, 1f - 0.6f * k, Offset(cx, cy)) }) { sprite(s, nom, cx, cy + 10f * k, dl, alpha = 1f - k) }
        1 -> {
            if (t < 0.15f) sprite(s, nom, cx, cy, dl, alpha = 1f - t / 0.15f)
            val couleurs = listOf(Color(0xFFC62828), Color(0xFFEF5350), Color(0xFF8D6E63), Color(0xFFFFCC80))
            for (i in 0 until 14) {
                val ang = (i * 2 * Math.PI / 14 + i * 0.3).toFloat()
                val r = 6f + 44f * k * (0.6f + (i % 3) * 0.2f)
                val px = cx + kotlin.math.cos(ang) * r
                val py = cy - 28f + kotlin.math.sin(ang) * r * 0.7f + 70f * t * t
                val c = couleurs[i % 4].copy(alpha = 1f - k)
                val tt = 7f * (1f - 0.5f * k)
                if (style.cubes) drawRect(c, topLeft = Offset(px - tt / 2, py - tt / 2), size = Size(tt, tt))
                else drawCircle(c, radius = tt / 2, center = Offset(px, py))
            }
        }
        else -> {
            val chute = adoucir(seg(t, 0f, 0.45f))
            val efface = seg(t, 0.5f, 1f)
            withTransform({ rotate(82f * chute, Offset(cx, cy)) }) { sprite(s, nom, cx, cy, dl, alpha = 1f - efface) }
            val p2 = seg(t, 0.4f, 0.8f)
            if (p2 in 0.001f..0.999f) for (i in 0 until 5) drawCircle(Color(0xFFD7CCC8).copy(alpha = 0.7f * (1f - p2)), radius = 6f + 8f * p2, center = Offset(cx + 18f + (i - 2) * 9f * (1f + p2), cy - 4f - 6f * p2))
        }
    }
}

private fun DrawScope.badgeNiveau(x: Float, y: Float, couleur: Color, niveau: Int) {
    drawCircle(Color.White, radius = 7f, center = Offset(x, y))
    drawCircle(couleur, radius = 7f, center = Offset(x, y), style = Stroke(2f))
    texte("$niveau", x, y + 3.5f, 10f, Color.Black)
}

private fun DrawScope.barreVie(cx: Float, y: Float, pv: Int, pvMax: Int) {
    val largeur = 24f
    drawRoundRect(Color(0xAA000000), topLeft = Offset(cx - largeur / 2, y), size = Size(largeur, 4f), cornerRadius = CornerRadius(2f, 2f))
    val part = (pv.toFloat() / pvMax.coerceAtLeast(1)).coerceIn(0f, 1f)
    drawRoundRect(
        if (part > 0.5f) Color(0xFF6BD26B) else if (part > 0.25f) Color(0xFFF2C14E) else Color(0xFFE5533D),
        topLeft = Offset(cx - largeur / 2, y), size = Size(largeur * part, 4f), cornerRadius = CornerRadius(2f, 2f),
    )
}






private fun DrawScope.texte(t: String, x: Float, y: Float, taille: Float, couleur: Color) {
    val peinture = android.graphics.Paint().apply {
        isAntiAlias = true
        textSize = taille
        color = android.graphics.Color.argb((couleur.alpha * 255).toInt(), (couleur.red * 255).toInt(), (couleur.green * 255).toInt(), (couleur.blue * 255).toInt())
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
    }
    drawContext.canvas.nativeCanvas.drawText(t, x, y, peinture)
}
