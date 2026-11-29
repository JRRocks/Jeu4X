package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.jeu4x.app.R
import fr.jeu4x.app.moteur.Clan

/** Écran de départ provisoire : nombre de joueurs et clan, les autres places à l'ordinateur. */
@Composable
fun EcranNouvellePartie(reglage: Reglage, surChoix: (Reglage) -> Unit, surCommencer: () -> Unit) {
    val noms = stringArrayResource(R.array.noms_clans)
    val resumes = stringArrayResource(R.array.clans_resumes)
    // Le bouton « Commencer » reste en bas, toujours visible, même sur un petit écran.
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background)) {
    Column(
        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.reglage_titre), fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        Text(stringResource(R.string.reglage_joueurs), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (n in 2..4) Pastille("$n", reglage.nbJoueurs == n, Modifier.testTag("joueurs-$n")) { surChoix(reglage.copy(nbJoueurs = n, humains = reglage.humains.coerceAtMost(n))) }
        }
        Text(stringResource(R.string.reglage_humains), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (n in 1..reglage.nbJoueurs) Pastille("$n", reglage.humains == n, Modifier.testTag("humains-$n")) { surChoix(reglage.copy(humains = n)) }
        }
        Text(stringResource(R.string.reglage_niveau), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        val niveaux = stringArrayResource(R.array.niveaux)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in 0..2) Pastille(niveaux[n], reglage.niveau == n, Modifier.testTag("niveau-$n")) { surChoix(reglage.copy(niveau = n)) }
        }
        Text(stringResource(R.string.reglage_clan), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        for (c in Clan.entries) {
            val choisi = reglage.clan == c
            Column(
                Modifier.fillMaxWidth()
                    .background(cs.surface, RoundedCornerShape(16.dp))
                    .border(if (choisi) 3.dp else 1.dp, if (choisi) cs.primary else cs.outline, RoundedCornerShape(16.dp))
                    .clickable { surChoix(reglage.copy(clan = c)) }
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(14.dp).background(couleurClan(c), CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(noms[c.ordinal], fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = cs.onSurface)
                }
                Text(resumes[c.ordinal], fontSize = 13.sp, color = cs.onSurface.copy(alpha = 0.75f))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reglage_nuits), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground, modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(checked = reglage.nuits, onCheckedChange = { surChoix(reglage.copy(nuits = it)) }, modifier = Modifier.testTag("nuits"))
        }
        Text(stringResource(R.string.reglage_code), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        OutlinedTextField(
            value = reglage.code,
            onValueChange = { surChoix(reglage.copy(code = it.take(12))) },
            singleLine = true,
            placeholder = { Text("K7QM-4XPA") },
            modifier = Modifier.fillMaxWidth().testTag("code"),
            shape = RoundedCornerShape(16.dp),
        )
        if (reglage.code.isNotBlank()) {
            val lu = CodeCarte.lire(reglage.code)
            Text(
                if (lu == null) stringResource(R.string.reglage_code_faux) else stringResource(R.string.reglage_code_bon, lu.second),
                fontSize = 13.sp, color = cs.onBackground,
            )
        }
        Text(stringResource(R.string.reglage_adversaires), fontSize = 13.sp, color = cs.onBackground.copy(alpha = 0.8f))
    }
    Button(onClick = surCommencer, modifier = Modifier.fillMaxWidth().padding(16.dp).height(58.dp).testTag("commencer"), shape = RoundedCornerShape(29.dp)) {
        Text(stringResource(R.string.reglage_commencer), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
    }
}

@Composable
private fun Pastille(texte: String, choisie: Boolean, modifier: Modifier, surToucher: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.background(if (choisie) cs.primary else cs.surface, RoundedCornerShape(24.dp))
            .border(2.dp, cs.primary, RoundedCornerShape(24.dp))
            .clickable(onClick = surToucher).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(texte, color = if (choisie) cs.onPrimary else cs.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}
