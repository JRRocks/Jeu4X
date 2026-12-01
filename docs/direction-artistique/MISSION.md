# Mission de la session 6 : direction artistique

> Écrite par la session maître le 2026-11-27. Branche : `s6-direction-artistique`. Dossier : `docs/direction-artistique/`. Préfixe des idées : `DA-`.
> Lire d'abord `CLAUDE.md`, `docs/ORGANISATION.md` et `docs/DECISIONS.md`.

## Ce que l'utilisateur a demandé

La sixième session travaille vraiment sur la colorisation et le style : elle propose différents modèles de **styles graphiques**, de **palettes de couleurs** et d'**interface** (D-08). La session 1 ne fait que des graphismes provisoires pour un premier aperçu.

Tu ne codes rien dans le jeu (D-11) : tu produis des aperçus.

## Ce qu'il faut produire

1. **Styles graphiques** : quatre à six univers visuels nettement différents, chacun montré sur la **même scène type** pour qu'on compare : un petit plateau de cases adressées (A1, B2…) avec plusieurs terrains, une ville, deux ou trois unités, une barre du haut et un bouton « Fin du tour », dans un cadre de téléphone en portrait. Les unités et la ville ne servent qu'à illustrer le style.
2. **Palettes de couleurs** : trois ou quatre jeux de couleurs (terrains, couleurs des clans, interface), lisibles sur un petit écran, couleurs de clans distinguables par les daltoniens, contrastes de l'interface vérifiés.
3. **Interface** : deux ou trois modèles (boutons, menus, police, icônes, disposition de l'écran de jeu), en t'appuyant sur le dossier UI/UX de la Library (`~/.claude/library/docs/ui-ux/`).

Pour chaque proposition : l'intention, ce qui la rend lisible sur un téléphone, ce qu'elle coûte à produire sans dessinateur (dessin par le code, images générées et leur licence, banques d'images libres et leur licence), son poids pour le téléphone.

Original (D-03) : rien qui ressemble à l'allure d'un jeu existant, Polytopia compris.

## Comment

- Images rendues depuis HTML ou SVG avec le Playwright de la session, à l'échelle 2 (`deviceScaleFactor: 2`), sans métadonnées, rangées dans `docs/direction-artistique/apercus/`.
- `docs/direction-artistique/README.md` : une ligne par image (numéro `DA-NNN`, ce qu'elle montre) ; `catalogue.md` au format commun ; `sources.md` ; `JOURNAL.md`.
- Rapport à la session maître : la liste des images avec leur chemin et une ligne chacune, ta recommandation, les questions pour l'utilisateur. Puis attendre ses choix.

## Mission 2 : deuxième série d'images (2026-11-27)

Le tri est fait : `docs/TRI.md` et `docs/DECISIONS.md` (D-22 à D-29) sur `main`. Style papier découpé, palette « Jour franc » et « Nuit » pour le mode sombre, interface « Pouce » (D-27), plateau en perspective sans adresse visible (D-16), départ zoomé (D-20). Montre, sur des écrans de téléphone :
- les terrains en perspective, des villages, une ville à plusieurs tailles ;
- les unités des quatre clans retenus (Crocs-Rouges, Murailliers, Veilleurs d'Astres, Vents-Errants ; voir `clans.md` sur `s2-game-design`), reconnaissables par la forme autant que par la couleur ;
- le brouillard qui se souvient : jamais vu, déjà vu, en vue ;
- une unité choisie avec ses cases atteignables, et l'annonce d'un combat avant d'attaquer ;
- l'écran de jeu « Pouce », de jour et de nuit.
Deux ou trois variantes là où un choix existe. Les cases en losange existent aussi chez Polytopia : l'originalité vient du papier, des ombres, des couleurs et des volumes (D-03). Images, rapport, puis attendre les choix.

## Mission 4 : de nouveaux styles, en parallèle avec S6.2 (2026-11-29)

L'essai 0.1.48 est validé sur le téléphone, sauf le visuel : l'utilisateur le trouve sans style ni beauté artistique (D-39). Crée 8 à 10 styles nettement différents, inspirés de ce qui se fait sur internet, selon `docs/STYLES.md`, à lire en entier. S6.2 en crée d'autres en parallèle : ne regarde pas ses propositions. S6.6 comparera les deux séries, puis l'utilisateur choisira lui-même parmi une dizaine.

Dans `docs/direction-artistique/styles/` :
- un dossier par style (`DA-034/`, `DA-035/`…) avec `jour.png`, `nuit.png` et `planche.png` ;
- `catalogue.md` : un tableau résumé en tête, puis une fiche par style ;
- un `README.md` ; les sources dans ton `sources.md`, le journal dans ton `JOURNAL.md`.

Ne touche ni à `art/sprites/` ni au code : le jeu ne change pas avant le choix de l'utilisateur.

Rapport à la session maître : la liste des styles (numéro, nom, l'idée en une ligne), le commit, ton préféré et pourquoi. Puis attendre.

## Mission 5 : produire Jouet de bois et Miniature dorée, thèmes au choix (2026-11-29, D-41)

L'utilisateur a choisi DB-006 Voxel (S6.2) comme style du jeu. Il garde, comme thèmes que le joueur pourra choisir, tes **DA-039 Jouet de bois** et **DA-034 Miniature dorée**, avec DB-007 et DB-008 de S6.2. Le plateau ne tourne pas : un seul angle.

Produis tes deux thèmes en entier :
- chaque pièce que le jeu dessine, de jour et de nuit, selon le contrat des sprites de `art/README.md` (liste de `art/sprites/*/sprites.json`, caméra, ancre, lumière) ;
- l'interface : palette, police, boutons, panneaux, icônes, dans un fichier de thème lisible par S1 (`theme.json`), sur le modèle de celui que S6.2 fera pour Voxel.

Retouches relevées par S6.6 :
- **Jouet de bois** : une nuit moins sombre, des formes et un cadrage resserrés ;
- **Miniature dorée** : le flou des bords figé dans les images (pas d'effet calculé, pour que ça marche d'Android 8 à 11) ;
- pour les deux : libellé « Nuit 1/2 » à 4,5:1 au moins.

Format (S7, PE-04) : sprites rendus à l'avance, jour et nuit, 192 px, en WebP sans perte.

Où : `art/themes/jouet-bois/` et `art/themes/miniature-doree/`, chacun avec ses sprites, son `sprites.json`, son `theme.json` et ses scripts. Ne touche ni à `art/sprites/` ni au code.

Rapport à la session maître à chaque thème fini : le commit, une planche de toutes les pièces (jour et nuit), le poids du thème.

## Mission : les icônes des menus, dans chaque thème (2026-11-29, D-43)

S1 retravaille la navigation des menus et les menus en jeu (arbre d'évolution, panneaux de ville, d'unité, de combat), avec les skills d'Impeccable. L'utilisateur veut des icônes à la place des mots partout où c'est possible : « +1 de vision » devient « +1 » suivi de l'icône de la vision, dessinée dans la matière de chaque thème (pas d'émoji).

S1 t'enverra directement l'inventaire des icônes manquantes. Dessine-les pour chacun de tes thèmes :
- dans la matière du thème ;
- en 96 px, WebP sans perte, mêmes règles et même dossier `icones/` que tes icônes actuelles, avec leur `icones.json` ;
- lisibles à 24 dp sur un téléphone ;
- chacune avec son nom pour TalkBack.

Livre-les à S1 dès qu'elles sont poussées, avec le commit et une planche de toutes les icônes sur fond clair et sur fond sombre. Fais ensuite ton rapport à la session maître.

## Mission : les logos de spécialité des unités (2026-11-30, D-48)

L'utilisateur veut un logo par type d'unité selon sa spécialité, et une fiche des spécialités qui ne montre que ce qui sort de l'ordinaire. S2 t'enverra directement la liste des spécialités et l'idée de chaque logo (`docs/game-design/specialites.md` et `specialites.json`). Dessine les logos pour chacun de tes thèmes, comme tes icônes :
- en 96 px, WebP sans perte, dans `icones/` avec `icones.json` et leur nom pour TalkBack ;
- lisibles à 24 dp ;
- dans la matière du thème.

L'APK est presque au plafond de 25 Mo : garde les fichiers légers. Livre-les à S1 avec le commit et une planche sur fond clair et sur fond sombre, puis fais ton rapport.

## Mission : animations des unités rendues dans Blender (2026-12-01, D-56)

L'utilisateur veut, pour chaque type d'unité, des animations typiques (attaque, coup reçu, mort, déplacement), rendues dans Blender avec la 3D et les ombrages. S6.2 définit le jeu d'animations et fait l'aperçu en Voxel ; le format est fixé avec S7.

Après le « oui » de l'utilisateur sur l'aperçu de S6.2, produis le même jeu d'animations pour Jouet de bois et Miniature dorée, au même format. D'ici là, rien à faire, sauf si S6.2 te consulte sur la façon de faire passer ses animations à tes thèmes.
