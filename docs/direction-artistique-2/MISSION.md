# Mission de la session S6.2 : de nouveaux styles visuels

> Session de travail créée le 2026-11-29 (D-39). Branche `s6-2-styles`, dossier `docs/direction-artistique-2/`, préfixe `DB-`.

## Ton rôle

Créer 8 à 10 styles visuels pour Jeu4X, en parallèle avec S6 et sans regarder ses propositions. Le détail commun est dans `docs/STYLES.md` : ce qu'est un style, ce qu'il livre, la scène témoin, le cadre. Lis-le en entier.

## Pour commencer

1. Lis `CLAUDE.md`, `docs/ORGANISATION.md` (règles communes), `docs/STYLES.md`, et dans `docs/DECISIONS.md` : D-03, D-16, D-31 à D-33, D-36 et D-37.
2. Regarde le jeu tel qu'il est :
   - les captures de la pré-version `essai-0.1.48` ;
   - `art/README.md` (contrat des sprites) et `art/blender/` (scripts des modèles actuels) ;
   - `docs/direction-artistique/guide-pouce-3d.md`.
3. Installe ce qu'il te faut : Blender en module Python (`pip install bpy`), comme S6 (son journal, 2026-11-28). Playwright est déjà là pour les rendus HTML et SVG.
4. Cherche sur internet ce qui se fait de beau aujourd'hui (voir `docs/STYLES.md`), puis choisis 8 à 10 directions très différentes entre elles.

## Ce que tu livres

Dans `docs/direction-artistique-2/` :
- un dossier par style (`DB-001/`, `DB-002/`…) avec `jour.png`, `nuit.png` et `planche.png` ;
- `catalogue.md` : un tableau résumé en tête, puis une fiche par style ;
- `README.md`, `sources.md`, `JOURNAL.md` ;
- tes scripts dans `source/`.

## Rapport

Message court à la session maître : la liste des styles (numéro, nom, l'idée en une ligne), le commit, ton préféré et pourquoi. Puis attendre.

## Mission 2 : produire le style Voxel, puis Art déco et Faïence (2026-11-29, D-41)

L'utilisateur a choisi ton style **DB-006 Voxel** comme style du jeu. Il garde aussi, comme thèmes que le joueur pourra choisir, **DB-007 Art déco** et **DB-008 Faïence** (avec DA-039 et DA-034 de S6). Le plateau ne tourne pas : un seul angle.

Dans l'ordre :
1. **Voxel, en entier**, d'abord. Chaque pièce que le jeu dessine, de jour et de nuit, selon le contrat des sprites de `art/README.md` : la liste de `art/sprites/*/sprites.json`, la caméra, l'ancre, la lumière. Pour l'interface : palette, police, boutons, panneaux, icônes, dans un fichier de thème que S1 pourra lire (`theme.json`). Reprends les retouches relevées par S6.6 : libellé « Nuit 1/2 » à 4,5:1 au moins ; clans distingués par la forme autant que par la couleur.
2. Puis **Art déco**, puis **Faïence**, de la même façon.

Format (S7, PE-04) : sprites rendus à l'avance, jour et nuit, 192 px, en WebP sans perte. Garde tes scripts capables de sortir d'autres tailles, au cas où le zoom le demanderait.

Où : `art/themes/voxel/`, `art/themes/art-deco/`, `art/themes/faience/`, chacun avec ses sprites, son `sprites.json`, son `theme.json` et ses scripts. Tu écris aussi dans ces dossiers (en plus du tien), et nulle part ailleurs : ni dans `art/sprites/`, ni dans le code.

Rapport à la session maître à chaque thème fini : le commit, une planche de toutes les pièces (jour et nuit), le poids du thème. S1 intègre Voxel dès ton premier rapport.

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

L'utilisateur trouve les animations de combat pauvres et toutes pareilles : « aucune différence entre l'attaque de mêlée et celle d'un archer. Fais une animation plus typique des unités. Utilise un vrai moteur de rendu, tel que Blender, pour les animations, la 3D, les ombrages, etc. »

1. **Le jeu d'animations** : pour chacun des neuf types d'unité, une attaque qui lui ressemble. Par exemple :
   - le Lancier pique ;
   - l'Archer tire une flèche qui vole jusqu'à la cible ;
   - la Catapulte lance une pierre en cloche ;
   - le Cavalier charge ;
   - le Porte-pavois frappe du bouclier.
   Ajoute le coup reçu, la mort et le déplacement. Appuie-toi sur les spécialités de S2 (`docs/game-design/specialites.md`). Écris-le dans un court document.
2. **Aperçu d'abord, en Voxel** : le Lancier, l'Archer, la Catapulte et le Cavalier, rendus dans Blender avec la caméra, la lumière et l'ombre du jeu (contrat de `art/README.md`), en GIF à la taille du jeu et en plus grand. Envoie-les à la session maître et attends le « oui » de l'utilisateur.
3. **Le format**, avec S7 : nombre d'images, taille, couleur du clan peinte à l'avance ou posée à l'affichage, poids par thème. L'APK fait 19,4 Mo pour un plafond de 25 Mo : vise le moins lourd qui reste beau. Donne le format à S1, qui prépare la lecture dans le jeu.
4. **Après le « oui »** : tous les types en Voxel, puis Art déco et Faïence. S6 fera Jouet de bois et Miniature dorée sur le même jeu d'animations.
