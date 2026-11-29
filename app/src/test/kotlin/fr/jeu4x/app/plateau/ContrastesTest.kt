package fr.jeu4x.app.plateau

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Contrastes WCAG de l'interface (version complète, critère « solide ») : chaque paire texte/fond,
 * de jour (Jour franc), en mode sombre (palette Nuit) et pendant la nuit du jeu (panneaux inchangés).
 * Seuils : 4,5:1 pour le texte, 3:1 pour les grands textes (18 sp, ou 14 sp en gras) et les boutons pleins.
 * Les couleurs sont celles du code (`EcranPartie`, `Theme`, `EcranMenuPrincipal`) ; une couleur à
 * transparence est d'abord mêlée à son fond.
 */
class ContrastesTest {
    private data class Paire(val nom: String, val texte: Long, val fond: Long, val grand: Boolean = false, val alpha: Float = 1f)

    private fun lum(c: Long): Double {
        fun v(x: Long): Double { val s = x / 255.0; return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4) }
        return 0.2126 * v(c shr 16 and 0xFF) + 0.7152 * v(c shr 8 and 0xFF) + 0.0722 * v(c and 0xFF)
    }

    private fun meler(c: Long, fond: Long, a: Float): Long {
        fun m(k: Int) = (((c shr k and 0xFF) * a + (fond shr k and 0xFF) * (1 - a)).toLong()) shl k
        return m(16) or m(8) or m(0)
    }

    private fun rapport(t: Long, f: Long): Double { val a = lum(t); val b = lum(f); return (max(a, b) + 0.05) / (min(a, b) + 0.05) }

    private val paires = listOf(
        // Panneaux et barre du haut (guide S6 § 2, « Interface »).
        Paire("texte / panneau, jour", 0x1C1E24, 0xFFFFFF), Paire("texte / panneau, sombre", 0xEEF1F5, 0x1C212A),
        Paire("secondaire / panneau, jour", 0x555B66, 0xFFFFFF), Paire("secondaire / panneau, sombre", 0xA9B1BD, 0x1C212A),
        Paire("vivres / panneau, jour", 0x8A5A00, 0xFFFFFF), Paire("vivres / panneau, sombre", 0xFFE14A, 0x1C212A),
        // Boutons carrés.
        Paire("bouton carré, jour", 0x1C1E24, 0xF7F4EC), Paire("bouton carré, sombre", 0xEEF1F5, 0x101318),
        // « Fin du tour », boutons pleins du thème, pastilles choisies.
        Paire("Fin du tour, jour", 0xFFFFFF, 0x1F5FBF, grand = true), Paire("Fin du tour, sombre", 0x0B1220, 0x7CC4FF, grand = true),
        Paire("bouton plein, jour", 0xFFFFFF, 0x1F5FBF), Paire("bouton plein, sombre", 0x0B1220, 0x7CC4FF),
        Paire("Attaquer, jour", 0xFFFFFF, 0xB3261E, grand = true), Paire("Attaquer, sombre", 0x0B1220, 0xFF8A80, grand = true),
        // Boutons à contour : texte de la couleur principale sur la surface.
        Paire("bouton à contour, jour", 0x1F5FBF, 0xFFFFFF), Paire("bouton à contour, sombre", 0x7CC4FF, 0x1C212A),
        // Sur la table (carnet, réglages, aide), les boutons à contour ont un fond de surface : voir ci-dessus.
        // Accueil, réglage, carnet, aide : textes sur la table.
        Paire("texte / table, jour", 0x1C1E24, 0xE2C9A0), Paire("texte / table, sombre", 0xEEF1F5, 0x0C1018),
        Paire("version / table, jour", 0x1C1E24, 0xE2C9A0, alpha = 0.7f), Paire("version / table, sombre", 0xEEF1F5, 0x0C1018, alpha = 0.7f),
        Paire("texte secondaire des cartes, jour", 0x1C1E24, 0xFFFFFF, alpha = 0.7f), Paire("texte secondaire des cartes, sombre", 0xEEF1F5, 0x1C212A, alpha = 0.7f),
        // Arbre d'évolution : avancée acquise.
        Paire("avancée acquise", 0xFFFFFF, VERT_ACQUISE),
        // Bulle du guide, annonces de la nuit, fin de partie : texte sur panneau (déjà ci-dessus).
    )

    @Test
    fun `chaque paire texte fond passe le seuil WCAG`() {
        val echecs = paires.mapNotNull { p ->
            val t = if (p.alpha < 1f) meler(p.texte, p.fond, p.alpha) else p.texte
            val r = rapport(t, p.fond)
            val seuil = if (p.grand) 3.0 else 4.5
            if (r < seuil) "${p.nom} : %.2f:1 (seuil %.1f)".format(r, seuil) else null
        }
        assertTrue(echecs.joinToString("\n"), echecs.isEmpty())
    }
}
