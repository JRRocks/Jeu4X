# Thème Art déco (DB-007, D-41)

Thème au choix du joueur, produit par S6.2 : une affiche de voyage des années trente. Les pièces ont des dégradés verticaux d'aérographe et des filets d'or. Les arbres sont des cyprès, les montagnes ont des facettes, les nuages forment des demi-cercles étagés.

| Chemin | Contenu |
|---|---|
| `sprites/jour/192/`, `sprites/nuit/192/` | 86 sprites chacun, WebP sans perte, 192 × 240, et leur `sprites.json` |
| `icones/96/` | 55 icônes de l'interface dans la matière du thème, WebP sans perte, mêmes noms qu'`art/icones/`, et `icones.json` |
| `polices/` | Josefin Sans SemiBold et Bold (lues par l'application) ; `titres/Limelight-Regular.ttf` à part ; licence OFL dans `OFL.txt` |
| `theme.json` | Interface : polices, couleurs jour et nuit, formes, éléments, icônes, contrastes |
| `scripts/formes.py` | Modèles communs aux thèmes lisses (Art déco, Faïence) : mêmes pièces que le jeu |
| `scripts/art_deco.py` | Palette, matières (dégradé, or) et variantes de forme du thème |
| `scripts/icones_lisses.py` | Les icônes : `python icones_lisses.py --theme art-deco|faience [--taille 96]` |
| `scripts/rendu.py` | Le rendu : `python rendu.py --theme art-deco --palette jour|nuit [--taille 192] [--seul nom]` |

Le contrat est celui d'`art/README.md`, sans changement : même caméra, même ancre, même soleil et mêmes noms ; seul le format passe en WebP. L'épaisseur de case est de 0,22. Les clans se distinguent par la coiffe (cornes, créneaux, pointe étoilée, plume) et, dès la taille 3, par le monument de la ville (totem, tour, observatoire, moulin). Il faut Blender 5.x en module Python (`pip install bpy`) et Pillow. Rendu Cycles sur processeur à 32 échantillons, environ deux minutes par palette. La planche de contrôle se fait avec `../voxel/scripts/planche.py`.
