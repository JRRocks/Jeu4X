package fr.jeu4x.app.maj

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.R
import fr.jeu4x.app.plateau.Icone
import fr.jeu4x.app.plateau.LocalHabillage
import fr.jeu4x.app.plateau.NomEntier
import fr.jeu4x.app.plateau.forme
import fr.jeu4x.app.plateau.libelle
import fr.jeu4x.app.plateau.rememberIcones

/** Nom de l'icône de mise à jour : celle du thème quand S6.2 et S6 l'auront livrée, sinon « importer ». */
@Composable
fun iconeMaj(): String = if (rememberIcones().avecOrigine("icone_mise_a_jour") != null) "icone_mise_a_jour" else "icone_importer"

/** Texte de la pré-version, en texte simple : sans titres ni balises Markdown. */
internal fun texteSimple(notes: String): String = notes.lineSequence()
    .map { it.trim().trimStart('#').trim() }
    .map { if (it.startsWith("- ") || it.startsWith("* ")) "· " + it.substring(2) else it }
    .map { it.replace("**", "").replace("`", "") }
    .filter { it.isNotEmpty() }
    .joinToString("\n")

private fun mo(octets: Long) = "%.1f".format(java.util.Locale.FRENCH, octets / 1_000_000.0)

/**
 * La fenêtre de mise à jour (D-50, variante C) : la nouvelle version, ce qui change, puis
 * « Plus tard » et « Mettre à jour » ; la progression du téléchargement ; l'étape d'autorisation
 * d'Android, expliquée en une phrase ; un échec, dit en français.
 */
@Composable
fun FenetreMaj(maj: MajViewModel) {
    if (!maj.fenetre) return
    val e = maj.etat
    val p = maj.disponible ?: return
    val c = LocalHabillage.current.couleurs(androidx.compose.foundation.isSystemInDarkTheme())
    val ctx = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable(enabled = false) {}, contentAlignment = Alignment.Center) {
        Column(
            // Les boutons restent toujours à l'écran : seul le texte de « ce qui change » défile.
            Modifier.windowInsetsPadding(WindowInsets.systemBars).padding(24.dp).fillMaxWidth().background(c.panneau, forme(20.dp)).padding(20.dp).testTag("maj"),
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icone(iconeMaj(), 64.dp)
            Text(stringResource(R.string.maj_titre, p.versionNom), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.texte, textAlign = TextAlign.Center)
            when (e) {
                is EtatMaj.AAutoriser -> {
                    Text(stringResource(R.string.maj_autoriser), fontSize = 14.sp, color = c.texte, textAlign = TextAlign.Center)
                    Bouton(stringResource(R.string.maj_ouvrir_autorisation), true, "maj-autoriser") { maj.mettreAJour { ctx.startActivity(MiseAJour.ecranSourcesInconnues(ctx)) } }
                    Bouton(stringResource(R.string.maj_plus_tard), false, "maj-plus-tard") { maj.plusTard() }
                }
                is EtatMaj.Telechargement -> {
                    Text(stringResource(R.string.maj_telechargement, mo((p.octets * e.fraction).toLong()), mo(p.octets)), fontSize = 14.sp, color = c.secondaire)
                    LinearProgressIndicator(progress = { e.fraction }, modifier = Modifier.fillMaxWidth().height(8.dp), color = c.accent, trackColor = c.bouton)
                }
                is EtatMaj.Echec -> {
                    Text(stringResource(e.motif), fontSize = 14.sp, color = c.texte, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { Bouton(stringResource(R.string.maj_plus_tard), false, "maj-plus-tard") { maj.plusTard() } }
                        Box(Modifier.weight(1.4f)) { Bouton(stringResource(R.string.maj_reessayer), true, "maj-reessayer") { maj.mettreAJour { ctx.startActivity(MiseAJour.ecranSourcesInconnues(ctx)) } } }
                    }
                }
                else -> {
                    val notes = texteSimple(p.notes)
                    if (notes.isNotEmpty()) {
                        Text(stringResource(R.string.maj_ce_qui_change), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.texte, modifier = Modifier.fillMaxWidth())
                        Text(notes, fontSize = 14.sp, color = c.texte, modifier = Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()).testTag("maj-notes"))
                    }
                    Text(stringResource(R.string.maj_poids, mo(p.octets)), fontSize = 12.sp, color = c.secondaire, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { Bouton(stringResource(R.string.maj_plus_tard), false, "maj-plus-tard") { maj.plusTard() } }
                        Box(Modifier.weight(1.4f)) { Bouton(stringResource(R.string.maj_mettre_a_jour), true, "maj-oui") { maj.mettreAJour { ctx.startActivity(MiseAJour.ecranSourcesInconnues(ctx)) } } }
                    }
                }
            }
        }
    }
}

@Composable
private fun Bouton(texte: String, principal: Boolean, etiquette: String, action: () -> Unit) {
    val c = LocalHabillage.current.couleurs(androidx.compose.foundation.isSystemInDarkTheme())
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).background(if (principal) c.accent else c.bouton, forme(14.dp)).clickable(onClick = action).testTag(etiquette).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Sur un petit écran, le libellé passe sur deux lignes ou rapetisse : jamais coupé (vu à l'émulateur, 0.1.74).
        NomEntier(libelle(texte), 15.sp, if (principal) c.surAccent else c.texte, Modifier.padding(vertical = 4.dp))
    }
}
