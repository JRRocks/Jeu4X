# Direction artistique, deuxième série (S6.2)

> Session S6.2, branche `s6-2-styles`, préfixe `DB-` (D-39). Mission : `MISSION.md`. Détail des styles : `catalogue.md`. Sources : `sources.md`. Journal : `JOURNAL.md`.

Dix styles visuels montrés sur la scène témoin de l'essai 0.1.48. Images PNG 1080 × 2400 (écran de téléphone entier), sans métadonnées.

## Images

| Image | Contenu |
|---|---|
| `DB-001/jour.png` | Pâte à modeler, scène témoin de jour (tour 1) |
| `DB-001/nuit.png` | Pâte à modeler, première nuit (tour 7), voile, halos, Rôdeur de brume et son antre |
| `DB-001/planche.png` | Pâte à modeler, planche des pièces |
| `DB-002/jour.png` | Ligne claire, jour |
| `DB-002/nuit.png` | Ligne claire, nuit |
| `DB-002/planche.png` | Ligne claire, planche |
| `DB-003/jour.png` | Taille-douce, jour |
| `DB-003/nuit.png` | Taille-douce, nuit |
| `DB-003/planche.png` | Taille-douce, planche |
| `DB-004/jour.png` | Vitrail, jour |
| `DB-004/nuit.png` | Vitrail, nuit |
| `DB-004/planche.png` | Vitrail, planche |
| `DB-005/jour.png` | Risographie, jour |
| `DB-005/nuit.png` | Risographie, nuit |
| `DB-005/planche.png` | Risographie, planche |
| `DB-006/jour.png` | Voxel, jour |
| `DB-006/nuit.png` | Voxel, nuit |
| `DB-006/planche.png` | Voxel, planche |
| `DB-007/jour.png` | Art déco, jour |
| `DB-007/nuit.png` | Art déco, nuit |
| `DB-007/planche.png` | Art déco, planche |
| `DB-008/jour.png` | Faïence, jour |
| `DB-008/nuit.png` | Faïence, nuit |
| `DB-008/planche.png` | Faïence, planche |
| `DB-009/jour.png` | Aquarelle, jour |
| `DB-009/nuit.png` | Aquarelle, nuit |
| `DB-009/planche.png` | Aquarelle, planche |
| `DB-010/jour.png` | Feutrine, jour |
| `DB-010/nuit.png` | Feutrine, nuit |
| `DB-010/planche.png` | Feutrine, planche |

Planche : les cinq terrains, une ville par clan en taille 1 et en taille 4 (capitale), une unité de chacun des quatre clans, le monstre et son antre (de nuit), le brouillard, puis un panneau et deux boutons de l'interface.

## Scripts (`source/`)

| Fichier | Rôle |
|---|---|
| `scene.json` | La scène témoin : terrain 8 × 8, lieux, unités, monstre, textes de l'interface, de jour et de nuit |
| `iso.js` | Moteur de dessin isométrique en SVG (projection 2:1 du plateau), modèles communs |
| `styles.js` | Les dix styles : palettes, peintres de faces, fonds, interface (CSS) |
| `ui.js` | L'interface commune (barre du haut, puces des clans, panneau du bas) et ses icônes |
| `page.html` | La page d'un écran : fond, plateau, interface ; et la planche des pièces |
| `rendu.js` | Rendu des vues par Playwright : `node rendu.js DB-002 jour,nuit,planche <sortie> [rendus Blender]` |
| `blender3d.py` | Styles 3D (DB-001, DB-006, DB-008, DB-010) : `python blender3d.py DB-001 plateau_jour|plateau_nuit|pieces <sortie>` |
