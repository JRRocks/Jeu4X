# Journal de la session 1 : environnement de jeu

> Entrée la plus récente en haut. On ne modifie ni ne supprime une entrée passée.

## 2026-12-02 · Essai 0.1.86 livré (attaques rendues, case rouge)

Claude, session S1.

- Runs 84 (case rouge) et 85 (attaques Voxel) annulés sur GitHub avant publication (par le compte du dépôt, sans doute pour aller au plus récent). Run 86 (fce6b99) : tests verts, émulateur tout vert (17 lignes OK). `essai-0.1.86`, 24 991 458 octets (25,0 Mo).
- Son texte de pré-version ne dit que la dernière ligne (les cinq thèmes) : la case rouge et le retrait des combats A/B/C n'y sont pas, faute des essais 84 et 85. Corriger le texte d'une pré-version est refusé à cette session (HTTP 403) : à faire à la main sur GitHub si besoin. NOUVEAUTES : les sections 0.1.84 à 0.1.86 sont réunies en « Essai 0.1.86 ».
- Poids : 25,0 Mo, le seuil de S7 ; la décision PE-14 (télécharger les thèmes autres que Voxel depuis le jeu) revient à la session maître.

## 2026-12-02 · Attaques rendues dans les cinq thèmes

Claude, session S1.

- Fusionnés : `s6-2-styles` b8a768c (Art déco, Faïence, même écriture que le Voxel) et `s6-direction-artistique` aafc421 (Jouet de bois, Miniature dorée). Bandes copiées dans `assets/themes/<thème>/animations/` : Art déco 0,9 Mo, Faïence 0,9 Mo, Jouet de bois 1,4 Mo, Miniature dorée 1,2 Mo, Voxel 1,4 Mo (5,8 Mo en tout).
- S6 écrit `animations.json` autrement : `bandes` au lieu de `animations`, `coup` et `tir` (nuls pour les tirs), `elan_cases` en un seul nombre, 14 images par seconde, flèche en 8 caps de 64 × 64, sans paramètres de vol. `Bandes` lit les deux écritures : sans image du coup, le coup porte à l'arrivée du projectile ; une avance unique devient un aller-retour culminant au coup ; vol par défaut (flèche 5 images, cloche 0,12 ; pierre 6 images, cloche 0,33) ; une flèche à caps prend le cap le plus proche de sa course au lieu d'être tournée. Les images par seconde viennent du thème.
- `BandesTest` : dans les cinq thèmes, les 23 attaques se lisent (élan, coup, projectile pour l'archer et la catapulte) et se décodent en 240 px de haut. 99 tests, aucun échec.
- Poids attendu de l'APK : environ 25 Mo (19,4 + 5,8). C'est le seuil de S7 (PE-14 : télécharger les thèmes autres que Voxel depuis le jeu) : à trancher par la session maître.

## 2026-12-02 · Attaques rendues de S6.2 branchées (Voxel, D-57)

Claude, session S1.

- `s6-2-styles` f8b07ab fusionnée : 24 bandes `attaque_<clan>_<type>.webp`, `lunette_veil_astronome.webp`, deux projectiles et `animations.json`, copiés dans `assets/themes/voxel/animations/` (1,4 Mo).
- `Bandes` lit `animations.json` : nombre d'images, élan par image (avance vers la cible, hauteur, en cases), image du coup, image du tir, projectile (images de vol, cloche, hauteurs). Projectiles décodés avec la bande.
- Dessin : l'attaquant joue sa bande à 16 images par seconde (62,5 ms par image sur 900 ms) ; l'élan est rejoué vers la vraie cible (une case = vecteur vers la case voisine, une hauteur = 1,224 demi-largeur) ; miroir pour une cible à gauche ; teinte de nuit (bleu froid, modulée) ; pas de geste du code pour lui. La cible réagit à l'image du coup (geste et éclat décalés). Flèche et pierre volent en cloche, tournées selon leur course, dessinées par-dessus le plateau.
- « Essais d'animation » : la ligne Combat est retirée ; sans bande (autres thèmes), le geste A du code. Mort et cases gardent leurs variantes.
- `AnimationsJeuTest` : une attaque Voxel joue sa bande jusqu'à ses dernières images (`SuiviBandes`, tests). 98 tests, aucun échec.
- Pas encore branchés : la lunette de l'Astronome (bande livrée, l'action Lunette n'a pas d'animation pour l'instant) ; Art déco et Faïence suivront au même format.
- Rythme des coups de nuit : non traité (voir l'entrée précédente).

## 2026-12-02 · D-57 : la case rouge (A) ; combats A/B/C abandonnés

Claude, session S1.

- Réponses de l'utilisateur (session maître, D-57) : case rouge A ; combats A/B/C abandonnés au profit des attaques rendues dans Blender par type (S6.2 les raccourcit et fait les neuf types) ; variantes de mort et de cases gardées ; lecture des bandes à préparer (fait, 96f029e) ; mort de nuit à corriger (fait, 96f029e, essai en cours).
- Case rouge : la case de chaque cible est remplie de rouge (50 %, 70 % pour la cible annoncée), liseré blanc ; les anneaux rouges sont retirés. `ApercuCible` et `ApercuCibleTest` supprimés (les planches restent dans `apercus/d56`). Capture `combat` vérifiée. 98 tests, aucun échec.
- Les variantes de combat restent dans « Essais d'animation » jusqu'au branchement des bandes de S6.2 ; je les retirerai alors.
- NOUVEAUTES : la mort de nuit compte pour l'essai en cours (0.1.83, si le numéro suit) ; la section suivante n'a que la case rouge.

## 2026-12-02 · Mort de nuit animée ; lecture des bandes Blender (D-56)

Claude, session S1.

- Session maître : mes messages lui sont refusés (appareil de confiance). Elle lit désormais mes résultats par `list_events` et ce journal. Rapport en fin de tour, ici et dans la conversation.
- **Mort de nuit sans animation** : cause trouvée. Une unité du joueur qui meurt emporte sa vision, sa case n'est plus « vue » après le coup, et `evenements` ne gardait que les morts sur une case vue après. Correction : vue avant **ou** après (unités et monstres). Et les coups des monstres sont maintenant reconnus : un monstre resté en place, voisin d'une unité blessée ou détruite que personne d'autre n'a frappée (hors riposte), fait le geste d'attaque ; le monstre frappé ou qui frappe bouge comme une unité. Test dans `AnimationsTest`.
- Rythme des coups de nuit : les monstres jouent tous dans la même action du moteur (fin du tour), leurs coups s'animent donc ensemble. Les séparer demanderait un découpage côté moteur : à décider.
- **Bandes Blender** (format S7 et S6.2, 1b0fd65) : `Bandes.kt`. Fichier `themes/<thème>/animations/attaque_<clan>_<unité>.webp`, images de 192 × 240 (12 au plus), même ancre que les sprites. Décodage hors du fil d'affichage dès que l'attaque est annoncée (ou que l'ordinateur attaque), cache LRU de 12 bandes, cache neuf à chaque thème. L'attaquant joue sa bande pendant l'attaque (10 % à 80 % du temps), en miroir si la cible est à gauche. Sans bande livrée, rien ne change. Teinte de nuit : à poser quand les premières bandes arriveront. `BandesTest` avec des bandes fabriquées. 99 tests, aucun échec.

## 2026-12-01 · Essais 0.1.81 (toucher) et 0.1.82 (défauts) livrés

Claude, session S1.

- CI 71543dc (n° 81) et 8a75dd3 (n° 82) : tests verts, émulateur tout vert (17 lignes OK chacun, mise à jour N → N+1 comprise). `essai-0.1.81` : le toucher (T1 à T5) ; `essai-0.1.82` : les défauts du rapport, 19,4 Mo. NOUVEAUTES : sections closes, « Prochaine version » vide.
- S7 et S6.2 ont fixé le format des animations Blender (commit 1b0fd65 de s7-performances, `docs/performances/animations.md`) : l'attaque seule en bande WebP (qualité 90, 192 × 240, 12 images au plus, clan peint, jour) ; coup reçu, mort, déplacement, retournement et teinte de nuit restent au code ; décodage hors du fil d'affichage, cache LRU d'une douzaine de bandes.

## 2026-12-01 · Défauts du rapport (suite) et aperçus de la case rouge (D-56)

Claude, session S1.

- Corrigés (sans aperçu, ce sont des défauts) :
  - l'attaquant n'est plus pâli pendant sa propre attaque ;
  - le titre de la fiche passe par `NomEntier` (« Porte-pavoi / s ») ;
  - « Retour » et « Finir le tour » se partagent la fenêtre, sur une ligne chacun ;
  - la poignée des tiroirs reste sous la barre d'état (`statusBars`) ;
  - le fond de l'accueil passe sous les barres d'Android (régression de 0.1.79 : la couleur de la fenêtre, sable, s'y voyait) ;
  - « Avancer jusqu'à la nuit » est grisé avec « Il fait déjà nuit. » ;
  - les grands boutons (« Reprendre », « Rejouer », « Commencer ») gardent la police du thème quand il n'a pas de police de titre (régression de D-53 : `fontFamily = null` remplaçait la police).
- Restent : la mort de nuit pendant le tour adverse, sans animation (à reproduire d'abord) ; combats A/B/C ; lecture des animations Blender (format attendu de S6.2 et S7).
- Combats A/B/C, d'après le code : le réglage s'applique (`StyleAnim(preferences.anCombat…)`), mais A et B ne diffèrent que par un trait d'arme de 0,15 s, et C par un saut de 22 px de l'attaquant ; à vitesse normale (900 ms), c'est invisible. À refaire plus marqué, avec des GIF d'aperçu.
- Aperçus de la case rouge : `ApercuCible` (tests seulement) et `ApercuCibleTest`. Planches `docs/environnement/apercus/d56/planche-voxel.png` et `planche-art-deco.png`, de gauche à droite : avant (anneau), A case pleine, B bord épais, C pulsation (creux, plein) ; en dessous, la cible annoncée (avant, A, B).

## 2026-12-01 · Toucher (D-56, T1 à T5)

Claude, session S1.

- Rapport de « Jeu4X local » sur 0.1.80, transmis par la session maître : le toucher passe sous les panneaux, et une unité prend la case de derrière.
- **T1** : `Modifier.absorbeToucher()` (`Toucher.kt`) sur la barre du haut, les pastilles des scores et le panneau du bas ; leurs boutons gardent le toucher. Quand une unité est choisie, la vue remonte (300 ms) pour garder l'unité, ses cases « aller » et ses cibles au-dessus du panneau actuel (`basVu`), sans passer sous la barre du haut.
- **T2 à T4** : `caseTouchee` (`Toucher.kt`, fonction pure) :
  0. le cercle rouge d'une cible répond partout ;
  1. le cœur (60 %) de la case visée l'emporte ;
  2. sinon, les silhouettes, de devant d'abord : unités et monstres (disque de 20 à 20 au-dessus du centre, plus petit que le cercle dessiné), villes (30 à 26) ;
  3. sinon, la case visée.
- **T5** : `toucherCase` sur la cible annoncée lance l'attaque.
- `ToucherTest` : T2, T3, T4 sur des points calculés ; T5 en partie ; T1 en touchant le panneau et la barre au-dessus de cases du plateau. Ce test échoue sans `absorbeToucher`, vérifié. `CadrageVu.caseSous` (tests) ajouté. 96 tests, aucun échec.
- Reste de D-56 (cible en case rouge avec aperçus, combats A/B/C trop proches, lecture des animations Blender, et les autres défauts du rapport) : après l'essai du toucher.

## 2026-12-01 · Essai 0.1.80 livré (D-55)

Claude, session S1.

- CI bcd4a9a (n° 80) : tests verts ; émulateur tout vert ; pré-version `essai-0.1.80`, 19,4 Mo, texte réduit à la ligne D-55. NOUVEAUTES : section close en « Essai 0.1.80 », « Prochaine version » vide (la CI écrira « Corrections. » si elle le reste).
- Le message de livraison à la session maître a été refusé par le serveur (appareil de confiance exigé) : transmis à l'utilisateur pour qu'il le relaie.

## 2026-12-01 · D-55 : unités trop chères en grisé ; « Ce qui change » par version

Claude, session S1.

- Réponses de l'utilisateur (par la session maître) : A Play Protect, non ; B « Ce qui change » ne dit que la dernière version ; C unités trop chères en grisé.
- C : `Partie::trop_chers(case)` (moteur : mêmes conditions que la production, sauf les vivres ; ne change rien), pont `Moteur.tropChers`, `Partie.tropChers`, `PartieViewModel.tropChers`. Dans la ville, après les tuiles à recruter, les trop chères : image et logo pâlis, nom et prix en couleur secondaire, état « pas assez de vivres » pour TalkBack ; toucher ne fait rien, l'appui long ouvre la fiche. Contraste « secondaire / bouton » ajouté à `ContrastesThemesTest` (4,5:1 passé dans les cinq thèmes, jour et sombre). `TropChersTest` (Art déco, Voxel) ; planche `docs/environnement/apercus/d55/planche.png`.
- B : `docs/NOUVEAUTES.md` refait par essai (0.1.78, 0.1.79, puis « Prochaine version » avec D-55 seulement). La CI écrit « Corrections. » si la section du haut est vide ou identique au texte du dernier essai. Le filtre de chemins de la CI existait déjà : un commit de journal ne publie rien (5bad0b8 n'a pas lancé d'essai) ; la 0.1.79 répétait la 0.1.78 parce que la section n'avait pas été vidée.
- 91 tests Kotlin et 43 tests du moteur verts.

## 2026-12-01 · Essai 0.1.79 livré (défauts à 360 dp)

Claude, session S1.

- CI d3673ef (n° 79) : tests verts, dont `TextesCoupesTest` ; émulateur tout vert (17 lignes OK, mise à jour N → N+1 comprise) ; artefact `captures-360dp` (144 Mo) ; pré-version `essai-0.1.79`, 19,4 Mo, texte tiré de NOUVEAUTES.

## 2026-12-01 · Huit défauts vus sur un Galaxy S25 (360 dp), et contrôle des textes coupés

Claude, session S1.

- Rapport de « Jeu4X local » (essais 0.1.75 à 0.1.78, émulateur Galaxy S25), transmis par la session maître. Reproduit ici avec Robolectric à 360 × 780 dp et une taille de texte Android de 1,15 et 1,3 : les défauts 1, 2, 3 et 5 apparaissent à 1,3, pas à 1,0 (les captures de CI étaient à 1,0).
- `TextesCoupesTest` (nouveau) : vraie partie jouée jusqu'au tour 15 de nuit, cinq thèmes, texte à 1,0 / 1,15 / 1,3. Écrans : réglages, aide, plateau, ville (recrutement au tour 1, puis plus tard), unité, combat, arbre, menu, fin du tour, accueil, nouvelle partie, carnet. Pour chaque texte : tronqué, ligne plus large que sa place, mot coupé, rogné (proportions changées), sous 55 %, dépasse de son bouton, sort de l'écran ; bouton Menu entier ; version de l'accueil au-dessus de 56 dp réservés aux barres. Captures `build/captures/360`, versées en artefact `captures-360dp` par la CI.
- Corrections :
  1. barre du haut : `Ajuste` (nouveau, `Pictos.kt`) réduit à l'échelle le tour et la nuit d'un côté, vivres et points de l'autre ; le bouton Menu garde ses 48 dp ;
  2. « Difficile » : `NomEntier` sur une ligne, marges de 10 dp ;
  3. « COMMENCER » : `NomEntier` dans la police de titre ;
  4. tuiles de la ville : hauteur minimale 112 dp, rangée à la hauteur de la plus haute (`IntrinsicSize.Max`) ;
  5. vignette de thème : `NomEntier` ;
  6. accueil : le décor rapetisse selon la place et la taille du texte (`BoxWithConstraints`) ;
  7. légende sous l'unité : trois textes, un par variante de cases (A points, B cases colorées, C cases éclairées), « cercles rouges » pour la cible ;
  8. fiche : l'icône de l'œil s'appelle « Vision » (`IconeNommee(nom = …)`).
- 90 tests, aucun échec. Non vérifié : le vrai téléphone (barres d'Android réelles, police du système Samsung).
- Questions A (Play Protect), B (nouveautés depuis la version installée), C (unités trop chères en grisé) : attendent l'utilisateur, non codées.

## 2026-12-01 · Essai 0.1.78 livré (D-54, libellés)

Claude, session S1.

- Run 77 (758c081, avec la pastille « Suivante ») annulé avant publication, à la demande de la session maître.
- CI e428a60 (n° 78) : tests verts ; émulateur tout vert, dont la mise à jour 78 → 79 par le faux serveur. Pré-version `essai-0.1.78`, texte tiré de NOUVEAUTES, 19,4 Mo. Sur la capture de l'émulateur, « PLUS TARD » et « METTRE À JOUR » tiennent sur deux lignes, plus rien de coupé.
- Les essais 0.1.75 et 0.1.76 existent aussi (libellés de la fenêtre de mise à jour, puis aperçus D-52) : depuis 0.1.74, la fenêtre du jeu propose directement 0.1.78.

## 2026-12-01 · D-54 (remplace D-53) : portraits et signal, sans « Suivante »

Claude, session S1.

- La session maître confirme B + C, sans A. Retirés : la pastille « 1 / 3 · Suivante », `uniteSuivante`, `fermerMontrer`, `montrerUnites`, `Affichage.montrer`, la chaîne `fin_suivante`.
- Toucher un portrait ferme la fenêtre, amène la vue sur l'unité (500 ms) et la choisit. Le signal (anneau et « ! ») ne vit que pendant que la fenêtre est ouverte.
- La fenêtre de fin du tour descend en bas, sur un voile léger (`Fenetre(enBas = true)`) : au milieu, elle cachait les unités signalées (vu sur les captures). C'est la disposition de l'aperçu C.
- `MontrerTest` réécrit (portrait touché, Retour, fin du tour). 87 tests, aucun échec. Planche : `docs/environnement/apercus/d53/planche.png`.

## 2026-12-01 · D-53 codé : portraits dans la fenêtre de fin du tour, signal, « Suivante » ; libellés de boutons

Claude, session S1.

- La session maître a transmis « A + C ». Puis l'utilisateur, dans cette session, sur une capture de l'aperçu B : « Utilise ce display, qui est très visuel donc parlant ». Fait : les portraits de B remplacent le bouton « Montrer les unités » de A ; le signal de C (anneau et « ! ») et la pastille « 1 / 3 · Suivante » de A sont gardés. À confirmer par la session maître.
- `PartieViewModel` : `casesActives`, `montrerUnite(case)`, `uniteSuivante`, `fermerMontrer`, `Affichage.montrer`, `centrerSur` ; `Affichage.signalees`. Retour ferme la pastille ; finir le tour aussi. Règles inchangées.
- `EcranPartie` : `PortraitsActifs` (76 dp, pas restants), `PastilleSuivante`, `signaler` (dessiné avec le plateau), vue amenée sur l'unité en 500 ms.
- Libellés : `BoutonCarre`, `BoutonPicto`, `Grand` (accueil) et `Bouton` passent par `NomEntier` (deux lignes ou plus petit) ; « RALLIER LE VILLAGE » tient sur deux lignes. `SurveillanceNoms` (pour les tests) ; `LibellesBoutonsTest` mesure chaque libellé trouvé dans le code, dans chaque sorte de bouton, dans les cinq thèmes, sans faute.
- `MontrerTest` (Art déco et Voxel) ; captures `docs/environnement/apercus/d53/planche.png`. 87 tests, aucun échec.

## 2026-11-30 · Aperçus D-52 (montrer les unités qui peuvent encore agir)

Claude, session S1.

- `ApercuMontrerTest` : vraie partie en fond (Art déco et Voxel), fenêtre et marques en maquette de test, prises dans le thème du jeu. Captures : `docs/environnement/apercus/d52` (avant, A, A-après, B, B-après, C, C-après ; planches `planche-art-deco.png`, `planche-voxel.png`).
  - A : bouton « Montrer les unités » ; après : l'unité choisie et une pastille « 1 / 3 · Suivante ».
  - B : portraits des unités dans la fenêtre, avec leurs pas restants ; toucher un portrait y mène.
  - C : la fenêtre descend sans voile sombre, les unités se signalent (anneau et « ! ») ; toucher une unité signalée la choisit.
- `CadrageVu` (interne, `EcranPartie.kt`) : retient le dernier cadrage dessiné, pour placer les marques des aperçus. Rien de visible.
- Vu au passage : le bouton « Rallier le village » se lit « RALLIER LE » (coupé). À corriger avec D-52.
- Rien n'est codé avant le « oui ».

## 2026-11-30 · Essai 0.1.74 livré ; libellés de la fenêtre de mise à jour

Claude, session S1.

- CI 2daf90b (n° 74) : tests cargo et Kotlin verts ; émulateur tout vert avec R8, dont la rubrique Thème et la mise à jour 74 → 75 par le faux serveur (empreinte vérifiée, jeu rouvert, plus rien à proposer). Pré-version `essai-0.1.74`, texte tiré de NOUVEAUTES, APK 19,4 Mo (19 393 365 octets, contre 24,6 Mo pour 0.1.67).
- Sur la capture de l'émulateur (320 × 640 dp, Faïence en majuscules), les boutons lisaient « PLUS » et « METTRE À » : libellés coupés. Les boutons de la fenêtre passent par `NomEntier` (deux lignes ou plus petit, jamais coupé). `FenetreMajTest` en Faïence vérifie « PLUS TARD » et « METTRE À JOUR ». Pour l'essai suivant.

## 2026-11-30 · Essai 0.1.73 à l'émulateur : deux échecs corrigés

Claude, session S1.

- CI c3160db (n° 73) : tests verts ; à l'émulateur, installation, partie, nuit, fin, carnet, plantage et fenêtre de mise à jour OK ; deux échecs.
  - « Rubrique Thème absente » : la rubrique « Essais d'animation » allonge les Réglages, le grand glissement passait au-delà de Faïence. Le script descend maintenant par petits pas jusqu'à voir Faïence.
  - « Mise à jour : version toujours 73 » : avec le texte de NOUVEAUTES (six lignes), les boutons de la fenêtre sortaient de l'écran (toute la fenêtre défilait). Seul le texte de « ce qui change » défile désormais ; les boutons restent à l'écran. Test `FenetreMajTest` (écran 320 × 640 dp, 30 lignes) ; `etat` et `fenetre` du `MajViewModel` passent en `internal set` pour ce test.
- `./gradlew :app:testDebugUnitTest` : 84 tests, aucun échec.

## 2026-11-30 · Spécialités codées (D-51) ; correctif de la CI (APK N effacé)

Claude, session S1.

- **Moteur** : `TypeUnite::ecarts()` calcule les écarts à l'unité classique de S2 depuis les tables et les règles (`Ecart`, `UNITE_CLASSIQUE`, `BONUS_SIEGE`, `BONUS_GARDE`, `PORTEE_LUNETTE`, `COUT_MONTAGNE_PLANEUR`, `garde()`, `frappe_repli()`, `lunette()`, `cout_montagne()`). Les règles utilisent ces constantes : comportement inchangé (empreinte de l'auto-contrôle identique). Test `ecarts_des_neuf_types_comme_s2`. `cargo test -p regles` : 43 réussis.
- **Pont** : `Moteur.fiche(type)` → coût, vie, attaque, défense, écarts. Kotlin `FicheType.de(t)`, `libelleEcart`. La liste `FICHES` recopiée dans `EcranPartie` est supprimée : la carte d'unité lit le moteur.
- **Écran (choix de l'utilisateur)** : logo A (24 dp) dans le coin de chaque tuile de recrutement et à côté du nom de l'unité ; appui long sur la tuile ou sur le portrait → fiche en tiroir du bas (Retour, voile, croix). Sur la tuile, le prix n'a plus de bulle de nom (`ValeurIcone(bulle = false)`) : l'appui long est à la fiche. Le déplacement prend `icone_deplacer` dans les thèmes de S6.
- **Tests** : `FichesTest` (neuf types : Éclaireur et Catapulte à 6 de vie ; appui long, Retour, croix ; captures `build/captures/d51`), `ThemesTest` (neuf logos par thème). `./gradlew :app:testDebugUnitTest` : 83 tests, aucun échec. Aperçus : `docs/environnement/apercus/d51`.
- **CI** : la seconde compilation (N+1, D-50) vidait `outputs/apk/essai` et l'émulateur ne trouvait plus l'APK N (« ÉCHEC installation »). L'APK N attend dans `app/build/abri` pendant ce temps.

## 2026-11-30 · Noms d'icônes D-48 alignés (S6.2 76ca234)

Claude, session S1.

- `s6-2-styles` 76ca234 fusionnée : dans Voxel, Art déco et Faïence, `specialite_<type>` devient `logo_<id>` et `ecart_<x>` devient `icone_<x>`, comme chez S6. Les copies de l'APK sont renommées (dessins inchangés, compression de PE-10 gardée) ; quatre icônes redessinées par S6.2 recopiées (`icone_exploiter` Art déco et Faïence, `clan_veil`, `clan_vents`, `icone_soir` Faïence).
- `res/values/icones.xml` : 138 noms, sans les anciens `nom_ecart_*` et `nom_specialite_*`, avec `nom_icone_deplacement`.
- `ApercuSpecialitesTest` : plus de repli vers `ecart_<x>`.
- `./gradlew :app:testDebugUnitTest` : 80 tests, aucun échec.

## 2026-11-30 · Allègement de l'APK (S7, PE-08 à PE-12) et icônes D-48 / D-50

Claude, session S1.

- **Icônes fusionnées** : `s6-2-styles` 917a4a6 et `s6-direction-artistique` a123a1c.
  - Logos de spécialité : S6.2 les nomme `specialite_<type>`, S6 `logo_<id>` ; les correspondances sont dans les `icones.json`.
  - Écarts et `icone_mise_a_jour` dans les cinq thèmes.
- **PE-08, R8** : `isMinifyEnabled = true` et `app/proguard-rules.pro`, avec `-dontobfuscate`, `-keepattributes SourceFile,LineNumberTable` et `-keep class fr.jeu4x.app.moteur.Moteur { *; }`.
  - La réflexion sur `android.os.SystemProperties` (adresse de l'essai) vise une classe du système, qu'R8 ne touche pas.
  - `assembleEssai` local réussi, sans avertissement bloquant.
- **PE-09** : `assets/icones/` retiré. Un nouveau test (`ThemesTest`) lit dans les sources toutes les icônes que le code affiche et vérifie que chaque thème les porte toutes. Seules exceptions : « précédent » en miroir, et `icone_mise_a_jour`, qui a son repli. Il passe.
- **PE-10** : 1 193 WebP recompressés par `outils/perf/alleger.py` de S7, pixels revérifiés ici avant chaque copie (−238 Ko).
- **PE-11** : les fichiers `merveille_veil*` sont retirés, avec un alias vers `merveille_tour_veil` dans `Sprites.ouvrir`. Pixels identiques vérifiés. Le nom n'est appelé nulle part par le code.
- **PE-12** : les 6 effets passent de PNG en WebP sans perte, pixels identiques vérifiés.
- **Poids** : APK d'essai local de **19,4 Mo**, contre 24,6, icônes de D-48 et D-50 comprises.
- Polices et musique inchangées.
- Tests verts. L'essai complet à l'émulateur, avec R8, se fera à la CI.

## 2026-11-30 · D-48 : aperçus du logo et de la fiche de spécialité

Claude, session S1.

- `specialites.json` de S2 (64cd630) relu : unité classique, écarts par type.
- Icônes copiées dans les assets, sans qu'aucun écran ne les affiche encore :
  - logos et écarts de S6 (f44713f) pour Jouet de bois et Miniature dorée ;
  - écarts de S6.2 et `icone_mise_a_jour` (937b50e) pour Voxel, Art déco et Faïence.
- `res/values/icones.xml` régénéré : 155 noms TalkBack.
- Les écarts n'ont pas le même nom chez S6 (`icone_<x>`) et chez S6.2 (`ecart_<x>`) : j'ai demandé l'alignement sur `icone_<x>`. Les logos du Voxel, d'Art déco et de Faïence ne sont pas encore livrés.
- Aperçus (`ApercuSpecialitesTest`), en Jouet de bois (vrais logos) et en Voxel (logos en pointillé), dans `docs/environnement/apercus/d48/` :
  - ville-A : le logo dans le coin de la carte de recrutement ;
  - ville-C : les écarts en petit sur la carte ;
  - unite : le logo à côté du nom ;
  - la fiche (tiroir) de la Catapulte et de l'Éclaireur : vie, attaque, défense, prix, puis une ligne par écart, en icône et en nombre.
- Rien n'est codé. La fiche devra lire les valeurs dans le moteur : il faudra exposer la fiche d'un type d'unité par le pont JNI.

## 2026-11-30 · D-50 : mise à jour depuis le jeu (fenêtre à l'ouverture)

Claude, session S1. Choix de l'utilisateur : variante C.

- **Brique** : `maj-auto-github` de la Library (`src/MiseAJour.kt`), reprise dans `app/.../maj/MiseAJour.kt`.
  - Variantes « dépôt de code public » et « à chaque ouverture » (Carnet de recette) : plancher d'une minute, échec non retenu.
  - Correctif de l'annulation avalée gardé.
  - Lecture JSON avec `org.json`, pour ne pas ajouter `kotlinx-serialization`.
- **Adaptations à l'essai**
  - Lecture de `/releases?per_page=30`, plus grand numéro parmi les balises `essai-` (le vrai jeu : `apercu-`).
  - Nom D-17 `Jeu4X-essai.<version>.apk`, `versionCode` = dernier nombre.
  - Empreinte SHA-256 (`digest`) calculée pendant le téléchargement et comparée. Sans empreinte annoncée, refus.
- **Interface**
  - `MajViewModel` porte l'état : proposée, à autoriser, téléchargement, échec.
  - `MainActivity.onStart` lance la vérification ; `onStop` réarme « Plus tard », sauf pendant une rotation.
  - `FenetreMaj` montre la version, « Ce qui change » (texte de la pré-version en texte simple), le poids, puis « Plus tard » ou « Mettre à jour ». Elle montre aussi la progression, l'étape d'autorisation d'Android expliquée en une phrase, et les échecs en français.
  - La fenêtre s'ouvre sur l'accueil à chaque ouverture.
  - Le menu en jeu garde une ligne « Mise à jour 0.1.N ».
  - Icône provisoire `icone_importer`, en attendant `icone_mise_a_jour`, demandée à S6.2 et S6.
- **Manifeste** : `INTERNET`, `REQUEST_INSTALL_PACKAGES`, `FileProvider` (`res/xml/fichiers_maj.xml`). Pour l'essai seulement, `reseau_essai.xml` autorise le HTTP vers 10.0.2.2, pour le faux serveur de l'émulateur.
- **Nouveautés** : `docs/NOUVEAUTES.md`, section du haut. La CI en fait le texte de la pré-version (`--notes`).
- **Essai à l'émulateur, de N vers N+1**
  - La CI compile aussi la N+1, avec la même clé.
  - `essai-emulateur.sh` sert `releases.json` et l'APK N+1 sur 10.0.2.2:8765 (`python3 -m http.server`). La propriété `debug.jeu4x.maj_url` fixe l'adresse.
  - L'autorisation d'installer est accordée par `appops`. Le script touche « Mettre à jour », puis le bouton de l'installateur, et vérifie que le `versionCode` passe à N+1.
  - Le reste de l'essai pointe vers une adresse qui ne répond pas : rien ne s'affiche.
- **Tests** : `MiseAJourTest` (choix de la plus récente balise `essai-`, numéro, empreinte, minute, échec, annulation, texte simple). Tous verts.

## 2026-11-30 · D-49 : animations du combat, de la mort et du déplacement (code)

Claude, session S1. Choix de l'utilisateur (D-49) :
- combat A, B et C, et mort A, B et C, à essayer en jouant ;
- cases B et C, l'actuelle A restant disponible ;
- trajet C seulement, avec le coût de chaque case.

- **Moteur** : `Partie::chemin(depart, arrivee)` rend les cases traversées et le coût d'entrée de chacune, tiré des `chemins` du moteur. Test `chemin_suit_les_couts`. Pont JNI `Moteur.chemin`, et `Partie.chemin` côté Kotlin.
- **Application**
  - `Affichage.chemin` est demandé au moteur avant chaque déplacement, celui du joueur comme celui de l'ordinateur.
  - `evenements()` reconnaît désormais les attaques (une unité qui vient d'attaquer, et la cible touchée la plus proche), les monstres blessés ou abattus, et le type de l'unité détruite.
- **Dessin** (`EcranPartie.kt`)
  - `gesteCombat` : élan, bond et retour, tremblement, riposte. En C, saut et écrasement de la cible.
  - `effetsCombat` : éclat rouge ; trait d'arme aux couleurs du thème en B, étincelles en A et C.
  - `mort` : A s'enfonce ; B éclate en cubes (Voxel) ou en éclats ronds ; C tombe sur le côté.
  - `positionSurChemin` et `traceChemin` : l'unité avance au rythme des pas (deux pas sur une case qui coûte 2). Le pointillé du chemin s'affiche, avec des traces de pas et l'icône du terrain qui ralentit.
  - Les cases où aller existent en A (pastilles), B (teintées) et C (zone pâle).
- **Rythme** : `dureeAnimation` donne 900 ms pour un combat, 700 pour une mort, 170 par pas. × 1,25 en vitesse « Posée », × 0,55 en « Rapide ». La pause de l'ordinateur laisse finir l'animation.
- **Coupures** : le réglage « Animations du plateau » et l'option d'Android `ANIMATOR_DURATION_SCALE` = 0 coupent les animations.
- **Sons calés** : attaque à l'élan, dégâts ou mort au choc, un pas à chaque case.
- **Réglages, version d'essai seulement** : rubrique « Essais d'animation » (combat, mort et cases en A, B ou C), gardée dans les préférences. Par défaut : combat A, mort B, cases B.
- **Tests** : `AnimationsJeuTest` joue une vraie attaque pour chaque variante, et un vrai déplacement long. Il vérifie que l'attaque est reconnue, la durée de 900 ms, et le chemin du moteur jusqu'à la case touchée. Les images sont dans `docs/environnement/apercus/d49/jeu-*.gif`.
- Tous les tests sont verts, Kotlin et Rust.

## 2026-11-30 · D-48 : les noms d'unité ne se coupent plus au milieu d'un mot

Claude, session S1.

- `main` fusionnée (d12855b), avec la mission D-48.
- Défaut vu par l'utilisateur : « Porte-pav / ois » sur la carte de recrutement.
- Correctif : `NomEntier` (`Pictos.kt`).
  - Il ne coupe qu'aux espaces et aux tirets, sans césure (`Hyphens.None`, `LineBreak.Heading`). Si un mot ne tient pas, le texte rapetisse, jusqu'à 70 %.
  - Il garde la police du thème : le style part de `LocalTextStyle`.
  - Il sert sur les cartes de la ville et dans le combat.
- `NomsUnitesTest` vérifie les 9 noms d'unité dans les 5 thèmes, sur 80 dp (carte de la ville) et 150 dp (combat) : pas de coupure au milieu d'un mot, pas de débordement. Il passe.
- Captures des villes regardées : « Porte- / pavois » se coupe au tiret dans Jouet de bois et Miniature dorée, et tient sur une ligne ailleurs.
- Les aperçus de D-48 attendent `specialites.json` de S2.

## 2026-11-30 · D-47 : aperçus de la mise à jour depuis le jeu

Claude, session S1.

- `main` fusionnée (57063de), avec la mission D-47.
- Fiche `maj-auto-github` de la Library lue en entier. Je reprendrai `src/MiseAJour.kt`, qui contient le correctif de l'annulation avalée, avec les variantes « dépôt de code public » et « à chaque ouverture » de Carnet de recette.
- Aperçus (`ApercuMajTest`, maquettes posées sur les vrais écrans), en Voxel et en Art déco, dans `docs/environnement/apercus/d47/` :
  - A : ligne d'état en haut de l'accueil (proposée, téléchargement, autorisation d'Android expliquée), reprise dans les Réglages ;
  - B : pastille sur « Réglages », la proposition étant dans les Réglages ;
  - C : fenêtre à l'ouverture, avec ce qui change.
- L'icône de mise à jour est provisoire (`icone_importer`). Il faudra en demander une à S6.2 et S6 après le choix.
- Rien n'est codé.

## 2026-11-30 · D-46 : aperçus animés (combat, mort, déplacement)

Claude, session S1.

- `main` fusionnée (4be1020), avec la mission D-46.
- `ApercuAnimationsTest` : maquette de test, une scène du plateau dessinée image par image (27 images pour le combat, 21 pour les autres), puis assemblée en GIF. Tout est dessiné par le code, sur les sprites du thème : aucune image ajoutée à l'APK.
- 12 variantes, en Voxel et en Jouet de bois : `docs/environnement/apercus/d46/<thème>-<variante>.gif`, avec une planche d'images clés par thème.
  - Combat, 0,9 s :
    - A : élan, bond, étincelles ;
    - B : trait d'arme aux couleurs du thème ;
    - C : saut et écrasement de la cible.
    - Les trois variantes ont la riposte et les dégâts qui montent.
  - Mort, 0,7 s :
    - A : l'unité s'enfonce dans le sol ;
    - B : éclat en morceaux, carrés en Voxel, ronds ailleurs ;
    - C : chute sur le côté, avec de la poussière.
  - Cases atteignables :
    - A : pastilles (l'actuel) ;
    - B : cases teintées qui pulsent ;
    - C : zone pâle, et chemin pointillé vers la case visée.
  - Façon d'aller :
    - A : glisse (l'actuel) ;
    - B : pas de case en case ;
    - C : trace du chemin, puis glisse avec une traînée.
- Rien n'est codé dans l'application : j'attends le « oui » de l'utilisateur.

## 2026-11-29 · Essai 0.1.64 livré (D-44, D-45)

Claude, session S1.

- CI n° 64 sur 3141fa8 : verte, avec tests et émulateur.
- APK de 24,6 Mo (23,5 Mio), sous la limite de 25 Mo mais tout près : à surveiller.
- IA difficile : 103 ms au pire.
- Capture du carnet regardée : « Exporter » et « Importer » sont entiers.
- Rapport envoyé à la maître.

## 2026-11-29 · Essai 0.1.62 : vert à l'émulateur, deux coupures corrigées

Claude, session S1.

- CI n° 62 sur de2df54 : verte. APK de 24,6 Mo (23,5 Mio), sous la limite de 25 Mo, mais de peu. IA difficile : 220 ms au pire.
- Deux coupures de texte relevées sur le petit écran de l'émulateur, corrigées :
  - le titre « Carnet » était coupé par les boutons : exporter et importer passent sur la ligne du bilan ;
  - le nom du clan se coupait dans le classement de fin : les valeurs passent sous le nom.
- Dans le carnet, les clans sont remplacés par leurs emblèmes, suivis de « vous » pour le vôtre.
- Tests verts. Captures regardées.

## 2026-11-29 · D-45 : icônes validées, toutes entrent dans l'APK

Claude, session S1.

- L'utilisateur valide les icônes des cinq thèmes (D-45).
- Fusions : `s6-2-styles` db1804a (flèche « devient » renforcée) et `s6-direction-artistique`.
- Toutes les icônes sont copiées dans l'APK, y compris les 7 redessinées : 119 pour Voxel, Art déco et Faïence, 117 pour Jouet de bois et Miniature dorée.
- Il manque à Jouet de bois et à Miniature dorée les icônes « précédent ». `Icone` prend alors « suivant », retourné en miroir.
- `CapturesTest.themes` : pour chaque thème, captures de jour, de nuit, de la ville, de l'arbre, du menu, du combat, de la fin et de l'accueil. Les 40 captures sont regardées.
- Tests verts.

## 2026-11-29 · D-44 : navigation A, arbre B, icônes et corrections de l'audit (code)

Claude, session S1. Structure validée par l'utilisateur (D-44) : navigation A et arbre B.

- **Navigation A**
  - L'accueil a maintenant deux grandes entrées, « Nouvelle partie » et « Défi du jour », plus « Continuer » quand une partie est en cours. Dessous, une rangée de trois icônes : carnet, aide, réglages.
  - Le mode spectateur passe dans Nouvelle partie, sous le nom « Regarder ».
  - Le menu en jeu devient un tiroir du bas. En haut, quatre bascules d'un toucher : bruitages, musique, vitesse, aide. Puis Défaire, Recommencer, Réglages, Accueil, Abandonner, et « Reprendre » au pouce.
  - Réglages et Aide, ouverts depuis une partie, y reviennent (`retour()`).
  - La fin de partie passe en écran plein : classement en icônes, « Rejouer », « Nouvelle carte », puis Revoir, Code (copié dans le presse-papiers) et Accueil.
  - Une revue ouverte depuis la fin revient à la fin.
- **Arbre B** : tiroir à trois onglets, Fer, Terre et Souffle. Chaque avancée montre :
  - son icône et son nom ;
  - son effet en icônes (`EffetAvancee`), avec l'avancée qu'elle exclut ;
  - à droite, une coche, un verrou ou son prix.
  - TalkBack lit le texte complet de l'effet.
- **Une seule règle de fermeture**
  - Les tiroirs se ferment par Retour, par un toucher sur le voile ou par la croix.
  - `retourEnPartie()` gère le bouton Retour : il ferme dans l'ordre la confirmation, le combat, l'arbre, puis le menu. Sur la fin de partie, il ramène à l'accueil. Sinon, il ouvre le menu.
- **Icônes à la place des mots** (`Pictos.kt`)
  - `ValeurIcone` (« +1 » suivi de l'icône), `AvantApres` (« 7 ❤ → 6 »), `IconeNommee`, `Repetee`, `BoutonPicto`, `EnTete`.
  - Les noms TalkBack sont dans `res/values/icones.xml`, repris des `icones.json` de S6 et S6.2. Un appui long les montre dans une bulle.
  - Écrans touchés : barre du haut, fiche d'unité, combat, ville et cadeaux de croissance, exploiter, arbre, fin, carnet, nouvelle partie, réglages, revue (les glyphes ⏮ ◀ ▶ ⏭ sont remplacés par des icônes), aide.
- **Corrections de l'audit**
  - Bord à bord (`enableEdgeToEdge`), avec les marges des barres du système sur chaque écran.
  - « Défaire » (un coup) et « Renoncer » (une attaque) remplacent les deux « Annuler ».
  - Les boutons à contour vert sur bleu nuit ont disparu : retour en icône, et boutons aux couleurs `bouton` et `texte` du thème.
  - Zones de toucher de 48 dp au moins.
- Les lignes d'essai du menu (nuit, finir à ma place) sont en tête du tiroir, pour rester visibles à l'émulateur.
- Script de l'émulateur : le carnet se trouve par « Carnet » et par « · ».
- Tests : Kotlin et Rust verts. Captures regardées : accueil, nouvelle partie, unité, ville, combat, arbre, menu, fin, carnet, réglages, aide, revue.
- Les 7 icônes redessinées ne sont pas encore copiées. L'essai n'est pas présenté : il attend l'accord de l'utilisateur sur les icônes.

## 2026-11-29 · D-43 : icônes de S6.2, aperçus dans les cinq thèmes

Claude, session S1.

- `s6-2-styles` 7fb6bd0 fusionnée : les icônes de D-43 pour Voxel, Art déco et Faïence.
  - 64 nouvelles par thème : les 62 du tableau, plus `icone_coup_precedent` et `icone_tour_precedent`.
  - Elles sont copiées dans les assets ; aucun écran ne les affiche encore.
  - Les 7 redessinées attendent le « oui ».
- Aperçus D-43 refaits dans les cinq thèmes, tous avec les vraies icônes (`<thème>-*.png`). Tests verts.
- Remarque pour S6.2 : en Voxel, `icone_fleche` se voit à peine à 14 dp, dans le combat (« 7 → 6 »).

## 2026-11-29 · D-43 : icônes de S6 dans les aperçus

Claude, session S1.

- `s6-direction-artistique` dad97fc fusionnée : les 62 icônes nouvelles et les 7 redessinées pour Jouet de bois et Miniature dorée.
- Seules les 62 nouvelles sont copiées dans les assets. Aucun écran ne les affiche encore, donc rien ne change dans l'application.
- Les 7 redessinées attendent le « oui » de l'utilisateur, car elles changent des écrans existants.
- Les aperçus D-43 sont refaits aussi en Jouet de bois (`jouet-bois-*.png`), avec les vraies icônes.
- `ThemesTest` : un thème peut avoir plus d'icônes que la série commune.
- Tous les tests sont verts.

## 2026-11-29 · D-43 : audit, inventaire, premiers aperçus

Claude, session S1.

- Audit Impeccable : `docs/environnement/d43/audit.md`. Il a été fait par un sous-agent, à partir des fichiers du skill, et je l'ai relu.
  - Critique : 23/40. Audit natif : 9/20.
  - Problèmes les plus graves (P1) : insets bord à bord ignorés ; Back mal géré en partie ; TalkBack muet sur les icônes ; boutons à contour vert sur bleu nuit (2,7:1) ; « Annuler » à deux sens.
- Inventaire des textes à changer en icônes : `docs/environnement/d43/inventaire-icones.md`. 191 lignes, 62 icônes à dessiner, 7 à redessiner. Envoyé à S6.2 et à S6 (priorité : Voxel et Art déco).
- Aperçus (`ApercuMenusTest`, maquettes de test, rien dans l'application) : `docs/environnement/apercus/d43/`.
  - Cartes de la navigation : la carte actuelle, et les variantes A (N1 + N4 + N5, recommandée), B (barre du bas) et C (un seul « Jouer »).
  - Écrans en Voxel et en Art déco : accueil A, B et C ; nouvelle partie ; Réglages ; carnet ; unité ; ville ; combat ; menu en jeu en tiroir ; fin en écran plein ; arbre A (trois colonnes) et B (tiroir à onglets).
  - Les captures « avant » s'appellent `avant-*`.
- Les icônes pas encore dessinées apparaissent en pointillé, avec leur nom en abrégé. Les aperçus seront refaits quand S6.2 aura livré son premier lot.

## 2026-11-29 · D-43 : début (Impeccable, PRODUCT.md, audit)

Claude, session S1.

- `main` fusionnée (de109ef) : la mission D-43 est arrivée.
- Impeccable : dépôt `pbakaus/impeccable`, commit 89dd7ea1627fa5a68fc528212293fa9e46ee8972, skill 4.12.0, licence Apache-2.0.
  - La copie dans `~/.claude/skills/` a été refusée par le garde-fou de la session. Je lis les fichiers du skill dans un dossier de travail hors du dépôt, comme la mission le prévoit dans ce cas.
  - Son exécutable (`scripts/impeccable`) n'est pas lancé : il télécharge un binaire.
- `PRODUCT.md` à la racine, avec `## Platform` à `android`. Il est écrit à partir des faits du projet (CLAUDE.md, décisions).
- Audit et inventaire des textes à remplacer par des icônes : en cours.

## 2026-11-29 · Essai 0.1.57 : finitions des thèmes, tout vert

Claude, session S1.

- CI n° 57 sur 7e61653 : verte. APK de 22,8 Mo (21,8 Mio), sous les 25 Mo.
- Émulateur : tout vert, rubrique « Thème » et Faïence gardé après relance compris. IA difficile : 152 ms au pire sur 20 tours.
- Rapport envoyé à la maître.

## 2026-11-29 · Finitions des thèmes : titres, cadrage, bords flous, vignette, puces

Claude, session S1. Demandé par la maître, sans nouvel aperçu : ces points réalisent les styles déjà choisis (D-41).

- Puces choisies (« Vitesse de l'ordinateur ») : `secondaryContainer` prend la couleur d'accent du thème, au lieu du mauve de Material.
- Police des titres (`Habillage.policeTitre`), lue dans `police.titres` (Limelight, Art déco) ou `police.petites_capitales` (Playfair Display SC, Faïence). Elle sert au numéro du tour, aux ressources et à « Fin du tour ».
- Cadrage du thème (`plateau.cases_par_largeur`), appliqué au lancement de la partie : 4,4 cases sur la largeur pour Jouet de bois, 5,6 pour Miniature dorée.
- Miniature dorée, bords flous (`plateau.flou_bords`) :
  - dans la bande haute (jusqu'à 0,33 de la hauteur) et la bande basse (dès 0,62), chaque pièce fixe est dessinée par sa copie `_flou` ;
  - le passage du net au flou se fait en fondu, sur 0,06 de la hauteur ;
  - les unités, les monstres et les voiles restent nets, faute de copie `_flou`.
  - Les 52 copies `_flou` sont dans les assets, de jour et de nuit (1,4 Mo).
- Vignette : le sprite `ecran_vignette` du thème (copie de `interface/vignette_<moment>.webp`) est étiré sur tout le plateau, sous l'interface.
- Correction : sous Robolectric, la liste des polices remontait aussi les sous-dossiers, d'où le plantage « Could not load font ». Seuls les `.ttf` du dossier lui-même sont lus.
- Tests verts : `ThemesTest` vérifie les titres, le cadrage, le flou et la vignette.
- Captures regardées : les cinq thèmes, de jour et de nuit, et la puce de vitesse.

## 2026-11-29 · Essai 0.1.56 : cinq thèmes, tout vert à l'émulateur

Claude, session S1.

- CI n° 56 sur 42b9a6a : verte, tests et émulateur. Les n° 52, 54 et 55 ont été annulées, chacune par le push suivant.
- APK `Jeu4X-essai.0.1.56.apk` : 21,4 Mo (20,4 Mio), sous les 25 Mo.
- Émulateur, tout vert, rubrique « Thème » comprise.
- Faïence est choisi, puis l'appli est relancée : les captures `theme-garde` et `accueil-faience` montrent Faïence coché et l'accueil en Faïence.
- IA difficile : 123 ms au pire sur 25 tours.
- Captures regardées : plateau, nuit du jeu, mode sombre, Réglages, thème gardé, accueil en Faïence.

## 2026-11-29 · Jouet de bois et Miniature dorée au format du Voxel

Claude, session S1.

- `s6-direction-artistique` fe312cc fusionnée.
- Jouet de bois et Miniature dorée sont recopiés dans les assets :
  - `sprites/<moment>/192` et `icones/96` ;
  - polices rubik-500 et 800, fraunces-400 et Bold.
- Ils se lisent maintenant par le chemin commun. Le lecteur du format de S6 reste, en secours.
- Le biseau suit désormais la forme du bloc (`contour`), découpé par `clipPath`. Avant, les coins carrés dépassaient des boutons arrondis de Jouet de bois.
- Tests verts. Captures regardées : plateau de jour et nuit du jeu, et gros plan des boutons de Jouet de bois et du Voxel.
- Clés de `plateau` laissées de côté pour l'instant : `cases_par_largeur`, `flou_bords`, `vignette`.

## 2026-11-29 · D-42 : cinq thèmes et rubrique « Thème » des Réglages

Claude, session S1.

- Fusions :
  - `s6-2-styles` 3d74074 : Art déco et Faïence au format du Voxel, icônes f3d9294 ;
  - `s6-direction-artistique` 1b9fe6a.
- Dans `assets/themes/`, cinq thèmes : voxel, art-deco, faience, jouet-bois, miniature-doree. Chacun a :
  - 86 sprites de jour et 86 de nuit (les `*_flou` de Miniature dorée sont laissés de côté) ;
  - 55 icônes, 2 polices, `theme.json`, et `vignette.webp`, tirée des maquettes de l'aperçu.
- « facettes » sort de l'APK. Le thème de secours des sprites devient le Voxel. `Habillage.FACETTES` reste dans le code, comme valeurs par défaut.
- Assets : 16 Mio en tout.
- Habillage :
  - lit aussi le format de S6 (`surface`, `texte_2`, `bouton` principal, `bouton_2`, `plateau.fond`, `formes.rayon_bouton_dp`) ;
  - pour ce format, le texte sur le fond prend celui de `texte` ou de `surface` qui tranche le plus (Miniature dorée : 1,70:1 sinon) ;
  - `formes.biseau` n'est actif que s'il vaut un objet ou `true` ;
  - poids des polices lus dans le nom du fichier (500, 600, 700, 800).
- Réglages (variante A, D-42) :
  - rubrique « Thème », grille de deux vignettes par ligne, la vignette choisie cochée ;
  - un toucher change le thème tout de suite, et le choix est gardé dans les préférences ;
  - un seul thème est chargé à la fois : `rememberSprites` et `rememberIcones` sont rattachés au thème, l'ancien cache est relâché.
- Licences OFL ajoutées : Josefin Sans, Playfair Display, Rubik, Fraunces. Le texte « à propos » cite les six polices.
- Tests :
  - `ThemesTest` : les cinq thèmes, complets et dans l'ordre ;
  - `ContrastesThemesTest` : les cinq thèmes passent ;
  - `CapturesTest.themes` : plateau de jour et nuit du jeu pour chaque thème, puis choix d'Art déco dans les Réglages.
  - Tout est vert.
- Essai à l'émulateur : la rubrique « Thème » ; le choix de Faïence ; la relance, avec captures `reglages-theme`, `theme-garde` et `accueil-faience`.
- Remarque : la puce choisie (« Normale ») garde le mauve par défaut de Material dans les thèmes autres que facettes. À reprendre, avec un aperçu.

## 2026-11-29 · Icônes du Voxel

Claude, session S1.

- `s6-2-styles` fusionnée : Faïence (6f07e69) et les icônes du Voxel (2c7e5ae).
- Les 55 icônes du Voxel (96 px, WebP sans perte, 0,4 Mo) sont dans `assets/themes/voxel/icones/`.
- `Icones` cherche d'abord dans le dossier du thème, puis dans `assets/icones/`. Seules les icônes communes reçoivent la teinte du thème.
- Tests verts. Capture `ville-tard` regardée : les icônes du Voxel s'affichent.

## 2026-11-29 · D-41 : le Voxel devient l'allure du jeu

Claude, session S1.

- Fusions : `s6-2-styles` (Voxel 0d91d17, Art déco 236ea33) et `s6-direction-artistique` (Jouet de bois, Miniature dorée 1b9fe6a), dans `art/themes/`.
- Dans l'APK pour l'instant : `voxel` (86 sprites jour et nuit en WebP, `theme.json` de S6.2, police Chakra Petch 600 et 700, SIL OFL, licence dans `docs/environnement/licences/`) et `facettes`, le thème de secours. Les autres thèmes y entreront avec le choix du thème, que l'utilisateur doit encore valider.
- Thème par défaut : `voxel`.
- Habillage (`Habillage.kt`), lu dans le `theme.json` du thème. Je prends le format de S6.2 comme référence :
  - couleurs `fond_haut` et `fond_bas`, `panneau` et ses variantes `_clair` et `_sombre`, `texte`, `texte_secondaire`, `bouton` et ses variantes, `bouton_inactif`, `texte_inactif`, `fin_du_tour` et ses variantes, `texte_fin_du_tour`, `icone`, `gain` ;
  - `formes.rayon_coins`, `formes.biseau`, `police.majuscules` ;
  - polices dans `polices/*.ttf`.
- Ce que l'habillage change à l'écran :
  - ciel en dégradé sous le plateau, et ciel de nuit pendant la nuit du jeu ;
  - panneaux bleu nuit, blocs carrés biseautés, « FIN DU TOUR » vert, libellés en majuscules ;
  - icônes teintées en jaune, pastilles et emblèmes carrés, police Chakra Petch ;
  - accueil, menus, carnet, réglages et aide aux couleurs du thème, par le jeu de couleurs Material.
- Facettes garde exactement l'allure de l'essai 0.1.48.
- Les recherches de texte de l'essai à l'émulateur et des captures ne tiennent plus compte de la casse, à cause des majuscules du Voxel.
- Tests : `ContrastesThemesTest`, seuils WCAG pour chaque thème de l'APK, de jour et en mode sombre, tout passe. Captures regardées : accueil, plateau, combat, ville, nuit du jeu, mode sombre, fin. Le résultat est proche de la maquette DB-006.
- Reste à faire : demander à S6 d'aligner le format du `theme.json` de Jouet de bois et de Miniature dorée (clés `surface`, `bouton`…) sur celui de S6.2.

## 2026-11-29 · Aperçu du choix du thème envoyé ; préchargement des sprites (avis de S7)

Claude, session S1.

- Aperçu du choix du thème, maquettes de test seulement (`ApercuThemesTest`, vignettes tirées des planches DB-006, DB-007, DB-008, DA-039, DA-034), dans `docs/environnement/apercus/choix-theme/` :
  - avant : Réglages et accueil ;
  - A : section « Thème » dans les Réglages (recommandée) ;
  - B : bouton « Thème » sur l'accueil, puis défilé en grand ;
  - C : choix à chaque nouvelle partie.
  Envoyé à la maître ; rien de codé avant le « oui » de l'utilisateur.
- Avis de S7 appliqué :
  - ARGB_8888 gardé, pour la transparence ;
  - pas de plafond de cache, environ 16 Mio par palette ;
  - préchargement de tous les sprites du thème hors du fil d'affichage, terrains d'abord, à chaque création du jeu de sprites (début de partie, changement de palette ou de thème). Cache synchronisé.

## 2026-11-29 · D-41 : l'application prête pour plusieurs thèmes (rien de visible)

Claude, session S1.

- `main` fusionnée (d2da1d5, mission D-41 en fin de `MISSION.md`).
- Thèmes : `assets/themes/<id>/<jour|nuit>/<nom>.webp` et `theme.json` (palette jour et nuit, couleurs de la nuit du jeu, police, rayons). Les sprites suivent le contrat de `art/README.md` : 192 × 240, ancre en (96 ; 163,2).
- Le style actuel (D-37) devient le thème `facettes`, thème de secours. Ses 172 PNG sont passés en WebP sans perte (PE-04 de S7, `exact=True` pour garder aussi les pixels transparents), vérifiés à l'octet près : 2,34 Mo → 1,50 Mo.
- `Sprites(assets, palette, theme)` lit le thème choisi. Un sprite absent est pris dans `facettes`, pour qu'un thème incomplet reste jouable. Seul le thème choisi est chargé.
- `Themes.disponibles` lit les `theme.json` de l'APK. Sous Robolectric, `list` rend les chemins complets ; on n'en garde que le premier segment.
- Réglage `theme` dans `reglages.txt`, sans écran pour le choisir : l'aperçu d'abord. Thème par défaut : `voxel` dès qu'il sera dans l'APK, sinon `facettes`.
- Tests : `ThemesTest` (thème de secours présent, décodage WebP 192 × 240 de jour et de nuit, repli d'un thème absent, réglage gardé). Captures inchangées : regardées, rendu identique.
- Avis demandé à S7 sur la mémoire : format de décodage, plafond de cache, préchargement.

## 2026-11-29 · Version complète livrée en essai : 0.1.48

Claude, session S1.

- CI n° 48 (409ff98) verte, pré-version `essai-0.1.48` : APK de 13,2 Mo.
- Émulateur Android 14 tout vert :
  1. accueil, nouvelle partie au niveau difficile, fin du tour, mode sombre ;
  2. sortie et reprise ;
  3. premier tour de nuit ;
  4. partie jusqu'à l'écran de fin, accueil sans reprise, partie au carnet ;
  5. rapport de plantage.
- Tour de l'ordinateur au niveau difficile : 136 ms au pire sur 24 tours, à l'émulateur x86_64 de la CI.
- Captures regardées : jour, nuit du jeu (voile de nuit au tour 7), sombre, fin (boutons « Revoir » et « Rejouer » sur une ligne), carnet, passation (Robolectric).
- Tests verts :
  - Rust : 41 tests de règles, 27 de l'IA, 200 parties automatiques avec nuits ;
  - Kotlin : partie complète à deux humains, contrastes WCAG, sauvegarde, guide, carnet, animations, nuit, modes ;
  - `:donnees:test`.
- Reste à vérifier sur le téléphone : `docs/environnement/a-verifier-telephone.md`.

## 2026-11-29 · « Solide » : nuit à l'émulateur, deux joueurs sur un téléphone, contrastes, fluidité

Claude, session S1, à la demande de la maître.

- Essai à l'émulateur :
  - la partie se joue au niveau difficile ;
  - après la reprise, « Avancer jusqu'à la nuit (essai) » laisse l'ordinateur jouer jusqu'au premier tour de nuit, pris en capture (`emulateur-nuit`) ; la capture du mode sombre s'appelle désormais `emulateur-sombre` ;
  - en essai seulement, la durée du calcul de chaque tour de l'ordinateur est journalisée (`tourIa niveau=… ms=…`), et le script relève le pire au niveau difficile ;
  - la barre du haut dit aussi « Nuit 1/2 · Tour 7 · … » pour le lecteur d'écran et le script.
- Le menu en jeu défile si l'écran est petit.
- Deux joueurs humains sur le même téléphone : `ModesTest` joue une partie entière, de la nouvelle partie à l'écran de fin, avec au moins 2 passations, et la range au carnet. Capture de la passation (`CapturesTest.deuxJoueursSurUnTelephone`). Le bouton dit « À moi de jouer » au lieu de « Je suis prêt », une tournure qui ne dépend pas du genre.
- Contrastes : `ContrastesTest` calcule le rapport WCAG de chaque paire texte/fond de l'interface, de jour et en mode sombre. La nuit du jeu ne change pas les panneaux. Seuils : 4,5:1, et 3:1 pour les grands boutons. Deux échecs, corrigés sans toucher aux couleurs validées :
  - avancée acquise (texte blanc sur #2E8B57, 4,25:1) : le fond passe à #1F7A4D (5,3:1). Cette couleur était de moi, pas du guide ;
  - boutons à contour posés sur la table kraft (texte #1F5FBF, 3,8:1) : ils prennent le fond blanc des surfaces (6,0:1).
  Les pastilles de clan, qui doublent toujours un nom écrit, et les icônes de S6, qui ont leur liseré intégré, ne sont pas mesurées.

## 2026-11-29 · Version complète : essai 0.1.46 tout vert, finitions

Claude, session S1.

- CI n° 46 (bb5ac03) verte, et la pré-version `essai-0.1.46` est publiée. Le 403 des Releases a disparu : le réglage du dépôt a sans doute été changé entre-temps.
- Essai à l'émulateur, tout vert :
  1. installation ;
  2. accueil, nouvelle partie, fin du tour, mode sombre ;
  3. appli fermée puis rouverte et reprise au même tour ;
  4. partie jouée jusqu'à l'écran de fin, retour à l'accueil sans reprise, partie au carnet ;
  5. rapport de plantage.
- APK : 13,2 Mo, sous les 25 Mo.
- Script de l'émulateur : il écarte les fenêtres « … isn't responding » du système (CI n° 42, Pixel Launcher) et fait défiler l'accueil jusqu'au carnet.
- Captures de l'émulateur regardées. À la fin, « Rejouer » se coupait lettre par lettre sur le petit écran : les deux boutons se partagent maintenant la largeur, sur une ligne (« Revoir », « Rejouer »).
- `docs/environnement/a-verifier-telephone.md` : la liste de ce qui reste à vérifier sur le téléphone.

## 2026-11-29 · Fin de la nuit : IA de nuit de S3, équilibre avec la nuit de S2, règles version 6

Claude, session S1.

- `s3-ia` 836066e fusionnée : `utilite-r5-v8` lit les monstres, les antres et la phase. Le difficile prépare son tour, le normal est `utilite-r5-v1`, le facile ne change pas.
- `s2-game-design` 38ba020 fusionnée : équilibre avec la nuit, mesuré par S2 sur 1 200 parties par format, environ 25,5 tours et 1 à 3 % de nulles.
  - Seuils de points : 64, 63 et 65.
  - La capitale des Vents-Errants rapporte un vivre de plus.
  - Le texte d'aide des Vents-Errants suit le réglage.
- `VERSION_REGLES` passe à 6. Les références « sans nuits » des tests de règles sont refaites (`REFERENCES_REGLES_6`, avec un générateur `imprimer_references_sans_nuits` ignoré par défaut), car l'équilibre change aussi les parties sans nuits.
- La page « Gagner » de l'aide affiche 64 points à deux joueurs.
- Essai à l'émulateur, CI n° 40 : tout vert jusqu'au retour à l'accueil après la fin. L'entrée « Carnet des parties » était sous le pli du petit écran de l'émulateur ; le script fait désormais défiler l'écran.
- Choix non tranché : je n'ai pas reproduit l'équilibre avec la nuit côté APK. Il s'appuie sur la mesure de S2, et S3 doit confirmer.

## 2026-11-29 · La nuit du jeu (D-32) : moteur, pont et écran ; correctif « ville tenue »

Claude, session S1. La partie moteur a été écrite par un sous-agent de cette session, à qui je l'avais confiée ; je l'ai relue, testée et intégrée.

- Moteur (`nuit.md` de S2), `VERSION_REGLES` 5, codage 4, replay 4 :
  - cycle de 6 tours de jour et 2 de nuit à partir du tour 7 ; vision -1 la nuit, sauf pour les Vents-Errants ;
  - antres placés après le choix de la carte, avec une graine dérivée : cartes et capitales sont inchangées ;
  - monstres du camp `NUIT` (Rôdeur de brume, Hurle-marée, Mange-lueur), tour automatique après le dernier joueur, disparition à l'aube ;
  - action « Combler » dans un nouveau bloc en fin de numérotation, de jour seulement : +8 vivres et 2 points ;
  - réglage `Reglages.nuits`. Sans nuits, la partie est identique à avant : empreintes de 15 parties comparées.
- Mesure du § 10 avec l'IA de S3, 100 parties par format :
  - 19 à 23 tours, 0 % de nulles ;
  - 0,18 à 0,23 unité perdue par nuit et par joueur ;
  - 0,5 à 1,8 antre comblé par partie ;
  - la durée reste sous les 25 tours visés, avec ou sans nuits.
- Correctif de la CI n° 36 et 38 (panique « ville tenue » par le JNI) : la vue d'un joueur gardait en mémoire une ville redevenue village après une élimination. `etat` lit maintenant le vrai propriétaire, et `prix_croissance` et `revenu_ville` rendent 0 pour un village, avec un test.
- Pont : `nouvellePartieNuits(…, nuits)`. Dans `etat`, les monstres arrivent dans la liste des unités (joueur -2, type 100 + id), puis en fin de bloc : phase, tours avant le changement, antres connus. Genre d'action 11 : Combler.
- Application :
  - `Etat.monstres`, `nuit`, `toursAvantChangement`, `antres` ;
  - plateau d'après le guide S6 § 7 : table #4A4A5E ou #05070D en 0,5 s, `voile_nuit`, `lueur_ville`, `antre`, monstres avec barre de vie ;
  - barre « Nuit 1/2 » avec `icone_soir` ; annonces « Le soir tombe » et « L'aube se lève » (2,5 s ou au toucher) ;
  - bouton « Combler » (`icone_combler`) ; panneau de combat contre un monstre ;
  - réglage « Nuits et monstres de nuit », activé par défaut. La partie guidée se joue sans nuits (§ 9.7).
  - Le réglage est gardé dans la sauvegarde. Au carnet, une partie sans nuits porte le suffixe d'identifiant `_sn`, pour que la revue la rejoue à l'identique.
- Écarts avec `nuit.md`, choisis au plus près :
  - les distances des antres sont relâchées sur les cartes encombrées (4 joueurs : 27 % des cartes ont un antre voisin d'un village) ;
  - l'équité tient par le placement des antres ;
  - les monstres n'entrent pas sur une ruine ;
  - à l'aube, les monstres s'effacent sans l'effet `detruit`.
- S3 doit requalifier son IA pour les règles 5 ; d'ici là, son secours tourne.
- Tests : 41 tests de règles, les 200 parties automatiques avec nuits, `NuitTest` côté Kotlin (cycle 7-8, 15-16, monstres et antres à l'écran, rien sans nuits). Capture de la revue au tour 7 regardée.

## 2026-11-29 · Bloc 3 : trois niveaux de l'IA (S3), équilibre V1 (S2), règles version 4

Claude, session S1.

- Fusions :
  - `s3-ia` cda6bd7 : trois niveaux sans triche (facile, normal, difficile), un caractère par clan, budget fixe de 2 500 états, reproductible ;
  - `s2-game-design` 3253d51 : aide corrigée (« en haut de la colonne Terre »), graine 0 acceptée ;
  - `s5-veille` 5df6ef8 : plus d'« étoiles » dans `audio/`.
- Le niveau choisi dans « Nouvelle partie » va jusqu'au pont (`tourIa(h, niveau)`). Le tour de l'ordinateur se calcule hors du fil d'affichage (`Dispatchers.Default`).
- Équilibre V1 de S2 (d7b7c63, confirmé par S3) appliqué dans les règles :
  - Lecture du ciel : -1 sur le 4e étage seulement ;
  - Porte-pavois et Guetteur-planeur à 4 ;
  - Réserve des Vents-Errants à 16 ;
  - seuil à 3 joueurs à 54.
  `VERSION_REGLES` passe à 4 : les sauvegardes de la version 3 ne sont pas reprises, comme prévu.
- Conséquence : la galerie de S3 marque `utilite-r3-v3` comme faite pour les règles 3. Deux tests de `ia` échouent et l'IA en service retomberait sur le hasard. J'ai demandé à S3 de la réadmettre pour les règles 4 ; je pousse avant sa réponse, les deux tests d'`ia` restent rouges en attendant.
- Guide : l'étape 9 (cueillette) se saute aussi après deux tours, si elle est impossible. Les tests du guide et des animations tolèrent d'autres déroulés de partie.

## 2026-11-29 · Essai à l'émulateur : parcours principal complet

Claude, session S1.

- Le script `outils/essai-emulateur.sh` suit maintenant le parcours de « solide » :
  1. accueil, puis « Nouvelle partie » et « Commencer » ;
  2. fin du tour, avec confirmation s'il reste des unités actives ;
  3. mode sombre ;
  4. appli fermée puis rouverte : « Continuer la partie » reprend au même tour ;
  5. menu en jeu (bouton retour), puis « Finir à ma place (essai) » : l'écran de fin s'affiche ;
  6. retour à l'accueil sans reprise possible, et la partie apparaît au carnet ;
  7. rapport de plantage.
- « Finir à ma place (essai) » n'existe que dans la version d'essai (`BuildConfig.PLANTAGE_DE_TEST`). L'ordinateur joue toutes les places au niveau normal au moins, sans pause.
- Nouvelles captures publiées avec chaque essai : `emulateur-accueil`, `-fin`, `-carnet`.
- APK de debug compilé en session : 14,8 Mo. L'essai, minifié, sera plus léger, sous les 25 Mo.

## 2026-11-29 · Critère « solide » : 200 parties automatiques

Claude, session S1.

- `moteur/android/tests/parties_automatiques.rs` : 200 parties entre IA de S3, de 2 à 4 joueurs, niveaux 0 à 2 mêlés, clans tournants, coups appliqués par numéros comme dans l'appli.
- Résultat : 200 parties sans erreur, 0 nulle, 18,8 tours en moyenne. Le niveau facile (au hasard tant que S3 n'a pas livré) raccourcit les parties.
- Le test dure 40 s en release, 9 min en debug : la CI passe donc les tests Rust en `--release`.

## 2026-11-29 · Bloc 4 : « Comment jouer », partie guidée, confirmation de fin de tour

Claude, session S1.

- Textes de S2 (344094c) repris tels quels dans `res/values/strings_aide.xml`.
- « Comment jouer » : 12 pages, Précédent et Suivant, avec le seuil à deux joueurs (58) dans la page « Gagner ». Le bouton « Jouer la partie guidée » est en bas de chaque page. On y accède depuis l'accueil.
- Partie guidée (`Guide.kt`, d'après `partie-guidee.json`) : Murailliers contre les Crocs-Rouges au niveau facile, joueur en premier.
  - Une bulle à la fois, la plus petite étape d'abord, aucune pendant le tour de l'ordinateur.
  - Les étapes 14 à 17 sont facultatives et expirent au tour 10. Annuler ne fait pas reculer le guide.
  - Les étapes faites sont gardées dans la sauvegarde (clé `guide`). Boutons « Compris » et « Passer le guide », « À vous de jouer » à la fin.
- Graine de la partie guidée : 0, trouvée par `moteur/regles/examples/graine_guidee.rs`.
  - Critère 4 de S2 adapté : capitales à 6 et non 7, car le moteur les place à 6 à deux joueurs. Signalé à S2.
- Choix non tranchés, au plus près du document de S2 :
  - pas de mise en surbrillance des cases et des boutons, la bulle seule ;
  - une étape bloquante ne bloque pas le reste du jeu ;
  - une étape qu'on ne peut pas faire est sautée au bout de 1 ou 2 tours (rallier, grandir, produire, avancée), selon la règle « skip_blocking_step_if_impossible ».
- « Fin du tour » avec des unités qui peuvent encore agir : le jeu demande confirmation (« 2 unités peuvent encore agir… »), comme l'annonce l'aide de S2. Le script de l'émulateur confirme.
- Tests : `GuideTest` (étapes 1 à 5 sur le vrai moteur, sauvegarde du guide, fin du guide, confirmation de fin de tour). Captures de l'aide, du guide et des réglages regardées.

## 2026-11-29 · Sons de S5, icônes, icône d'application, lancement et effets de S6

Claude, session S1.

- Sons (S5, d103dc7, tout fait par nous) : `assets/audio/`. Les bruitages passent par SoundPool, chargés au démarrage ; les musiques bouclent en MediaPlayer. Les volumes conseillés de `sons.json` sont repris, et les réglages du joueur s'appliquent (bruitages, musique).
  - Bruitages joués depuis l'écran : choix d'une unité, attaque, fin du tour, recherche.
  - Bruitages joués depuis les animations, pour les coups de l'ordinateur aussi : déplacement, dégâts, unité détruite, ville ou village pris, croissance, construction, ruine.
  - Musique de l'accueil hors partie, de la partie en jeu. À la fin : la musique se coupe, victoire ou défaite, puis la musique de fin au bout de 4 s. Pause quand l'appli passe en arrière-plan.
  - Signalé à S5 : « pas assez d'étoiles » dans `sons.json`, terme d'un autre jeu (D-03), à remplacer par « vivres ».
- Icônes 3D de S6 (96 px, `assets/icones/`) partout :
  - barre du haut (emblème du clan, vivres, points, menu) ;
  - boutons carrés (prendre ou rallier, ville, renvoyer, évolution, annuler) ;
  - « Fin du tour », combat, et les avancées de l'arbre (correspondance avec les identifiants de regles-v1 § 12.6).
- Icône de l'application adaptative, avec monochrome et fond #E2C9A0. Écran de lancement Android 12+ (`Theme.Jeu4X`, icône 3D, table de jour ou de nuit). Décor 3D de l'accueil.
- Effets de S6 (`assets/effets/`, 8 images à 16 images/s, ordre 9) : dégâts, détruit, capture, croissance, construction ; le chiffre des dégâts reste.

## 2026-11-29 · Fusions des branches S2, S4, S5, S6 ; carnet sur le module de S4 ; écran Réglages

Claude, session S1.

- Fusionnées dans `s1-environnement`, sans conflit :
  - `s4-donnees` : module `donnees/`, page `outils/tableau-ia/` ;
  - `s5-veille` : `audio/` ;
  - `s6-direction-artistique` : icônes, application, effets ;
  - `s2-game-design` : textes d'aide et partie guidée.
- Le carnet passe par le module `:donnees` de S4 (`include(":donnees")`, greffon Kotlin JVM 2.0.21, `implementation(project(":donnees"))`, `:donnees:test` en CI).
  - Mon format de l'étape précédente est abandonné, à la demande de S4.
  - Chaque partie finie ou abandonnée y est rangée : graine, joueurs (IA `utilite-r3-v3_n<niveau>`), actions, scores, fin (capitale, points, dernier debout, nulle, abandon), durée.
  - Le carnet entier s'exporte et s'importe au format `.jeu4x` depuis l'écran Carnet.
- La revue coup par coup ne change pas : elle rejoue les actions du carnet.
- Choix non tranché : la cause de la fin se déduit de l'état final. Score au seuil : victoire aux points ; à 3 ou 4 joueurs : dernier debout ; sinon prise de la capitale. Le moteur ne l'expose pas.
- Écran Réglages : bruitages, musique, animations du plateau, vitesse de l'ordinateur (posée, normale, rapide), à propos et licences. Fichier `reglages.txt`.

## 2026-11-29 · Bloc 4 : carnet des parties, revoir coup par coup, export

Claude, session S1.

- Chaque partie finie, contre l'ordinateur, à plusieurs ou en défi, s'inscrit au carnet. Les parties en spectateur n'y vont pas.
- Le carnet est un fichier texte par partie dans `carnet/`, et garde les 100 dernières. Un fichier contient la sauvegarde complète et le résultat : gagnant, tours, mode et date.
- Écran Carnet : la partie la plus récente en haut, avec le résultat, les clans, la date et le code de carte.
- Revoir une partie : plateau sans brouillard, coup par coup ou tour par tour, avec une barre pour aller à un coup précis. On rejoue le journal jusqu'au coup voulu, puisque le moteur est reproductible.
- Exporter : l'utilisateur choisit où enregistrer le fichier texte (sélecteur de documents d'Android), lisible et rejouable.
- S4 n'a pas encore répondu sur son module `donnees/`. Faute de réponse, j'ai pris un format texte « clé=valeur » minimal, que S4 pourra reprendre.
- Tests : `CarnetTest` vérifie la partie finie au carnet, la relecture du fichier et la revue jusqu'à la fin avec le même gagnant. Captures du carnet et de la revue regardées.

## 2026-11-29 · Bloc 2 : animations

Claude, session S1.

- `Animations.kt` compare deux états vus par le même joueur et en tire les animations : déplacements (même joueur et même type, la plus proche), dégâts, unité détruite, capture, croissance, construction. C'est un calcul pur, testé sur le vrai moteur (`AnimationsTest`).
- Sur le plateau :
  - l'unité glisse vers sa case en 220 ms, avec un petit saut ;
  - les dégâts montrent un chiffre rouge qui monte et un éclair ;
  - une unité détruite part en éclats gris ;
  - une capture, une croissance ou une construction fait un anneau à la couleur du clan (▲ ou ✦), en 520 ms.
- Changement de tour : un bandeau « Tour 7 · Votre tour » (ou le clan qui joue) apparaît 1,1 s sous la barre du haut.
- Les effets de S6 (sprites d'animation) remplaceront ces dessins s'ils arrivent.

## 2026-11-29 · Bloc 3 (ma part) : plusieurs joueurs sur un téléphone, spectateur, défi du jour, code de carte

Claude, session S1.

- Réglage : choix du nombre de joueurs humains sur le téléphone (1 au nombre de joueurs) ; ils prennent des places qui se suivent à partir de celle tirée de la graine. Entre deux joueurs humains, un écran caché « Je suis prêt » passe le téléphone.
- Spectateur : l'ordinateur contre lui-même au niveau choisi, vue sans brouillard (nouvelle `Partie::vue_spectateur`, JNI `etat(h, -1)`), compteur des victoires par clan et des nulles, partie suivante seule après 4 s. Rien n'est sauvegardé, et la partie en cours du joueur reste intacte.
- Défi du jour : la carte, les clans et la place viennent de la date (graine FNV de « jeu4x-defi-AAAA-MM-JJ »), à deux joueurs, ordinateur au niveau normal. Record (moins de tours pour gagner) gardé par jour dans `defis.txt`, affiché à l'accueil et à la fin.
- Code de carte : graine et nombre de joueurs en 8 signes (alphabet sans 0/O/1/I), avec un signe de contrôle (« K7QM-4XPA »). Il est montré à la fin et dans le menu en jeu, et se tape dans le réglage pour rejouer la carte.
- CI n° 21 rouge : le pot Robolectric n'a pas pu être téléchargé, panne réseau et pas de code. Parade (skill `depannage-ci`) : cache `actions/cache` et préchargement avec reprises.
- Tests verts (nouveaux `ModesTest` et `CodeCarteTest`).
- Choix non tranché : le défi du jour se joue à deux joueurs, ordinateur au niveau normal, clans tirés de la date. C'est le cadre le plus simple pour comparer les tours (D-30).

## 2026-11-29 · Bloc 2 (début) : disposition « Pouce », police Fredoka, thème du guide

Claude, session S1.

- Disposition « Pouce » (D-27, guide S6 § 10 et image DA-028) : le plateau occupe tout l'écran. Par-dessus flottent :
  - une barre du haut en carte de 62 dp (emblème du clan, tour, vivres et revenu, points et seuil, menu) et les scores des joueurs en pastilles ;
  - un panneau du bas aux coins arrondis : poignée, carte de l'unité (portrait 3D recadré, nom, PV, attaque, défense, pas, barre de vie), trois boutons carrés, puis « Fin du tour » sur toute la largeur.
- Les trois boutons carrés :
  - le premier change selon le contexte : Prendre ou Rallier, Ville, Renvoyer, ou Capitale quand rien n'est choisi ;
  - le deuxième ouvre l'évolution ;
  - le troisième annule le dernier coup.
- Panneau du combat (§ 11) : face-à-face des deux unités, « PV 10 ➜ 9 », barres vert et rose, « Annuler » sur un tiers et « Attaquer » sur deux tiers.
- Cadrage dans la zone libre, entre la barre et le panneau.
- Police Fredoka (SIL OFL, fichier variable de google/fonts via jsDelivr), licence dans `docs/environnement/licences/`. Thème `ThemeJeu` : couleurs Jour franc et Nuit du guide, police appliquée partout.
- Accueil, réglage, arbre et fin repris aux couleurs du guide.
- Choix non tranché : DA-028 montre « Fortifier / Soigner / Plus », absents des règles V1 ; on garde trois boutons, aux actions de nos règles. « Ton lancier » devient « Votre Lancier », pour rester au vouvoiement comme le reste de l'interface.
- Icônes : symboles provisoires (●, ⚑, ✦, ↶, ⌂) en attendant les icônes 3D de S6.

## 2026-11-29 · D-38, bloc 1 : accueil, menu en jeu, sauvegarde, annuler, recommencer

Claude, session S1 (intégrateur de la version complète).

- `main` fusionnée (plan `docs/VERSION-COMPLETE.md`). Demandes envoyées à S2 (aide, partie guidée), S3 (trois niveaux), S4 (format du carnet), S5 (sons), S6 (icônes, icône d'appli, effets).
- Pont JNI : `tourIa(partie, niveau)` (0 facile, 1 normal, 2 difficile ; le niveau 2 vaut le normal tant que S3 n'a pas livré) et `appliquerSuite(partie, coups)` pour rejouer d'un appel.
- `Partie` tient le journal des actions. `Sauvegarde` (texte « clé=valeur », format 1) garde graine, clans, niveaux par place (-1 humain), journal, recommencements, défi ; fichier `partie-en-cours.json` écrit après chaque coup humain et chaque tour de l'ordinateur (fichier temporaire puis renommage). Une sauvegarde d'une autre version des règles n'est pas reprise.
- Annuler : le dernier coup du tour, tant qu'aucun coup du tour n'a révélé de case ni fouillé de ruine (on rejoue le journal moins un coup). Bouton « ↶ » dans le panneau et dans le menu.
- Recommencer son tour : une fois par partie et par joueur humain.
- Accueil (« Continuer la partie » si sauvegarde, « Nouvelle partie ») ; réglage avec le niveau de l'ordinateur ; menu en jeu (☰ ou bouton retour) : reprendre, annuler, recommencer mon tour, recommencer la partie (même carte), accueil, abandonner (avec confirmation).
- Plusieurs joueurs sur un téléphone : passation prévue dans le modèle (écran « Je suis prêt »), réglage à venir au bloc 3.
- Choix non tranché, pris au plus près des décisions : « annuler » ne traverse pas une découverte (VERSION-COMPLETE : « tant que rien de caché n'est révélé ») ; un combat, sans hasard et annoncé, reste annulable.
- Essai à l'émulateur : passe maintenant par l'accueil, et vérifie la sortie puis la reprise (appli fermée, rouverte, « Continuer la partie » au même tour).
- Tests Kotlin verts (nouveau `SauvegardeTest`) ; captures accueil, réglage et menu en jeu regardées.

## 2026-11-28 · Noms de clan lisibles : texte à l'encre et pastille (pas encore publié)

Claude, session S1.

- Retour de S6 : de jour, sur la barre blanche, les noms écrits en jaune ou en bleu ciel atteignent environ 2:1. Choix de la maître : texte foncé et pastille à la couleur du clan.
- Barre du haut : « Votre tour » ou « Tour de … », et chaque joueur, avec une pastille de couleur devant un texte à l'encre de l'interface (#1C1E24 de jour, #EEF1F5 de nuit). Vivres de jour en #8A5A00. L'annonce de victoire est à l'encre, en gras.
- Tests Kotlin verts ; captures de la barre regardées, de jour et de nuit.
- Poussé avec `[skip ci]` : la maître ne veut pas d'essai pour ce seul point. Il partira dans le prochain essai, avec les corrections qui suivront les retours de jeu de l'utilisateur.

## 2026-11-28 · Essai 0.1.20 publié (couleurs du guide, cadrage)

Claude, session S1.

- CI n° 20 verte (commit e6efb54) ; pré-version `essai-0.1.20`.
- Émulateur API 34 tout vert : installation, partie, fin du tour, mode sombre, rapport de plantage.
- Captures de l'émulateur regardées : table kraft et barre blanche de jour, panneaux sombres de nuit. Les unités, au bord haut du plateau, restent dans le tiers central ; le vide est réduit.
- APK : 9 670 059 octets (9,7 Mo).

## 2026-11-28 · Couleurs du guide de S6 et cadrage (consigne de la maître, essai 0.1.20)

Claude, session S1.

- Table sous le plateau : kraft #E2C9A0 de jour, #0C1018 de nuit (guide S6 § 2).
- Barre du haut et panneau du bas : blancs avec texte #1C1E24 de jour ; #1C212A avec texte #EEF1F5 de nuit. Boutons du panneau en jeu sombre Material de nuit. Encre de « Fin du tour » : brun #2B2118 sur Murailliers et Vents-Errants, blanc ailleurs.
- Cadrage (D-20, D-21) : on part du centre des unités, puis la vue glisse d'au plus un sixième de l'écran pour que le plateau couvre mieux la vue. Les unités restent dans le tiers central. Tests de `CadrageTest` réécrits en conséquence.
- Disposition « Pouce » (D-27) non touchée : elle attend les retours de jeu de l'utilisateur.
- Tests Kotlin verts ; captures de jour et de nuit regardées.

## 2026-11-28 · Essai 0.1.19 publié (sprites 3D, merveilles, anneau)

Claude, session S1.

- CI n° 19 verte (commit 700c507) ; pré-version `essai-0.1.19`.
- Passage à l'émulateur API 34 tout vert : installation, partie, fin du tour, mode sombre (sprites de Nuit), rapport de plantage.
- Captures de l'émulateur regardées, de jour et de nuit : plateau 3D, anneaux sous les unités, brouillard en nuages.
- Poids de l'APK : 9 670 059 octets (9,7 Mo).
- Non vérifié : merveilles à l'écran (aucune construite au tour 1-2), toucher sur un vrai téléphone.

## 2026-11-28 · Merveilles par clan et anneau 3D (livraison S6 a0d53a4)

Claude, session S1.

- Sprites 192 px jour et nuit repris de `s6-direction-artistique` (a0d53a4) : 80 par jeu, 2,4 Mo d'assets.
- Chaque merveille (arène, verger, tour) a son sprite propre, aux couleurs du clan qui tient la ville.
- L'anneau 3D `anneau_<clan>` se dessine juste avant l'unité ; l'ovale 2D est retiré.
- Tests Kotlin verts ; captures de jour et de nuit regardées (anneaux visibles sous les unités). Aucune merveille n'apparaît encore dans les captures.

## 2026-11-28 · Sprites 3D low poly de S6 intégrés (D-37)

*Claude, session S1.*
- Sprites de S6 (`s6-direction-artistique`, 808edf9 et 846c60a), variante retenue « dalles épaisses, facettes, trapus » seulement, en 192 px, Jour et Nuit : `app/src/main/assets/sprites/{jour,nuit}/`, 2,0 Mo. Le 192 px couvre le zoom de départ (case d'environ 190 px sur un écran de 1080 px). 96 et 288 px ne sont pas embarqués.
- `Sprites.kt` charge à la demande. Chaque sprite est posé par son ancre (96 ; 163,2) sur `Perspective.centre()`, à la largeur d'une case. Ordre par case, de l'arrière vers l'avant : terrain ou nuage, exploitation, remparts du fond, lieu, surcouches, voile « vue autrefois », puis l'unité.
- Repères en 2D par-dessus : voile de territoire, pastilles, socle de couleur, barre de vie, anneaux de cible, niveau de ville.
- Le toucher vise d'abord la silhouette de l'unité, celles de devant en premier, puis la case.
- Mode sombre du téléphone : sprites de Nuit et fond plus sombre (D-33).
- Cas tranché ici : les sprites portent la couleur du clan (rouge, jaune, indigo, turquoise). Chaque joueur prend donc la couleur de son clan, et l'écran nomme les joueurs par leur clan au lieu de « Bleu » ou « Rouge ».
- Une seule merveille a un sprite (`merveille_veil`), il sert pour les trois.
- Tests Kotlin verts ; captures jour et nuit regardées. L'émulateur passe aussi en mode sombre et en fait une capture.

## 2026-11-27 · Essai jouable 0.1.17 vert à l'émulateur

*Claude, session S1.* CI n° 17 (b0fa065) verte, pré-version `essai-0.1.17` publiée. Résumé de l'émulateur : installation, « Nouvelle partie » puis « Commencer », « Votre tour », « Fin du tour » (l'ordinateur joue, retour au tour 2), plantage provoqué, rapport et relance, tout vert. Les captures, regardées : le Rouge (le joueur humain) au tour 1, puis au tour 2, avec 7 puis 11 vivres. Contenu : règles V1 complètes, IA `utilite-r3-v3` de S3, réglage de durée de S2. Non vérifié : une partie entière sur un téléphone, les gestes, la lisibilité, l'installation par-dessus.

## 2026-11-27 · CI n° 16 rouge : profil pixel_6 trop lent, retiré

*Claude, session S1.* Avec le profil `pixel_6`, plus rien ne répond à temps à l'émulateur, même l'écran de plantage, qui passait avant. Le profil est retiré. Le bouton « Commencer » fixé en bas reste, et doit suffire sur le petit écran par défaut. Le script affiche désormais dans le journal de la CI les textes visibles à l'écran quand une étape échoue, pour voir au lieu de deviner.

## 2026-11-27 · CI n° 12 à 15 rouges : « Commencer » hors de l'écran de l'émulateur

*Claude, session S1.* Les quatre exécutions depuis la version jouable échouent au même endroit : l'émulateur (écran 320 × 640, mdpi) ne montre pas le bouton « Commencer », placé au bas d'une colonne qui défile, et uiautomator ne voit que l'écran visible. Les tests, la compilation et le plantage provoqué sont verts. Réparation durable : le bouton reste fixé en bas de l'écran « Nouvelle partie » ; l'émulateur prend le profil `pixel_6` (1080 × 2400), plus proche d'un vrai téléphone. Les essais 0.1.12 à 0.1.15 n'ont pas été publiés.

## 2026-11-27 · Réglage de la durée des parties (S2)

*Claude, session S1.* Valeurs de S2 (`reglage-duree.md` sur `s2-game-design`) reportées dans `donnees.rs` : coût de croissance [8, 14, 20, 26], revenu par niveau [2, 2, 3, 3, 4], points tenus [1, 2, 3, 4, 5], seuil 58 / 56 / 56, +2 vivres de départ par rang, +2 de défense dans sa propre capitale. Mesure avec l'adversaire simple (`examples/parties_ia.rs`) : 19 à 21 tours en moyenne (S3 mesure 30 à 34 avec son IA). Tests verts.

## 2026-11-27 · IA de S3 fusionnée et branchée

*Claude, session S1.* `s3-ia` ab33186 fusionnée (avance rapide, elle contenait 0fa9c01). Le pont `tourIa` appelle `ia::adversaire::jouer_tour_numeros(…, Niveau normal)` au lieu de `ia_simple` (gardé pour les tests et les mesures). `cargo test --workspace` vert (ia compris, 30 s), tests Kotlin verts.

## 2026-11-27 · Version jouable de bout en bout (D-34) : règles V1 complètes, adversaire simple

*Claude, session S1.* Consigne de la maître (D-34) : une version d'essai jouable de la nouvelle partie à la fin, sans aperçu à valider, graphismes provisoires, tests légers.

- Moteur (VERSION_REGLES 3, codage 3, replay 3 avec les clans) :
  - `donnees.rs` : tables du § 12 (9 unités, 4 clans, 15 avancées, exploitations, bâtiments, niveaux de ville, trésors).
  - Carte : villages (deux par capitale à distance 2 à 4, plus proches d'elle), ruines à trésor tiré à la création.
  - Villes et villages, rallier/prendre, territoire, revenu, entretien, croissance avec cadeau a/b, exploitations, remparts, marché, trois merveilles (une seule de chaque, détruite à l'élimination).
  - Combat sans hasard (§ 6.3) avec annonce (`annonce_combat`), triangle, siège, Forge, Porte-pavois, riposte, Razzia ; repos et soins.
  - Arbre en trois branches avec choix exclusifs ; prix des Veilleurs et des Écoles ; ruines (réserve, savoir, recrue, carte) ; lunette de l'Astronome.
  - Victoire : capitale prise (élimination ; dernier debout), seuil annoncé à la fin du tour et gagné au début du suivant, nulle après le tour 80.
  - Espace d'actions fixe en blocs (`B_DEPLACER` … `B_RECHERCHER`, 103 k numéros).
  - `ia_simple.rs` : adversaire provisoire (prendre, attaquer si rentable, grandir, produire, exploiter, rechercher, avancer vers le but connu le plus proche). L'IA de S3 (`s3-ia`, 977f5f2) attend l'adaptation à ces règles : pas encore fusionnée.
  - 30 tests Rust verts.
- Cas non tranchés par les règles, décidés ici (à revoir avec S2) :
  - pas de revenu au début du tour 1 (les vivres de départ suffisent) ;
  - défense de ville seulement pour une unité dans une ville de son camp ;
  - le Savoir d'une ruine donne la moins chère des avancées ouvertes ;
  - la ruine et les exploitations se voient sur toute case connue, même vue autrefois ;
  - une ville prise garde ses remparts gratuits (c'est un bâtiment) mais perd les autres cadeaux ;
  - la place du joueur humain est tirée de la graine ; les autres clans vont à l'ordinateur dans l'ordre.
- Mesure (`examples/parties_ia.rs`, 40 parties par nombre de joueurs, adversaires simples) : toutes gagnées au seuil, en 8 à 10 tours en moyenne, loin des 25 à 35 visés par S2. À signaler : l'économie et le seuil sont à régler.
- Application : écran « Nouvelle partie » (2 à 4 joueurs, clan), partie contre l'ordinateur qui joue action par action, barre (tour, vivres et revenu, unités, scores et seuil, annonce), pastilles blanches et rouges, panneau d'annonce du combat (D-31), panneaux de ville et d'exploitation, arbre d'évolution plein écran, écran de fin (victoire, défaite, nulle, n° de carte). Toucher : la silhouette de l'unité d'abord, puis le losange (guide S6). Montagne grise froide, colline ocre (S6).
- Pont JNI : `nouvellePartie(graine, nbJoueurs, clans)`, `etat(h, joueur)`, `permises`, `appliquer(numéro)`, `annonce`, `tourIa`.
- Émulateur (`outils/essai-emulateur.sh`) : « Nouvelle partie » → « Commencer » → « Votre tour » → « Fin du tour » → retour à notre tour au tour suivant, puis plantage provoqué.
- Tests Kotlin verts ; captures en session : réglage, plateau, unité choisie, ville, arbre, combat, fin.
- Non fait : annuler un coup, recommencer son tour (coûteux), code de carte saisissable (seul le n° de carte s'affiche).

## 2026-11-27 · Règles V1, étape a : 8 directions, 2 à 4 joueurs, collines, brouillard

*Claude, session S1.* Consigne de la maître : coder les règles validées (D-30), étape a d'abord.

- Moteur (`moteur/regles`, VERSION_REGLES 2, codage 2, format de replay 2) :
  - `Reglages::pour(n)` : 2 joueurs 11×11, 3 joueurs 12×12, 4 joueurs 14×14 ; distance des capitales 6, 6, 7 ; limite 80 tours. `Default` = 2 joueurs.
  - Terrain `Colline` (coût 2, vision +1 ; montagne vision +1 aussi). Voisines dans 8 directions, distance = plus grand écart.
  - Carte (`carte.rs`) : deux champs lissés (altitude, humidité), classés pour des parts exactes (15 % eau, 8 % montagne, 12 % colline, 20 % forêt). Capitales tirées puis abords retouchés par échanges avec des cases lointaines (parts gardées) ; conditions du § 2.3 vérifiées (voisines, plaines à 2 près, chemin) ; sinon graine dérivée `graine + k·0x9E3779B97F4A7C15` (pas `graine + 1`, qui faisait retomber 42 sur 43). Mesure (`examples/essais_carte.rs`) : 1,0 essai en moyenne, 2 au plus, sur 2 000 graines à 2, 3 et 4 joueurs.
  - Départ : capitale (vision 2), un Lancier (1 point, vision 2) et un Éclaireur (3 points, vision 3) sur deux voisines.
  - Brouillard par joueur (inconnue, vue autrefois, visible) avec souvenir du dernier propriétaire des villes. Déplacements d'après ce que sait le joueur : cases connues seulement, zone de contrôle des adverses visibles, premier pas toujours permis, arrêt sur surprise case par case.
  - `Partie::vue(joueur)` pour S3 ; `coder` lit la vue (14 canaux, retourné pour mettre sa capitale en bas à gauche). Scores et gagnant provisoires (cases découvertes) jusqu'à l'étape e.
  - 32 tests verts. Vitesse : 973 parties/s à 2 joueurs (80 tours), 412 à 4 joueurs.
- Pont JNI : `nouvellePartie(graine, nbJoueurs)`, `etat` rend la vue du joueur courant (terrain -1 si inconnu).
- Application : brouillard du joueur dont c'est le tour, cases vues autrefois assombries, collines, capitale (maison), signe de l'Éclaireur. Graphismes provisoires. L'application reste à 2 joueurs : un choix du nombre de joueurs demanderait un aperçu.
- Captures en session : `plateau`, `plateau-choix`, `plateau-souvenir` (nouvelle), `plateau-tour-rouge`. 33 tests Kotlin verts.

## 2026-11-27 · Essai 0.1.10 vert à l'émulateur, glissement de début de tour (D-21)

*Claude, session S1.*

- CI n° 10 (commit 49bce61) verte ; pré-version `essai-0.1.10` publiée avec l'APK, le résumé et les captures.
- Résumé de l'émulateur (API 34, x86_64) : installation, plateau, passage au Rouge, plantage provoqué, rapport et relance, tout vert.
- Capture `emulateur-tour-rouge` regardée : 2 s après « Fin du tour », les trois unités rouges sont au centre de la vue, zoom ×2 gardé.
- Non vérifié : douceur réelle de l'animation (une capture fixe ne la montre pas), gestes, téléphone ARM, installation par-dessus.

## 2026-11-27 · Début de tour : la vue glisse vers les unités du joueur (D-21)

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : réponse a) de l'utilisateur (D-21).
- **Réalisé** : `Perspective.decalagePour` (centre moyen des unités au milieu de la vue, à l'échelle donnée) ; `EcranPartie` : au changement de tour ou de joueur, animation de 500 ms du décalage seul, zoom gardé. Script d'émulateur : capture après « Fin du tour » (`capture-tour-rouge.png`), jointe à la pré-version. Capture haute définition : `docs/environnement/captures/plateau-tour-rouge.png` (les trois unités rouges au centre).
- **Décisions** : aucune nouvelle.
- **Vérifications** : `:app:testDebugUnitTest` 31 verts (dont le centrage au changement de tour) ; capture regardée.
- **Non vérifié sur téléphone** : douceur de l'animation, confort.
- **Problèmes et dette** : aucun.
- **Prochaine étape** : essai à l'émulateur, rapport.

## 2026-11-27 · Essai 0.1.9 vert à l'émulateur, cadrage zoomé

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`, `a44f0b0`, exécution CI n° 9
- **Objectif** : livrer D-20 en essai.
- **Réalisé** : pré-version `essai-0.1.9` (APK 7,1 Mo, capture du plateau au lancement, capture du rapport, résumé). Le miroir de Google a tenu.
- **Décisions** : aucune.
- **Vérifications** : Android 14 x86_64 : installation, plateau (« Tour 1 sur 30 », « Joueur Bleu »), « Fin du tour » → « Joueur Rouge », plantage provoqué et rapport, relance : tout vert. Capture retéléchargée et regardée : les unités bleues au centre, cases deux fois plus grandes.
- **Non vérifié sur téléphone** : pincer pour dézoomer, confort du zoom, ARM réel.
- **Problèmes et dette** : tour du Rouge, unités hors de l'écran (voir l'entrée du cadrage).
- **Prochaine étape** : avis de l'utilisateur sur le changement de tour.

## 2026-11-27 · CI n° 8 rouge : Maven Central 429, miroir de Google ajouté

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : réparer l'exécution n° 8 (commit `8e56a05`), rouge avant tout test.
- **Réalisé** : cause lue dans le journal de la CI : « Could not GET …kotlin-reflect-2.0.21.pom … status code 429 Too Many Requests » sur `repo.maven.apache.org`, à la configuration de Gradle ; le code n'y est pour rien. Parade durable plutôt qu'une relance : `settings.gradle.kts` interroge d'abord le miroir de Maven Central chez Google (`maven-central.storage-download.googleapis.com`), Maven Central en repli.
- **Décisions** (développeur) : miroir de Google en premier pour les deux listes de dépôts.
- **Vérifications** : `./gradlew --refresh-dependencies help` en session : OK.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : aucun essai 0.1.8 publié (l'exécution a échoué avant la compilation) ; le numéro 0.1.8 est sauté, le prochain essai sera 0.1.9.
- **Prochaine étape** : CI verte, essai 0.1.9 à l'émulateur, rapport.

## 2026-11-27 · Cadrage au lancement zoomé sur ses unités (D-20)

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : réponse de l'utilisateur sur le cadrage : b), zoomé sur ses unités (D-20).
- **Réalisé** : `Perspective.cadrageSur` (échelle = 2 × la vue d'ensemble, centre = moyenne des unités du joueur qui commence) ; appliqué au lancement et à chaque « Nouvelle partie » (`Affichage.numeroPartie`). Changement de tour inchangé, comme demandé. Captures : `docs/environnement/captures/plateau.png` (lancement), `plateau-choix.png`, `plateau-tour-rouge.png`.
- **Décisions** : aucune nouvelle.
- **Vérifications** : `:app:testDebugUnitTest` 30 verts (dont `CadrageTest`) ; captures regardées : au lancement les trois unités bleues sont au centre, cases deux fois plus grandes.
- **Non vérifié sur téléphone** : confort du zoom de départ, pincer pour dézoomer.
- **Problèmes et dette** : au tour du Rouge, la vue reste sur les unités bleues ; les unités rouges sont hors de l'écran (en haut à droite) : il doit faire glisser la vue pour les trouver. Solution proposée, non codée : au début de chaque tour, faire glisser la vue en douceur vers les unités du joueur dont c'est le tour, sans changer le zoom.
- **Prochaine étape** : essai à l'émulateur, rapport.

## 2026-11-27 · Essai 0.1.7 : plateau vert à l'émulateur

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`, `3f15a9e`, exécution CI n° 7 (7 min 46)
- **Objectif** : vérifier le plateau à l'émulateur avant tout envoi à l'utilisateur (D-19).
- **Réalisé** : pré-version `essai-0.1.7` (APK, capture du plateau, capture du rapport, résumé).
- **Décisions** : aucune.
- **Vérifications** : Android 14 (API 34) x86_64 : installation, plateau affiché depuis le moteur (« Tour 1 sur 30 », « Joueur Bleu »), « Fin du tour » touché donne « Joueur Rouge », plantage provoqué et rapport, relance : tout vert. Capture retéléchargée et regardée.
- **Non vérifié sur téléphone** : toucher une case précise, glisser, pincer ; lisibilité (plateau petit au premier cadrage) ; ARM réel.
- **Problèmes et dette** : cadrage de départ trop petit sur un écran de téléphone.
- **Prochaine étape** : avis de l'utilisateur sur l'essai, puis zoom de départ.

## 2026-11-27 · Plateau en perspective jouable à deux sur le même téléphone

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : étape C, affichage du plateau choisi par l'utilisateur (D-16 : variante C, perspective, aucune adresse à l'écran).
- **Réalisé** : pont JNI étendu (partie tenue côté Rust par une poignée ; état lu en un seul bloc ; cases atteignables ; déplacer ; fin du tour). Kotlin : `moteur/Partie.kt` (lecture du bloc), `plateau/Perspective.kt` (projection en losanges, case sous le doigt, ordre de dessin), `plateau/EcranPartie.kt` (barre « Tour n sur 30 · Joueur Bleu/Rouge », plateau dessiné dans un `Canvas`, glisser pour déplacer la vue, pincer pour zoomer, toucher une unité puis une case jaune, bouton « Fin du tour », « Nouvelle partie » à la fin), `plateau/PartieViewModel.kt`. Couleurs et dessins provisoires repris de l'aperçu C. L'écran de contrôle du moteur ne s'affiche plus que si la bibliothèque Rust est en défaut. Captures : `docs/environnement/captures/plateau.png` et `plateau-choix.png`.
- **Décisions** (développeur) : deux joueurs humains sur le même téléphone (pas encore d'IA) ; graine de la carte tirée de l'horloge du téléphone (hors des règles, qui restent reproductibles) ; plateau 11 × 11 par défaut.
- **Vérifications** : `cargo test` 21 verts ; `:app:testDebugUnitTest` 29 verts (dont 4 de géométrie, 4 de l'écran de partie branché sur le vrai moteur, 2 captures) ; captures regardées. Script d'émulateur mis à jour : plateau affiché (« Tour 1 sur 30 », « Joueur Bleu »), toucher « Fin du tour » donne « Joueur Rouge », plantage provoqué, relance.
- **Non vérifié sur téléphone** : gestes (glisser, pincer, toucher une case précise), lisibilité des cases sur un petit écran, fluidité.
- **Problèmes et dette** : au premier cadrage le plateau tient dans la largeur et paraît petit ; à revoir avec l'utilisateur (zoom de départ). Rotation de l'écran : l'état est gardé par le ViewModel, cadrage recalculé.
- **Prochaine étape** : CI verte avec capture du plateau à l'émulateur, rapport à la session maître.

## 2026-11-27 · Essai 0.1.6 vert à l'émulateur

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`, `1449b5d`, exécution CI n° 6 (7 min 20)
- **Objectif** : premier passage de l'essai à l'émulateur (D-19).
- **Réalisé** : pré-version `essai-0.1.6` publiée avec l'APK, deux captures et le résumé.
- **Décisions** : aucune.
- **Vérifications** : résumé de la CI, Android 14 (API 34) x86_64 : installation OK ; ouverture OK, « Moteur de règles 1 : contrôle réussi » à l'écran ; plantage provoqué : écran « Jeu4X s'est arrêté » avec la cause « Plantage de test demandé », commit et appareil dans le rapport ; relance normale OK. Captures retéléchargées depuis la pré-version et regardées.
- **Non vérifié sur téléphone** : processeur ARM réel (bibliothèque `arm64-v8a`), gestes, lisibilité, installation par-dessus une version précédente, boutons Copier et Partager du rapport.
- **Problèmes et dette** : captures de l'émulateur en 320 × 640 (définition par défaut de l'appareil virtuel).
- **Prochaine étape** : affichage du plateau en perspective, sans adresses (D-16), avec le même essai à l'émulateur à chaque version.

## 2026-11-27 · Essai vérifié à l'émulateur dans la CI (D-19)

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : consigne de l'utilisateur, « utilise l'émulateur Android Studio pour ce genre de test » : vérifications de base à l'émulateur avant de lui demander quoi que ce soit.
- **Réalisé** : l'essai embarque aussi la bibliothèque Rust `x86_64` (le vrai jeu reste `arm64-v8a`, D-18) ; plantage provoqué possible dans l'essai seulement (`BuildConfig.PLANTAGE_DE_TEST`, extra `fr.jeu4x.app.PLANTAGE_DE_TEST`) ; script `outils/essai-emulateur.sh` (installation, ouverture, texte « Moteur de règles 1 : contrôle réussi » lu par `uiautomator`, plantage provoqué puis écran du rapport et cause, relance normale, deux captures, résumé) ; CI : KVM, `reactivecircus/android-emulator-runner@v2` (API 34, x86_64, google_apis), puis pré-version `essai-0.1.<n>` avec l'APK, les deux captures et le résumé. Durée bornée à 20 min (D-15). Une pré-version n'est publiée que si l'essai à l'émulateur est vert.
- **Décisions** (développeur) : le logcat de l'appli reste dans le journal de la CI, pas dans la pré-version (dépôt public : pas de journal de test brut publié).
- **Vérifications** : en session : `assembleEssai` contient `lib/arm64-v8a` et `lib/x86_64/libjeu4x_android.so`, l'APK de debug seulement `arm64-v8a` ; tests unitaires verts ; script vérifié par `bash -n`. L'émulateur lui-même ne tourne qu'en CI (pas de KVM en session).
- **Non vérifié sur téléphone** : tout ; l'émulateur ne remplace ni les gestes, ni la lisibilité, ni un vrai processeur ARM.
- **Problèmes et dette** : aucun pour l'instant.
- **Prochaine étape** : CI verte avec captures, rapport à la session maître, puis affichage du plateau.

## 2026-11-27 · Moteur Rust : plateau, terrains, déplacements, tours, interface d'actions

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : avancer sur le moteur seul, testé sans appareil, en attendant le retour du téléphone sur l'essai (consigne de la session maître).
- **Réalisé** : `moteur/regles` : `plateau` (carré de 6 à 16 cases de côté, adresses internes A1…, jamais à l'écran, D-16 ; plaine coût 1, forêt coût 2, montagne et eau infranchissables), `partie` (réglages en paramètre : taille 11 par défaut, 3 unités par joueur, 3 points de mouvement, 30 tours ; deux joueurs au tour par tour ; actions numérotées dans un espace fixe de 1 + 256 × 256 numéros ; masque ; copie par `Clone` ; scores provisoires ; empreinte ; codage en 8 plans 16 × 16 du point de vue du joueur ; actions en texte « B2>C3 » et « FIN »), `replay` (format texte versionné, empreintes de contrôle toutes les 50 actions), `aleatoire` (joueur au hasard), exemple `vitesse`.
- **Décisions** (développeur, provisoires jusqu'au tri de S2) : un déplacement = une action (départ, arrivée) dans la portée restante ; les points non dépensés restent à l'unité jusqu'à la fin du tour ; score provisoire = unités dans la moitié adverse ; pas de brouillard ni de combat.
- **Vérifications** : `cargo test` : 21 tests verts (adresses, coûts, portée, refus sans effet, tours et fin, numéros aller-retour pour 6, 11, 14, 16, masque, codage des deux points de vue, replays rejoués et relus, replay altéré détecté). Vitesse (`cargo run --release --example vitesse`, un cœur du conteneur) : 11 × 11 : 2 622 parties/s de 196 actions, 1,95 µs par action (liste des actions permises comprise) ; 14 × 14 : 2 053 parties/s, 2,49 µs.
- **Non vérifié sur téléphone** : sans objet (moteur seul).
- **Problèmes et dette** : une partie de 1 000 actions reviendrait à environ 500 parties/s : au-dessus du minimum de S3 (200), sous sa cible (1 000) ; la liste des actions alloue à chaque appel, à optimiser si besoin. Pont JNI pas encore étendu à cette interface (attendre l'affichage).
- **Prochaine étape** : retour du téléphone sur l'essai, puis affichage en perspective sans adresses.

## 2026-11-27 · Version d'essai « Jeu4X essai » (D-16, D-17)

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : livrer tout de suite une version d'essai installable, en attendant la clé de l'utilisateur (D-17) ; noter le choix du plateau (D-16).
- **Réalisé** : type de compilation `essai` : `fr.jeu4x.app.essai`, nom « Jeu4X essai » (`app/src/essai/res`), clé d'essai publique versionnée `app/essai/cle-essai.keystore` (mot de passe `essai-public`, expliqué dans `app/essai/LISEZMOI.md`). La CI publie à chaque push de code `Jeu4X-essai.0.1.<n>.apk` en pré-version `essai-0.1.<n>`. Le vrai `fr.jeu4x.app` ne change pas.
- **Décisions** : D-16 (utilisateur) : plateau en perspective (variante C), aucune adresse à l'écran ; les adresses restent dans le moteur. D-17 (utilisateur) : essai maintenant, clé plus tard.
- **Vérifications** : `assembleEssai` en session : `aapt2` lit `fr.jeu4x.app.essai`, « Jeu4X essai », `arm64-v8a` ; `apksigner` : certificat `CN=Jeu4X essai`. Tests `:app:testDebugUnitTest` verts. Contrôle `depot-public` : deux alertes attendues (mot de passe et clé d'essai publics), admises par D-17.
- **Non vérifié sur téléphone** : installation, écran, mise à jour par-dessus.
- **Problèmes et dette** : aucun.
- **Prochaine étape** : lien de l'essai à la session maître, puis moteur Rust (plateau, terrains, déplacements, tours, interface d'actions).

## 2026-11-27 · CI verte, compilation Rust pour Android vérifiée sur GitHub

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`, `aa332ab` puis `4810263`
- **Objectif** : vérifier en CI ce qui ne l'était qu'en session : la compilation du moteur Rust pour le téléphone.
- **Réalisé** : sans clé, la CI compile maintenant un APK de debug (jamais livré) et vérifie qu'il contient `lib/arm64-v8a/libjeu4x_android.so`. Panne révélée : « NDK is not installed » (le NDK 27.2.12479018 n'est pas sur le runner et AGP ne l'installe pas pour une tâche Exec). Parade : étape `sdkmanager --install "ndk;27.2.12479018"` avant Gradle.
- **Décisions** : aucune.
- **Vérifications** : exécution 1 (`19daecf`) verte, 3 min 24 ; exécution 2 (`aa332ab`) rouge sur la panne NDK ; exécution 3 (`4810263`) verte, 4 min, tests Rust + Kotlin + APK de debug avec la bibliothèque native.
- **Non vérifié sur téléphone** : tout.
- **Problèmes et dette** : actions GitHub en Node 20 dépréciées (avertissement), à monter de version plus tard.
- **Prochaine étape** : clé de signature par l'utilisateur, choix de l'aperçu du plateau.

## 2026-11-27 · Vérification des développeurs Android

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : vérifier à la source l'information de la veille (S5) transmise par la session maître.
- **Réalisé** : section ajoutée à `signature.md`, avec les sources. Obligatoire depuis le 30/09/2026 dans quatre pays (boutiques participantes), partout en 2027 ; APK installé directement pas encore concerné ; compte à distribution limitée (20 appareils, sans pièce d'identité) suffisant pour un usage privé ; il faudra déclarer `fr.jeu4x.app` et l'empreinte SHA-256 de la clé release.
- **Décisions** : aucune ; identifiant et clé déjà compatibles. Aucun compte créé.
- **Vérifications** : pages officielles Google (blog, guide, FAQ, aide), consultées le 2026-11-27.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : versions d'Android concernées (7 ou 8 et plus) différentes selon les pages.
- **Prochaine étape** : résultat de la CI, rapport d'étape B.

## 2026-11-27 · Étape B : application vide, pont Rust, CI, aperçus du plateau

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : étape B de la mission (application qui s'installe, CI, version, signature, rapport de plantage, aperçus du plateau).
- **Réalisé** : moteur Rust (`moteur/regles` : version des règles, hasard PCG32 dans l'état, empreinte FNV-1a ; `moteur/android` : pont JNI) ; application Kotlin + Compose `fr.jeu4x.app` (écran provisoire : nom, version, contrôle du moteur) ; rapport de plantage repris de la Library (`rapport-plantage`) ; workflow `.github/workflows/apk.yml` (tests Rust, tests Kotlin, APK release signé en pré-version `apercu-0.1.<n>`) ; `signature.md`, `commandes.md` ; trois aperçus du plateau (`apercus/plateau-a|b|c.png`, maquettes HTML rendues par Playwright, rien dans l'application).
- **Décisions** (développeur) : identifiant d'application `fr.jeu4x.app`, définitif ; version `0.1.<numéro d'exécution de la CI>` ; seule architecture `arm64-v8a` ; minSdk 26 ; release non réduite (R8 plus tard) ; pas de mise à jour intégrée à cette étape (elle demande une interface, donc un aperçu).
- **Vérifications** : `cargo test` 4/4 ; `./gradlew :app:testDebugUnitTest` 20/20 (dont 3 tests du pont Kotlin ↔ Rust sur la bibliothèque compilée pour le PC, 9 tests du rapport de plantage sous Robolectric, 1 capture d'écran) ; `assembleDebug` : APK avec `lib/arm64-v8a/libjeu4x_android.so` ; `assembleRelease` signé avec une clé jetable dont le mot de passe contient `\` et une espace : `apksigner verify` OK, `versionCode 7` / `0.1.7` lus depuis l'environnement ; clé jetable effacée.
- **Non vérifié sur téléphone** : installation, chargement de la bibliothèque native (« contrôle réussi » à l'écran), rapport de plantage, installation par-dessus.
- **Problèmes et dette** : Robolectric a reçu des 429 de Maven Central en session (pot préchargé depuis le miroir de Google) ; `captureToImage()` bloque sous Robolectric (remplacé par un dessin de la vue, comme la Library). Aucun APK tant que les secrets de signature manquent.
- **Prochaine étape** : CI verte, clé de signature par l'utilisateur, choix de l'aperçu du plateau, puis étape C.

## 2026-11-27 · Décision : règles et IA en Rust, affichage en Kotlin + Compose

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : revoir le choix avec le facteur de l'utilisateur (entraînement sur PC en Rust, IA pré-entraînée sur le téléphone), et l'écrire : l'utilisateur m'a autorisé à suivre ma recommandation.
- **Réalisé** : section « Décision retenue » en tête du comparatif (mélange par domaine).
- **Décisions** : règles, IA du téléphone et entraînement en Rust ; affichage Kotlin + Compose ; pont JNI à la main ; CI cargo test → cargo ndk → Gradle. À reporter par la session maître dans `docs/DECISIONS.md`.
- **Vérifications** : SDK 35, NDK 27.2 et `cargo-ndk` 4.1.2 installés dans le scratchpad ; bibliothèque Rust + crate `jni` compilée pour `arm64-v8a` (8 s).
- **Non vérifié sur téléphone** : chargement de la bibliothèque native.
- **Problèmes et dette** : InnovAdapt-CRM (antécédent) non relu, dépôt hors de la session.
- **Prochaine étape** : étape B.

## 2026-11-27 · Comparatif revu avec les besoins de la session 3

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : intégrer `docs/ia/besoins-moteur.md` (branche `s3-ia`, 825a0a4) au comparatif, à la demande de la session maître.
- **Réalisé** : § 2 bis ajouté (mesure des règles appelées depuis Python, tableau besoins E1 à E11) ; avis contraire de la session 3 (Rust) écrit dans « En bref ». Recommandation inchangée : Kotlin + Compose.
- **Décisions** : aucune.
- **Vérifications** : essai jetable dans le scratchpad, même règles en Rust (PyO3, `maturin`) et en Kotlin (JPype), 180 actions par partie : pas à pas 0,7 µs/action (Rust) contre 3,8 µs (Kotlin) ; par lots 13 500 et 14 100 parties/s ; mêmes actions permises à chaque pas et même empreinte pour la graine 42.
- **Non vérifié sur téléphone** : tout.
- **Problèmes et dette** : JPype non essayé en plusieurs processus.
- **Prochaine étape** : attendre le choix de l'utilisateur.

## 2026-11-27 · Comparatif des technologies

- **Auteur** : Claude, session S1
- **Branche et commit** : `s1-environnement`
- **Objectif** : étape A de la mission, comparer les technologies avant le choix de l'utilisateur (D-04).
- **Réalisé** : `docs/environnement/comparatif-technologies.md` (cinq options, quatre écartées, mesure de vitesse). Recommandation : Kotlin + Compose, règles dans un module Kotlin pur.
- **Décisions** : aucune ; le choix revient à l'utilisateur.
- **Vérifications** : essai jetable dans le scratchpad (non versionné), même partie de 30 tours sur 12 × 12 : Rust 15 200 parties/s, Kotlin JVM 12 800, Node 7 400, Python 590 ; même résultat (891) pour la graine 42 dans les quatre langages. Godot 4.3 téléchargé, mais son exécution a été refusée par la session : GDScript non mesuré.
- **Non vérifié sur téléphone** : tout (pas d'appareil).
- **Problèmes et dette** : besoins de la session 3 (`docs/ia/besoins-moteur.md`) pas encore reçus.
- **Prochaine étape** : attendre le choix de l'utilisateur transmis par la session maître, puis étape B.
