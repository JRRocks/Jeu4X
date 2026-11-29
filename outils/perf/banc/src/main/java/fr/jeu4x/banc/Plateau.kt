package fr.jeu4x.banc

import kotlin.random.Random

/** Plateau de mesure : mêmes cases et mêmes objets pour le rendu par images et pour la 3D. */
class Plateau(val n: Int, objetsDisponibles: List<String>) {
    val terrain = Array(n * n) { "" }
    val objet = Array<String?>(n * n) { null }

    init {
        val r = Random(42)
        val types = listOf("P", "P", "P", "F", "F", "C", "M", "E")
        for (k in 0 until n * n) {
            terrain[k] = "terrain_" + types[r.nextInt(types.size)]
            if (terrain[k] != "terrain_E" && r.nextInt(4) == 0) objet[k] = objetsDisponibles[r.nextInt(objetsDisponibles.size)]
        }
    }

    companion object {
        /** Objets posés sur les cases : unités, villes, exploitations, merveilles, monstres. */
        fun objetsParmi(noms: Collection<String>) =
            noms.filter { !it.startsWith("terrain_") && it != "nuage" }.sorted()
    }
}
