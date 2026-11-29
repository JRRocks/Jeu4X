# Catalogue S6.2 : dix styles visuels (D-39)

> Session S6.2, 2026-11-29. Chaque style montre la scène témoin de l'essai 0.1.48 (mêmes cases, mêmes unités, mêmes villes, mêmes textes), de jour (`jour.png`) et de nuit (`nuit.png`), plus une planche des pièces (`planche.png`), dans `DB-0xx/`. Sources : `sources.md`. Rien n'est changé dans le jeu.

| N° | Nom | L'idée en une ligne | Intérêt | Coût |
|---|---|---|---|---|
| DB-001 | Pâte à modeler | Un plateau modelé à la main : formes dodues, matière mate, traces de doigts | Chaleureux, lisible, très « jouet » | M |
| DB-002 | Ligne claire | Une case de bande dessinée franco-belge : trait noir égal, aplats francs | Le plus lisible sur petit écran, très personnel | S |
| DB-003 | Taille-douce | Une vieille carte gravée au burin puis coloriée au lavis | Le plus « carte d'explorateur », élégant | M |
| DB-004 | Vitrail | Une verrière : chaque face est un verre serti de plomb, traversé de lumière | Spectaculaire, la nuit surtout | M |
| DB-005 | Risographie | Une affiche imprimée en trois encres, trames et repérage décalé | Le plus graphique et le plus moderne | M |
| DB-006 | Voxel | Un monde en petits cubes, net comme un jouet de construction | Très lisible, fabrication simple et régulière | M |
| DB-007 | Art déco | Une affiche de voyage des années trente : soleil rayonnant, filets d'or | Le plus « luxueux », superbe de nuit | M |
| DB-008 | Faïence | Des pièces de céramique émaillée : blanc laiteux, cobalt, filets d'or | Précieux, calme, original pour un 4X | M |
| DB-009 | Aquarelle | Un carnet de voyage peint : lavis transparents, crayon léger | Le plus doux et le plus « artistique » | L |
| DB-010 | Feutrine | Un plateau cousu main : feutre de laine, bords piqués, couleurs douces | Tendre, tactile, unique dans le genre | M |

Coût : S, quelques jours avec nos outils ; M, une à deux semaines ; L, davantage ou un rendu délicat à tenir sur toutes les pièces.

Commun à tous : clans en rouge, jaune, bleu et blanc-turquoise, choisis pour rester distincts aux daltoniens (ils diffèrent aussi par la clarté et par la coiffe : cornes, créneau, chapeau pointu, plume) ; texte courant à 4,5:1 au moins sur son fond, gros boutons (texte de plus de 18 points) à 3:1 au moins, selon la règle WCAG des grands textes ; les boutons inactifs (« Annuler ») sont volontairement pâles ; brouillard en nuages (D-31) ; nuit avec voile, halos chauds sous les villes et monstre à contour clair (D-32).

---

## DB-001 · Pâte à modeler

- **Idée** : tout semble modelé à la main dans de la pâte : socles épais aux arêtes arrondies, arbres en boules, unités dodues, nuages bouffis. Une petite île posée sur un fond pêche.
- **Inspirations** : la 3D « dodue » et tactile de 2026 (Creative Bloq, GarageFarm), la pâte à modeler simulée dans Blender (devlog itch.io, 80.lv).
- **Palette** : plaine `#9fd16a`, forêt `#5fae5a`, colline `#f2b35c`, montagne `#b7aed0`, eau `#3fa8e8`, socle `#c9824e` / `#e8a866` ; fond `#fff3dc` → `#f6b98f` ; nuit `#3a3f7a` → `#1c1f45`. Clans `#ee4433`, `#ffc61a`, `#4a5ce8`, `#f6f3ec`.
- **Police** : Fredoka (arrondie).
- **Pourquoi c'est beau** : la lumière douce glisse sur des formes rondes, les petites bosses de la matière accrochent la lumière ; l'ensemble donne envie de toucher.
- **Lisible sur téléphone** : silhouettes simples, couleurs franches, ombre courte sous chaque pièce ; les cases restent séparées par un joint.
- **Original** : ni facettes ni aplats ; une matière, pas un dessin. Boutons « en pâte » bombés avec un bourrelet sous chaque bouton.
- **Coût** : M. Les scripts Blender existent déjà (`source/blender3d.py`) ; il reste à affiner les modèles et la matière.
- **Poids dans l'APK** : environ 9 Mo de sprites (jour et nuit, trois tailles), comme aujourd'hui.

## DB-002 · Ligne claire

- **Idée** : le plateau dessiné comme une case de bande dessinée franco-belge : contour noir d'épaisseur égale autour de chaque objet, aplats en deux tons, ciel crème. L'interface reprend les bulles et les cadres de la BD, avec une ombre portée noire décalée.
- **Inspirations** : la ligne claire (Wikipédia), la direction artistique de Rollerdrome (contour constant, aucun dégradé), l'art de Sable (deux tons, ciel chaud).
- **Palette** : plaine `#bcd67c`, forêt `#86b562`, colline `#e8bf6e`, montagne `#c4c0cf`, eau `#5fb0e0`, socle `#b98551` / `#d9a86c`, encre `#1b1b1f`, papier `#fffaf0`, fond `#f7efd8` ; nuit `#141a3a` → `#3a3f70`. Clans `#e2402f`, `#f3c623`, `#3f5fd1`, `#f4f4f0`.
- **Police** : Patrick Hand et Patrick Hand SC (lettrage de bulle).
- **Pourquoi c'est beau** : la netteté du trait et la sobriété des aplats ; tout est clair et calme.
- **Lisible sur téléphone** : le meilleur des dix : chaque pièce a son contour noir, même minuscule.
- **Original** : aucun jeu de stratégie du genre n'adopte la ligne claire ; le trait est le nôtre, tracé par le code.
- **Coût** : S. Dessin par le code (SVG), déjà écrit (`source/iso.js`, `source/styles.js`).
- **Poids dans l'APK** : moins de 1 Mo si le dessin se fait par le code dans l'application ; environ 6 Mo en sprites PNG (aplats, se compressent bien).

## DB-003 · Taille-douce

- **Idée** : une carte ancienne gravée au burin puis coloriée à la main : hachures pour les ombres, pointillés sur les plaines, ondes gravées sur l'eau, rose des vents et nom de mer en italique. La nuit devient une gravure claire sur papier bleu nuit.
- **Inspirations** : les cartes gravées et coloriées (Library of Congress, Osher Map Library), leur reprise numérique (Esri).
- **Palette** : papier `#f4ead0` → `#e2cfa4`, encre `#2b2118`, lavis plaine `#cfd39b`, forêt `#a9b783`, colline `#dcc08f`, montagne `#cfc8b6`, eau `#a9c3c4`, vermillon `#a8321c` ; nuit papier `#232b45`, encre `#e9dcb8`. Clans `#c8452c`, `#e0ac2e`, `#3d5c9a`, `#7fb3a3`.
- **Police** : IM Fell English et IM Fell English SC.
- **Pourquoi c'est beau** : la richesse des hachures et la retenue des couleurs ; on a l'impression de jouer sur une carte d'explorateur.
- **Lisible sur téléphone** : les couleurs restent douces mais distinctes ; les hachures se règlent selon la taille de case (plus espacées au petit zoom).
- **Original** : aucun 4X sur téléphone ne se joue sur une gravure ; les motifs sont tracés par le code.
- **Coût** : M. Le trait légèrement tremblé et les hachures sont faits ; il faut tenir la finesse au petit zoom.
- **Poids dans l'APK** : environ 10 Mo en sprites (les hachures se compressent moins bien).

## DB-004 · Vitrail

- **Idée** : le plateau comme une verrière : chaque face est un verre coloré serti de plomb noir, les dessus de case sont faits de quatre vitres un peu irrégulières, la lumière diffuse autour. Une rosace derrière le plateau. La nuit, seules les villes brillent, comme une église éclairée de l'intérieur.
- **Inspirations** : Saga of Sins (un jeu dessiné en vitrail), les vitraux inspirés du jeu vidéo (Game Informer).
- **Palette** : plomb `#15131a`, plaine `#8fd14f`, forêt `#2f9e5b`, colline `#f0a830`, montagne `#9a8fd6`, eau `#2f86e0`, vitres de fond `#1f4a5a`, `#2a3a6a`, `#5a2a3a`, `#2f5a3a`, `#6a4a1f` ; filet d'or `#c9a24a` ; rubis `#ff4a4a` → `#a00a18`. Clans `#e0242a`, `#ffc21a`, `#3a3ad8`, `#f2f6ff`.
- **Police** : Cinzel et Cinzel Decorative.
- **Pourquoi c'est beau** : couleurs pures et lumineuses, contraste fort avec le plomb ; la nuit est la plus spectaculaire des dix.
- **Lisible sur téléphone** : les plombs séparent nettement les cases ; attention, le fond chargé distrait un peu (on peut l'assombrir davantage).
- **Original** : la verrière comme plateau de 4X n'existe pas ; le découpage des vitres est tiré au hasard par le code.
- **Coût** : M. Dessin par le code ; le halo lumineux demande un filtre, à vérifier sur téléphone pour la fluidité.
- **Poids dans l'APK** : environ 8 Mo en sprites ; le fond de verrière se dessine par le code.

## DB-005 · Risographie

- **Idée** : une affiche imprimée en trois encres, rose fluo, bleu et jaune : aplats posés, trames de points pour les ombres, contour bleu décalé de quelques pixels comme un repérage raté, grain de papier. Un grand soleil jaune derrière le plateau ; de nuit, l'encre bleue envahit tout et le jaune fait les lumières.
- **Inspirations** : l'illustration en risographie (It's Nice That, People of Print).
- **Palette** : papier `#f5efe1`, rose `#ff48b0`, bleu `#2b3fbf`, jaune `#ffd400` ; plaine `#d7e36a`, forêt `#5aa86a`, colline `#ffb648`, montagne `#b6aee6`, eau `#5a8be8` ; nuit `#1f2a7a`. Clans `#ff3b5c`, `#ffd400`, `#2b4fd8`, `#7fe0c0`.
- **Police** : Archivo Black, Archivo, Space Mono.
- **Pourquoi c'est beau** : l'énergie des couleurs fluo et la matière imprimée ; une image qu'on aurait envie d'afficher.
- **Lisible sur téléphone** : couleurs très contrastées ; le contour décalé reste léger pour ne pas brouiller les petites unités.
- **Original** : la risographie n'est utilisée par aucun jeu de stratégie connu ; le décalage et les trames sont produits par le code.
- **Coût** : M. Dessin par le code ; le grain se pose une fois sur tout l'écran.
- **Poids dans l'APK** : environ 7 Mo en sprites ; le grain est une petite texture répétée.

## DB-006 · Voxel

- **Idée** : un monde en petits cubes. Les cases forment une seule île continue (sans joint), chaque cube a sa nuance ; arbres, unités, maisons et nuages sont faits de cubes plus petits. Lumière franche, ombres courtes. L'interface est en blocs biseautés.
- **Inspirations** : les micro-mondes voxel en isométrique (ArtStation, Mari.K ; 80.lv).
- **Palette** : plaine `#8cc65a`, forêt `#4f9a4a`, colline `#e0a85a`, montagne `#9a98b0`, eau `#3a8ad8`, socle d'ardoise `#5a5f7e` / `#7d82a0` ; ciel `#8fd0ff` → `#d8f0ff` ; panneaux `#2e3550`, bouton `#2f8a24`. Clans `#e23a2a`, `#f6c21a`, `#3a4ed8`, `#eef2f0`.
- **Police** : Chakra Petch.
- **Pourquoi c'est beau** : la précision du jouet de construction, la variation de couleur d'un cube à l'autre.
- **Lisible sur téléphone** : très bonne ; les unités sont de petits personnages en cubes bien détachés.
- **Original** : socle en ardoise bleutée (pas de terre brune sous l'herbe), cubes de tailles différentes selon les pièces ; interface sombre en blocs.
- **Coût** : M. Scripts Blender faits ; les pièces sont régulières et rapides à produire.
- **Poids dans l'APK** : environ 9 Mo en sprites.

## DB-007 · Art déco

- **Idée** : une affiche de voyage des années trente : soleil (ou lune) rayonnant derrière le plateau, dégradés lisses d'aérographe sur chaque face, filets d'or sur les bâtiments et les bords, arbres en cyprès élancés, nuages en demi-cercles étagés. Interface bleu nuit à pans coupés et filets d'or.
- **Inspirations** : les affiches de voyage art déco (Spoongraphics, Cassandre chez King & McGaw), les caractères du style (Adobe).
- **Palette** : bleu nuit `#14213d`, or `#d9b24a`, crème `#f4ead2`, ciel `#f6d9b0` → `#e9a982` ; plaine `#9cc49a`, forêt `#2f7a6a`, colline `#e3b77a`, montagne `#c9b8c8`, eau `#2a7a9a`, socle `#1d3a4a` / `#2a5a64` ; nuit `#0c1430` → `#24366a`. Clans `#d9533a`, `#e8b830`, `#3a4fa8`, `#e8f0ea`.
- **Police** : Limelight (titres), Josefin Sans.
- **Pourquoi c'est beau** : élégance, géométrie, lumière dorée ; le jour et la nuit sont deux affiches différentes.
- **Lisible sur téléphone** : bonne ; les filets d'or soulignent les bâtiments et les unités.
- **Original** : le dessin est tracé par le code, les formes (cyprès, nuages en gradins) sont les nôtres.
- **Coût** : M. Dessin par le code ; dégradés faciles à refaire dans l'application.
- **Poids dans l'APK** : environ 7 Mo en sprites ; le fond rayonnant se dessine par le code.

## DB-008 · Faïence

- **Idée** : les pièces du jeu sont en céramique émaillée : socles blanc laiteux cerclés de cobalt, dessus de case en émaux colorés, unités comme des figurines de porcelaine, reflets brillants. Le fond est un carrelage peint d'un motif de pétales (dessin original). Interface blanche émaillée, filets d'or.
- **Inspirations** : le retour des matières brillantes et du « fait main » en 3D (Creative Bloq, GarageFarm) ; le carrelage peint traditionnel comme principe, sans reprendre de motif existant.
- **Palette** : blanc `#f4f1e8`, cobalt `#2a4fa8`, or `#e6b84a` ; plaine `#86bf6e`, forêt `#2f7f6a`, colline `#e2a95e`, montagne `#aab6d4`, eau `#1f4fb0` ; nuit `#16224a`. Clans `#c8342a`, `#f0b42a`, `#1f3aa0`, `#fbf8f0`.
- **Police** : Playfair Display et Playfair Display SC.
- **Pourquoi c'est beau** : la lumière sur l'émail, le bleu et blanc précieux et calme.
- **Lisible sur téléphone** : bonne, mais les reflets demandent une lumière réglée pour ne pas blanchir les couleurs.
- **Original** : aucun 4X n'a des pièces de faïence ; le motif du fond est dessiné ici.
- **Coût** : M. Scripts Blender faits ; réglage de la lumière et des reflets à soigner.
- **Poids dans l'APK** : environ 9 Mo en sprites.

## DB-009 · Aquarelle

- **Idée** : un carnet de voyage peint : lavis transparents dont les bords débordent un peu, pigment plus foncé sur les bords, trait de crayon léger, papier grain torchon, taches de couleur dans le ciel. Interface en papier aux bords irréguliers, écriture à la main.
- **Inspirations** : Nanotale et Dordogne (aquarelle en jeu), Lunarium (isométrique peint), « Wing It! » de Blender Studio (voile de texture).
- **Palette** : papier `#faf6ec`, crayon `#4a4038`, plaine `#b9d08a`, forêt `#86ab78`, colline `#e7bf8f`, montagne `#b2aec4`, eau `#86bede`, tache de ciel `#cfe2f0` ; nuit `#1d2448` et lavis `#3a4a9a`. Clans `#e0533f`, `#f0bf3a`, `#4a63c8`, `#f4f1ea`.
- **Police** : Caveat (écriture), Nunito.
- **Pourquoi c'est beau** : douceur, transparence, imperfection maîtrisée ; le plus « œuvre d'artiste » des dix.
- **Lisible sur téléphone** : correcte de jour ; la nuit est plus délicate (contraste à renforcer à la production).
- **Original** : effets de lavis produits par le code (bruit et déplacement), aucun pinceau ni image empruntés.
- **Coût** : L. L'effet de lavis par filtre est lourd à l'écran ; il faudra le figer en sprites et le régler pièce par pièce.
- **Poids dans l'APK** : environ 12 Mo en sprites (textures de papier et de lavis).

## DB-010 · Feutrine

- **Idée** : un plateau cousu main en feutre de laine : chaque case est une pièce de feutre bordée d'un point avant blanc, les arbres sont des disques de feutre empilés, les montagnes des bosses rembourrées. Reflet doux de fibre. Interface en pièces de feutre cousues.
- **Inspirations** : les scènes en feutrine faites dans Blender (80.lv, deux articles).
- **Palette** : plaine `#b2c47e`, forêt `#6f8f5a`, colline `#dcae7a`, montagne `#aaa2b8`, eau `#6f9cc8`, socle `#a07a5e`, couture `#fbf6ea` ; fond `#d9c7a8` ; nuit `#262a4a`. Clans `#d8483a`, `#f0be3a`, `#4a5cc0`, `#f4f0e6`.
- **Police** : Baloo 2.
- **Pourquoi c'est beau** : la tendresse de la matière, la couture qui dessine les cases ; un jeu de stratégie qui ressemble à un jouet d'enfant fait main.
- **Lisible sur téléphone** : bonne ; les coutures marquent les cases sans trait noir.
- **Original** : aucun 4X en feutrine ; modèles et coutures faits par nos scripts.
- **Coût** : M. Scripts Blender faits ; le grain de fibre est plus long à rendre.
- **Poids dans l'APK** : environ 11 Mo en sprites (grain de fibre).
