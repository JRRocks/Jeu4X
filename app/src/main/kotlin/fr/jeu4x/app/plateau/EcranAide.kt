package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.R

/** Pages de « Comment jouer » (textes de S2), dans l'ordre. */
private val PAGES = listOf(
    R.string.aide_but_titre to R.string.aide_but_texte,
    R.string.aide_tour_titre to R.string.aide_tour_texte,
    R.string.aide_vivres_titre to R.string.aide_vivres_texte,
    R.string.aide_villes_titre to R.string.aide_villes_texte,
    R.string.aide_villages_titre to R.string.aide_villages_texte,
    R.string.aide_brume_titre to R.string.aide_brume_texte,
    R.string.aide_combat_titre to R.string.aide_combat_texte,
    R.string.aide_soin_titre to R.string.aide_soin_texte,
    R.string.aide_evolution_titre to R.string.aide_evolution_texte,
    R.string.aide_clans_titre to R.string.aide_clans_texte,
    R.string.aide_gagner_titre to R.string.aide_gagner_texte,
    R.string.aide_astuces_titre to R.string.aide_astuces_texte,
)

/** Seuil de points à deux joueurs (`regles::partie`, D-35), pour la page « Gagner ». */
private const val SEUIL_DEUX = 64

/** « Comment jouer » : une page à la fois, puis la partie guidée. */
@Composable
fun EcranAide(surGuidee: () -> Unit, surFermer: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var page by remember { mutableIntStateOf(0) }
    val (titre, texte) = PAGES[page]
    Column(Modifier.fillMaxSize().background(cs.background).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.aide_titre), fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground, modifier = Modifier.weight(1f))
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = surFermer) { Text(stringResource(R.string.aide_fermer)) }
        }
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.weight(1f).fillMaxWidth().background(cs.surface, RoundedCornerShape(20.dp)).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("${page + 1} / ${PAGES.size}", fontSize = 13.sp, color = cs.onSurface.copy(alpha = 0.7f))
            Text(stringResource(titre), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, modifier = Modifier.testTag("aide-titre"))
            Text(if (texte == R.string.aide_gagner_texte) stringResource(texte, SEUIL_DEUX) else stringResource(texte), fontSize = 16.sp, color = cs.onSurface, lineHeight = 23.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = { page-- }, enabled = page > 0, modifier = Modifier.weight(1f).height(52.dp)) { Text(stringResource(R.string.aide_precedent)) }
            Button(onClick = { page++ }, enabled = page < PAGES.size - 1, modifier = Modifier.weight(1f).height(52.dp).testTag("aide-suivant")) { Text(stringResource(R.string.aide_suivant)) }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = surGuidee, modifier = Modifier.fillMaxWidth().height(56.dp).testTag("guidee"), shape = RoundedCornerShape(28.dp)) {
            Text(stringResource(R.string.aide_lancer_guidee), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
