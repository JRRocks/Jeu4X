package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Etat

/** Ce qui s'anime entre deux états affichés : déplacements et effets sur des cases. */
data class Evenements(
    /** Case d'arrivée → case de départ, pour les unités qui ont bougé. */
    val mouvements: Map<Int, Int> = emptyMap(),
    val effets: List<Effet> = emptyList(),
    /** Attaques (D-49) : case de l'attaquant → case de la cible. */
    val attaques: List<Pair<Int, Int>> = emptyList(),
) {
    val vide get() = mouvements.isEmpty() && effets.isEmpty()
}

/**
 * Durée d'une animation du plateau (D-49), en millisecondes : combat 900, mort 700, un pas 170,
 * effet simple 520, glissé 220 ; × 1,25 en vitesse « Posée », × 0,55 en « Rapide ».
 */
fun dureeAnimation(ev: Evenements, pas: Int, vitesse: Int): Long {
    if (ev.vide) return 0
    val base = when {
        ev.attaques.isNotEmpty() -> 900
        ev.effets.any { it.genre == GenreEffet.DETRUITE } -> 700
        ev.mouvements.isNotEmpty() && pas > 1 -> 170 * pas + 80
        ev.effets.isNotEmpty() -> 520
        else -> 220
    }
    val k = when (vitesse) { 0 -> 1.25; 2 -> 0.55; else -> 1.0 }
    return (base * k).toLong()
}

enum class GenreEffet { DEGATS, DETRUITE, CAPTURE, CROISSANCE, CONSTRUCTION, RUINE }

/** Un effet sur une case ; [valeur] : les dégâts, ou le joueur concerné ; [type] : l'unité détruite (D-49). */
data class Effet(val case: Int, val genre: GenreEffet, val valeur: Int = 0, val type: Int = -1)

/**
 * Compare deux états vus par le même joueur et en tire les animations (calcul pur, testé sans écran).
 * Une unité qui quitte une case et une autre du même joueur et du même type qui apparaît ailleurs :
 * c'est un déplacement (la plus proche d'abord).
 */
fun evenements(avant: Etat, apres: Etat): Evenements {
    if (avant.taille != apres.taille) return Evenements()
    val mouvements = HashMap<Int, Int>()
    val effets = ArrayList<Effet>()
    val parties = avant.unites.filter { u -> apres.unites.none { it.case == u.case && it.joueur == u.joueur && it.type == u.type } }.toMutableList()
    val arrivees = apres.unites.filter { u -> avant.unites.none { it.case == u.case && it.joueur == u.joueur && it.type == u.type } }
    for (a in arrivees) {
        val d = parties.filter { it.joueur == a.joueur && it.type == a.type }.minByOrNull { apres.distance(it.case, a.case) } ?: continue
        // Une unité produite apparaît sans venir de loin : au-delà de 3 cases, ce n'est pas elle.
        if (apres.distance(d.case, a.case) > 3) continue
        parties.remove(d)
        mouvements[a.case] = d.case
        if (a.pv < d.pv) effets.add(Effet(a.case, GenreEffet.DEGATS, d.pv - a.pv))
    }
    // Vue avant ou après : une unité du joueur qui meurt emporte sa vision avec elle (mort de nuit sans animation, 2026-12-01).
    val vue = { c: Int -> avant.visibilite.getOrNull(c) == fr.jeu4x.app.moteur.Visibilite.VISIBLE || apres.visibilite.getOrNull(c) == fr.jeu4x.app.moteur.Visibilite.VISIBLE }
    for (d in parties) if (vue(d.case)) effets.add(Effet(d.case, GenreEffet.DETRUITE, d.joueur, d.type.ordinal))
    // Monstres de nuit blessés ou abattus (D-49) : la cible d'une attaque peut être l'un d'eux.
    for (m in avant.monstres) {
        val n = apres.monstres.firstOrNull { it.case == m.case && it.id == m.id }
        if (n == null) { if (vue(m.case)) effets.add(Effet(m.case, GenreEffet.DETRUITE, -2, 100 + m.id)) }
        else if (n.pv < m.pv) effets.add(Effet(m.case, GenreEffet.DEGATS, m.pv - n.pv))
    }
    for (u in apres.unites) {
        val v = avant.unites.firstOrNull { it.case == u.case && it.joueur == u.joueur && it.type == u.type } ?: continue
        if (u.pv < v.pv) effets.add(Effet(u.case, GenreEffet.DEGATS, v.pv - u.pv))
    }
    for (v in apres.villes) {
        val w = avant.villes.firstOrNull { it.case == v.case } ?: continue
        when {
            w.joueur != v.joueur -> effets.add(Effet(v.case, GenreEffet.CAPTURE, v.joueur))
            v.niveau > w.niveau -> effets.add(Effet(v.case, GenreEffet.CROISSANCE, v.joueur))
            v.batiments != w.batiments -> effets.add(Effet(v.case, GenreEffet.CONSTRUCTION, v.joueur))
        }
    }
    // Une ruine fouillée : elle disparaît d'une case vue.
    for (c in avant.ruines.indices) if (avant.ruines[c] && !apres.ruines.getOrElse(c) { true }) effets.add(Effet(c, GenreEffet.RUINE))
    // Une attaque (D-49) : une unité qui vient d'attaquer, et la cible blessée ou détruite la plus proche.
    val attaques = ArrayList<Pair<Int, Int>>()
    for (u in apres.unites) {
        val v = avant.unites.firstOrNull { it.case == u.case && it.joueur == u.joueur && it.type == u.type }
            ?: mouvements[u.case]?.let { de -> avant.unites.firstOrNull { it.case == de } } ?: continue
        if (!u.aAttaque || v.aAttaque) continue
        val cible = effets.filter { (it.genre == GenreEffet.DEGATS || it.genre == GenreEffet.DETRUITE) && it.case != u.case }
            .minByOrNull { apres.distance(it.case, u.case) } ?: continue
        attaques.add(u.case to cible.case)
    }
    // Les coups des monstres de nuit : un monstre resté en place, voisin d'une unité blessée ou détruite
    // que personne d'autre n'a frappée.
    // (Les blessures d'un attaquant sont la riposte de sa cible : elles ne viennent pas d'un monstre.)
    val frappees = attaques.flatMap { listOf(it.first, it.second) }.toSet()
    for (eff in effets) {
        if ((eff.genre != GenreEffet.DEGATS && eff.genre != GenreEffet.DETRUITE) || eff.case in frappees) continue
        if (eff.genre == GenreEffet.DETRUITE && eff.valeur == -2) continue
        if (apres.monstres.any { it.case == eff.case } || avant.monstres.any { it.case == eff.case }) continue
        val m = avant.monstres.filter { m -> apres.monstres.any { it.case == m.case } && avant.distance(m.case, eff.case) == 1 }.firstOrNull() ?: continue
        attaques.add(m.case to eff.case)
    }
    return Evenements(mouvements, effets, attaques)
}
