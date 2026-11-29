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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import fr.jeu4x.app.BuildConfig
import fr.jeu4x.app.R

/** Réglages : bruitages, musique, vitesse de l'ordinateur, animations. */
@Composable
fun EcranReglages(p: Preferences, surChanger: (Preferences) -> Unit, surRetour: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reglages_titre), fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground, modifier = Modifier.weight(1f))
            OutlinedButton(colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface), onClick = surRetour) { Text(stringResource(R.string.menu_accueil)) }
        }
        Column(Modifier.fillMaxWidth().background(cs.surface, RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Interrupteur(stringResource(R.string.reglages_bruitages), p.bruitages, "bruitages") { surChanger(p.copy(bruitages = it)) }
            Interrupteur(stringResource(R.string.reglages_musique), p.musique, "musique") { surChanger(p.copy(musique = it)) }
            Interrupteur(stringResource(R.string.reglages_animations), p.animations, "animations") { surChanger(p.copy(animations = it)) }
            Text(stringResource(R.string.reglages_vitesse), fontSize = 16.sp, color = cs.onSurface)
            val vitesses = stringArrayResource(R.array.vitesses)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (v in 0..2) FilterChip(selected = p.vitesse == v, onClick = { surChanger(p.copy(vitesse = v)) }, label = { Text(vitesses[v]) }, modifier = Modifier.testTag("vitesse-$v"))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.reglages_apropos, BuildConfig.VERSION_NAME), fontSize = 13.sp, color = cs.onBackground)
        Text(stringResource(R.string.reglages_licences), fontSize = 12.sp, color = cs.onBackground.copy(alpha = 0.8f))
    }
}

@Composable
private fun Interrupteur(texte: String, valeur: Boolean, etiquette: String, surChanger: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(texte, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = valeur, onCheckedChange = surChanger, modifier = Modifier.testTag(etiquette))
    }
}
