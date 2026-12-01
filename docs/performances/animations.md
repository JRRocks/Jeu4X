# Poids des animations rendues dans Blender (S7, mission 3, D-56)

> Claude, session S7, 2026-12-01. Rendus d'essai faits avec les modèles Voxel de S6.2 (`art/themes/voxel/scripts`, branche `s6-2-styles`). Lancier, archer et catapulte, attaque, coup reçu, mort et déplacement : 84 images de 192 × 240 (`outils/perf/anim_echantillons.py`).
> Le mouvement d'essai est grossier : il sert à peser, pas à juger la beauté. **PC** = mesuré dans la session ; **calcul** = à partir de ces mesures.

## Recommandation (PE-13)

1. **Une bande WebP avec perte, qualité 90, par animation.** Toutes les images d'une animation sont côte à côte dans un seul fichier.
   - Poids : 5,4 Ko par image (PC), contre 12,9 Ko en WebP sans perte image par image.
   - Écart moyen avec l'original : 1,1 sur 255 ; 99 % des pixels à moins de 14. À l'œil, l'image est identique, même agrandie 3 fois : `mesures/animations/planche-q.png` (sans perte, q90, q80).
2. **La couleur du clan peinte à l'avance.** La poser à l'affichage ne fait rien gagner en Voxel :
   - les clans diffèrent aussi par la forme (coiffe), donc les images ne sont pas partageables ;
   - avec un seul masque, l'écart va de 16 à 33 sur 255 sur les pixels du clan, car l'ombre du tissu sort fausse (PC).
3. **La nuit par une teinte**, pas de second rendu. C'est ÷ 2 sur le poids. À vérifier par S6.2 sur l'aperçu : les unités Voxel n'ont pas de lumière propre, sauf les yeux.
4. **Le déplacement par le code** : glissement et petit saut du sprite fixe. **Un coup reçu de 4 images, 8 pour l'attaque et la mort.**
5. **Les projectiles et les effets partagés** entre types et clans, un jeu par thème : flèche, pierre, éclat, poussière. Environ 0,05 Mo par thème (calcul, d'après les effets actuels).

Poids : **2,6 Mo pour Voxel, 10,6 Mo pour les cinq thèmes** (calcul). L'APK fait 19,4 Mo : avec les cinq thèmes, il passerait à **30 Mo**, au-dessus du plafond de 25 Mo. Avec Voxel seul : 22 Mo.

## Le poids, format par format (calcul sur mesures du PC)

24 unités par thème : 4 clans × (5 types communs + 1 type propre), soit 9 types. Les autres thèmes pèsent 0,77 fois Voxel : leurs sprites d'unités font 9,5 Ko en moyenne, contre 12,3 Ko pour Voxel, dans l'APK 0.1.64.

| Format | Images par unité | Jour + nuit rendus | Un thème (Voxel) | Cinq thèmes |
|---|---|---|---|---|
| PNG, image par image | 28 (8 attaque, 6 coup, 8 mort, 6 déplacement) | oui | 44.4 | 181.2 |
| WebP sans perte, image par image | 28 (8 attaque, 6 coup, 8 mort, 6 déplacement) | oui | 17.3 | 70.8 |
| WebP sans perte, une bande par animation | 28 (8 attaque, 6 coup, 8 mort, 6 déplacement) | oui | 12.3 | 50.2 |
| WebP q90, une bande par animation | 28 (8 attaque, 6 coup, 8 mort, 6 déplacement) | oui | 7.3 | 29.7 |
| WebP q90, une bande par animation | 28 | non : nuit par teinte | 3.6 | 14.8 |
| WebP q90, une bande par animation | 20 (8 attaque, 4 coup, 8 mort ; déplacement par le code) | non : nuit par teinte | 2.6 | 10.6 |
| WebP q90, une bande par animation | 15 (6 attaque, 3 coup, 6 mort ; déplacement par le code) | non : nuit par teinte | 1.9 | 8.0 |

Rendu : 0.65 s par image (PC, Cycles CPU, 32 échantillons, 4 processeurs) ; 24 unités × 20 images = 5 min par thème.

Autres mesures (PC) :
- un WebP animé, où chaque image ne garde que ce qui change, ne fait pas mieux qu'une bande : 11,9 Ko par image sans perte, 6,2 Ko en q90 ;
- recadrer les images autour de l'unité ne gagne rien, car le vide est déjà gratuit en WebP ;
- la qualité 80 gagne encore 14 %, mais des points apparaissent sur les arêtes des cubes.

## Mémoire et chargement

| | Mémoire décodée | Où |
|---|---|---|
| Une image | 180 Kio (192 × 240 × 4) | calcul |
| Un combat : attaque 8 + coup 4 + mort 8 | 3,6 Mio | calcul |
| Tout un thème chargé d'avance (24 unités × 20 images) | 86 Mio | calcul : à éviter |
| Conseillé : charger la bande au moment de l'attaque, garder les 12 dernières | 17 Mio au plus | calcul |

Chargement :
- à l'émulateur, décoder 26 sprites prend 30 à 70 ms (S7, banc 0.4) ;
- une bande de 8 images prendrait environ 10 à 20 ms (estimation) ;
- la décoder hors du fil d'affichage dès que l'attaque est choisie, avant de la jouer.

## Coût de production

- 0,65 s par image (PC, Cycles sur processeur, 32 échantillons, 4 processeurs) ;
- 24 unités × 20 images : **5 minutes par thème**, 26 minutes pour les cinq.

## Si le plafond de 25 Mo ne suffit plus

Dans l'ordre :
1. **Ne livrer dans l'APK que le thème Voxel** ; les quatre autres se téléchargent depuis le jeu quand le joueur les choisit, par le même chemin que la mise à jour intégrée (D-47) :
   - APK ≈ 22 Mo avec les animations Voxel ;
   - chaque autre thème ≈ 2 Mo de sprites + 2 Mo d'animations à télécharger (calcul).
2. Moins d'images : 6 pour l'attaque, 3 pour le coup, 6 pour la mort. Cinq thèmes à 8,0 Mo au lieu de 10,6, mais un mouvement moins fluide : aperçu à montrer.
3. Images plus petites, 160 px au lieu de 192 : environ −30 %, avec un léger flou au zoom maximal. Aperçu à montrer.

Le Play Store saurait livrer les thèmes à part (Play Asset Delivery), mais le jeu s'installe par APK depuis les Releases : ce n'est pas notre cas.

## Idées

| N° | Titre | L'idée en une ligne | Intérêt | Coût |
|---|---|---|---|---|
| PE-13 | Bandes WebP q90, nuit par teinte, déplacement par le code | 20 images par unité, une bande par animation | 2,6 Mo par thème au lieu de 17,3 | S |
| PE-14 | Thèmes à télécharger | Voxel dans l'APK, les autres à la demande | APK sous 25 Mo avec cinq thèmes animés | M |
| PE-15 | Charger les bandes à la demande | Décoder au choix de l'attaque, garder les 12 dernières | 17 Mio au plus au lieu de 86 | S |

## Accord avec S6.2 (2026-12-01) : format retenu

Mesures de S6.2 (PC, sa branche `s6-2-styles`, `art/themes/voxel/scripts/animations_voxel.py --bande`), bandes d'attaque Voxel 192 × 240 :

| Unité | Images | Sans perte | q90 | q80 |
|---|---|---|---|---|
| Lancier | 12 | 107 Ko | 54 Ko | 47 Ko |
| Archer | 16 | 108 Ko | 60 Ko | 51 Ko |
| Catapulte | 20 | 186 Ko | 86 Ko | 71 Ko |
| Cavalier | 18 | 284 Ko | 122 Ko | 105 Ko |

En q90, une image pèse de 3,8 à 6,8 Ko. Mes rendus d'essai donnaient 5,4 Ko : les deux mesures concordent.

Ce qui change par rapport à PE-13 : **seule l'attaque est rendue dans Blender**. Le coup reçu, la mort et le déplacement sont faits par l'application avec le sprite fixe. Une cible à gauche s'obtient par retournement de l'image.

**Format retenu : PE-13 révisé.**
- Une bande par attaque : WebP qualité 90, alpha 100, 192 × 240, couleur du clan peinte, jour seulement (la nuit par une teinte).
- **12 images au plus** par attaque ; l'application glisse entre les poses s'il en faut plus.
- Budget : **1,3 Mo par thème** (24 bandes × 12 images × 4,5 Ko environ). Cinq thèmes : **environ 5,3 Mo** (calcul).

La marge sous 25 Mo est de 5,6 Mo : cela tient, de justesse. Les logos, la mise à jour intégrée et la suite la consommeront. La solution durable reste PE-14 : seul le thème choisi est complet dans l'APK, les autres se téléchargent.

La piste « pas de bande pour les quatre unités propres » est écartée : l'utilisateur veut une animation typique par type.
