# Thème Voxel (DB-006, D-41)

Style du jeu choisi par l'utilisateur : tout est fait de petits cubes. Produit par S6.2.

| Chemin | Contenu |
|---|---|
| `sprites/jour/192/`, `sprites/nuit/192/` | 86 sprites chacun, WebP sans perte, 192 × 240, et leur `sprites.json` |
| `icones/96/` | 55 icônes de l'interface en voxels, WebP sans perte, mêmes noms qu'`art/icones/`, et `icones.json` |
| `theme.json` | Interface : police, couleurs jour et nuit, formes, éléments, icônes, contrastes |
| `scripts/voxel.py` | Les modèles en voxels (case, unités, villes, merveilles, monstres…) |
| `scripts/rendu_voxel.py` | Le rendu : `python rendu_voxel.py --palette jour|nuit --taille 192 [--seul nom]` |
| `scripts/icones_voxel.py` | Les icônes : les modèles d'`art/blender/icones.py` passés en voxels ; `--taille 64` ou `128` au besoin |
| `scripts/planche.py` | Planche de contrôle (toutes les pièces et un petit plateau monté) : `python planche.py <dossier du thème> <sortie.png>` |

## Contrat

Celui d'`art/README.md`, sans changement : caméra, ancre `(taille/2 ; 0,85 taille)`, soleil de l'avant-gauche, ombre sur sa propre case, mêmes noms de sprites et même ordre de dessin. `rendu_voxel.py` reprend la caméra et la lumière d'`art/blender/lib.py`. Seul le format change (PE-04) : WebP sans perte au lieu de PNG.

- Épaisseur de case : 0,24 (deux couches de voxels de 0,12) ; voxel du sol 1/8 de case, voxel des objets 1/16.
- Les cases se touchent sans joint : le plateau forme une seule île.
- Nuit (mode sombre) : palette plus sombre, lune bleutée, fenêtres allumées, yeux des monstres lumineux ; les monstres ont leur contour clair.
- Clans distingués par la forme autant que par la couleur : coiffe (cornes, créneaux, pointe étoilée, plume) et monument de ville dès la taille 3 (totem à cornes, tour crénelée, observatoire, moulin).
- Autres tailles : `--taille 96` ou `--taille 288` (dossier `sprites/<palette>/<taille>/`).

Commande : Blender 5.x en module Python (`pip install bpy`) et Pillow ; Cycles sur processeur, 32 échantillons, débruitage. Environ une minute par palette.
