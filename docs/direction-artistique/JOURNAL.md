# Journal de la session 6 : direction artistique

> Entrée la plus récente en haut. Gabarit de `docs/JOURNAL.md`.

## 2026-12-02 · D-56 et D-57 : animations d'attaque de Jouet de bois et Miniature dorée

- **Auteur** : Claude, session S6
- **Réalisé** : au format arrêté par S6.2 et S7 (`docs/performances/animations.md`, s7-performances 1b0fd65) et avec les gestes de S6.2 (`docs/direction-artistique-2/animations.md`) : 24 bandes par thème dans `art/themes/<thème>/animations/192/`, cinq types communs par clan et les quatre unités propres (l'Astronome lève sa longue-vue, `lunette_veil_astronome`). 12 images de 192 × 240, 14 images par seconde, soit 0,86 s (D-57 : 0,8 à 1 seconde), jour seulement, vers la droite et le bas de l'écran ; `animations.json` (coup, tir, projectile, élan) ; `projectile_fleche` (8 caps) et `projectile_pierre`. Les unités de D-37 reçoivent des pivots (corps, arme) posés image par image dans Blender, dans la matière du thème. Outils : `animations_theme.py`, `planche_animations.py`. Planche `planche-animations.png` ; GIF d'aperçu dans `docs/direction-artistique/animations/` (hors de l'APK).
- **Poids** : Jouet de bois 1,31 Mo (qualité 80, la veine du bois pesait 1,51 Mo en qualité 90), Miniature dorée 1,12 Mo (qualité 90). Budget de S7 : 1,3 Mo par thème.
- **Choix faits seul** : 14 images par seconde ; images du coup et du tir (dans `animations.json`) ; qualité 80 pour Jouet de bois.
- **Non vérifié** : dans le jeu et sur un téléphone ; l'application ne lit pas encore les bandes.

## 2026-11-30 · D-50 : icône de mise à jour pour Jouet de bois et Miniature dorée

- **Auteur** : Claude, session S6
- **Réalisé** : à la demande de S1, `icone_mise_a_jour` (« Nouvelle version à installer ») : un colis de bois neuf et une étoile dorée, distinct d'`icone_importer` et d'`icone_exporter` (plateau et flèche) comme d'`icone_recommencer`. 96 px, WebP sans perte, nom TalkBack dans `icones.json`. Planche de comparaison `planche-mise-a-jour.png` dans chaque thème.

## 2026-11-30 · D-48 : logos de spécialité et icônes d'écart pour Jouet de bois et Miniature dorée

- **Auteur** : Claude, session S6
- **Réalisé** : d'après S2 (s2-game-design 64cd630, `specialites.md` § 2 et § 4) : neuf logos `logo_<id de l'unité>` (scout, spearman, archer, rider, catapult, ridge_runner, shield_bearer, astronomer, glider_scout), un rond de la couleur de la famille (exploration vert, mêlée rouge, tir bleu, monture or, soutien violet) et le symbole en clair ; huit icônes d'écart nouvelles (`icone_portee_min`, `icone_contre_cavalier`, `icone_contre_archer`, `icone_contre_lancier`, `icone_siege`, `icone_frappe_repli`, `icone_garde`, `icone_sans_attaque`). Les cinq autres existent déjà (D-43) : `icones.json` donne la correspondance (`alias` : deplacement → icone_deplacer, vision → icone_spectateur, portee, lunette, montagne). Noms TalkBack dans `icones.json`. 96 px, WebP sans perte, environ 0,14 Mo de plus par thème. Planche `planche-specialites.png` dans chaque thème. Outil : `art/themes/outils/logos.py`.
- **Choix faits seul** : la couleur par famille et les noms de fichiers (`logo_<id>`, `icone_<icône de S2>`).
- **Non vérifié** : à 24 dp sur un vrai téléphone.

## 2026-11-29 · D-43 : icônes des menus pour Jouet de bois et Miniature dorée

- **Auteur** : Claude, session S6
- **Réalisé** : d'après l'inventaire de S1 (s1-environnement 070390d, `docs/environnement/d43/inventaire-icones.md`) : les 62 icônes nouvelles et les 7 redessinées (annuler, menu, renvoyer, prendre, défense, rechercher, produire), dans les deux thèmes, 96 px, WebP sans perte, dans `icones/96/` ; `icones.json` porte maintenant le nom TalkBack de chacune des 117 icônes. Pictogrammes en relief (traits épais et aplats extrudés, tournés vers la caméra), deux couleurs au plus, dans la matière du thème (veine du bois et biseau pour Jouet de bois, lumière dorée pour Miniature dorée) ; terrains, brume et ruine repris des modèles du plateau. Outils : `art/themes/outils/icones_menus.py`, `planche_icones.py`. Planches `planche-icones.png` (panneau clair puis sombre, 96 px et 24 dp).
- **Choix faits seul** : la forme de chaque pictogramme (cadran pour le tour, cœur pour la vie, épée droite pour l'attaque, pointillés et cible pour la portée, fiole pour rechercher, pion et plus pour produire, tour crénelée pour prendre, pion qui s'en va pour renvoyer, trois barres pour le menu) ; « précédent » par miroir de « suivant », comme le prévoit l'inventaire.
- **Vérifié** : planches regardées aux deux tailles et sur les deux panneaux. Non vérifié : à 24 dp sur un vrai téléphone.
- **Prochaine étape** : intégration par S1 après les aperçus de Voxel et Art déco.

## 2026-11-29 · Thèmes intégrés par S1 (essai 0.1.56)

- **Auteur** : Claude, session S6
- **Réalisé** : S1 a intégré Jouet de bois et Miniature dorée tels que livrés (fe312cc) dans l'essai 0.1.56 ; les contrastes passent le test de l'application ; S1 a fait suivre au liseré les coins arrondis des boutons de Jouet de bois. Les clés facultatives de `plateau` (`cases_par_largeur`, `flou_bords`, `vignette`) ne sont pas encore lues : signalé par S1 à la session maître pour plus tard. Tant qu'elles ne le sont pas, Miniature dorée s'affiche sans son flou des bords.
- **Prochaine étape** : attendre la suite.

## 2026-11-29 · Thèmes alignés sur le format du Voxel (demande de S1)

- **Auteur** : Claude, session S6
- **Réalisé** : à la demande de S1 (s1-environnement d604d37), les deux `theme.json` suivent le format du Voxel de S6.2 : `couleurs.jour|nuit` (`fond_haut`, `fond_bas`, `texte_sur_fond`, `panneau`, `panneau_clair`, `panneau_sombre`, `texte`, `texte_secondaire`, `gain`, `vivres`, `bouton`…, `fin_du_tour`…, `attaque`, `texte_attaque`), `couleurs.clans` avec la forme qui distingue chaque clan, `formes.rayon_coins` et `formes.biseau` (Jouet de bois seulement), `police.famille`, `police.majuscules` (vide) et `police.fichiers`. Sprites déplacés dans `sprites/<jour|nuit>/192/`, icônes dans `icones/96/` ; noms identiques au Voxel (vérifié). Polices nommées pour que l'application reconnaisse la graisse (`fraunces-Bold.ttf`, `rubik-800.ttf`). Contrastes recalculés : texte 4,6:1 au moins, bords des boutons 3,7:1 au moins.
- **Prochaine étape** : intégration par S1.

## 2026-11-29 · Mission 5 (D-41) : thèmes Jouet de bois et Miniature dorée produits

- **Auteur** : Claude, session S6
- **Réalisé** : main fusionnée (d2da1d5). Dans `art/themes/jouet-bois/` et `art/themes/miniature-doree/` : les 86 pièces du jeu (mêmes noms que `art/sprites/*/sprites.json`), de jour et de nuit, 192 × 240, WebP sans perte (PE-04), avec leur `sprites.json` ; 55 icônes 96 px dans la matière du thème ; polices TTF (Rubik ; Fraunces) ; `theme.json` pour S1 (fond, cadrage, couleurs jour et nuit, clans, polices, formes, icônes, contrastes) ; une planche de toutes les pièces. Outils communs dans `art/themes/outils/`, mode d'emploi dans `art/themes/README.md`.
- **Retouches de S6.6** : Jouet de bois a une nuit nettement plus claire (lune plus forte, ciel plus présent), des pièces 20 % plus grosses (unités) et 10 % (lieux) et un cadrage de départ resserré (4,4 cases de large au lieu de 5,6, dans `theme.json`). Miniature dorée a le flou de maquette figé dans les images : 52 copies `_flou` des pièces fixes, à dessiner dans les bandes haute et basse de l'écran, plus une vignette ; rien n'est calculé sur le téléphone. « Nuit 1/2 » (texte secondaire sur le panneau de nuit) est à 8,8:1 et 10,1:1 ; chaque texte du thème est vérifié à 4,5:1 au moins par `theme.py`.
- **Corrigé en route** : l'eau sortait noire avec le biseau (surface qui recouvrait l'eau) ; plus de biseau sur les cases d'eau.
- **Choix faits seul** : format de `theme.json` (celui de S6.2 pour Voxel n'existait pas encore) ; icônes refaites dans la matière du thème ; aube et soir laissés à la teinte d'affichage (PE-04).
- **Vérifié** : les deux planches regardées, jour et nuit ; contrastes calculés. Non vérifié : l'allure dans le jeu et sur un téléphone.
- **Prochaine étape** : rapport à la session maître, puis intégration par S1.

## 2026-11-29 · Mission 4 (D-39) : dix nouveaux styles, DA-034 à DA-043

- **Auteur** : Claude, session S6
- **Réalisé** : main fusionnée (3b9af48). Dix styles nettement différents, chacun avec `jour.png` et `nuit.png` (1080 × 2400, interface comprise) et `planche.png`, dans `styles/DA-034/` à `styles/DA-043/` : Miniature dorée, Pâte à modeler, Cubes, Encre et lavis, Gouache, Jouet de bois, Papier découpé, Ligne claire, Pixel, Gravure d'atlas. Fiches dans `styles/catalogue.md`, sources dans `sources.md` (section Mission 4), outils dans `styles/source/` (scène relevée, styles, rendu Blender, retouches, interface HTML).
- **Comment** : les modèles de D-37 (`art/blender`, non modifiés) rendus en une seule scène par style, avec palette, forme (biseau, cubes, lissage), matière, lumière, trait Freestyle et retouche propres ; interface en HTML par style (police OFL, panneaux, boutons). Nuit par la lumière (lune, feux des villes), un Hurle-marée et son antre ajoutés.
- **Choix faits seul** : scène témoin relevée case par case sur les captures 0.1.48 (le moteur ne la rejoue pas d'une graine) ; icônes de D-38 gardées telles quelles ; images réduites à 256 couleurs pour le poids du dépôt. Sans consulter la série de S6.2.
- **Vérifié** : chaque image regardée ; contrastes des boutons calculés (4,6:1 au moins). Non vérifié : l'allure sur un vrai téléphone.
- **Prochaine étape** : rapport à la session maître, puis attendre la comparaison de S6.6 et le choix de l'utilisateur.

## 2026-11-29 · Monstres et nuit du jeu (D-38, point 5)

- **Auteur** : Claude, session S6
- **Réalisé** : d'après `docs/game-design/nuit.md` (S2, s2-game-design, 344094c) : trois monstres originaux, chacun sur une case, avec un contour clair (Rôdeur de brume bas et allongé, Hurle-marée massif et voûté, Mange-lueur rond et flottant à cœur lumineux) ; l'antre (grotte basse entre des rochers, bouche noire, brume) ; `voile_nuit` et `lueur_ville` pour la nuit du jeu ; icônes `icone_soir`, `icone_aube`, `icone_combler`. Tous les dossiers de sprites et leurs `sprites.json` à jour (jour et nuit, 96, 192, 288). Maquette DA-033, guide § 7.
- **Choix faits seul** : nuit du jeu = voile bleu par case, doublé hors de vue, table assombrie, halo sous les villes ; annonces en carte centrée qui part après 2,5 s. Révisables.
- **Vérifié** : rendus regardés de jour et de nuit, maquette rendue. Non vérifié sur téléphone.
- **Prochaine étape** : intégration par S1.

## 2026-11-29 · Icônes : taille 96 et cinq ajouts pour S1

- **Auteur** : Claude, session S6
- **Réalisé** : à la demande de S1 (icônes en 96 px, ville, savoir, défense, menu, recommencer), les icônes sont aussi rendues en 96 px et cinq s'ajoutent : `icone_ville` (maisons et tour, sans couleur de clan), `icone_savoir` (rouleau et plume), `icone_defense` (même écu que `icone_fortifier`), `icone_menu` (trois dalles empilées), `icone_recommencer` (flèche en boucle). 52 icônes en tout ; une seule série sert de jour et de nuit, grâce au liseré. Rectificatif de l'entrée précédente : il y avait 47 icônes, pas 48.
- **Prochaine étape** : intégration par S1.

## 2026-11-29 · D-38 : icônes 3D, icône de l'application, effets, guide Pouce 3D

- **Auteur** : Claude, session S6
- **Réalisé** : 48 icônes 3D en 64 et 128 px (`art/icones/`) : vivres, points, actions, les 19 avancées, remparts, marché, exploitations, emblèmes des quatre clans ; liseré sombre pour qu'elles se lisent de jour et de nuit. Icône de l'application en couches adaptatives (une dalle flottante, tour des Veilleurs, arbres, nuages), monochrome, classique, 512 px ; écran de lancement et décor d'accueil (île 5 × 5 flottante), jour et nuit (`art/application/`). Six effets en bandes de 8 images (`art/effets/192/`). Guide `guide-pouce-3d.md`, maquettes DA-030, DA-031, planche DA-032. Poids ajouté : 1,4 Mo.
- **Choix faits seul (D-38, pas de question)** : les icônes gardent l'angle du plateau ; l'icône de l'application montre les Veilleurs d'Astres (clan de la palette d'exemple depuis DA-025) sur fond kraft ; les effets se jouent une fois, à 16 images par seconde ; les icônes des boutons de l'accueil sont des propositions. Tous révisables.
- **Vérifié** : rendus regardés un par un et sur les planches ; maquettes rendues par Playwright. Non vérifié : l'allure sur un vrai téléphone et le rendu de l'icône par les lanceurs (masques ronds, carrés).
- **Prochaine étape** : intégration par S1 ; les monstres de la nuit dès que S2 écrit leurs règles.

## 2026-11-28 · Contraste des noms de clan corrigé par S1

- **Auteur** : Claude, session S6
- **Réalisé** : la parade a) est retenue par la session maître et codée par S1 (s1-environnement, 6fc056e) : texte `#1C1E24` de jour et `#EEF1F5` de nuit, pastille de la couleur du clan devant le nom, vivres de jour en `#8A5A00` (5,9:1 sur blanc, calculé). J'ai vérifié sur la capture de session : c'est lisible. J'ai signalé que cette capture montre encore un plateau décalé vers la droite, peut-être selon le moment de la capture.
- **Prochaine étape** : attendre la suite.

## 2026-11-28 · Captures de l'essai 0.1.20 regardées

- **Auteur** : Claude, session S6
- **Réalisé** : la table, les panneaux de nuit et le cadrage sont corrigés par S1. Un écart d'accessibilité est signalé à S1 et à la session maître : de jour, les textes dans la couleur d'un clan, sur le panneau blanc, sont sous le seuil de 4,5:1 (or `#F3B01D` à 2:1 environ, ciel `#5CCBFA` de même). Parade proposée : texte `#1C1E24` et une pastille ou un socle de la couleur du clan devant le nom ; à défaut, une teinte foncée pour le texte de jour.
- **Prochaine étape** : attendre la suite.

## 2026-11-28 · Captures de l'essai 0.1.19 regardées

- **Auteur** : Claude, session S6
- **Réalisé** : j'ai regardé les captures de session de S1, de jour et de nuit (s1-environnement, `docs/environnement/captures/plateau.png` et `plateau-nuit.png`). Les sprites tombent juste sur les cases, sans joint ni décalage ; les anneaux, les nuages et les sprites Nuit sont en place.
- **Écarts signalés à S1, sans blocage** :
  1. Le fond de jour est vert foncé au lieu du kraft `#E2C9A0`.
  2. En mode Nuit, le panneau du bas reste blanc (attendu `#1C212A`), et la barre du haut ne suit pas la palette.
  3. Le cadrage de départ n'est pas centré sur les unités (D-20).
  4. La disposition « Pouce » n'est pas encore en place (provisoire, D-34).
- **Prochaine étape** : attendre la suite.

## 2026-11-28 · Merveilles et anneaux intégrés par S1

- **Auteur** : Claude, session S6
- **Réalisé** : rien de nouveau. S1 a intégré la livraison a0d53a4 (s1-environnement, 700c507). Chaque merveille a son sprite par bâtiment et par clan ; l'anneau 3D remplace l'ovale 2D sous les unités.
- **Prochaine étape** : attendre les captures de l'émulateur, de jour et de nuit, qui viendront avec la pré-version.

## 2026-11-28 · Merveilles et anneaux de repérage en 3D

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log`
- **Objectif** : feu vert de la session maître, sans aperçu à valider à part (D-34). Les deux merveilles manquantes et un anneau sous les unités, demandés par S1.
- **Réalisé** :
  - l'Arène des Crêtes (gradins de pierre en fer à cheval ouvert vers le joueur, sable, oriflammes, deux crêtes de roche) et le Grand Verger (arbre-mère aux fruits d'or, petits arbres fruitiers, clôture basse) ;
  - les trois merveilles déclinées pour les 4 clans ;
  - `anneau_<clan>` : une couronne à la couleur du clan, avec un liseré clair dehors et dedans ;
  - le jeu complet rendu de nouveau : 80 sprites, Jour et Nuit, 96, 192 et 288 px ;
  - la planche DA-029.
- **Vérifications** : planche regardée, de jour, de nuit et en gris ; en gris, le clan se lit au socle et à la coiffe, et l'anneau reste visible grâce à son liseré.
- **Prochaine étape** : attendre la suite.

## 2026-11-28 · Sprites intégrés par S1

- **Auteur** : Claude, session S6
- **Réalisé** : rien de nouveau. S1 a intégré les sprites (s1-environnement, cc9852e). L'APK n'embarque que le réglage retenu, en 192 px, Jour et Nuit ; chaque joueur prend la couleur de son clan.
- **Demandes de S1 pour plus tard** :
  - les deux autres merveilles (l'Arène des Crêtes et le Grand Verger) ; `merveille_veil` sert pour les trois en attendant ;
  - un anneau de couleur sous les unités pour mieux les repérer ; S1 le dessine en 2D en attendant.
  Rien n'est entamé sans le feu vert de la session maître.
- **Prochaine étape** : attendre la suite.

## 2026-11-28 · Réglage 3D retenu (D-37), dépôt allégé

- **Auteur** : Claude, session S6
- **Réalisé** : l'utilisateur a retenu les recommandations (D-37) : dalles épaisses, facettes nettes, personnages trapus, intégration par S1. J'ai retiré du dépôt les sprites des variantes écartées (ils se refont à la commande, voir `art/README.md`). Les `sprites.json` du réglage retenu sont complets (64 sprites, Jour et Nuit, 96, 192 et 288 px). Les images DA-025 et DA-026 restent comme trace ; pour les refaire, il faut d'abord rendre de nouveau les variantes.
- **Prochaine étape** : répondre à S1 sur les sprites si besoin ; attendre la suite.

## 2026-11-28 · Mission 4 : style 3D low poly (Blender)

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log` ; `main` fusionnée avant de commencer
- **Objectif** : D-36, tout en 3D low poly vu en 2D. Modèles par scripts Blender, sprites dans la projection du plateau de S1, aperçus avant intégration.
- **Réalisé** : Blender 5.3 sous forme de module Python (`pip install bpy`) dans un environnement de la session, sans écran. Moteur : Cycles sur processeur (Workbench et EEVEE ne rendent rien sans carte graphique : essai fait). Scripts `art/blender/` (lib, modèles, rendu) ; 65 sprites par palette et par taille (terrains, nuage, 24 unités, villes 1 à 5 × 4 clans, capitale, remparts, marché, exploitations, ruine, merveille, calque) ; Jour et Nuit en 96, 192 et 288 px ; variantes dalles fines, ombrage doux, personnages élancés en 192 px. Aperçus DA-025 à DA-028 assemblés à partir des sprites ; `catalogue-3.json` (DA-Q11 à DA-Q14).
- **Décisions** : aucune décision de l'utilisateur. Choix de travail : image `taille × 1,25 taille`, ancre au centre du dessus de la case à (0,5 ; 0,85 taille) ; losange 2:1 vérifié dans `Perspective.kt` (s1-environnement) et mesuré sur un sprite (haut du losange à 118 px pour 117,4 attendus en 192 px).
- **Vérifications** : chaque planche regardée ; tailles et ancre mesurées sur les PNG ; JSON validé.
- **Non vérifié sur téléphone** : lisibilité des unités à 72 dp par case, fluidité.
- **Problèmes et dette** : la colonne « en gris » de DA-026 grise aussi la case ; les ombres ne débordent pas sur la case voisine (limite des sprites) ; la cape de l'éclaireur se voit peu.
- **Prochaine étape** : attendre les réponses DA-Q11 à DA-Q14 ; S1 intégrera après le « oui ».

## 2026-11-27 · Guide transmis à S1, questions en attente

- **Auteur** : Claude, session S6
- **Réalisé** : rien de nouveau. La session maître a reçu la mission 3 (e796775) et transmet le guide à S1. L'utilisateur veut une version jouable au plus vite, même avec un visuel provisoire (D-34).
- **En attente** : les deux questions de la mission 3 (couleurs de la montagne et de la colline, nouvelles formes) seront posées à l'utilisateur quand il aura joué. D'ici là, S1 applique mes recommandations à titre provisoire.
- **Prochaine étape** : ne rien entamer ; attendre la suite.

## 2026-11-27 · Mission 3 : guide de dessin de la V1 pour S1

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log` ; `main` fusionnée avant de commencer
- **Objectif** : après D-31 à D-33, écrire `guide-v1.md` pour que S1 dessine le jeu dans Compose sans deviner, avec des planches de référence.
- **Réalisé** : `guide-v1.md` (couleurs, projection et toucher, terrains, villes 1 à 5, 9 unités × 4 clans, brouillard, ordre de dessin, marques, Pouce, panneau du combat) ; planches DA-019 à DA-024 ; `iso.js` complété (colline, lancier, cavalier, catapulte, villes niveau 5, capitale, remparts, marché, ruine, exploitations) ; page `source/guide.html`.
- **Décisions** : aucune décision de l'utilisateur. Choix de travail, à valider : la colline (nouvelle) en `#C98A3E` / `#AB8C2C`, et la montagne refroidie (`#8E8C99` / `#8C8A9A`) pour rester distincte de la colline chez les daltoniens ; texte foncé sur « Attaquer » de nuit (le blanc n'atteignait pas 3:1) ; plafond des décors et des unités à 1,25 H ; toucher par silhouette d'unité puis par losange.
- **Vérifications** : chaque planche regardée après rendu ; contrastes calculés (`couleurs.js`) ; images sous 1 Mo (DA-024 réduite à 256 couleurs).
- **Non vérifié sur téléphone** : toucher des cases de 36 dp de haut, lisibilité des personnages au zoom le plus petit, fluidité des ombres.
- **Problèmes et dette** : la transparence des décors devant une case marquée est décrite mais pas dessinée ; la merveille n'est pas dessinée ; les images de la série 2 gardent les anciennes formes (guerrier, ailes plus hautes).
- **Prochaine étape** : attendre les retours de la session maître et de S1.

## 2026-11-27 · Mission 2 : deuxième série, en perspective

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log` ; `main` fusionnée dans la branche avant de commencer
- **Objectif** : mission 2 (`MISSION.md`) après le tri D-27 : terrains en perspective, villages et villes, unités des quatre clans, brouillard, unité choisie et combat, écran Pouce de jour et de nuit.
- **Réalisé** : 6 images DA-013 à DA-018 (variantes A/B/C), moteur de rendu `source/iso.js` et page `source/apercu2.html`, catalogue complété, `catalogue-2.json` (questions DA-Q5 à DA-Q10).
- **Décisions** : aucune décision de l'utilisateur. Choix de travail : cases de 72 × 36 px au départ (environ deux fois la vue d'ensemble, D-20), aucune adresse affichée (D-16), clans en couleurs Jour franc (Crocs-Rouges rouge, Murailliers or, Veilleurs indigo, Vents-Errants ciel).
- **Vérifications** : chaque image regardée après rendu ; JSON validé ; chemins d'image vérifiés ; DA-013 réduite à 256 couleurs pour passer sous 1 Mo.
- **Non vérifié sur téléphone** : taille des cases (36 px de haut, sous les 48 dp) et des personnages en main, lisibilité du « déjà vu » en mode Nuit.
- **Problèmes et dette** : les montagnes en couches de carton peuvent rappeler des pyramides à gradins ; noms d'unités provisoires, à caler sur les règles de S2.
- **Prochaine étape** : attendre les choix DA-Q5 à DA-Q10.

## 2026-11-27 · Information reçue : vue du plateau en perspective (D-16)

- **Auteur** : Claude, session S6
- **Réalisé** : rien de nouveau. La session maître signale que l'utilisateur a choisi un plateau en perspective, en cases losanges (variante C de la session 1), sans adresse de case visible (D-16). Mes aperçus sont en vue de dessus, avec les adresses en marge.
- **Conséquence** : une éventuelle deuxième série (DA-Q4) se fera dans cette vue en perspective, sans adresses à l'écran, en restant loin de l'allure de Polytopia (D-03). Point d'attention : Polytopia utilise lui aussi des losanges ; l'originalité devra venir du trait, des couleurs et des volumes, pas de la grille.
- **Prochaine étape** : attendre le résultat du tri.

## 2026-11-27 · Question DA-Q4 ajoutée au catalogue

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, a55c81d
- **Réalisé** : à la demande de la session maître, ajout dans `catalogue.json` de la question 4 du rapport (deuxième série de variantes avant la session 1), en DA-Q4 avec les options a et b, recommandation a.
- **Vérifications** : `python3 -m json.tool` passe.
- **Note** : le commit a55c81d avait aussi modifié l'entrée précédente du journal ; cette modification est annulée ici, le passé du journal ne se réécrit pas.

## 2026-11-27 · Catalogue au format de la page de choix

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log`
- **Objectif** : demande de la session maître : fichier `catalogue.json` pour la page où l'utilisateur coche ses choix.
- **Réalisé** : `catalogue.json` (12 idées, 3 questions, une image par option) ; DA-000 et DA-001 réduites à 256 couleurs pour passer sous 1 Mo (1,5 et 1,3 Mo avant, 0,3 et 0,5 Mo après).
- **Vérifications** : `python3 -m json.tool` passe ; chaque chemin d'image existe ; limites de mots contrôlées par script ; DA-001 réduite regardée, pas de défaut visible.
- **Prochaine étape** : attendre les choix de l'utilisateur.

## 2026-11-27 · Premiers aperçus : cinq styles, quatre palettes, trois interfaces

- **Auteur** : Claude, session S6
- **Branche et commit** : `s6-direction-artistique`, voir `git log`
- **Objectif** : mission S6, point 1 à 3 : styles graphiques, palettes, interfaces, montrés sur la même scène type.
- **Réalisé** : 13 images DA-000 à DA-012 (`apercus/`), catalogue, sources, et dans `source/` le moteur de rendu (HTML et SVG dessinés par le code, rendu Playwright à l'échelle 2). Couleurs des clans choisies par recherche automatique pour maximiser l'écart minimal (OKLab) sous trois simulations de daltonisme, puis ajustées à la main ; terrains de même.
- **Décisions** : aucune décision de l'utilisateur ; propositions seulement. Choix de travail : cases carrées vues de dessus (pas d'isométrie, pour s'éloigner de Polytopia), nos pions ronds et ceux de l'ennemi en losange pour ne pas dépendre de la couleur.
- **Vérifications** : chaque image regardée après rendu ; contrastes et écarts calculés par `couleurs.js` (valeurs dans le catalogue) ; PNG contrôlés sans bloc de métadonnées (seulement IHDR, IDAT, IEND) ; contrôle `depot-public` avant push.
- **Non vérifié sur téléphone** : taille réelle des cases en main, plein soleil, confort du pouce, fluidité des effets, lecture par des personnes daltoniennes (simulation seulement).
- **Problèmes et dette** : la palette Lavis a des terrains très proches (0,04), seuls les symboles les séparent ; la police du Carnet a des chiffres à l'ancienne (1 ≈ I).
- **Prochaine étape** : attendre les choix de l'utilisateur transmis par la session maître.
