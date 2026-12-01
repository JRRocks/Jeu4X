package fr.jeu4x.app.plateau

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Contrastes WCAG de l'habillage de chaque thème présent dans l'APK (D-41), de jour et en mode sombre.
 * Seuils : 4,5:1 pour le texte courant, 3:1 pour les grands textes (« Fin du tour », « Attaquer »).
 * Les libellés inactifs sont volontairement pâles (WCAG les exempte).
 */
@RunWith(AndroidJUnit4::class)
class ContrastesThemesTest {
    private val assets = ApplicationProvider.getApplicationContext<Context>().assets

    private fun rapport(a: Color, b: Color): Double {
        val la = a.luminance().toDouble(); val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun `chaque theme passe les seuils WCAG`() {
        val echecs = ArrayList<String>()
        for (t in Themes.disponibles(assets)) {
            val h = Habillage.lire(assets, t.id)
            for ((palette, c) in listOf("jour" to h.jour, "sombre" to h.nuit)) {
                fun verifier(nom: String, texte: Color, fond: Color, seuil: Double) {
                    val r = rapport(texte, fond)
                    if (r < seuil) echecs.add("${t.id}, $palette, $nom : %.2f:1 (seuil %.1f)".format(r, seuil))
                }
                verifier("texte / panneau", c.texte, c.panneau, 4.5)
                verifier("secondaire / panneau", c.secondaire, c.panneau, 4.5)
                verifier("vivres / panneau", c.vivres, c.panneau, 4.5)
                verifier("texte / bouton", c.texte, c.bouton, 4.5)
                // D-55 : nom et prix d'une unité trop chère, grisés sur sa carte.
                verifier("secondaire / bouton (carte grisée)", c.secondaire, c.bouton, 4.5)
                verifier("texte sur le fond, haut", c.texteSurFond, c.fondHaut, 4.5)
                verifier("texte sur le fond, bas", c.texteSurFond, c.fondBas, 4.5)
                verifier("Fin du tour (grand texte)", c.surAccent, c.accent, 3.0)
                verifier("Attaquer (grand texte)", c.surAttaque, c.attaque, 3.0)
            }
        }
        assertTrue(echecs.joinToString("\n"), echecs.isEmpty())
    }
}
