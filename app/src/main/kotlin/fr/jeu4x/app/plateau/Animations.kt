package fr.jeu4x.app.plateau

import fr.jeu4x.app.moteur.Etat

/** Ce qui s'anime entre deux états affichés : déplacements et effets sur des cases. */
data class Evenements(
    /** Case d'arrivée → case de départ, pour les unités qui ont bougé. */
    val mouvements: Map<Int, Int> = emptyMap(),
    val effets: List<Effet> = emptyList(),
) {
    val vide get() = mouvements.isEmpty() && effets.isEmpty()
}

enum class GenreEffet { DEGATS, DETRUITE, CAPTURE, CROISSANCE, CONSTRUCTION, RUINE }

/** Un effet sur une case ; [valeur] : les dégâts, ou le joueur concerné. */
data class Effet(val case: Int, val genre: GenreEffet, val valeur: Int = 0)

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
    for (d in parties) if (apres.visibilite.getOrNull(d.case) == fr.jeu4x.app.moteur.Visibilite.VISIBLE) effets.add(Effet(d.case, GenreEffet.DETRUITE, d.joueur))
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
    return Evenements(mouvements, effets)
}
