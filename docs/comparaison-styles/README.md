# Comparaison des styles (S6.6)

Session S6.6, branche `s6-6-comparaison`, préfixe `DC-`. Mission : `MISSION.md`.

| Fichier | Contenu |
|---|---|
| `MISSION.md` | La mission, écrite par la session maître |
| `grille.md` | Les sept critères, leurs poids, comment chacun se mesure |
| `sources.md` | Les sources qui fondent la grille |
| `source/comparer.py` | Outils : planche contact, vue à 6 pouces, daltonisme, écarts entre clans, contrastes |
| `etalonnage/` | La grille appliquée aux captures de l'essai 0.1.48, point de départ à dépasser |
| `JOURNAL.md` | Journal de la session |
| `comparaison.md` | La note des vingt styles, la sélection classée (huit styles) et la recommandation |
| `planches/` | Planches contact : les vingt styles de jour, de nuit, et la sélection |

## Images

| Image | Ce qu'elle montre |
|---|---|
| `etalonnage/0.1.48-jour-daltonisme.png` | Essai 0.1.48, tour 2 : normale, protanopie, deutéranopie, tritanopie, gris, gris flou |
| `etalonnage/0.1.48-nuit-daltonisme.png` | Essai 0.1.48, première nuit : mêmes six vues |
| `planches/tous-jour.png` | Les vingt styles (DA-034 à DA-043, DB-001 à DB-010), scène de jour |
| `planches/tous-nuit.png` | Les vingt styles, scène de nuit |
| `planches/selection.png` | Les huit styles retenus, dans l'ordre du classement, jour et nuit |

## Lancer les outils

Python 3 avec numpy et Pillow. Aide complète : `python3 source/comparer.py -h`.
