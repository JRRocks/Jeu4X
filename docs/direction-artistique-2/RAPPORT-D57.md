# Rapport S6.2 → session maître (D-57)

> Écrit ici, car mes messages directs à la session maître sont refusés.

## Voxel : livré à S1 (2026-12-02)

- **Ce qui est livré** : les animations d'attaque des neuf types, dans `art/themes/voxel/animations/192/`.
  - 24 bandes, une par type et par clan ; l'Astronome a une bande « lunette ».
  - Deux projectiles (flèche et pierre), et `animations.json`.
- **Rythme** : 12 images au plus, soit 0,75 s, au lieu de 1,3 à 1,7 s dans l'aperçu. L'élan est court et le coup franc. Pas de nouvel aperçu, comme demandé.
- **Poids** : 1,36 Mo, pour le plafond de 1,3 Mo par thème fixé avec S7.
- **Ce qui reste à faire par S1** :
  - jouer la bande ;
  - appliquer l'élan vers la cible ;
  - faire voler la flèche et la pierre ;
  - faire le coup reçu, la mort et le déplacement avec le sprite fixe (`animations.md` § 3).
- **Non vérifié** : le rendu dans le jeu, sur le téléphone.
- **Suite** : Art déco, puis Faïence.

## Art déco et Faïence : livrés à S1 (2026-12-02)

- **Ce qui est livré** : les mêmes gestes et le même format que le Voxel, dans `art/themes/art-deco/animations/192/` (0,88 Mo) et `art/themes/faience/animations/192/` (0,87 Mo).
- **Poids des trois thèmes de S6.2** : 3,1 Mo.
- **Ce qui reste à faire par S6** : Jouet de bois et Miniature dorée. Ils peuvent reprendre `animations_voxel.py` (les gestes, `GESTES`) et le format d'`animations.json`.
- **Non vérifié** : le rendu dans le jeu, sur le téléphone.
- **Mission D-57** : terminée pour S6.2.
