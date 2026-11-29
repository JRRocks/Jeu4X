package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.R

/** Carnet des parties finies : la plus récente en haut ; toucher une partie la revoit coup par coup. */
@Composable
fun EcranCarnet(fiches: List<FichePartie>, surRevoir: (FichePartie) -> Unit, surRetour: () -> Unit, surExporter: () -> Unit = {}, surImporter: () -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    val noms = stringArrayResource(R.array.noms_clans)
    Column(Modifier.fillMaxSize().background(cs.background).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.carnet_titre), fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground, modifier = Modifier.weight(1f))
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = surRetour) { Text(stringResource(R.string.menu_accueil)) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = surExporter, enabled = fiches.isNotEmpty(), modifier = Modifier.testTag("carnet-exporter")) { Text(stringResource(R.string.carnet_exporter)) }
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = surImporter, modifier = Modifier.testTag("carnet-importer")) { Text(stringResource(R.string.carnet_importer)) }
        }
        Spacer(Modifier.height(12.dp))
        if (fiches.isEmpty()) Text(stringResource(R.string.carnet_vide), fontSize = 15.sp, color = cs.onBackground)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(fiches, key = { it.id }) { f ->
                val s = f.sauvegarde
                val humain = s.niveaux.indexOfFirst { it < 0 }
                val resultat = when {
                    f.gagnant == -2 -> stringResource(R.string.carnet_abandon)
                    f.gagnant < 0 -> stringResource(R.string.fin_nulle)
                    s.niveaux.getOrElse(f.gagnant) { 0 } < 0 && s.niveaux.count { it < 0 } == 1 -> stringResource(R.string.fin_victoire)
                    s.niveaux.count { it < 0 } > 1 -> stringResource(R.string.fin_clan_gagne, noms[s.clans[f.gagnant].ordinal])
                    else -> stringResource(R.string.fin_defaite)
                }
                Column(
                    Modifier.fillMaxWidth().background(cs.surface, RoundedCornerShape(16.dp)).clickable { surRevoir(f) }
                        .padding(14.dp).testTag("fiche-${f.id}"),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(resultat, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.carnet_tours, f.tours), fontSize = 14.sp, color = cs.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        s.clans.forEachIndexed { j, c ->
                            Box(Modifier.size(10.dp).background(couleurClan(c), CircleShape))
                            Text(noms[c.ordinal] + if (j == humain) " (" + stringResource(R.string.partie_vous) + ")" else "", fontSize = 12.sp, color = cs.onSurface)
                        }
                    }
                    Text(
                        f.date + " · " + (if (f.mode == "defi") stringResource(R.string.accueil_defi) + " · " else "") + CodeCarte.coder(s.graine, s.clans.size),
                        fontSize = 12.sp, color = cs.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}
