package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

/**
 * Icônes à la place des mots (D-43) : chaque icône a un nom en français (`res/values/icones.xml`,
 * repris des `icones.json` de S6 et S6.2), lu par TalkBack et montré par un appui long.
 */
@Composable
fun nomIcone(nom: String): String {
    val ctx = LocalContext.current
    val id = ctx.resources.getIdentifier("nom_$nom", "string", ctx.packageName)
    return if (id != 0) ctx.getString(id) else nom.substringAfter('_').replace('_', ' ')
}

/** Une icône qui tient lieu de mot : nommée pour TalkBack, son nom s'affiche par un appui long. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconeNommee(icone: String, taille: Dp, modifier: Modifier = Modifier, nom: String? = null) {
    val texte = nom ?: nomIcone(icone)
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(texte) } },
        state = rememberTooltipState(),
    ) {
        Icone(icone, taille, modifier.clearAndSetSemantics { contentDescription = texte })
    }
}

/**
 * « +1 » suivi d'une icône (« +1 de vision » devient « +1 » et la lunette). TalkBack lit
 * le nombre puis le nom de l'icône ; un appui long montre ce nom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValeurIcone(
    valeur: String, icone: String, couleur: Color, modifier: Modifier = Modifier,
    taille: Dp = 20.dp, police: TextUnit = 15.sp, apres: String? = null, couleurApres: Color = couleur,
    /** Faux là où l'appui long sert déjà à autre chose (la fiche, D-51) : pas de bulle du nom. */
    bulle: Boolean = true,
) {
    val nom = nomIcone(icone)
    val contenu: @Composable () -> Unit = {
        Row(
            modifier.clearAndSetSemantics { contentDescription = listOfNotNull(valeur.takeIf { it.isNotEmpty() }, nom, apres).joinToString(" ") },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (valeur.isNotEmpty()) Text(valeur, fontSize = police, fontWeight = FontWeight.SemiBold, color = couleur, fontFamily = LocalHabillage.current.policeTitre)
            Icone(icone, taille)
            if (apres != null) Text(apres, fontSize = (police.value * 0.8f).sp, color = couleurApres)
        }
    }
    if (!bulle) { contenu(); return }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(nom) } },
        state = rememberTooltipState(),
    ) { contenu() }
}

/** « 7 ❤ → 6 » : une valeur avant, l'icône, la flèche « devient », la valeur après. */
@Composable
fun AvantApres(avant: Int, apres: Int, icone: String, couleur: Color, modifier: Modifier = Modifier) {
    val nom = nomIcone(icone)
    val devient = nomIcone("icone_fleche")
    Row(
        modifier.clearAndSetSemantics { contentDescription = "$nom $avant, ${devient.lowercase()} $apres" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text("$avant", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = couleur)
        Icone(icone, 20.dp)
        Icone("icone_fleche", 16.dp)
        Text("$apres", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = couleur)
    }
}

/** Petite rangée d'icônes répétées (difficulté, vitesse) : une, deux ou trois. */
@Composable
fun Repetee(icone: String, n: Int, taille: Dp = 18.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) { repeat(n) { Icone(icone, taille, Modifier.size(taille)) } }
}

/**
 * Bouton d'une icône et d'un petit mot dessous (D-43), 56 dp de haut au moins : retour, exporter,
 * importer… Le mot dit ce que fait le bouton, l'icône le montre.
 */
@Composable
fun BoutonPicto(icone: String, mot: String, modifier: Modifier = Modifier, actif: Boolean = true, etiquette: String? = null, surToucher: () -> Unit) {
    val h = LocalHabillage.current
    val c = h.couleurs(androidx.compose.foundation.isSystemInDarkTheme())
    val forme = forme(14.dp)
    androidx.compose.foundation.layout.Column(
        modifier.androidx_min().background(if (actif) c.bouton else c.boutonInactif, forme)
            .then(if (h.biseau && actif) Modifier.biseau(true, c.boutonClair, c.boutonSombre, contour = forme) else Modifier.border(1.dp, c.boutonClair, forme))
            .clickable(enabled = actif, onClick = surToucher).then(if (etiquette != null) Modifier.testTag(etiquette) else Modifier)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icone(icone, 26.dp, Modifier.alpha(if (actif) 1f else 0.4f))
        NomEntier(libelle(mot), 11.sp, if (actif) c.texte else c.texteInactif)
    }
}

private fun Modifier.androidx_min() = this.then(Modifier.heightIn(min = 56.dp).widthIn(min = 64.dp))

/** En-tête d'un écran secondaire : la flèche de retour (48 dp, lue « Retour »), le titre, puis des actions. */
@Composable
fun EnTete(titre: String, surRetour: () -> Unit, actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {}) {
    val c = LocalHabillage.current.couleurs(androidx.compose.foundation.isSystemInDarkTheme())
    val nom = nomIcone("icone_retour")
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(48.dp).clickable(onClickLabel = nom, onClick = surRetour).semantics { contentDescription = nom }.testTag("retour"),
            contentAlignment = Alignment.Center,
        ) { Icone("icone_retour", 32.dp) }
        Text(titre, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = c.texteSurFond, modifier = Modifier.weight(1f), maxLines = 1)
        actions()
    }
}

/**
 * Une rangée qui rapetisse pour tenir dans sa place (D-55) : mesurée sans limite de largeur, puis
 * réduite à l'échelle s'il le faut, jamais agrandie. `droite` l'aligne à droite.
 */
@Composable
fun Ajuste(modifier: Modifier = Modifier, droite: Boolean = false, contenu: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    androidx.compose.ui.layout.Layout(
        content = { androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically, content = contenu) },
        modifier = modifier,
    ) { mesurables, c ->
        val p = mesurables.first().measure(androidx.compose.ui.unit.Constraints())
        val l = if (c.hasBoundedWidth) c.maxWidth else p.width
        val h = if (c.hasBoundedHeight) minOf(c.maxHeight, p.height) else p.height
        val e = minOf(1f, if (p.width > 0) l.toFloat() / p.width else 1f, if (p.height > 0) (if (c.hasBoundedHeight) c.maxHeight.toFloat() else p.height.toFloat()) / p.height else 1f)
        layout(l, h) {
            val x = if (droite) l - p.width else 0
            p.placeWithLayer(x, (h - p.height) / 2) {
                scaleX = e; scaleY = e
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(if (droite) 1f else 0f, 0.5f)
            }
        }
    }
}

/** Pour les tests : chaque [NomEntier] mesuré rapporte son texte, et s'il reste coupé ou déborde. */
internal object SurveillanceNoms {
    @Volatile var rapport: ((String, Boolean) -> Unit)? = null
}

/**
 * Un nom qui ne se coupe jamais au milieu d'un mot : retour à la ligne aux espaces et aux tirets
 * seulement ; si un mot ne tient pas sur la largeur, le texte rapetisse (jusqu'à 70 %).
 */
@Composable
fun NomEntier(
    texte: String, taille: TextUnit, couleur: Color, modifier: Modifier = Modifier,
    lignes: Int = 2, graisse: FontWeight = FontWeight.SemiBold,
    centre: Boolean = true,
    surMesure: ((androidx.compose.ui.text.TextLayoutResult) -> Unit)? = null,
) {
    var echelle by androidx.compose.runtime.remember(texte, taille) { androidx.compose.runtime.mutableFloatStateOf(1f) }
    Text(
        texte, modifier = modifier, fontSize = (taille.value * echelle).sp, fontWeight = graisse, color = couleur,
        maxLines = lignes, lineHeight = (taille.value * echelle * 1.12f).sp,
        textAlign = if (centre) androidx.compose.ui.text.style.TextAlign.Center else null,
        style = androidx.compose.material3.LocalTextStyle.current.copy(
            hyphens = androidx.compose.ui.text.style.Hyphens.None,
            lineBreak = androidx.compose.ui.text.style.LineBreak.Heading,
        ),
        onTextLayout = { r ->
            val faute = coupeUnMot(texte, r) || r.hasVisualOverflow
            if (echelle > 0.7f && faute) echelle -= 0.06f
            else { surMesure?.invoke(r); SurveillanceNoms.rapport?.invoke(texte, faute) }
        },
    )
}

/** Vrai si une ligne se termine au milieu d'un mot (ni espace, ni tiret à la coupure). */
fun coupeUnMot(texte: String, r: androidx.compose.ui.text.TextLayoutResult): Boolean {
    for (l in 0 until r.lineCount - 1) {
        val fin = r.getLineEnd(l)
        if (fin <= 0 || fin >= texte.length) continue
        val avant = texte[fin - 1]
        val apres = texte[fin]
        if (avant != ' ' && avant != '-' && apres != ' ') return true
    }
    return false
}
