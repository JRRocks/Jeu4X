# Catalogue des styles, série S6 (D-39)

Dix directions artistiques pour remplacer l'allure de l'essai 0.1.48, jugée « sans style ni beauté artistique ». Chacune montre la même scène témoin, de jour et de nuit, avec son interface (`README.md`).

Coût : S = quelques jours avec nos outils, M = une à deux semaines, L = plus, ou un outil à écrire. Le poids est celui des sprites dans l'APK, toutes tailles comprises ; aujourd'hui (D-37) environ 8 Mo.

| N° | Nom | L'idée en une ligne | Police | Coût | Poids estimé |
|---|---|---|---|---|---|
| DA-034 | Miniature dorée | Une maquette posée sur un bureau, à l'heure dorée, bords flous comme une photo de maquette | Fraunces | S | 8 Mo |
| DA-035 | Pâte à modeler | Tout est modelé dans une pâte tendre aux tons doux ; interface bombée | Baloo 2 | M | 9 Mo |
| DA-036 | Cubes | Un monde de petits cubes nets ; interface en blocs à ombre dure | Bungee, Rubik | S | 6 Mo |
| DA-037 | Encre et lavis | Un carnet de voyage : trait d'encre au pinceau, couleurs à l'eau, papier | Kalam | M | 10 Mo |
| DA-038 | Gouache | Un tableau peint : aplats mats, touches visibles, nappe bleu nuit | Alegreya Sans | M | 10 Mo |
| DA-039 | Jouet de bois | Des pièces de bois peint et poli sur une table d'atelier | Rubik | S | 9 Mo |
| DA-040 | Papier découpé | Des couches de papier coloré aux bords blancs, qui projettent leur ombre | Patrick Hand | S | 8 Mo |
| DA-041 | Ligne claire | Une bande dessinée : contour noir régulier, aplats francs, bulles | Bangers, Nunito | S | 5 Mo |
| DA-042 | Pixel | Les pixels des vieilles consoles, mais en relief | Pixelify Sans, Silkscreen | S | 2 Mo |
| DA-043 | Gravure d'atlas | Une carte ancienne gravée sur cuivre, rehaussée d'aquarelle | Cormorant Garamond, IM Fell | M | 9 Mo |

Ce qui vaut pour tous :
- Les couleurs des clans restent rouge, or, indigo et ciel, nuancées par style : rouge et or se distinguent aussi pour un daltonien (clarté très différente), comme dans D-22.
- Les clans se distinguent aussi par la forme, dans tous les styles (modèles de D-37) : coiffe (casque à cornes des Crocs-Rouges, heaume carré des Murailliers, capuche pointue et étoile des Veilleurs, chapeau large et écharpe des Vents-Errants) et forme du socle (étoile, carré, étoile à quatre branches, aile). Voir les planches.
- Les textes de l'interface sont à 4,5:1 au moins sur leur fond (texte sombre sur clair, ou l'inverse ; bouton principal vérifié par style).
- La nuit garde la règle D-32 : vue réduite, feux des villes, un monstre et son antre avec un contour clair. Elle s'obtient ici par la lumière (lune, feux) plutôt que par un voile posé sur les cases.
- Les modèles sont ceux de D-37 ; ce qui change d'un style à l'autre : la palette, la forme (arêtes, cubes, lissage), la matière, la lumière, le trait, la retouche, et toute l'interface.
- Les icônes de l'interface sont celles de D-38, telles quelles ; le style choisi aura les siennes.

---

## DA-034 · Miniature dorée

**L'idée** : la carte est une maquette posée sur un bureau de bois sombre, éclairée par un soleil bas de fin de journée. Les bords haut et bas de l'écran sont flous, comme sur une photo de maquette (tilt-shift).

- **Inspirations** : les dioramas isométriques et le flou de maquette (Krea, 80.lv ; `sources.md`).
- **Palette** : plaine `#8CC63F`, forêt `#2D6A35`, colline `#D99A4E`, montagne `#9C98A8`, eau `#2C9AD8`, bureau `#5A4030` ; panneau `#FFF6E6`, texte `#2B1E14`, bouton `#A94B22` (texte `#FFF6E6`, 5,3:1) ; soleil `#FFD39C`.
- **Police** : Fraunces, une antique douce et chaleureuse.
- **Pourquoi c'est beau** : la lumière rasante dore les arêtes et allonge les ombres ; le flou donne l'impression de tenir un petit monde dans la main.
- **Lisible** : le centre reste net, là où l'on joue ; seuls les bords sont flous. Les panneaux crème sur fond sombre se détachent bien.
- **Original** : aucun jeu du genre ne met sa carte sur un bureau, à l'heure dorée.
- **Coût** : S. Les sprites se rendent comme aujourd'hui avec une autre lumière ; le flou des bords est un effet de l'écran (un dégradé de flou sur deux bandes), à coder par S1.

## DA-035 · Pâte à modeler

**L'idée** : chaque case, chaque maison, chaque guerrier semble modelé à la main dans une pâte tendre, aux bords arrondis et aux tons pastel. L'interface suit : boutons bombés comme des galets de pâte.

- **Inspirations** : le rendu « clay » et le « claymorphism » (80.lv, BlenderNation, devlog itch.io).
- **Palette** : plaine `#A9D68B`, forêt `#5E9F70`, colline `#E9B57F`, montagne `#B9B3CB`, eau `#7CC6EA`, table `#E9D2BE` ; panneau `#FFF7EF`, texte `#3A2E3A`, bouton `#5B4BC4` (texte blanc, 6,5:1).
- **Police** : Baloo 2, ronde et grasse.
- **Pourquoi c'est beau** : la douceur des formes et des couleurs, la lumière diffuse, sans ombre dure ; tout donne envie de toucher.
- **Lisible** : les tons pastel restent nettement différents d'un terrain à l'autre ; le rouge des Crocs et l'or des Murailliers gardent du contraste.
- **Original** : la pâte à modeler n'est pas l'allure d'un jeu de stratégie connu.
- **Coût** : M. Biseaux, lissage et léger cabossage se font par script, mais le rendu est plus lent (il faut alléger les nuages).

## DA-036 · Cubes

**L'idée** : tout le monde est fait de petits cubes nets, comme des briques de construction. L'interface est en blocs à bord noir et à ombre dure, comme des pièces empilées.

- **Inspirations** : les dioramas en voxels (80.lv, MagicaVoxel).
- **Palette** : plaine `#79CF4A`, forêt `#2D8A3E`, colline `#E3A03E`, montagne `#9C9BB0`, eau `#39A2F2`, table `#263043` ; panneau blanc, texte `#18202E`, bouton `#FFC93C` (texte `#18202E`, 10,6:1).
- **Police** : Bungee pour les chiffres et les boutons, Rubik pour les phrases.
- **Pourquoi c'est beau** : l'ordre des cubes, la lumière franche qui fait lire chaque marche ; tout est net.
- **Lisible** : silhouettes très simples, contours nets ; les cubes restent lisibles à petite taille.
- **Original** : le voxel est un procédé répandu, mais pas dans un 4X au tour par tour sur téléphone ; ni clan ni carte n'y ressemblent à un jeu précis.
- **Coût** : S. Le passage en cubes est automatique (modificateur « Remesh », mode blocs) ; la taille du cube se règle d'un chiffre.

## DA-037 · Encre et lavis

**L'idée** : un carnet de voyage. Un trait d'encre au pinceau souligne les silhouettes ; les couleurs sont posées à l'eau, avec leur bord plus foncé ; tout repose sur un papier crème.

- **Inspirations** : Freestyle de Blender, encre et aquarelle (Blender NPR) ; le carnet de voyage dessiné.
- **Palette** : plaine `#A6D98A`, forêt `#5E9E62`, colline `#EDB070`, montagne `#ADAAC4`, eau `#7FC1EE`, papier `#F5EEDD`, encre `#2B2520` ; bouton `#2F5E8E` (texte `#FFFDF6`, 6,6:1).
- **Police** : Kalam, une écriture à la main.
- **Pourquoi c'est beau** : la chaleur du fait-main, les couleurs légères, le trait qui vibre un peu.
- **Lisible** : le trait d'encre détache chaque objet ; les couleurs restent claires, le texte foncé.
- **Original** : un 4X qui ressemble à un carnet de croquis.
- **Coût** : M. Le trait vient de Freestyle (sur processeur) ; le lavis est une retouche par script, à appliquer à chaque sprite.

## DA-038 · Gouache

**L'idée** : la carte est un tableau peint à la gouache : aplats mats, touches visibles, couleurs franches sur une nappe bleu nuit.

- **Inspirations** : les décors 3D au rendu peint (80.lv : paysages peints, scènes impressionnistes).
- **Palette** : plaine `#9DC85A`, forêt `#33693A`, colline `#DA913C`, montagne `#8E8AA2`, eau `#2C84C8`, nappe `#22394B` ; panneau `#F7EEDC`, texte `#1E2F3E`, bouton `#C2471D` (texte `#FFF6E6`, 4,6:1).
- **Police** : Alegreya Sans, humaniste, pleine de caractère.
- **Pourquoi c'est beau** : la matière de la peinture, les formes simplifiées par le pinceau, des couleurs riches.
- **Lisible** : le filtre garde les bords nets (filtre de Kuwahara) ; les petites pièces restent reconnaissables.
- **Original** : le rendu peint est rare sur téléphone dans ce genre.
- **Coût** : M. Le filtre de peinture est un script ; il faut le régler par taille de sprite pour que la touche reste la même.

## DA-039 · Jouet de bois

**L'idée** : des pièces de jeu en bois peint et verni, aux arêtes adoucies, dont la veine transparaît sous la peinture, posées sur une table d'atelier ; l'interface est en planchettes.

- **Inspirations** : les pièces de jeux de société en bois peint (`sources.md`).
- **Palette** : plaine `#8DB34D`, forêt `#3D6E48`, colline `#D59448`, montagne `#ABA398`, eau `#5AAEE6`, table `#B48A5E` ; panneau bois clair `#F3E2C4`, texte `#3A2716`, bouton `#2E6E4E` (texte `#FFF8EA`, 5,7:1).
- **Police** : Rubik, ronde et solide.
- **Pourquoi c'est beau** : la chaleur du bois, le léger brillant du vernis, l'envie de prendre une pièce.
- **Lisible** : formes inchangées, couleurs franches ; le bois n'est qu'une veine légère.
- **Original** : un plateau de jeu en bois, sans rien emprunter à un jeu existant.
- **Coût** : S. Veine, biseau et vernis sont des réglages de matière.

## DA-040 · Papier découpé

**L'idée** : chaque case et chaque pièce sont découpées dans du papier coloré, avec le bord blanc de la découpe et une ombre courte ; l'interface est faite de cartons collés.

- **Inspirations** : les jeux en papier (Tengami, Papetura), les assets isométriques de papier (Erin Brume).
- **Palette** : plaine `#A9CF4F`, forêt `#3F7F45`, colline `#F0A04A`, montagne `#B3AACB`, eau `#3FA6EA`, kraft `#CDB894` ; panneau blanc, texte `#26303A`, bouton `#BF3A15` (texte blanc, 5,5:1).
- **Police** : Patrick Hand, écrite à la main mais très lisible.
- **Pourquoi c'est beau** : le bord blanc fait vibrer chaque forme ; les ombres courtes donnent l'épaisseur des couches.
- **Lisible** : le liseré blanc sépare naturellement les cases et les pièces.
- **Original** : le papier en isométrie reste rare.
- **Coût** : S. Liseré par Freestyle (en blanc), grain du papier par la matière.

## DA-041 · Ligne claire

**L'idée** : une bande dessinée. Contour noir d'épaisseur égale, aplats francs sans ombre portée, panneaux en forme de bulles à ombre décalée.

- **Inspirations** : le principe de la ligne claire de la bande dessinée franco-belge (aucune œuvre précise prise pour modèle) ; Freestyle de Blender.
- **Palette** : plaine `#7DD35A`, forêt `#2E8F4A`, colline `#F2B24A`, montagne `#A99FE0`, eau `#3D7FEA`, papier `#F4EBD6`, contour `#141010` ; bouton `#E0262E` (texte blanc, 4,7:1).
- **Police** : Bangers pour les titres et les chiffres, Nunito pour les phrases.
- **Pourquoi c'est beau** : la clarté et l'énergie de la BD ; tout est net et gai.
- **Lisible** : le meilleur des dix sur un petit écran : contour noir partout, couleurs pleines.
- **Original** : peu de 4X en ligne claire ; ni personnage ni décor emprunté.
- **Coût** : S. Le trait vient de Freestyle, les aplats d'une lumière presque plate.

## DA-042 · Pixel

**L'idée** : les pixels des vieilles consoles, mais tirés de nos modèles en relief : peu de couleurs, contour d'un pixel, interface en cadres de pixels.

- **Inspirations** : l'art isométrique en pixels (OpenGameArt, Kenney).
- **Palette** : plaine `#7FCB4C`, forêt `#2F7F3E`, colline `#E39B46`, montagne `#9897AE`, eau `#3393E8`, fond `#2A2238` ; panneau `#F4F0E6`, texte `#1A1424`, bouton `#3B5DC9` (texte blanc, 5,8:1).
- **Police** : Pixelify Sans pour le texte, Silkscreen pour les boutons.
- **Pourquoi c'est beau** : la netteté du pixel, la nostalgie, une palette réduite qui tient ensemble.
- **Lisible** : contours sombres d'un pixel, aplats ; il faut garder une taille de pixel assez grosse (4 pixels d'écran).
- **Original** : différent de l'esquisse pixel DA-002 : ici les pixels viennent du rendu 3D.
- **Coût** : S. Rendu en basse définition puis agrandi ; les sprites sont tout petits.

## DA-043 · Gravure d'atlas

**L'idée** : une carte ancienne gravée sur cuivre : hachures pour les ombres, encre sépia sur vélin, couleurs posées à la main en lavis léger ; l'interface prend des cartouches à double filet.

- **Inspirations** : les cartes gravées et coloriées à la main (Library of Congress), le relief dessiné d'Erwin Raisz (Esri).
- **Palette** : plaine `#C9D59A`, forêt `#8BA77A`, colline `#DDBB88`, montagne `#B5AE9E`, eau `#A9C6D2`, vélin `#EFE3C6`, encre `#3A2816` ; bouton `#7A2E1E` (texte `#F7EFDC`, 8,2:1).
- **Police** : Cormorant Garamond pour le texte, IM Fell French Canon pour les boutons.
- **Pourquoi c'est beau** : le savoir-faire de la taille-douce, le calme du sépia, l'élégance des cartouches.
- **Lisible** : les hachures donnent le relief sans couleur forte ; les couleurs de clan restent pleines pour se repérer. À vérifier sur un vrai téléphone : les hachures fines peuvent scintiller.
- **Original** : un 4X qui ressemble à un atlas ancien, sans copier de carte réelle.
- **Coût** : M. Hachures par retouche, trait par Freestyle ; il faut régler l'écart des hachures par taille de sprite.
