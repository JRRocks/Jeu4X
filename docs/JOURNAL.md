# Journal de bord

> Journal général, tenu par la session maître. Entrée la plus récente **en haut**. On ne modifie
> ni ne supprime une entrée passée : une erreur se corrige par une nouvelle entrée.
> Chaque session de travail tient aussi le sien dans `docs/<dossier>/JOURNAL.md`.

Gabarit :

```markdown
## AAAA-MM-JJ · <titre écrit pour l'utilisateur>

- **Auteur** : Claude, session <maître ou Sx> (ou Antigravity)
- **Branche et commit** :
- **Objectif** :
- **Réalisé** :
- **Décisions** :
- **Vérifications** : <commandes lancées et résultats>
- **Non vérifié sur téléphone** : <points précis, reportés dans le plan>
- **Problèmes et dette** :
- **Prochaine étape** :
```

---

## 2026-12-02 · Point de situation : toucher corrigé, attaques rendues validées, messages des sessions bloqués

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 71543dc et 8a75dd3 (essais 0.1.81 et 0.1.82) ; `s6-2-styles` 296c6f1 (`RAPPORT-D56.md`, GIF des attaques) ; `s7-performances` 1b0fd65
- **Objectif** : faire le point demandé par l'utilisateur et recueillir ses choix.
- **Réalisé** :
  - depuis l'autorisation donnée par l'utilisateur le 2026-12-01 (session maître limitée à ses appareils de confiance), le serveur refuse les messages des sessions de travail vers la session maître. Leurs rapports d'essais 0.1.81 et 0.1.82, d'aperçus et de format ne sont pas arrivés. Ils sont lus désormais par `list_events`, avec une relève programmée toutes les deux heures ;
  - essais 0.1.81 (toucher T1 à T5) et 0.1.82 (défauts du rapport de « Jeu4X local ») vérifiés et présentés ;
  - « Jeu4X local » est arrêtée sur le PC de l'utilisateur et n'a pas pu être prévenue ; son dernier rapport porte sur la 0.1.80 ;
  - choix de l'utilisateur (D-57) : case rouge pleine, attaques rendues gardées et raccourcies, combats A, B, C abandonnés ; consignes transmises à S1, S6.2 et S6.
- **Décisions** : D-57.
- **Vérifications** : 0.1.82, APK de 19,4 Mo, SHA-256 identique à la pré-version, même certificat, émulateur tout vert (17 contrôles) ; GIF des quatre attaques regardés (images de l'Archer : arc tendu, flèche, coup reçu) ; planche de la case rouge regardée.
- **Non vérifié sur téléphone** : le toucher corrigé.
- **Problèmes et dette** : la mort d'une unité pendant le tour adverse de nuit n'a toujours pas d'animation.
- **Prochaine étape** : les attaques raccourcies et les neuf types ; la case rouge dans un essai.

---

## 2026-12-01 · Rapport de « Jeu4X local » sur la 0.1.80 : le toucher en priorité

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : transmettre le rapport de la session de test locale (émulateur Galaxy S25, 360 dp, Android 16, texte à 1,3).
- **Réalisé** :
  - les huit correctifs de la 0.1.79 sont confirmés, ainsi que les cartes trop chères grisées (D-55) ;
  - cinq défauts du toucher transmis en priorité à S1, ceux qui rendent le toucher « pas très fiable » selon l'utilisateur : panneau et barre qui laissent passer le toucher au plateau, silhouette d'unité qui prend la case derrière elle, cercle des monstres et villes sans prise au toucher, deuxième toucher sur la cible qui ferme l'annonce ;
  - autres défauts transmis : mort sans animation pendant le tour adverse de nuit, attaquant pâli pendant son attaque, six points mineurs ;
  - variantes de combat : « Jeu4X local » voit B et C au ralenti ; elles sont donc sans doute trop proches à vitesse normale pour l'utilisateur.
- **Décisions** : aucune nouvelle ; le deuxième toucher qui vaut « Attaquer » est traité comme une correction.
- **Vérifications** : sans objet (rapport reçu).
- **Non vérifié sur téléphone** : le toucher sur le vrai téléphone, après correction.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : l'essai de S1 avec le toucher corrigé, annoncé à « Jeu4X local ».

---

## 2026-12-01 · Cible en case rouge, animations typiques rendues dans Blender

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur (D-56).
- **Réalisé** :
  - S1 : aperçus de la case rouge ; défaut des variantes de combat à reproduire ; lecture des animations rendues à préparer ;
  - S6.2 : jeu d'animations par type d'unité et aperçu en Voxel (Lancier, Archer, Catapulte, Cavalier) ;
  - S7 : format et poids des animations ;
  - S6 : Jouet de bois et Miniature dorée après le « oui ».
  - La capture de l'utilisateur reste hors du dépôt public.
- **Décisions** : D-56.
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : le poids des animations rendues peut dépasser le plafond de 25 Mo : S7 chiffre d'abord.
- **Prochaine étape** : les aperçus de S1 et de S6.2, la recommandation de S7.

---

## 2026-12-01 · Réponses de l'utilisateur : Play Protect, nouveautés, unités trop chères

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : noter les réponses aux trois questions venues du rapport de « Jeu4X local ».
- **Réalisé** : D-55 transmise à S1. Pas de ligne sur Play Protect. Les nouveautés de la dernière version seulement, à écrire pour chaque essai, sans publier d'essai pour un simple commit de journal. Les unités trop chères en grisé, avec leur fiche.
- **Décisions** : D-55.
- **Vérifications** : sans objet.
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : l'essai de S1 ; l'accord de l'utilisateur pour écrire à « Jeu4X local ».

---

## 2026-12-01 · Essai 0.1.79 : les huit défauts de 360 dp corrigés

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` d3673ef ; pré-version `essai-0.1.79`, exécution 79 de la CI
- **Objectif** : vérifier et présenter les corrections du rapport de « Jeu4X local ».
- **Réalisé** : S1 a reproduit les huit défauts à 360 dp avec le texte d'Android agrandi à 1,3, et les a corrigés. Un nouveau contrôle, `TextesCoupesTest`, porte sur les vrais écrans, les cinq thèmes, le texte à 1,0, 1,15 et 1,3, jusqu'au tour 15 de nuit ; ses captures sont gardées dans l'artefact « captures-360dp » de la CI.
- **Décisions** : aucune nouvelle.
- **Vérifications** :
  - APK de 19,4 Mo, SHA-256 identique à la pré-version, même certificat ; résumé de l'émulateur tout vert (17 contrôles) ;
  - artefact « captures-360dp » téléchargé (195 captures) ; huit écrans regardés au texte agrandi à 1,3 : version de l'accueil en Faïence entière, barre du haut de nuit au tour 15 avec le bouton Menu (Voxel et Miniature dorée), « Difficile » et « COMMENCER » entiers (Voxel et Art déco), prix visible sous « Porte- / pavois », légende « Cases colorées : aller. Cercles rouges : attaquer. ».
- **Non vérifié sur téléphone** : les vraies barres d'Android et la police de Samsung.
- **Problèmes et dette** : les questions A, B et C (Play Protect, nouveautés, unités trop chères) attendent l'utilisateur.
- **Prochaine étape** : ses réponses ; prévenir « Jeu4X local » de la 0.1.79 si l'utilisateur autorise l'échange.

---

## 2026-12-01 · Premier rapport de « Jeu4X local » : huit défauts sur un écran de 360 dp

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : prendre en compte le rapport de la session de test que l'utilisateur a ouverte sur son PC (émulateur Galaxy S25, 360 dp, Android 16).
- **Réalisé** :
  - huit défauts transmis à S1 : barre du haut qui déborde la nuit et cache le Menu ; « Difficile » et « COMMENCER » coupés ; prix rogné sur les cartes à deux lignes ; vignette « Miniature dorée » coupée ; « Version » coupée en Faïence ; texte d'aide des cases qui ne suit pas la variante ; icône de la vision nommée « Spectateur » ;
  - demandé à S1 : captures et contrôles de coupure à 360 dp dans la CI, dans les cinq thèmes ;
  - trois questions posées à l'utilisateur : une ligne sur Play Protect, les nouveautés depuis la version installée, les unités trop chères en grisé ;
  - ce qui marche chez lui : la vraie mise à jour depuis le jeu (0.1.74 → 0.1.76 → 0.1.78), le trajet avec les traces de pas, le combat A, la mort B, les fiches, la fin du tour ;
  - la session maître ne peut pas encore écrire à « Jeu4X local » : un message d'une session cloud vers une session de son PC demande l'accord de l'utilisateur.
- **Décisions** : aucune pour l'instant.
- **Vérifications** : sans objet (rapport reçu).
- **Non vérifié sur téléphone** : le vrai téléphone reste à voir ; l'émulateur de l'utilisateur couvre la mise à jour depuis GitHub.
- **Problèmes et dette** : la CI teste à 411 dp, d'où ces défauts non vus.
- **Prochaine étape** : les réponses de l'utilisateur ; les corrections de S1.

---

## 2026-12-01 · Essai 0.1.78 : la fin du tour avec portraits et signaux

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` e428a60 ; pré-version `essai-0.1.78`
- **Objectif** : vérifier et présenter l'essai de D-54.
- **Réalisé** :
  - fenêtre de fin du tour en bas, sur un voile léger, avec les portraits et les pas restants ; anneau et « ! » sur le plateau ; toucher un portrait mène à l'unité. S1 a descendu la fenêtre pour qu'elle ne cache pas les unités signalées, comme dans la variante C ;
  - libellés de boutons contrôlés dans les cinq thèmes ;
  - boutons de la fenêtre de mise à jour entiers.
- **Décisions** : aucune nouvelle.
- **Vérifications** : APK de 19,4 Mo, SHA-256 identique à la pré-version, même certificat que 0.1.48 ; résumé de l'émulateur tout vert (17 contrôles), y compris la mise à jour 78 → 79 ; captures regardées (Art déco et Voxel, fenêtre de mise à jour).
- **Non vérifié sur téléphone** : R29 ; la vraie mise à jour depuis GitHub (R27), première fois.
- **Problèmes et dette** : un commit de journal de S1 produira une 0.1.79 au contenu identique ; le jeu pourra la proposer juste après la 0.1.78.
- **Prochaine étape** : les retours de l'utilisateur (animations, mise à jour, fin du tour).

---

## 2026-12-01 · Fin du tour : finalement les portraits, avec les signaux

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : noter le changement de l'utilisateur pour la fenêtre de fin du tour.
- **Réalisé** : l'utilisateur a renvoyé la capture de la variante B (portraits), jugée « très visuelle donc parlante » ; à la question posée ensuite, il garde les signaux sur le plateau : B + C (D-54, qui révise D-53) ; consigne transmise à S1, qui retire le bouton et la pastille de A s'il les avait déjà codés.
- **Décisions** : D-54.
- **Vérifications** : sans objet.
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : l'essai de S1.

---

## 2026-11-30 · Fin du tour : le bouton « Montrer les unités » et les signaux choisis

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 3398a3e (aperçus `docs/environnement/apercus/d52/`)
- **Objectif** : présenter les aperçus de D-52 et noter le choix.
- **Réalisé** : planches en Art déco et en Voxel envoyées ; l'utilisateur choisit A + C (D-53) ; défaut vu sur les aperçus, « Rallier le village » coupé, confié à S1 avec une vérification de tous les libellés de boutons.
- **Décisions** : D-53.
- **Vérifications** : planche en Art déco regardée (avant, A, B, C et leur suite).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : l'essai de S1.

---

## 2026-11-30 · Fin du tour : montrer les unités qui peuvent encore agir

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur (D-52).
- **Réalisé** : mission de S1, aperçus d'abord. La capture de l'utilisateur, prise sur son téléphone en Art déco, montre aussi que la barre du haut reste sous la barre d'état du téléphone (bord à bord correct) et que le logo de spécialité est à côté du nom.
- **Décisions** : D-52.
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : la capture reste hors du dépôt public (barre d'état du téléphone de l'utilisateur).
- **Prochaine étape** : les aperçus de S1.

---

## 2026-11-30 · Essai 0.1.74 : animations à comparer, mise à jour depuis le jeu, spécialités, APK allégé

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 2daf90b ; pré-version `essai-0.1.74`, exécution 74 de la CI ; correctif des boutons de la fenêtre de mise à jour en 6096274 (exécution 75)
- **Objectif** : vérifier et présenter l'essai qui réunit D-49, D-50 et D-51, avec l'allègement de S7.
- **Réalisé** : animations du combat, de la mort et des cases à comparer dans « Essais d'animation » ; trajet C avec deux traces de pas sur une case qui coûte deux pas ; fenêtre de mise à jour à l'ouverture avec les nouveautés (texte de la pré-version, `docs/NOUVEAUTES.md`) ; logos de spécialité et fiche par appui long ; APK de 19,4 Mo au lieu de 24,6.
- **Décisions** : aucune nouvelle.
- **Vérifications** : APK téléchargé, SHA-256 identique à la pré-version, même certificat que 0.1.48 ; résumé de l'émulateur tout vert, y compris la mise à jour 74 → 75 par un faux serveur (fenêtre, empreinte vérifiée, installation par-dessus, plus rien à proposer ensuite) ; captures regardées : fenêtre de mise à jour, logos de la ville et de l'unité, fiche de l'Éclaireur (6 de vie, déplacement +2, vision +1), images du trajet.
- **Non vérifié sur téléphone** : R26 à R28 ; la vraie mise à jour depuis GitHub.
- **Problèmes et dette** : dans 0.1.74, les boutons de la fenêtre de mise à jour sont coupés sur un écran étroit (« PLUS », « METTRE À ») ; corrigé dans 0.1.75. La rubrique « Essais d'animation » est à retirer après le choix de l'utilisateur.
- **Prochaine étape** : le choix des animations par l'utilisateur ; la vraie mise à jour 0.1.74 → 0.1.75 sur son téléphone.

---

## 2026-11-30 · Spécialités : logo dans le coin, fiche par appui long ; APK allégé

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` (aperçus `docs/environnement/apercus/d48/`) ; `s6-direction-artistique` f44713f ; `s6-2-styles` 917a4a6 et 937b50e ; `s7-performances` 95d112e
- **Objectif** : présenter les aperçus des spécialités (D-48) et noter le choix ; transmettre l'allègement de S7.
- **Réalisé** :
  - logos de spécialité et icônes d'écart dans les cinq thèmes ; icône de mise à jour dans les thèmes de S6.2 ;
  - planche des aperçus en Jouet de bois envoyée ; l'utilisateur choisit le logo dans le coin et la fiche par appui long (D-51) ;
  - S7 : 5,9 Mo de gain sans un pixel changé (R8 en gardant les noms des classes, icônes en double, recompression, doublon, effets en WebP) ; polices et musique écartées ; transmis à S1, qui fait passer la variante R8 à l'émulateur avant de livrer.
- **Décisions** : D-51.
- **Vérifications** : aperçus regardés ; dans les aperçus, la vie de l'Éclaireur et de la Catapulte vaut 10 au lieu des 6 du moteur, et S1 doit tester les vraies valeurs.
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : la fenêtre de question s'est encore fermée sur un redémarrage, puis a été reposée.
- **Prochaine étape** : l'essai des animations, de la mise à jour et de l'allègement, puis les spécialités.

---

## 2026-11-30 · Mise à jour depuis le jeu : la fenêtre à l'ouverture ; spécialités définies

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` (aperçus `docs/environnement/apercus/d47/`) ; `s2-game-design` 64cd630 (`docs/game-design/specialites.md`, `specialites.json`)
- **Objectif** : présenter les aperçus de la mise à jour (D-47) ; noter la livraison de S2 (D-48).
- **Réalisé** :
  - planche des variantes A, B et C envoyée ; l'utilisateur choisit C (D-50) ; consignes transmises à S1, avec un fichier des nouveautés repris comme texte de la pré-version ;
  - S2 : unité classique, c'est-à-dire les valeurs du Lancier sans son bonus contre le Cavalier (déplacement 1, portée 1, vision 2) ; une spécialité et un logo par type, en cinq familles (exploration, mêlée, tir, monture, soutien) ; seuls les écarts sont montrés ; les effets de clan, d'avancée et de nuit s'affichent à part (choix de S2, noté à son journal).
- **Décisions** : D-50.
- **Vérifications** : les six aperçus de la mise à jour regardés (Voxel).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : l'essai des animations et de la mise à jour ; les aperçus des spécialités après les logos.

---

## 2026-11-30 · Animations : l'utilisateur choisira en jouant

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 6897cf2 (aperçus animés, `docs/environnement/apercus/d46/`)
- **Objectif** : présenter les aperçus animés de S1 (D-46) et noter les choix.
- **Réalisé** : quatre GIF montés par la session maître (trois variantes côte à côte, en Voxel), envoyés à l'utilisateur ; ses réponses donnent D-49 ; consignes transmises à S1.
- **Décisions** : D-49. Lecture de « 1 et 3 » pour les cases : 1 et 3 de la liste qu'il avait sous les yeux, soit B et C ; A reste disponible, donc les deux lectures sont couvertes.
- **Vérifications** : planche des images clés de S1 regardée ; durées des GIF de 1,3 à 1,5 s, combat de 0,9 s.
- **Non vérifié sur téléphone** : tout le ressenti des animations, à juger en jouant.
- **Problèmes et dette** : la rubrique « Essais d'animation » est provisoire, à retirer après le choix.
- **Prochaine étape** : l'essai avec toutes les variantes ; les aperçus de la mise à jour (D-47) et des spécialités (D-48).

---

## 2026-11-30 · Logos de spécialité et fiche des spécialités ; alléger l'APK

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur sur les unités (D-48), et préparer la place qu'elle demande dans l'APK.
- **Réalisé** :
  - S2 définit l'unité classique, une spécialité par type (neuf types du moteur) et ce qui est spécifique ; S6.2 et S6 dessinent les logos ; S1 fait les aperçus, puis le code, avec une fiche calculée à partir du moteur ;
  - défaut relevé sur la capture de l'utilisateur : « Porte-pavois » coupé au milieu du mot, confié à S1 ;
  - S7 cherche des gains de poids invisibles, l'APK étant à 24,6 Mo pour 25.
- **Décisions** : D-48.
- **Vérifications** : fiches des unités lues dans `moteur/regles/src/donnees.rs` (coût, vie, attaque, défense, déplacement, portée, portée minimale, vision, classe).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : la liste de S2, puis les aperçus de S1, présentés avec ceux des animations et de la mise à jour.

---

## 2026-11-30 · Mise à jour depuis le jeu

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur (D-47).
- **Réalisé** : brique trouvée dans la Library, `maj-auto-github` (éprouvée ; défaut connu de l'annulation avalée, corrigé dans `src/` mais pas vérifié sur appareil) ; mission de S1 avec deux adaptations (pré-versions `essai-*`, nom D-17 des APK) et un contrôle d'empreinte ; aperçus d'abord.
- **Décisions** : D-47.
- **Vérifications** : fiche de la brique lue : objet, variantes, conventions, points de vigilance.
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : les deux adaptations sont à signaler à la fiche de la Library après l'essai sur le téléphone.
- **Prochaine étape** : les aperçus de S1, avec ceux des animations.

---

## 2026-11-30 · Animations du combat, de la mort et du déplacement

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur (D-46).
- **Réalisé** : mission de S1 ; aperçus animés avec variantes d'abord ; pour le déplacement, les deux sens possibles seront montrés (affichage des cases accessibles, mouvement de l'unité) et l'utilisateur choisira.
- **Décisions** : D-46.
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : l'APK est à 24,6 Mo pour 25 au plus : les animations seront dessinées par le code autant que possible.
- **Prochaine étape** : les aperçus animés de S1.

---

## 2026-11-29 · Essai 0.1.64 : les nouveaux menus

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 3141fa8 ; pré-version `essai-0.1.64`, exécution 64 de la CI
- **Objectif** : vérifier et présenter l'essai des menus (D-43 à D-45).
- **Réalisé** :
  - navigation A : accueil réduit, le spectateur devient « Regarder » dans Nouvelle partie, menu en jeu en tiroir du bas (bruitages, musique, vitesse, aide d'un toucher), fin de partie en plein écran ;
  - arbre à onglets Fer, Terre et Souffle, effets en icônes, avancées exclues, coche, verrou ou prix ;
  - une seule règle de fermeture (Retour, voile, croix) ;
  - icônes à la place des mots partout, nom lu par TalkBack et affiché par un appui long ;
  - corrections de l'audit : bord à bord d'Android 15, « Défaire » et « Renoncer » au lieu des deux « Annuler », plus de vert sur bleu nuit, zones de toucher de 48 dp au moins.
- **Décisions** : aucune nouvelle.
- **Vérifications** : exécution 64 verte ; APK de 24 645 655 octets, même certificat que 0.1.48 ; résumé de l'émulateur tout vert (IA difficile : 103 ms au pire) ; trente captures regardées (cinq thèmes × accueil, ville, combat, arbre, menu, fin).
- **Non vérifié sur téléphone** : R23 à R25 (gestes des tiroirs, appui long et TalkBack, bord à bord), avec R19 à R22 et R18 toujours en attente.
- **Problèmes et dette** : l'APK est à 24,6 Mo pour 25 au plus : il faudra alléger avant d'ajouter des images.
- **Prochaine étape** : les retours de l'utilisateur sur l'essai.

---

## 2026-11-29 · Menus : les icônes des cinq thèmes validées

- **Auteur** : Claude, session maître
- **Branche et commit** : `s6-2-styles` 7fb6bd0 ; `s6-direction-artistique` dad97fc ; aperçus de S1 dans les cinq thèmes (`s1-environnement` 8211358, `docs/environnement/apercus/d43/`)
- **Objectif** : montrer les vraies icônes à l'utilisateur avant la version d'essai, comme annoncé.
- **Réalisé** :
  - 119 icônes par thème, chacune avec son nom pour TalkBack, vérifiées réduites à 24 dp sur fond clair et sur fond sombre ;
  - planches envoyées : les écrans en Voxel, les écrans des quatre autres thèmes, toutes les icônes du Voxel ;
  - l'utilisateur valide (D-45).
- **Décisions** : D-45.
- **Vérifications** : les trois planches regardées ; plus aucun cadre en pointillé ; flèche « devient » du combat peu visible en Voxel, retouche demandée à S6.2.
- **Non vérifié sur téléphone** : la lecture des icônes à 24 dp sur un vrai écran.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : la version d'essai des nouveaux menus.

---

## 2026-11-29 · Menus : la navigation A et l'arbre à onglets choisis

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 070390d (audit), 2d0d4f1 (aperçus) ; `s6-direction-artistique` dad97fc (icônes)
- **Objectif** : présenter les aperçus des menus (D-43) et noter le choix de l'utilisateur.
- **Réalisé** :
  - audit de S1 avec Impeccable 4.12.0 (lu à part : l'installation dans `~/.claude/skills` a été refusée par le garde-fou de sa session) : critique 23 sur 40, audit natif 9 sur 20 ; défauts principaux : bord à bord d'Android 15, bouton Retour sur l'arbre, le combat et la fin, icônes muettes pour TalkBack, texte vert sur bleu nuit du Voxel à 2,7:1, « Annuler » à deux sens ;
  - inventaire : 191 textes, 62 icônes à dessiner et 7 à redessiner ; S6 a livré les siennes pour Jouet de bois et Miniature dorée ; S6.2 dessine celles de Voxel, Art déco et Faïence ;
  - cinq planches d'aperçus envoyées à l'utilisateur (cartes de navigation, accueil, arbre, écrans après et avant) ; il a choisi la navigation A et l'arbre B (D-44).
- **Décisions** : D-44.
- **Vérifications** : les aperçus regardés un à un ; les cadres en pointillé marquent les icônes encore à dessiner, comme annoncé à l'utilisateur.
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : S1 code la structure et corrige les défauts de l'audit ; aperçus avec les vraies icônes présentés à l'utilisateur avant l'essai.

---

## 2026-11-29 · Menus : navigation, menus en jeu et icônes, avec Impeccable

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : lancer la demande de l'utilisateur sur les menus (D-43).
- **Réalisé** :
  - Impeccable vérifié sur son site et son dépôt : skills de conception d'interface pour agents, par Paul Bakaus, licence Apache-2.0 ; prise en charge d'Android (Material 3) par `## Platform` dans `PRODUCT.md` ; `audit` lit le code Compose ; le détecteur automatique et le mode en direct ne marchent que pour le web ;
  - missions : S1 fait l'audit et les aperçus, avant et après, avec variantes ; S6.2 et S6 dessinent les icônes manquantes dans leurs thèmes, sur l'inventaire de S1 ;
  - Impeccable est installé dans chaque session, pas dans le dépôt.
- **Décisions** : D-43.
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : rien de nouveau ; l'essai 0.1.57 attend les retours de l'utilisateur.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : les aperçus de S1, présentés à l'utilisateur avant tout code.

---

## 2026-11-29 · Essai 0.1.57 : finitions des thèmes

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 7e61653 ; pré-version `essai-0.1.57`, exécution 57 de la CI
- **Objectif** : vérifier les finitions demandées à S1 après l'essai 0.1.56 et les présenter à l'utilisateur.
- **Réalisé** : couleur d'accent du thème sur le choix « Vitesse de l'ordinateur » (plus de mauve) ; cadrage resserré de Jouet de bois (4,4 cases de large) ; bords flous et vignette de Miniature dorée, figés dans les images ; polices de titre Limelight (Art déco) et Playfair Display SC (Faïence).
- **Décisions** : aucune.
- **Vérifications** : exécution 57 verte ; moteur de règles inchangé ; APK de 22 838 679 octets (25 Mo au plus), SHA-256 identique à la pré-version, même certificat que 0.1.48 ; résumé de l'émulateur tout vert (IA difficile : 152 ms au pire) ; captures des cinq thèmes de jour et de nuit et des Réglages regardées : Miniature dorée se distingue maintenant de Jouet de bois.
- **Non vérifié sur téléphone** : R19 à R22, et R18 (banc 0.4).
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : les retours de l'utilisateur sur 0.1.57.

---

## 2026-11-29 · Essai 0.1.56 : le jeu en Voxel, cinq thèmes dans les Réglages

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 42b9a6a ; pré-version `essai-0.1.56`, exécution 56 de la CI
- **Objectif** : vérifier l'essai de S1 (D-41, D-42) et le présenter à l'utilisateur.
- **Réalisé** :
  - Voxel par défaut ; rubrique « Thème » des Réglages avec cinq vignettes (Voxel, Art déco, Faïence, Jouet de bois, Miniature dorée) ; choix appliqué tout de suite et gardé après fermeture ; un seul thème chargé à la fois ; thème de secours « facettes » sorti de l'APK ;
  - contrastes WCAG testés sur les cinq thèmes, de jour et en mode sombre ; un texte de Miniature dorée à 1,70:1 corrigé par S1 ;
  - restent à faire par S1, pour coller aux images choisies : le cadrage resserré de Jouet de bois, le flou des bords et la vignette de Miniature dorée, les polices de titre d'Art déco et de Faïence, et les couleurs du thème sur le choix « Vitesse de l'ordinateur », encore mauve.
- **Décisions** : aucune nouvelle. Les retouches ci-dessus réalisent les styles déjà choisis par l'utilisateur (D-41) : elles ne demandent pas de nouvel aperçu.
- **Vérifications** :
  - exécution 56 verte (tests Rust, tests de l'application, émulateur, publication) ; moteur de règles inchangé depuis 0.1.48 ;
  - APK téléchargé : 21 413 052 octets (25 Mo au plus), SHA-256 identique à la pré-version, même certificat que 0.1.48 (il s'installe par-dessus) ;
  - résumé de l'émulateur tout vert, rubrique « Thème » comprise ; tour de l'IA difficile 123 ms au pire ;
  - quinze captures regardées : Voxel de jour, de nuit et en mode sombre, les Réglages, Faïence gardé après relance, et les quatre autres thèmes de jour et de nuit.
- **Non vérifié sur téléphone** : R19 à R21 (installation par-dessus 0.1.48, choix du thème au doigt, lisibilité des cinq thèmes), et toujours R18 (banc 0.4).
- **Problèmes et dette** : sans le flou et la vignette, Miniature dorée ressemble encore beaucoup à Jouet de bois.
- **Prochaine étape** : les retouches de S1 dans un nouvel essai ; les retours de l'utilisateur sur 0.1.56.

---

## 2026-11-29 · Cinq thèmes fabriqués ; le thème se choisira dans les Réglages

- **Auteur** : Claude, session maître
- **Branche et commit** : `s6-2-styles` 0d91d17, 236ea33, 6f07e69, 2c7e5ae, f3d9294 ; `s6-direction-artistique` 1b9fe6a ; aperçus de S1 dans `docs/environnement/apercus/choix-theme/` (`s1-environnement`)
- **Objectif** : suivre la production des thèmes (D-41) et faire choisir à l'utilisateur où se choisit le thème.
- **Réalisé** :
  - S6.2 : Voxel (2,2 Mo de sprites), Art déco (1,6 Mo), Faïence (1,5 Mo), chacun avec 86 pièces de jour et de nuit, un `theme.json` et 55 icônes dans la matière du thème (0,4 Mo par thème) ;
  - S6 : Jouet de bois (2,2 Mo) et Miniature dorée (3,1 Mo, flou figé dans des copies « _flou » des pièces fixes), avec leurs icônes ; nuit du Jouet de bois éclaircie, pièces agrandies, cadrage resserré ;
  - S1 : application prête pour plusieurs thèmes (thème de secours « facettes », un seul thème chargé à la fois), puis trois variantes d'aperçu pour le choix du thème ;
  - planche avant et après des variantes envoyée à l'utilisateur ; il a choisi A (D-42).
- **Décisions** : D-42.
- **Vérifications** : aperçus téléchargés et regardés (six images, 1080 × 2400) ; poids des thèmes relevés dans les rapports ; l'APK devra rester sous 25 Mo avec les cinq thèmes, à vérifier sur l'essai.
- **Non vérifié sur téléphone** : l'allure des thèmes dans le jeu ; la mesure du banc 0.4 (R18).
- **Problèmes et dette** : la fenêtre de question s'est fermée trois fois sur un redémarrage de la session ; les questions sont désormais aussi posées en clair dans le message.
- **Prochaine étape** : l'essai de S1 avec Voxel par défaut et la rubrique « Thème » des Réglages.

---

## 2026-11-29 · Le jeu sera en Voxel, avec quatre thèmes au choix

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : noter le choix de l'utilisateur et lancer la production (D-41).
- **Réalisé** :
  - choix de l'utilisateur sur la page : style du jeu DB-006 Voxel ; thèmes au choix du joueur : DB-007 Art déco, DA-039 Jouet de bois, DB-008 Faïence, DA-034 Miniature dorée ; plateau sans rotation ;
  - missions : S6.2 produit Voxel en entier, puis Art déco et Faïence ; S6 produit Jouet de bois et Miniature dorée, avec les retouches relevées par S6.6 ; S1 prépare l'application à plusieurs thèmes, intègre Voxel, et fait d'abord un aperçu du choix du thème ; S7 prévenue : pas de rotation ;
  - document de travail `docs/STYLES.md` supprimé : le choix est fait ; il reste dans l'historique du dépôt.
- **Décisions** : D-41 (remplace l'allure de D-37).
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : la mesure du banc 0.4 (R18) attend toujours.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : la planche complète de Voxel par S6.2, puis l'essai en Voxel par S1 ; l'aperçu du choix du thème.

---

## 2026-11-29 · Vingt styles créés, huit retenus : le choix est à l'utilisateur

- **Auteur** : Claude, session maître
- **Branche et commit** : `s6-direction-artistique` d0abffc puis 9d1d76d (DA-034 à DA-043) ; `s6-2-styles` de79d6b (DB-001 à DB-010) ; `s6-6-comparaison` 1ea3fd8 (`docs/comparaison-styles/comparaison.md`)
- **Objectif** : réunir les deux séries de styles, les faire comparer par S6.6, présenter la sélection à l'utilisateur (D-39).
- **Réalisé** :
  - S6 et S6.2 ont livré chacune dix styles, sans voir l'autre série ; S6.6 les a notés avec sa grille (étalon : l'essai 0.1.48, 66,6 sur 100) ;
  - huit styles retenus, classés : DB-007 Art déco 87,6 ; DB-003 Taille-douce 86,0 ; DB-002 Ligne claire 85,6 ; DB-008 Faïence 82,4 ; DB-006 Voxel 82,0 ; DB-004 Vitrail 71,0 ; DB-009 Aquarelle 70,2 ; DA-039 Jouet de bois 69,4. Recommandation de S6.6 : DB-007 ; plus sûr DB-002 ; plus rare DB-003 ;
  - écartés : les doublons d'un style mieux noté (DA-041, DA-036, DA-043, DA-035) et les styles sous l'étalon ; DB-010 Feutrine (81,6), jumeau de DB-008, ajouté en neuvième pour élargir le choix, comme S6.6 le proposait ;
  - constats de S6.6 : les clans se distinguent aussi par la coiffe et le socle ; le petit libellé « Nuit 1/2 » est sous 4,5:1 dans plusieurs styles, à corriger à la production ; le flou de DA-034 ne marche qu'à partir d'Android 12, d'où sa note ; les huit styles tiennent en sprites figés selon PE-04 de S7 ;
  - page de choix publiée pour l'utilisateur (page privée, lien dans la conversation) : neuf styles de jour et de nuit, images en grand à la taille de l'écran, planche des pièces, le jeu actuel pour comparer, les vingt styles en planche ; la question de S7 sur la rotation du plateau y est posée aussi.
- **Décisions** : aucune ; le choix revient à l'utilisateur.
- **Vérifications** : planche de sélection de S6.6 regardée (huit styles, jour et nuit) ; page de choix testée dans Chromium à 390 et 760 px, en clair et en sombre : aucune erreur, aucun défilement de côté, images en grand chargées (1080 px), texte copié conforme.
- **Non vérifié sur téléphone** : la lisibilité réelle des styles (hachures de DB-003, nuits) ; elle se verra à la production du style choisi.
- **Problèmes et dette** : la question de la rotation est restée sans réponse deux fois, la fenêtre de question ayant été fermée par un redémarrage de la session ; elle est reposée sur la page.
- **Prochaine étape** : le choix de l'utilisateur, puis la production complète du style choisi et son intégration par S1.

---

## 2026-11-29 · S7 : images rendues à l'avance ou 3D sur le téléphone

- **Auteur** : Claude, session maître
- **Branche et commit** : `s7-performances` 74c3b5d (`docs/performances/comparaison-rendu.md`) ; pré-version `banc-0.4` (APK de mesure `fr.jeu4x.banc`, commit b7d7585)
- **Objectif** : vérifier la première mission de S7 (D-40) et la présenter à l'utilisateur.
- **Réalisé** :
  - réponse de S7 à la question de l'utilisateur : des images seules ne remplissent pas la mémoire vive si l'on ne charge que le moment affiché (15 Mio de sprites, 34 Mio avec les grandes tailles) ; ce qui explose, c'est le poids de l'APK (+108 Mo en WebP sans perte pour la matrice de 12 384 images) et la production (2,6 h de rendu par version des modèles, 12 384 images à vérifier) ;
  - recommandation PE-04 : garder les sprites rendus dans Blender (jour, nuit, 192 px, WebP sans perte) et faire l'aube, le soir et les niveaux de lumière par une teinte posée à l'affichage (écart de 6 à 14 sur 255 avec un vrai rendu, contre 26 à 72 sans teinte) ; la 3D en direct (OpenGL ES sans moteur : +0,25 Mo ; Filament : +5,8 Mo) reste en réserve jusqu'aux mesures du téléphone ; Unreal Engine ne tourne pas en session cloud, Blender reste l'outil ;
  - question de S7 à l'utilisateur : le plateau doit-il tourner ?
- **Décisions** : aucune pour l'instant.
- **Vérifications** :
  - méthode : chaque chiffre dit où il est mesuré (PC, émulateur, calcul, à mesurer) ;
  - calculs refaits par la session maître : 86 éléments × 48 combinaisons × 630 Kio décodés = 2,5 Gio ; un jeu affiché, 86 × 180 Kio = 15 Mio ; poids de la matrice cohérent avec les poids par image mesurés ;
  - APK de mesure téléchargé : SHA-256 identique à la pré-version, signé par la clé d'essai (D-17), 2,0 Mo, sans bibliothèque native ; six mesures passées à l'émulateur (SwiftShader), captures regardées ; la batterie n'est pas mesurable à l'émulateur.
- **Non vérifié sur téléphone** : temps d'image réel et consommation (R18).
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : réponse de l'utilisateur sur la rotation du plateau ; résultats du banc sur son téléphone, transmis à S7.

---

## 2026-11-29 · Session S7 : tests de performance

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : répondre à la proposition de l'utilisateur sur les effets visuels, et créer la session de performance qu'il demande (D-40).
- **Réalisé** :
  - D-40 ; mission de S7 dans `docs/performances/MISSION.md` ; session S7 créée, branche `s7-performances` ;
  - S6, S6.2 et S6.6 prévenues de l'idée de l'utilisateur : effets calculés à l'avance dans Blender ; pour leurs images, un angle, le jour et la nuit suffisent en attendant les chiffres de S7 ;
  - S6.6 a rendu sa grille de comparaison (ab33091) : l'essai 0.1.48 y vaut 66,6 sur 100 ; grille transmise à S6 et S6.2. Défaut relevé sur 0.1.48 : sous deutéranopie, Crocs-Rouges et Murailliers se rapprochent, et seule la couleur distingue les clans ; S6 et S6.2 doivent aussi distinguer les clans par la forme.
- **Décisions** : D-40.
- **Vérifications** : sans objet (organisation).
- **Non vérifié sur téléphone** : rien.
- **Problèmes et dette** : rien de nouveau.
- **Prochaine étape** : S7 mesure et recommande ; S6 et S6.2 créent leurs styles ; S6.6 compare quand les deux séries sont livrées.

---

## 2026-11-29 · Essai 0.1.48 validé sur le téléphone ; nouveaux styles visuels lancés

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`, fusion de `s1-environnement` (eb9b4d1), `s2-game-design` (1979124), `s3-ia` (b867f09) et `s4-donnees` (3ce8075) ; `s5-veille` et `s6-direction-artistique` étaient déjà dans `s1-environnement`
- **Objectif** : noter la séance d'essai de l'utilisateur, faire entrer le travail validé dans `main`, lancer la recherche de nouveaux styles (D-39).
- **Réalisé** :
  - séance guidée faite par l'utilisateur : 16 points bons sur 16 (R2 à R17) ; tout est bon, sauf le visuel, qui manque de style et de beauté artistique ;
  - branches validées fusionnées dans `main`, sans conflit : le code y entre ; le commit de tête porte `[skip ci]`, car le code est celui de l'essai 0.1.48 déjà compilé et vérifié ;
  - D-39 : document commun `docs/STYLES.md` ; mission 4 de S6 ; nouvelles sessions S6.2 (styles en parallèle) et S6.6 (comparaison), avec leurs missions dans leurs dossiers.
- **Décisions** : D-39.
- **Vérifications** : fusions sans conflit ; tests de l'outil de suivi de S4 : 8 tests réussis ; tests Rust déjà rejoués au commit 409ff98 (entrée précédente).
- **Non vérifié sur téléphone** : rien de nouveau.
- **Problèmes et dette** : la page « Progrès de l'IA » attend toujours d'être mise en ligne par l'utilisateur (GitHub Pages) ; le vrai jeu attend sa clé de signature.
- **Contrôle « dépôt public »** : trois signalements, aucun privé. La clé d'essai et son mot de passe « essai-public » sont publics par choix (D-17) : ils ne signent que « Jeu4X essai », jamais le vrai jeu. Les « coordonnées » sont des matrices de simulation du daltonisme. Le cache Python créé par les tests est retiré et ignoré (`.gitignore`).
- **Prochaine étape** : S6 et S6.2 créent ; S6.6 prépare sa grille ; la session maître présentera la dizaine de styles retenus à l'utilisateur.

---

## 2026-11-29 · Version complète livrée : essai 0.1.48

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` 409ff98 (code) et eb9b4d1 (journal de S1) ; pré-version `essai-0.1.48`, exécution 48 de la CI ; `main` : mémoire du projet
- **Objectif** : vérifier que la version complète remplit « solide » (D-38), puis la présenter à l'utilisateur en un seul message.
- **Réalisé** :
  - S1 a rendu la version complète : partie contre l'ordinateur à trois niveaux (difficile, normal, facile), à plusieurs sur un téléphone, spectateur, défi du jour, code de carte, partie guidée, la nuit et ses monstres (règles 6), style 3D low poly de jour, de nuit et en mode sombre, sons, carnet des parties avec export et import, rapport de plantage ;
  - avant le rapport final, la session maître a demandé à S1 quatre compléments, tous faits : une vraie capture de nuit, une partie entière à deux humains dans les tests, un test des contrastes WCAG (deux couleurs de S1 corrigées, aucune couleur validée touchée), la mesure du temps de l'IA difficile à l'émulateur ;
  - page d'essai guidé de 16 points préparée pour le téléphone (page privée de l'utilisateur, lien donné dans la conversation) ; correspondance des numéros dans `docs/PLAN.md` ;
  - plan de travail `docs/VERSION-COMPLETE.md` supprimé : la version est livrée ; il reste dans l'historique du dépôt ;
  - suivi programmé toutes les deux heures supprimé.
- **Décisions** : aucune nouvelle. Choix faits par les sessions sans l'utilisateur, selon D-38, à lui soumettre s'il le souhaite :
  - S2 : seuils de victoire 64, 63 et 65 points à 2, 3 et 4 joueurs ; capitale des Vents-Errants à un vivre de plus ;
  - S3 : niveau facile = une vraie IA distraite une décision sur trois ; niveau normal = l'IA admise juste avant celle en service ;
  - S1 : distances des antres relâchées sur les cartes encombrées ; partie guidée avec capitales à distance 6 au lieu de 7.
- **Vérifications** :
  - exécution 48 de la CI verte de bout en bout : tests Rust, tests de l'application, compilation, essai à l'émulateur Android 14 et publication ;
  - résumé de l'émulateur relu : installation, nouvelle partie, fin du tour, mode sombre, reprise après fermeture, premier tour de nuit, partie jusqu'à l'écran de fin (défaite au tour 25), carnet, rapport de plantage, tout vert ; tour de l'IA difficile 136 ms au pire sur 24 tours ;
  - les neuf captures regardées une à une : accueil, plateau, tour suivant, nuit (voile au tour 7), mode sombre, fin, carnet, rapport de plantage, passage de main ;
  - APK téléchargé : 13 189 097 octets, SHA-256 identique à celui de la pré-version, bibliothèques arm64-v8a et x86_64 ;
  - même certificat de signature que l'essai 0.1.20 (empreinte comparée) : il s'installe par-dessus ;
  - tests Rust rejoués par la session maître au commit 409ff98 : 41 tests de règles, 27 de l'IA, 200 parties automatiques sans erreur (`cargo test --locked --release`, 2 min 50 s) ;
  - critères de « solide » : partie complète contre l'ordinateur et à plusieurs sans plantage (émulateur et tests), 200 parties, parcours principal à l'émulateur, APK de 13 Mo (25 au plus), contrastes testés, fluidité à l'émulateur, mémoire à jour, liste du téléphone prête.
- **Non vérifié sur téléphone** : R2 à R17 de `docs/PLAN.md` (16 points), dont l'APK sur un vrai processeur ARM, jamais exécuté hors émulateur.
- **Problèmes et dette** :
  - la partie guidée surligne peu ; la cause de la fin est déduite de l'état final pour le carnet ;
  - l'équilibre avec la nuit vient des mesures de S2 et S3, pas d'une partie jouée à la main ;
  - correction de l'entrée précédente : la version complète a été lancée le 2026-11-29, et non le 2026-11-28.
- **Prochaine étape** : l'utilisateur essaie l'essai 0.1.48 avec la page guidée ; ses retours décident de la suite. Le code entrera dans `main` quand il aura validé la version.

---

## 2026-11-29 · Version complète en autonomie : les parts sont finies, S1 intègre

- **Auteur** : Claude, session maître
- **Branche et commit** : `main` e49ac01 (lancement, D-38) ; `pages` afe6565 (tirée de `s4-donnees` 3ce8075) ; pré-version `essai-0.1.41` (`s1-environnement`, eab49de)
- **Objectif** : mener la version complète (D-38, `docs/VERSION-COMPLETE.md`) jusqu'à « solide » sans solliciter l'utilisateur, puis la livrer en une fois.
- **Réalisé** :
  - lancement le 2026-11-28 : D-38, plan `docs/VERSION-COMPLETE.md`, missions envoyées aux six sessions, coordination directe entre elles autorisée ;
  - parts finies : S2 équilibre avec la nuit, règles 6 (1979124) ; S3 trois niveaux sans triche, caractère par clan, IA de nuit `utilite-r6-v2` (b867f09) ; S4 carnet des parties et page « Progrès de l'IA » en règles 6 (3ce8075) ; S5 sons (5df6ef8) ; S6 nuit et monstres (7b83bfc) ;
  - S1 intègre le tout (règles 6, IA de nuit) ; la CI publie de nouveau les pré-versions : `essai-0.1.41`, 13,2 Mo, avec ses captures de l'émulateur (accueil, plateau, tour de l'adversaire, nuit, fin de partie, carnet, plantage) ;
  - branche `pages` créée (option A de `outils/tableau-ia/LISEZMOI.md`) : la page « Progrès de l'IA » à la racine, prête pour GitHub Pages ; la mise en ligne se fait par l'utilisateur, dans les réglages du dépôt.
- **Décisions** : aucune nouvelle.
- **Vérifications** : `maj.py tout` sur les résultats de S3 : aucun nouveau tournoi, 11 fichiers, 0 erreur ; page ouverte dans Chromium à 390 px de large : aucune erreur, courbe Elo de 8 tournois (meilleure IA : 2 370) ; contrôle `depot-public` sur toute la branche `pages` : rien à signaler, identités `noreply`.
- **Non vérifié sur téléphone** : rien de nouveau ici (la liste du plan reste valable).
- **Problèmes et dette** : exécutions 42 et 43 de la CI en échec après les dernières fusions, en cours de correction par S1 ; le refus 403 des exécutions 29 et 30 ne s'est pas reproduit, sans cause établie.
- **Prochaine étape** : rapport « solide » de S1, puis vérification par la session maître (lien, captures, émulateur) et livraison.

---

## 2026-11-28 · Essai 0.1.20 : table kraft, panneaux de nuit, cadrage centré

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement`, pré-version `essai-0.1.20`
- **Objectif** : corriger trois écarts relevés par S6 entre l'essai 0.1.19 et les images validées (DA-025, DA-028, D-20).
- **Réalisé** : table kraft de jour et presque noire de nuit ; barre du haut et panneau du bas blancs de jour, sombres de nuit ; départ centré sur les unités du joueur.
- **Décisions** : aucune ; la disposition « Pouce » attend les retours de jeu.
- **Vérifications** : lien vérifié ; l'APK diffère bien de la 0.1.19 (empreinte comparée, même taille par hasard) ; captures de jour et de nuit relues.
- **Non vérifié sur téléphone** : toucher, fluidité, lisibilité des unités.
- **Problèmes et dette** : aucun nouveau.
- **Prochaine étape** : retours de jeu de l'utilisateur.

## 2026-11-28 · Le jeu passe en 3D low poly (essai 0.1.19)

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement`, pré-version `essai-0.1.19` ; modèles sur `s6-direction-artistique` (a0d53a4)
- **Objectif** : remplacer les dessins provisoires par le style 3D low poly retenu (D-36, D-37).
- **Réalisé** : S6 a modélisé dans Blender, par scripts, terrains, villes, constructions, merveilles (trois, une par branche, déclinées par clan), unités des quatre clans, anneau sous les unités et brouillard en nuages, rendus en sprites de jour et de nuit ; S1 les a intégrés (192 px seulement dans l'APK).
- **Décisions** : D-36, D-37.
- **Vérifications** : lien de l'APK vérifié (9,7 Mo) ; captures de l'émulateur de jour et de nuit relues ; test à l'émulateur vert (installation, partie, fin du tour, mode sombre, rapport de plantage).
- **Non vérifié sur téléphone** : le toucher, la lisibilité des unités, qui paraissent petites quand on voit toute la carte, la fluidité ; aucune merveille n'a encore été vue à l'écran dans une partie.
- **Problèmes et dette** : les deux questions de style du papier découpé (couleur de la montagne et de la colline, nouvelles formes) n'ont plus d'objet depuis D-36.
- **Prochaine étape** : retours de jeu de l'utilisateur.

## 2026-11-27 · Première version jouable de bout en bout (essai 0.1.17)

- **Auteur** : Claude, session maître
- **Branche et commit** : `s1-environnement` (c60aa38), pré-version `essai-0.1.17`
- **Objectif** : une version jouable complète pour essayer les mécaniques (D-34).
- **Réalisé** : S1 a codé les règles de la première version (villes, villages, vivres, croissance avec cadeau, exploitations, bâtiments, merveilles, 9 unités, combat sans chance annoncé, brouillard par joueur, arbre en trois branches, 4 clans, ruines, victoire par la capitale ou le seuil, élimination, nulle au tour 80) et l'écran « Nouvelle partie » (2 à 4 joueurs, choix du clan) ; l'ordinateur joue avec l'IA `utilite-r3-v3` de S3. S2 et S3 ont réglé la durée des parties (D-35).
- **Décisions** : D-34, D-35.
- **Vérifications** : lien de l'APK vérifié (7,4 Mo) ; capture de l'émulateur relue : seuil de 58 points à deux joueurs, réglage appliqué ; test à l'émulateur vert (installation, « Commencer », fin de tour, tour de l'ordinateur, plantage provoqué, relance). Les exécutions 14 à 16 étaient rouges (bouton « Commencer » hors de l'écran de l'émulateur), corrigé ; pas d'essais 0.1.12 à 0.1.16.
- **Non vérifié sur téléphone** : une partie entière, les gestes, la lisibilité des panneaux, l'installation par-dessus l'essai précédent (R8).
- **Problèmes et dette** : graphismes provisoires ; ni « annuler un coup » ni « recommencer son tour » ; les captures haute définition du dépôt montrent encore l'ancien seuil de 45 (images de test, pas l'application) ; 10 à 12 % de nulles et Vents-Errants un peu faibles (D-35).
- **Prochaine étape** : l'utilisateur joue et donne ses retours ; ensuite les questions de style en attente (S6) et la nuit (D-32).

## 2026-11-27 · Page de tri : boutons qui bloquaient, corrigé

- **Auteur** : Claude, session maître
- **Branche et commit** : hors dépôt (page de tri privée, version 3)
- **Objectif** : l'utilisateur signale que les boutons de la page de tri ne répondent pas toujours et que la page bloque pendant ses choix.
- **Réalisé** : défaut reproduit sur un banc d'essai (téléphone émulé, processeur ralenti, base simulée qui renvoie parfois un état en retard) : chaque toucher reconstruisait toute la liste deux à trois fois, et un état en retard venu de la base pouvait effacer les derniers choix, puis enregistrer cet effacement (2 à 3 choix perdus sur 6). Correction : un toucher ne redessine que sa carte ; la base ne remplace l'écran que par un état plus récent ; rien n'est écrit avant d'avoir relu les choix déjà enregistrés ; nouvel essai automatique en cas d'échec ; état de l'enregistrement affiché en haut ; brouillon gardé sur l'appareil.
- **Décisions** : aucune.
- **Vérifications** : même banc, avant et après : 6 choix sur 6 affichés et enregistrés, choix d'une visite précédente conservés, 0 ou 1 reconstruction de la liste au lieu de 21 ou 22, réponse au toucher en 80 à 115 ms au lieu de 130 à 330 ms. Non vérifié : la base réelle sur le téléphone de l'utilisateur.
- **Non vérifié sur téléphone** : la page corrigée.
- **Problèmes et dette** : les validations déjà faites (game design avec un seul changement, IA sans changement) ont pu perdre des choix à cause du défaut ; l'utilisateur est prévenu.
- **Prochaine étape** : l'utilisateur reprend le tri.

## 2026-11-27 · Point de contrôle : plateau choisi, version d'essai demandée

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : faire le point sur les six sessions et transmettre les réponses de l'utilisateur.
- **Réalisé** : S1 a livré l'étape B sauf l'APK (moteur Rust et pont JNI, application Kotlin + Compose vide, rapport de plantage repris de la Library, CI verte à l'exécution 3, vérifiée par l'outil GitHub) ; l'APK attend la clé de signature de l'utilisateur. L'utilisateur a choisi le plateau en perspective sans adresse visible (D-16) et une version d'essai installable tout de suite (D-17) ; consignes transmises à S1, information transmise à S6. Sessions 2 à 6 en attente du tri ; aucun choix encore enregistré sur la page de tri.
- **Décisions** : D-16, D-17, D-18 ; section « Commandes » de `CLAUDE.md` remplie d'après S1.
- **Vérifications** : exécutions de la CI lues (1 et 3 vertes, 2 en échec réparée) ; collection `tri` de la page lue, vide.
- **Non vérifié sur téléphone** : tout ; la version d'essai n'est pas encore livrée.
- **Problèmes et dette** : retours de S1 pour la Library (rapport de plantage repris sans retouche ; blocage de `captureToImage()` sous Robolectric 4.14 ; NDK à installer par `sdkmanager` sur la machine GitHub) à reporter dans les fiches.
- **Prochaine étape** : relayer le lien de la version d'essai ; lire les choix du tri.

## 2026-11-27 · Tous les catalogues livrés, page de tri publiée

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : réunir les cinq catalogues de recherche sur une seule page de tri (D-13).
- **Réalisé** : S2 (54 idées, 8 questions), S3 (19 idées, 1 question), S4 (21 idées, 4 questions), S5 (80 idées, 5 questions) et S6 (12 propositions en images, 4 questions) ont livré un `catalogue.json` chacun. Page de tri privée publiée pour l'utilisateur : recommandations pré-cochées, choix enregistrés dans la base de la page, une collection `tri` avec un document par session. S1 a retenu les technologies (D-14) et prépare la première application installable.
- **Décisions** : D-14 (technologies), D-15 (usage limité de GitHub Actions).
- **Vérifications** : les cinq JSON passent le contrôle de fusion (champs, recommandations, identifiants, images présentes) ; page rendue à 390 px de large sans erreur ni défilement de côté ; collection `tri` lue une fois, vide comme attendu. Non vérifié : l'enregistrement d'un choix depuis le téléphone de l'utilisateur.
- **Non vérifié sur téléphone** : rien à installer encore.
- **Problèmes et dette** : les liens vers les fiches s'appuient sur des ancres GitHub que S2 n'a pas vérifiées dans un navigateur ; au pire, le lien ouvre le haut du fichier.
- **Prochaine étape** : lire les choix de l'utilisateur, les reporter dans les décisions et le plan, et donner la suite à chaque session.

## 2026-11-27 · Premiers livrables, choix de la technologie et de la façon de trier

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`
- **Objectif** : relayer les premiers livrables et les décisions de l'utilisateur.
- **Réalisé** : S3 a livré les besoins du moteur pour l'entraînement (vitesse, reproductibilité, actions numérotées), transmis à S1. S1 a livré un comparatif mesuré par essais jetables : 15 200 parties par seconde en Rust, 12 800 en Kotlin, 7 400 en JavaScript, 590 en Python ; quand Python joue coup par coup, Rust est environ 5 fois plus rapide que Kotlin, à égalité quand le moteur joue par lots. S2 (54 idées `GD-`), S3 (19 idées `IA-`) et S4 (21 idées `DO-`) ont livré leurs catalogues.
- **Décisions** : D-12 (technologie : un mélange par points forts, entraînement sur ordinateur idéalement en Rust, IA déjà entraînée sur le téléphone), D-13 (tri sur une page à cocher).
- **Vérifications** : commits des branches relus (présence des fichiers, identité `noreply`). Sources de S2 et S4 consultées en ligne ; celles de S3, d'abord citées de mémoire, revérifiées à ma demande : 24 sources, 19 tiennent, 3 corrigées, 1 non vérifiable, 1 affirmation retirée.
- **Non vérifié sur téléphone** : rien à installer encore.
- **Problèmes et dette** : les vitesses de S1 viennent d'essais jetables non versionnés ; à refaire sur le vrai moteur.
- **Prochaine étape** : S1 revoit le mélange de technologies puis enchaîne sur l'étape B ; page de tri à publier ; livrables de S5 et S6.

## 2026-11-27 · Création du projet et lancement des six sessions

- **Auteur** : Claude, session maître
- **Branche et commit** : `main`, commit de départ
- **Objectif** : poser le dépôt, sa mémoire et l'organisation, puis lancer les six sessions de travail.
- **Réalisé** : dépôt public créé par l'utilisateur ; mémoire posée (`CLAUDE.md`, plan, décisions, organisation, une mission par session) ; six sessions de travail lancées, chacune sur sa branche (`docs/ORGANISATION.md`).
- **Décisions** : D-01 à D-11.
- **Vérifications** : contrôle `depot-public` avant le push. Le commit initial créé par GitHub portait une identité personnelle : historique remplacé par ce commit à identité `noreply`, avec l'accord de l'utilisateur ; il doit activer la protection de son adresse dans les réglages GitHub.
- **Non vérifié sur téléphone** : rien à installer encore.
- **Problèmes et dette** : aucun.
- **Prochaine étape** : comparatif des technologies (S1) à présenter à l'utilisateur ; premiers rapports des sessions 2 à 6.
