package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
    Column(Modifier.fillMaxSize().background(cs.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
        EnTete(stringResource(R.string.carnet_titre), surRetour)
        Spacer(Modifier.height(8.dp))
        // Bilan du carnet en icônes (D-43) : victoires, défaites, nulles ; puis exporter et importer.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val humainGagne = { f: FichePartie -> f.gagnant >= 0 && f.sauvegarde.niveaux.getOrElse(f.gagnant) { 0 } < 0 }
            ValeurIcone("${fiches.count(humainGagne)}", "icone_victoire", cs.onBackground)
            ValeurIcone("${fiches.count { it.gagnant >= 0 && !humainGagne(it) || it.gagnant == -2 }}", "icone_defaite", cs.onBackground)
            ValeurIcone("${fiches.count { it.gagnant == -1 }}", "icone_nulle", cs.onBackground)
        }
        Spacer(Modifier.height(8.dp))
        // Exporter et importer sur leur propre ligne : rien ne se coupe sur un petit écran.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoutonPicto("icone_exporter", stringResource(R.string.carnet_exporter_court), Modifier.weight(1f), actif = fiches.isNotEmpty(), etiquette = "carnet-exporter", surToucher = surExporter)
            BoutonPicto("icone_importer", stringResource(R.string.carnet_importer_court), Modifier.weight(1f), etiquette = "carnet-importer", surToucher = surImporter)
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icone(
                            when {
                                f.gagnant == -2 -> "icone_abandon"
                                f.gagnant < 0 -> "icone_nulle"
                                s.niveaux.getOrElse(f.gagnant) { 0 } < 0 -> "icone_victoire"
                                else -> "icone_defaite"
                            }, 30.dp,
                        )
                        Text(resultat, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, modifier = Modifier.weight(1f))
                        if (f.mode == "defi") IconeNommee("icone_defi", 22.dp)
                        ValeurIcone("${f.tours}", "icone_tour", cs.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Les clans de la partie en emblèmes (D-43) ; le vôtre suivi de « vous ».
                        s.clans.forEachIndexed { j, c ->
                            IconeNommee("clan_" + listOf("crocs", "mur", "veil", "vents")[c.ordinal], 24.dp)
                            if (j == humain) Text(stringResource(R.string.partie_vous), fontSize = 12.sp, color = cs.onSurface)
                        }
                    }
                    Text(
                        f.date + " · " + CodeCarte.coder(s.graine, s.clans.size),
                        fontSize = 12.sp, color = cs.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}
