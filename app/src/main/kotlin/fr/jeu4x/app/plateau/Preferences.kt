package fr.jeu4x.app.plateau

import java.io.File

/** Réglages de l'application, gardés d'une ouverture à l'autre. */
data class Preferences(
    val bruitages: Boolean = true,
    val musique: Boolean = true,
    /** Vitesse de l'ordinateur : 0 posé, 1 normal, 2 rapide. */
    val vitesse: Int = 1,
    val animations: Boolean = true,
    /** Thème visuel (D-41) ; vide : le thème par défaut de l'application. */
    val theme: String = "",
    /** Essais d'animation (D-49, version d'essai seulement) : variante 0 = A, 1 = B, 2 = C. */
    val anCombat: Int = 0,
    val anMort: Int = 1,
    val anCases: Int = 1,
) {
    /** Pause après une action visible de l'ordinateur, en millisecondes. */
    val pause get() = when (vitesse) { 0 -> 420L; 2 -> 90L; else -> 220L }

    fun versTexte() = "bruitages=$bruitages\nmusique=$musique\nvitesse=$vitesse\nanimations=$animations\ntheme=$theme\nanCombat=$anCombat\nanMort=$anMort\nanCases=$anCases\n"

    companion object {
        fun depuisTexte(t: String): Preferences {
            val m = t.lineSequence().filter { '=' in it }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
            val d = Preferences()
            return Preferences(
                bruitages = m["bruitages"]?.toBooleanStrictOrNull() ?: d.bruitages,
                musique = m["musique"]?.toBooleanStrictOrNull() ?: d.musique,
                vitesse = m["vitesse"]?.toIntOrNull()?.coerceIn(0, 2) ?: d.vitesse,
                animations = m["animations"]?.toBooleanStrictOrNull() ?: d.animations,
                theme = m["theme"]?.filter { it.isLetterOrDigit() || it == '-' || it == '_' } ?: d.theme,
                anCombat = m["anCombat"]?.toIntOrNull()?.coerceIn(0, 2) ?: d.anCombat,
                anMort = m["anMort"]?.toIntOrNull()?.coerceIn(0, 2) ?: d.anMort,
                anCases = m["anCases"]?.toIntOrNull()?.coerceIn(0, 2) ?: d.anCases,
            )
        }
    }
}

class FichierPreferences(private val fichier: File?) {
    fun lire(): Preferences = fichier?.takeIf { it.exists() }?.let { runCatching { Preferences.depuisTexte(it.readText()) }.getOrNull() } ?: Preferences()
    fun ecrire(p: Preferences) {
        val f = fichier ?: return
        runCatching { f.parentFile?.mkdirs(); f.writeText(p.versTexte()) }
    }
}
