package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Etat
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

/** Silhouette d'une unité ou d'un monstre pour le toucher : un disque au-dessus du centre de sa case (repère plateau). */
internal const val SILHOUETTE_Y = 24f
internal const val SILHOUETTE_R = 26f

/** Au toucher, la silhouette est plus petite que le cercle dessiné : elle ne mord plus les cases de derrière (T2). */
private const val TOUCHER_Y = 20f
private const val TOUCHER_R = 20f

/** Silhouette d'une ville : ses murs montent plus haut qu'une unité (T4). */
private const val VILLE_Y = 26f
private const val VILLE_R = 30f

/** Le cœur d'une case : un losange de 60 % de la case, autour de son centre. */
private const val COEUR = 0.6f

/**
 * La case touchée au point (px, py) du repère plateau (D-56, T2 à T4) :
 * 0. une cible d'attaque, dans son cercle rouge ;
 * 1. le cœur de la case visée l'emporte toujours : on touche la case qu'on voit sous le doigt ;
 * 2. ailleurs, la silhouette d'une unité, d'un monstre ou d'une ville qui dépasse sur la case
 *    (de devant d'abord : c'est elle qu'on voit par-dessus) ;
 * 3. sinon, la case visée.
 */
internal fun caseTouchee(p: Perspective, etat: Etat, px: Float, py: Float, cibles: Set<Int> = emptySet()): Int? {
    // T3 : une cible (unité, monstre ou ville) répond dans tout son contour, même au-dessus de sa case rouge.
    cibles.sortedByDescending { etat.colonne(it) + (etat.taille - 1 - etat.rangee(it)) }.firstOrNull { k ->
        val (cx, cy) = p.centre(etat.colonne(k), etat.rangee(k))
        val dx = px - cx
        val dy = py - (cy - SILHOUETTE_Y)
        dx * dx + dy * dy <= (SILHOUETTE_R + 4f) * (SILHOUETTE_R + 4f)
    }?.let { return it }
    val visee = p.caseSous(px, py)?.let { (x, y) -> y * etat.taille + x }
    if (visee != null) {
        val (cx, cy) = p.centre(etat.colonne(visee), etat.rangee(visee))
        if (abs(px - cx) / p.demiLargeur + abs(py - cy) / p.demiHauteur <= COEUR) return visee
    }
    data class Silhouette(val case: Int, val dy: Float, val r: Float)
    val silhouettes = etat.unites.map { Silhouette(it.case, TOUCHER_Y, TOUCHER_R) } +
        etat.monstres.map { Silhouette(it.case, TOUCHER_Y, TOUCHER_R) } +
        etat.villes.map { Silhouette(it.case, VILLE_Y, VILLE_R) }
    val devant = silhouettes.sortedByDescending { etat.colonne(it.case) + (etat.taille - 1 - etat.rangee(it.case)) }.firstOrNull { s ->
        val (cx, cy) = p.centre(etat.colonne(s.case), etat.rangee(s.case))
        val dx = px - cx
        val dy = py - (cy - s.dy)
        dx * dx + dy * dy <= s.r * s.r
    }
    return devant?.case ?: visee
}

/**
 * Un élément d'interface posé sur le plateau absorbe le toucher (D-56, T1) : sans cela, toucher le
 * fond d'un panneau, un nom ou un chiffre agissait sur la case cachée dessous. Ses boutons gardent
 * leur toucher : ils le reçoivent avant lui.
 */
internal fun androidx.compose.ui.Modifier.absorbeToucher(): androidx.compose.ui.Modifier =
    this.then(androidx.compose.ui.Modifier.pointerInput(Unit) { detectTapGestures { } })
