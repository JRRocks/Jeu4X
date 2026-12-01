# Performances (S7)

Tests de performance de Jeu4X : poids de l'APK, mémoire, fluidité, autonomie. Session S7, branche `s7-performances`, préfixe `PE-`.

| Fichier | Contenu |
|---|---|
| `MISSION.md` | La mission de S7 |
| `allegement-apk.md` | Mission 2 : alléger l'APK sans rien changer à l'écran (PE-08 à PE-12) |
| `animations.md` | Mission 3 : poids des animations Blender (PE-13 à PE-15) |
| `comparaison-rendu.md` | Mission 1 : images rendues à l'avance, 3D sur le téléphone, ou le mélange. Tableau résumé, détail, recommandation |
| `mesures/` | Les mesures brutes (JSON) : inventaire des images, rendus Blender, modèles, essai à l'émulateur |
| `sources.md` | Sources consultées, avec lien et date |
| `JOURNAL.md` | Journal de S7 |

## Outils (`outils/perf/`)

| Outil | Rôle | Commande |
|---|---|---|
| `inventaire.py` | Poids PNG / WebP et mémoire décodée des images du jeu (PC) | `python3 outils/perf/inventaire.py --echantillons DOSSIER > mesures.json` (plusieurs minutes) |
| `echantillons_blender.py` | Triangles de chaque modèle ; rendus « angle × moment de la journée » chronométrés | `python outils/perf/echantillons_blender.py --sortie DOSSIER` (bpy 5.3) |
| `exporter_modeles.py` | Modèles du jeu pour l'APK de mesure (`banc/actifs/modeles.bin`) | `python outils/perf/exporter_modeles.py --sortie DOSSIER` (bpy 5.3) |
| `teinte_vs_rendu.py` | Écart entre une teinte posée sur le rendu « jour » et un vrai rendu d'un autre moment | `python3 outils/perf/teinte_vs_rendu.py DOSSIER` |
| `matrice.py` | Tableau de la matrice d'images et de ses variantes | `python3 outils/perf/matrice.py` |
| `alleger.py` | Recompression WebP sans perte vérifiée au pixel, doublons exacts | `python3 outils/perf/alleger.py DOSSIER_ASSETS SORTIE > rapport.json` |
| `polices.py`, `preuve_polices.py`, `preuve_glyphes.py` | Réduction des polices et preuve de rendu (FreeType) | voir l'en-tête de chaque script |
| `comparer_captures.py` | Captures de deux essais à l'émulateur, au pixel près | `python3 outils/perf/comparer_captures.py A B` |
| `banc/` | APK de mesure `fr.jeu4x.banc` (images, images + teinte, 3D OpenGL ES ; en continu et une image par seconde) | `cd outils/perf/banc && ../../../gradlew assembleRelease` |
| `essai-banc.sh` | Essai du banc à l'émulateur (CI `.github/workflows/perf.yml`, commit marqué `[banc]` ; essai R8 : `[r8]`) | voir le workflow |

## APK de mesure : marche à suivre (3 gestes)

Pré-version `banc-0.<n>` (dernière : `banc-0.4`) des Releases du dépôt, fichier `Jeu4X-banc.0.<n>.apk`. Il s'installe à côté du jeu (identifiant `fr.jeu4x.banc`, clé d'essai publique).

1. Débrancher le chargeur, ouvrir « Jeu4X banc », toucher **Lancer**.
2. Poser le téléphone, écran allumé, 3 minutes (six mesures de 30 s).
3. Toucher **Copier les résultats** et coller le texte à la session maître.
