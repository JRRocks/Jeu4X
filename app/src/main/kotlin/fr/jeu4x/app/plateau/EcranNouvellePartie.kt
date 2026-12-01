package fr.jeu4x.app.plateau

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
fun EcranNouvellePartie(reglage: Reglage, surChoix: (Reglage) -> Unit, surCommencer: () -> Unit, surRetour: () -> Unit = {}, surRegarder: (() -> Unit)? = null) {
    val noms = stringArrayResource(R.array.noms_clans)
    val resumes = stringArrayResource(R.array.clans_resumes)
    // Le bouton « Commencer » reste en bas, toujours visible, même sur un petit écran.
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
    androidx.compose.foundation.layout.Box(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)) { EnTete(stringResource(R.string.reglage_titre), surRetour) }
    Column(
        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Titre("icone_joueurs", stringResource(R.string.reglage_joueurs))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (n in 2..4) Pastille("$n", reglage.nbJoueurs == n, Modifier.testTag("joueurs-$n")) { surChoix(reglage.copy(nbJoueurs = n, humains = reglage.humains.coerceAtMost(n))) }
        }
        Titre("icone_telephone", stringResource(R.string.reglage_humains))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (n in 1..reglage.nbJoueurs) Pastille("$n", reglage.humains == n, Modifier.testTag("humains-$n")) { surChoix(reglage.copy(humains = n)) }
        }
        Titre("icone_difficulte", stringResource(R.string.reglage_niveau))
        val niveaux = stringArrayResource(R.array.niveaux)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // D-43 : une, deux ou trois flammes au-dessus du mot.
            for (n in 0..2) Pastille(niveaux[n], reglage.niveau == n, Modifier.testTag("niveau-$n"), haut = { Repetee("icone_difficulte", n + 1) }) { surChoix(reglage.copy(niveau = n)) }
        }
        Text(stringResource(R.string.reglage_clan), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
        val codesClans = listOf("crocs", "mur", "veil", "vents")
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
                    Icone("clan_" + codesClans[c.ordinal], 32.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(noms[c.ordinal], fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = cs.onSurface)
                }
                Text(resumes[c.ordinal], fontSize = 13.sp, color = cs.onSurface.copy(alpha = 0.75f))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icone("icone_soir", 28.dp)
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
    // « Commencer » au pouce ; à côté, « Regarder » : l'ordinateur joue toutes les places (spectateur, D-44).
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (surRegarder != null) BoutonPicto("icone_spectateur", stringResource(R.string.reglage_regarder), etiquette = "spectateur", surToucher = surRegarder)
        Button(onClick = surCommencer, modifier = Modifier.weight(1f).height(58.dp).testTag("commencer"), shape = forme(29.dp)) {
            Icone("icone_jouer", 26.dp)
            Spacer(Modifier.width(8.dp))
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalTextStyle provides androidx.compose.material3.LocalTextStyle.current.let { it.copy(fontFamily = fr.jeu4x.app.plateau.LocalHabillage.current.policeTitre ?: it.fontFamily) },
            ) { fr.jeu4x.app.plateau.NomEntier(libelle(stringResource(R.string.reglage_commencer)), 20.sp, androidx.compose.material3.LocalContentColor.current, lignes = 1) }
        }
    }
    }
}

@Composable
private fun Pastille(texte: String, choisie: Boolean, modifier: Modifier, haut: (@Composable () -> Unit)? = null, surToucher: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).background(if (choisie) cs.primary else cs.surface, forme(24.dp))
            .border(2.dp, if (choisie) cs.primary else cs.outline, forme(24.dp))
            .clickable(onClick = surToucher).padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        haut?.invoke()
        // Jamais coupé au milieu d'un mot (« Difficile », texte agrandi) : plus petit s'il le faut.
        fr.jeu4x.app.plateau.NomEntier(texte, 18.sp, if (choisie) cs.onPrimary else cs.onSurface, lignes = 1)
    }
}

/** Titre d'une rubrique : son icône (D-43), puis le mot. */
@Composable
private fun Titre(icone: String, texte: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icone(icone, 28.dp)
        Text(texte, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
    }
}
