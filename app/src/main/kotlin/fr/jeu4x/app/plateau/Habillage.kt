package fr.jeu4x.app.plateau

import android.content.res.AssetManager
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/**
 * Couleurs de l'interface pour une palette (jour franc, ou mode sombre du téléphone, D-33).
 * Les noms suivent le `theme.json` de S6.2 (Voxel, D-41) : `fond_haut`, `panneau`, `bouton`, `fin_du_tour`…
 */
data class CouleursInterface(
    val fondHaut: Color, val fondBas: Color, val texteSurFond: Color,
    val panneau: Color, val panneauClair: Color, val panneauSombre: Color,
    val texte: Color, val secondaire: Color, val gain: Color, val vivres: Color,
    val bouton: Color, val boutonClair: Color, val boutonSombre: Color,
    val boutonInactif: Color, val texteInactif: Color,
    val accent: Color, val accentClair: Color, val accentSombre: Color, val surAccent: Color,
    val attaque: Color, val surAttaque: Color,
    /** Teinte posée sur les icônes de l'interface (Voxel : jaune), ou `null` pour les garder telles quelles. */
    val icone: Color?,
)

/** Bandes floues, en fraction de la hauteur de l'écran : en haut jusqu'à `finHaut`, en bas dès `debutBas`. */
data class FlouBords(val finHaut: Float, val debutBas: Float, val fondu: Float)

/**
 * Habillage d'un thème (D-41) : couleurs de jour et de nuit, rayon des coins, biseau des blocs,
 * majuscules des libellés, police. Lu dans `assets/themes/<id>/theme.json` ; les clés absentes
 * gardent les valeurs du thème « facettes » (guide de S6, § 2 et § 10).
 */
data class Habillage(
    val id: String,
    val jour: CouleursInterface,
    val nuit: CouleursInterface,
    /** Rayon des cartes et des boutons (0 : blocs carrés du Voxel). */
    val rayon: Dp,
    /** Blocs biseautés : liseré clair en haut à gauche, sombre en bas à droite (Voxel). */
    val biseau: Boolean,
    /** Libellés des boutons, de « Tour » et de « Fin du tour » en majuscules. */
    val majuscules: Boolean,
    /** Police du thème, ou `null` pour Fredoka. */
    val police: FontFamily?,
    /** Police des titres (numéro du tour, ressources, « Fin du tour ») : Limelight, petites capitales… */
    val policeTitre: FontFamily? = null,
    /** Cases sur la largeur de l'écran au lancement (Jouet de bois : 4,4), ou `null` pour le cadrage commun. */
    val casesParLargeur: Float? = null,
    /** Bandes de l'écran où les pièces fixes sont dessinées floues (Miniature dorée). */
    val flouBords: FlouBords? = null,
) {
    fun couleurs(nuitTelephone: Boolean) = if (nuitTelephone) nuit else jour

    companion object {
        private fun c(v: Long) = Color(0xFF000000 or v)

        /** Le style validé de l'essai 0.1.48 (D-37), thème de secours. */
        val FACETTES = Habillage(
            id = "facettes",
            jour = CouleursInterface(
                fondHaut = c(0xE2C9A0), fondBas = c(0xE2C9A0), texteSurFond = c(0x1C1E24),
                panneau = c(0xFFFFFF), panneauClair = c(0xFFFFFF), panneauSombre = c(0xD9D3C4),
                texte = c(0x1C1E24), secondaire = c(0x555B66), gain = c(0x555B66), vivres = c(0x8A5A00),
                bouton = c(0xF7F4EC), boutonClair = c(0xD9D3C4), boutonSombre = c(0xD9D3C4),
                boutonInactif = c(0xF7F4EC), texteInactif = c(0x555B66).copy(alpha = 0.5f),
                accent = c(0x1F5FBF), accentClair = c(0x1F5FBF), accentSombre = c(0x1F5FBF), surAccent = c(0xFFFFFF),
                attaque = c(0xB3261E), surAttaque = c(0xFFFFFF), icone = null,
            ),
            nuit = CouleursInterface(
                fondHaut = c(0x0C1018), fondBas = c(0x0C1018), texteSurFond = c(0xEEF1F5),
                panneau = c(0x1C212A), panneauClair = c(0x1C212A), panneauSombre = c(0x2C3440),
                texte = c(0xEEF1F5), secondaire = c(0xA9B1BD), gain = c(0xA9B1BD), vivres = c(0xFFE14A),
                bouton = c(0x101318), boutonClair = c(0x2C3440), boutonSombre = c(0x2C3440),
                boutonInactif = c(0x101318), texteInactif = c(0xA9B1BD).copy(alpha = 0.5f),
                accent = c(0x7CC4FF), accentClair = c(0x7CC4FF), accentSombre = c(0x7CC4FF), surAccent = c(0x0B1220),
                attaque = c(0xFF8A80), surAttaque = c(0x0B1220), icone = null,
            ),
            rayon = 16.dp, biseau = false, majuscules = false, police = null,
        )

        private fun couleur(o: JSONObject?, cle: String, defaut: Color): Color {
            val t = o?.optString(cle).orEmpty()
            if (!t.startsWith("#") || t.length != 7) return defaut
            return t.substring(1).toLongOrNull(16)?.let { c(it) } ?: defaut
        }

        private fun lireCouleurs(o: JSONObject?, d: CouleursInterface) = CouleursInterface(
            fondHaut = couleur(o, "fond_haut", d.fondHaut), fondBas = couleur(o, "fond_bas", d.fondBas),
            texteSurFond = couleur(o, "texte_sur_fond", d.texteSurFond),
            panneau = couleur(o, "panneau", d.panneau), panneauClair = couleur(o, "panneau_clair", d.panneauClair),
            panneauSombre = couleur(o, "panneau_sombre", d.panneauSombre),
            texte = couleur(o, "texte", d.texte), secondaire = couleur(o, "texte_secondaire", d.secondaire),
            gain = couleur(o, "gain", d.gain), vivres = couleur(o, "vivres", couleur(o, "texte", d.vivres)),
            bouton = couleur(o, "bouton", d.bouton), boutonClair = couleur(o, "bouton_clair", d.boutonClair),
            boutonSombre = couleur(o, "bouton_sombre", d.boutonSombre),
            boutonInactif = couleur(o, "bouton_inactif", d.boutonInactif), texteInactif = couleur(o, "texte_inactif", d.texteInactif),
            accent = couleur(o, "fin_du_tour", d.accent), accentClair = couleur(o, "fin_du_tour_clair", d.accentClair),
            accentSombre = couleur(o, "fin_du_tour_sombre", d.accentSombre), surAccent = couleur(o, "texte_fin_du_tour", d.surAccent),
            attaque = couleur(o, "attaque", d.attaque), surAttaque = couleur(o, "texte_attaque", d.surAttaque),
            icone = if (o?.has("icone") == true) couleur(o, "icone", Color.White) else d.icone,
        )

        private fun contraste(a: Color, b: Color): Float {
            val la = a.luminance() + 0.05f
            val lb = b.luminance() + 0.05f
            return maxOf(la, lb) / minOf(la, lb)
        }

        /**
         * Format des thèmes de S6 (Jouet de bois, Miniature dorée) : `surface`, `texte_2`, `bouton`
         * (le bouton principal), `bouton_2` (les autres), fond du plateau dans `plateau.fond`.
         */
        private fun lireCouleursS6(o: JSONObject?, fond: String?, d: CouleursInterface): CouleursInterface {
            val f = couleur(JSONObject().put("f", fond ?: ""), "f", d.fondBas)
            val texte = couleur(o, "texte", d.texte)
            val secondaire = couleur(o, "texte_2", d.secondaire)
            val boutonPrincipal = couleur(o, "bouton", d.accent)
            // Texte posé sur le fond du plateau : le texte ou la surface, celui qui tranche le mieux.
            val surface = couleur(o, "surface", d.panneau)
            val surFond = if (contraste(texte, f) >= contraste(surface, f)) texte else surface
            return CouleursInterface(
                fondHaut = f, fondBas = f, texteSurFond = surFond,
                panneau = couleur(o, "surface", d.panneau), panneauClair = couleur(o, "surface_2", d.panneauClair),
                panneauSombre = couleur(o, "bord", d.panneauSombre),
                texte = texte, secondaire = secondaire, gain = secondaire, vivres = texte,
                bouton = couleur(o, "bouton_2", d.bouton), boutonClair = couleur(o, "surface_2", d.boutonClair),
                boutonSombre = couleur(o, "ligne", d.boutonSombre),
                boutonInactif = couleur(o, "bouton_2", d.boutonInactif), texteInactif = couleur(o, "desactive", d.texteInactif),
                accent = boutonPrincipal, accentClair = boutonPrincipal, accentSombre = couleur(o, "bouton_bord", boutonPrincipal),
                surAccent = couleur(o, "bouton_texte", d.surAccent),
                attaque = d.attaque, surAttaque = d.surAttaque, icone = null,
            )
        }

        /** Lit l'habillage d'un thème ; un thème sans `theme.json` lisible garde celui de « facettes ». */
        fun lire(assets: AssetManager, id: String): Habillage = runCatching {
            val o = JSONObject(assets.open("themes/$id/theme.json").bufferedReader().use { it.readText() })
            val couleurs = o.optJSONObject("couleurs")
            val formes = o.optJSONObject("formes")
            val police = o.optJSONObject("police")
            val polices = assets.list("themes/$id/polices").orEmpty()
                // Robolectric rend les chemins complets, sous-dossiers compris : seules les polices du dossier lui-même.
                .map { it.removePrefix("themes/$id/polices/") }.filter { it.endsWith(".ttf") && '/' !in it }
            val famille = if (polices.isEmpty()) null else FontFamily(
                polices.map { f ->
                    val poids = when {
                        f.contains("SemiBold") || f.contains("600") -> FontWeight.SemiBold
                        f.contains("Bold") || f.contains("700") -> FontWeight.Bold
                        f.contains("800") -> FontWeight.ExtraBold
                        f.contains("500") -> FontWeight.Medium
                        else -> FontWeight.Normal
                    }
                    Font("themes/$id/polices/$f", assets, poids)
                },
            )
            // Police des titres : `police.titres` (Art déco) ou `police.petites_capitales` (Faïence).
            val titre = (police?.optJSONObject("titres") ?: police?.optJSONObject("petites_capitales"))
                ?.optJSONArray("fichiers")?.optString(0)?.takeIf { it.endsWith(".ttf") }
                ?.let { f -> runCatching { assets.open("themes/$id/polices/$f").close(); FontFamily(Font("themes/$id/polices/$f", assets)) }.getOrNull() }
            val plateau = o.optJSONObject("plateau")
            val cases = plateau?.optDouble("cases_par_largeur", Double.NaN)?.takeIf { !it.isNaN() && it > 1.0 }?.toFloat()
            val flou = plateau?.optJSONObject("flou_bords")?.let { f ->
                val haut = f.optJSONArray("bande_haute")
                val bas = f.optJSONArray("bande_basse")
                if (haut == null || bas == null) null
                else FlouBords(haut.optDouble(1, 0.0).toFloat(), bas.optDouble(0, 1.0).toFloat(), f.optDouble("fondu", 0.06).toFloat().coerceAtLeast(0.01f))
            }
            val formatS6 = couleurs?.optJSONObject("jour")?.has("surface") == true
            val fondS6 = o.optJSONObject("plateau")?.optJSONObject("fond")
            Habillage(
                id = id,
                jour = if (formatS6) lireCouleursS6(couleurs?.optJSONObject("jour"), fondS6?.optString("jour"), FACETTES.jour)
                else lireCouleurs(couleurs?.optJSONObject("jour"), FACETTES.jour),
                nuit = if (formatS6) lireCouleursS6(couleurs?.optJSONObject("nuit"), fondS6?.optString("nuit"), FACETTES.nuit)
                else lireCouleurs(couleurs?.optJSONObject("nuit"), FACETTES.nuit),
                rayon = (formes?.optDouble(if (formatS6) "rayon_bouton_dp" else "rayon_coins", 16.0) ?: 16.0).toFloat().dp,
                // « biseau » : un objet (épaisseur, côtés) ou `true` ; `false` ou absent, pas de biseau.
                biseau = formes?.opt("biseau").let { it is JSONObject || it == true },
                majuscules = (police?.optJSONArray("majuscules")?.length() ?: 0) > 0,
                police = famille,
                policeTitre = titre,
                casesParLargeur = cases,
                flouBords = flou,
            )
        }.getOrDefault(FACETTES)
    }
}

/** L'habillage du thème en cours, fourni par l'écran principal. */
val LocalHabillage = staticCompositionLocalOf { Habillage.FACETTES }
