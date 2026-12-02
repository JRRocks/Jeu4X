# Thèmes au choix du joueur (D-41)

Le style du jeu est DB-006 Voxel (S6.2). Le joueur pourra choisir un autre thème ; S6 produit ici les deux qui viennent de sa série :

| Dossier | Thème | D'après |
|---|---|---|
| `jouet-bois/` | Jouet de bois : pièces de bois peint et verni sur une table d'atelier | DA-039 |
| `miniature-doree/` | Miniature dorée : une maquette sur un bureau, à l'heure dorée | DA-034 |

Rien ici ne touche `art/sprites/` (D-37, encore dans le jeu) ni le code.

## Contenu d'un thème

| Chemin | Contenu |
|---|---|
| `style.py` | Le réglage du thème : palette, forme, matière, lumière de jour et de nuit, teinte, calques |
| `theme.json` | Ce que lit l'application, au format du Voxel de S6.2 (`art/themes/voxel/theme.json`) : police, couleurs jour et nuit (`fond_haut`, `panneau`, `bouton`, `fin_du_tour`…), clans, formes (`rayon_coins`, `biseau`), icônes, plateau (cadrage, flou des bords), contrastes mesurés |
| `sprites/jour/192/`, `sprites/nuit/192/` | Toutes les pièces du jeu, mêmes noms que le Voxel, 192 × 240 px, WebP sans perte (PE-04), et `sprites.json` |
| `icones/96/` | Les icônes de l'interface (mêmes noms que `art/icones`), 96 px, WebP sans perte, et `icones.json` |
| `polices/` | Les polices du thème en TTF (SIL OFL 1.1) |
| `interface/` | Images de l'interface : veine du bois des panneaux (Jouet de bois), vignette des bords (Miniature dorée) |
| `planche.png` | Toutes les pièces, de jour puis de nuit |

## Contrat des sprites

Celui de `art/README.md`, inchangé : image 192 × 240, ancre au centre du dessus de la case à (96 ; 163,2) px, même caméra, même ordre de dessin, mêmes noms que `art/sprites/*/sprites.json`. Ce qui change : la palette, la matière, la lumière, et la taille des pièces sur leur case (Jouet de bois).

- Aube et soir : une teinte posée à l'affichage sur les sprites de jour (PE-04), pas d'autres images.
- `calque`, `voile_nuit`, `lueur_ville` : comme dans D-37 et D-38, aux couleurs du thème.
- Miniature dorée seulement : chaque pièce fixe (terrains, nuage, lieux, villes, merveilles, antre) a aussi une copie `<nom>_flou`. Le flou de maquette est figé dans ces images : dans les bandes haute et basse de l'écran (`theme.json`, `plateau.flou_bords`), on dessine la copie floue ; les unités et les monstres restent nets. Aucun effet n'est calculé sur le téléphone : cela marche d'Android 8 à 11.

## Refaire un thème

Avec le Python où `bpy` est installé (`art/README.md`), depuis `art/themes/outils/` :

```
python rendu_theme.py --theme jouet-bois                 # toutes les pièces, jour et nuit (--moment, --seul)
python icones_theme.py --theme jouet-bois                # les icônes
python theme.py --theme jouet-bois --polices <node_modules/@fontsource>   # theme.json, polices, images d'interface ; vérifie les contrastes (texte 4,5:1, boutons 3:1)
python planche.py --theme jouet-bois                     # la planche
```

`habillage.py` applique la forme, la matière et la lumière du thème aux modèles de `art/blender` (sans les modifier) ; `finition.py` nettoie, teinte, ajoute le contour des monstres, enregistre en WebP et fabrique les calques et les copies floues.

## Animations d'attaque (D-56, D-57)

Format arrêté par S6.2 et S7 (`docs/performances/animations.md`, § Accord avec S6.2) : dans `animations/192/`, une bande par attaque, `attaque_<clan>_<type>.webp` (et `lunette_veil_astronome.webp` : l'Astronome n'attaque pas, il lève sa longue-vue), 12 images de 192 × 240 côte à côte, même ancre que les sprites, WebP avec perte (qualité 90, 80 pour Jouet de bois à cause de la veine du bois), alpha 100, jour seulement, l'unité tournée vers la droite et le bas de l'écran. `animations.json` donne pour chaque bande l'image du coup, celle du tir, le projectile et l'élan vers la cible ; 14 images par seconde, soit 0,86 s (D-57 : vers 0,8 à 1 seconde). `projectile_fleche.webp` (8 caps) et `projectile_pierre.webp` volent, poussés par l'application. Le coup reçu, la mort et le déplacement sont faits par l'application avec le sprite fixe.

```
python animations_theme.py --theme jouet-bois             # les 24 bandes (--seul lancier, --clans crocs)
python animations_theme.py --theme jouet-bois --projectiles
python animations_theme.py --manifeste jouet-bois         # animations.json
python planche_animations.py --theme jouet-bois           # planche-animations.png, et des GIF dans docs/direction-artistique/animations/
```
