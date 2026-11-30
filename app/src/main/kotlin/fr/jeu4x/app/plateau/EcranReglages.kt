package fr.jeu4x.app.plateau

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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

/** Réglages : bruitages, musique, vitesse de l'ordinateur, animations, thème (D-42). */
@Composable
fun EcranReglages(
    p: Preferences, surChanger: (Preferences) -> Unit, surRetour: () -> Unit,
    themes: List<ThemeVisuel> = emptyList(), themeActuel: String = "",
) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background).windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EnTete(stringResource(R.string.reglages_titre), surRetour)
        Column(Modifier.fillMaxWidth().background(cs.surface, RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Interrupteur("icone_bruitages", stringResource(R.string.reglages_bruitages), p.bruitages, "bruitages") { surChanger(p.copy(bruitages = it)) }
            Interrupteur("icone_musique", stringResource(R.string.reglages_musique), p.musique, "musique") { surChanger(p.copy(musique = it)) }
            Interrupteur("icone_animations", stringResource(R.string.reglages_animations), p.animations, "animations") { surChanger(p.copy(animations = it)) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icone("icone_vitesse", 28.dp)
                Text(stringResource(R.string.reglages_vitesse), fontSize = 16.sp, color = cs.onSurface)
            }
            // La vitesse en une, deux ou trois icônes (D-43) ; le mot se lit avec TalkBack.
            val vitesses = stringArrayResource(R.array.vitesses)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (v in 0..2) FilterChip(
                    selected = p.vitesse == v, onClick = { surChanger(p.copy(vitesse = v)) },
                    label = { Repetee("icone_vitesse", v + 1) },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = vitesses[v] }.testTag("vitesse-$v"),
                )
            }
        }
        if (themes.size > 1) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icone("icone_theme", 28.dp)
                Text(stringResource(R.string.reglages_theme), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            }
            for (ligne in themes.chunked(2)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (t in ligne) CarteTheme(t, t.id == themeActuel, Modifier.weight(1f)) { surChanger(p.copy(theme = t.id)) }
                if (ligne.size == 1) Spacer(Modifier.weight(1f))
            }
            Text(stringResource(R.string.reglages_theme_note), fontSize = 13.sp, color = cs.onBackground)
        }
        // Rubrique provisoire de la version d'essai (D-49) : l'utilisateur choisit les animations en jouant.
        if (BuildConfig.PLANTAGE_DE_TEST) {
            Text(stringResource(R.string.reglages_essais_animation), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Column(Modifier.fillMaxWidth().background(cs.surface, RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((titre, valeur, changer) in listOf(
                    Triple(R.string.essai_combat, p.anCombat) { v: Int -> p.copy(anCombat = v) },
                    Triple(R.string.essai_mort, p.anMort) { v: Int -> p.copy(anMort = v) },
                    Triple(R.string.essai_cases, p.anCases) { v: Int -> p.copy(anCases = v) },
                )) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(titre), fontSize = 16.sp, color = cs.onSurface, modifier = Modifier.weight(1f))
                        for (v in 0..2) FilterChip(
                            selected = valeur == v, onClick = { surChanger(changer(v)) },
                            label = { Text("ABC"[v].toString()) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("essai-$titre-$v"),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.reglages_apropos, BuildConfig.VERSION_NAME), fontSize = 13.sp, color = cs.onBackground)
        Text(stringResource(R.string.reglages_licences), fontSize = 12.sp, color = cs.onBackground.copy(alpha = 0.8f))
    }
}

@Composable
private fun Interrupteur(icone: String, texte: String, valeur: Boolean, etiquette: String, surChanger: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icone(icone, 28.dp)
        Text(texte, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = valeur, onCheckedChange = surChanger, modifier = Modifier.testTag(etiquette))
    }
}

/** Vignette d'un thème (`assets/themes/<id>/vignette.webp`), cochée quand c'est le thème choisi. */
@Composable
private fun CarteTheme(t: ThemeVisuel, choisi: Boolean, modifier: Modifier, surChoisir: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val contexte = androidx.compose.ui.platform.LocalContext.current
    val image = androidx.compose.runtime.remember(t.id) {
        runCatching {
            contexte.assets.open("themes/${t.id}/vignette.webp").use { android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap() }
        }.getOrNull()
    }
    val coins = forme(16.dp)
    Column(
        modifier.clip(coins).background(cs.surface, coins)
            .border(if (choisi) 3.dp else 1.dp, if (choisi) cs.primary else cs.outline, coins)
            .selectable(selected = choisi, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = surChoisir)
            .testTag("theme-${t.id}").padding(8.dp),
    ) {
        Box {
            if (image != null) Image(image, null, Modifier.fillMaxWidth().height(110.dp).clip(forme(10.dp)), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxWidth().height(110.dp).background(cs.surfaceVariant, forme(10.dp)))
            if (choisi) Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(26.dp).background(cs.primary, rond()),
                contentAlignment = Alignment.Center,
            ) { Text("✓", color = cs.onPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(6.dp))
        Text(t.nom, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, maxLines = 1)
    }
}
