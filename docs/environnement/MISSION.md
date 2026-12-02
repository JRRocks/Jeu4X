# Mission de la session 1 : environnement de jeu

> Écrite par la session maître le 2026-11-27. Branche : `s1-environnement`. Dossier : `docs/environnement/` et le code. Préfixe des idées : `EN-`.
> Lire d'abord `CLAUDE.md`, `docs/ORGANISATION.md` et `docs/DECISIONS.md`.

## Ce que l'utilisateur a demandé

« L'objectif primaire, c'est de créer l'environnement : des cases avec des adresses, comme sur un jeu d'échecs, le mouvement de tour à tour et des petits graphiques. » Des concepts de design basiques, juste pour avoir un aperçu : le vrai travail de style revient à la session 6.

## Étape A : comparer les technologies (maintenant)

L'utilisateur a choisi que tu compares avant de coder (D-04). Skill `revue-langages`.

- Domaines : règles du jeu ; affichage et animations ; IA sur le téléphone ; entraînement de l'IA hors du téléphone ; réseau et données (plus tard) ; chaîne de compilation qui produit l'APK depuis un dépôt public ; vérification des écrans sans émulateur ; reprise des briques de la Library (`maj-auto-github`, `rapport-plantage`, `docs/methodes/android-en-session-cloud.md`, `docs/methodes/captures-compose-robolectric.md`).
- Candidats au minimum : Kotlin + Compose avec les règles dans un module Kotlin pur ; Godot 4 ; règles en Rust + interface Kotlin. Ajoute ce qui mérite de l'être (libGDX, Flutter + Flame, web + Capacitor, Unity…) en disant pourquoi tu le gardes ou l'écartes.
- Besoin de la session 3 (IA) à prendre en compte : les règles doivent jouer des milliers de parties sans écran, vite et de façon reproductible, avec la liste des actions permises, la copie d'un état et le replay d'une partie (graine + liste d'actions). La session maître te transmettra ses besoins précis dès qu'elle les aura.
- Un petit essai jetable pour vérifier une affirmation est permis (par exemple un export Godot en CI) ; rien de ces essais n'est poussé.
- Livrable : `docs/environnement/comparatif-technologies.md`, puis un rapport à la session maître avec une question numérotée, des choix et ta recommandation en premier. **Attends le choix de l'utilisateur.**

## Étape B : livrer dès le premier jour (après le choix)

Skills `nouveau-projet` (§ 4 et 5) et `livraison` :

- une application vide qui s'installe sur le téléphone, compilée par la CI à chaque push, tests avant la compilation ;
- une version qui monte seule, un fichier `Jeu4X.<version>.apk`, l'installation par-dessus la précédente (même identifiant d'application et même clé de signature, toujours) ;
- signature : le dépôt est public, aucune clé ne s'y versionne ; propose la solution et dis à la session maître ce que l'utilisateur doit faire, s'il doit faire quelque chose ;
- un rapport de plantage lisible sur le téléphone (`rapport-plantage`) ;
- en même temps, des aperçus du plateau en images (deux ou trois variantes : par exemple vue de dessus ou en perspective, adresses toujours visibles ou au toucher). **Attends le choix** avant de coder l'affichage.

## Étape C : l'environnement (après le choix de l'aperçu)

- Plateau carré de cases, adresses comme aux échecs : colonnes en lettres, rangées en chiffres (A1, B2…).
- Quelques terrains (par exemple plaine, forêt, montagne, eau) qui ralentissent ou bloquent le déplacement.
- Des unités pour deux joueurs, au tour par tour : toucher une unité, voir les cases atteignables, la déplacer, passer le tour ; le tour et le joueur en cours affichés.
- Déplacer la vue et zoomer.
- Les règles dans un module sans affichage, testé, reproductible, avec l'interface d'actions demandée par la session 3.
- Petits graphismes simples et provisoires.
- Livraison : un APK au numéro nouveau, son lien envoyé à la session maître avec ce que l'utilisateur doit vérifier sur son téléphone.

## Hors mission

Clans, arbre d'évolution, combat, villes, IA, serveur, style définitif : d'autres sessions s'en occupent. Si le besoin se présente, demande à la session maître.

## Mission : le style Voxel et les thèmes au choix (2026-11-29, D-41)

L'utilisateur a validé l'essai 0.1.48 (16 points bons sur 16) et choisi un nouveau style : **DB-006 Voxel**. Il garde quatre autres styles comme **thèmes que le joueur pourra choisir** : DB-007 Art déco, DB-008 Faïence, DA-039 Jouet de bois, DA-034 Miniature dorée. Le plateau ne tourne pas : un seul angle.

1. **Tout de suite, sans rien de visible** : prépare l'application à plusieurs thèmes. Un thème, c'est un jeu de sprites jour et nuit (`art/themes/<thème>/`, contrat de `art/README.md`, 192 px en WebP sans perte selon PE-04 de S7) et un `theme.json` (palette, police, formes de l'interface). Garde l'APK sous 25 Mo avec cinq thèmes, et demande l'avis de S7 (`s7-performances`) sur la mémoire et le chargement.
2. **Aperçu d'abord** : le choix du thème est un nouvel élément visible. Fais deux ou trois variantes (par exemple dans les Réglages, sur l'accueil, au lancement d'une partie), en captures de l'application, avant et après, et envoie-les à la session maître. Ne code pas ce choix avant le « oui » de l'utilisateur.
3. **Voxel** : dès que S6.2 livre `art/themes/voxel/`, fais-en l'allure du jeu, à la place des sprites actuels. Version d'essai comme d'habitude : tests, émulateur, captures de jour, de nuit et en mode sombre. Rapport à la session maître avec le lien.
4. Les autres thèmes arriveront de S6 et S6.2 au fil de l'eau : ils entreront dans le choix du thème une fois celui-ci validé.

## Mission : la navigation des menus et les menus en jeu, avec Impeccable (2026-11-29, D-43)

L'utilisateur demande de retravailler :
1. **la navigation entre les menus** : accueil, nouvelle partie, Réglages, carnet, défi du jour, spectateur, comment jouer, fin de partie ;
2. **les menus en jeu** : arbre d'évolution, panneaux de ville, d'unité et de combat, barre du haut ;
3. **partout, des icônes à la place des mots chaque fois que c'est possible** : « +1 de vision » devient « +1 » suivi de l'icône de la vision. L'icône est dessinée dans la matière de chaque thème : pas d'émoji.

**Outil : les skills d'Impeccable** (https://impeccable.style, dépôt `pbakaus/impeccable`, licence Apache-2.0).
- Installe-les pour ta session, pas dans le dépôt : copie `.claude/skills/impeccable` du dépôt d'Impeccable, à un commit fixé que tu notes au journal, dans `~/.claude/skills/`. Si la commande `/impeccable` n'apparaît pas sans redémarrage, lis directement les fichiers du skill et suis-les.
- `/impeccable init` écrit `PRODUCT.md` : mets `## Platform` à `android` (Material 3, Compose). Tu peux créer `PRODUCT.md` et `DESIGN.md` à la racine du dépôt.
- Commandes utiles : `shape` (l'expérience avant le code), `critique` et `audit` (leur version native lit le code Compose), `layout`, `distill`, `clarify`, `typeset`, `harden`, `adapt`, `polish`.

**Étapes :**
1. **Audit.** `critique` et `audit` de tous les écrans et menus actuels. Fais l'inventaire de tous les textes qui peuvent devenir une icône : vision, déplacement, attaque, défense, vie, vivres, production, savoir, etc. Envoie cet inventaire directement à S6.2 (Voxel, Art déco, Faïence) et à S6 (Jouet de bois, Miniature dorée) : elles dessinent les icônes manquantes dans chaque thème.
2. **Aperçus d'abord.**
   - La carte de la navigation, avant et après.
   - Les écrans clés, avant et après, avec deux ou trois variantes là où un choix existe : accueil, nouvelle partie, Réglages, carnet, arbre d'évolution, panneau de ville, panneau d'unité, annonce de combat.
   - Les icônes dans au moins deux thèmes : Voxel et Art déco.
   - Ce sont des captures de l'application (Compose) ; aucun code n'est livré à ce stade. Envoie-les à la session maître et attends le « oui » de l'utilisateur.
3. **Après le « oui »** : code, tests, version d'essai, captures de chaque thème.

**Règles :**
- Tout reste lisible sur un petit écran.
- Une icône seule doit rester compréhensible : son nom s'entend avec TalkBack et s'affiche par un appui long.
- Contrastes WCAG.
- Rien ne change dans les règles du jeu.

## Mission : animations du combat, de la mort et du déplacement (2026-11-30, D-46)

L'utilisateur demande : « Crée des petites animations durant un combat. Ainsi que la mort. Change le visuel pour le déplacement d'un personnage. »

1. **Combat** : de petites animations pendant un combat, par exemple l'élan de l'attaquant, le coup, le chiffre des dégâts, la riposte.
2. **Mort** : une animation quand une unité meurt.
3. **Déplacement** : un nouveau visuel. Montre les deux sens possibles, l'utilisateur choisira : la façon d'afficher les cases où l'unité peut aller, et la façon dont l'unité s'y rend (pas, saut, glissé, trace du chemin).

**Aperçus d'abord** : de courtes animations (GIF ou WebP animé), faites à partir de l'application (horloge de Compose avancée image par image, ou enregistrement à l'émulateur). Prévois deux ou trois variantes pour chacun des trois points, en Voxel et dans un autre thème. Envoie-les à la session maître et attends le « oui » de l'utilisateur avant de coder.

**Règles :**
- Des animations courtes, pour que les tours restent vifs. La vitesse de l'ordinateur (Réglages) les raccourcit pendant son tour.
- Le réglage « Animations du plateau » et l'option d'Android qui retire les animations sont respectés.
- Elles suivent le thème : matière et couleurs du thème, par exemple des cubes qui s'éparpillent en Voxel ou des éclats de bois en Jouet de bois.
- Elles sont dessinées par le code autant que possible : l'APK pèse 24,6 Mo pour 25 au plus. Si un thème a besoin de petites images (étincelles, éclats), demande-les directement à S6.2 (Voxel, Art déco, Faïence) ou à S6 (Jouet de bois, Miniature dorée), en restant sous les 25 Mo.
- Les sons existants (déplacement, attaque) sont calés sur les animations.
- Impeccable : sa commande `animate` peut guider le rythme et les transitions.
- Rien ne change dans les règles du jeu ni dans le moteur.

## Mission : la mise à jour depuis le jeu (2026-11-30, D-47)

L'utilisateur : « Crée un lien de mise à jour depuis le menu du jeu. Ainsi toute évolution, je pourrais mettre à jour directement depuis le jeu. »

**Brique de la Library : `maj-auto-github`**, éprouvée dans Popote Compagnie. Lis sa fiche en entier (`moteurs/maj-auto-github/README.md` du dépôt Library, ou `~/.claude/library/`), surtout les points de vigilance : l'annulation avalée a son correctif dans `src/`. Reprends-la selon sa section « Intégration », avec les variantes « dépôt de code public » et « à chaque ouverture ».

**Adaptations pour l'essai :**
- l'essai est publié en pré-version (`essai-0.1.N`), que `/releases/latest` ignore. L'essai lit donc la liste des versions et prend la plus récente dont la balise commence par `essai-`. Le vrai jeu (`fr.jeu4x.app`), quand il sera publié, suivra `/releases/latest`, comme dans la fiche ;
- l'APK garde son nom `Jeu4X-essai.<version>.apk` (D-17). Le `versionCode` se lit dans le dernier nombre de la version (0.1.N donne N). Note cet écart à la fiche dans ton journal ;
- l'APK téléchargé est vérifié par son empreinte SHA-256 (champ `digest` de l'API) avant d'aller à l'installateur ;
- permissions `INTERNET` et `REQUEST_INSTALL_PACKAGES`. Android demandera une fois d'autoriser l'installation depuis « Jeu4X essai » : explique-le en une ligne au bon moment.

**Aperçus d'abord**, car c'est visible :
- où l'on trouve la mise à jour : accueil, Réglages, menu en jeu ;
- à quoi ressemble la proposition : ligne d'état, fenêtre, barre de téléchargement ;
- deux ou trois variantes, avec les icônes du thème, en Voxel et dans un autre thème. Envoie-les à la session maître et attends le « oui ».

**Ordre avec les animations (D-46)** : fais les aperçus des deux missions, puis code d'abord celle qui reçoit le « oui » en premier.

**Essai** : à l'émulateur, d'une version N vers une version N+1, par exemple avec un faux serveur local qui imite l'API de GitHub. Le vrai passage se fera sur le téléphone.

## Mission : logos de spécialité et fiche des spécialités (2026-11-30, D-48)

L'utilisateur, sur le panneau de la capitale : « Ajoute un logo pour le type d'unité selon leur spécialité. Ajoute également la possibilité de voir la fiche technique des spécialités d'une unité. Si une unité de base se déplace d'1 case, le marquer quand une unité se déplace de 2 cases. Ne rien marquer quand c'est classique, uniquement quand c'est spécifique. »

- S2 définit l'unité classique, une spécialité par type et ce qui est spécifique (`docs/game-design/specialites.md`, `specialites.json`). S6.2 et S6 dessinent les logos dans chaque thème.
- La fiche se calcule à partir des données du moteur comparées à l'unité classique, pour rester juste quand les règles changent. Elle est faite d'icônes et de nombres, sans phrase (D-43).
- **Aperçus d'abord** : où se voit le logo (cartes de recrutement de la ville, panneau d'unité, plateau) et comment s'ouvre la fiche (toucher la carte, bouton d'information, appui long). Deux ou trois variantes, en Voxel et dans un autre thème. Envoie-les à la session maître avec ceux des animations et de la mise à jour, et attends le « oui ».
- **Défaut vu par l'utilisateur sur sa capture** : « Porte-pavois » se coupe en « Porte-pav / ois » sur la carte de recrutement. Un nom ne se coupe jamais au milieu d'un mot : retour à la ligne au tiret, ou texte un peu plus petit. Vérifie tous les noms d'unité dans les cinq thèmes.

## Mission : montrer les unités qui peuvent encore agir (2026-11-30, D-52)

Sur sa capture du téléphone (thème Art déco), l'utilisateur montre la fenêtre « Une unité peut encore agir. Finir le tour quand même ? », avec « Retour » et « Finir le tour ». Il demande : « Ici, propose de montrer qui peut être bougé. »

**Aperçus d'abord**, deux ou trois variantes, par exemple :
- un bouton « Montrer » qui ferme la fenêtre, amène la vue sur l'unité et la sélectionne ; avec plusieurs unités, « Suivante » passe à la prochaine ;
- la fenêtre montre les portraits des unités qui peuvent encore agir, et toucher un portrait y mène ;
- à l'ouverture de la fenêtre, les unités qui peuvent encore agir se signalent sur le plateau.

Pour chaque variante : avant et après, en Art déco (le thème de sa capture) et en Voxel, avec les icônes du thème. Envoie-les à la session maître et attends le « oui ».

Règles : même règle de fermeture que les autres fenêtres ; boutons de 48 dp au moins, jamais coupés ; rien ne change dans les règles du jeu.

## Mission : cible d'attaque en case rouge, animations par type d'unité rendues dans Blender (2026-12-01, D-56)

L'utilisateur, sur une capture où il a entouré les anneaux rouges des cibles :
- « Change le visuel de sélection d'attaque : la case de l'emplacement devient rouge, plutôt qu'un simple cercle visuellement pauvre. »
- « Pour les animations d'attaque, je n'ai vu aucune variation entre A, B et C. »
- « Il n'y a aucune différence entre l'attaque de mêlée et celle d'un archer. Fais une animation plus typique des unités. »
- « Utilise un vrai moteur de rendu, tel que Blender, pour les animations, la 3D, les ombrages, etc. »

Ta part :
1. **Cible d'attaque** : la case de chaque cible devient rouge à la place de l'anneau. Aperçus d'abord, deux ou trois variantes (teinte, bord, pulsation), en Voxel et dans un autre thème ; puis le « oui ».
2. **Combat A, B et C sans différence visible** : reproduis-le sur l'essai, comme un utilisateur, depuis la rubrique « Essais d'animation ». Le réglage est-il bien appliqué ? Les variantes sont-elles trop proches ? Corrige le défaut et dis-le dans ton rapport.
3. **Animations rendues dans Blender** : S6.2 et S6 vont produire, pour chaque type d'unité, des animations rendues image par image (attaque typique du type, coup reçu, mort, déplacement). Prépare dès maintenant, sans rien de visible, leur lecture dans le jeu : planches d'images par thème, type, action et image, couleur du clan posée à l'affichage si S7 le conseille, chargement et libération du thème choisi seulement, et le réglage d'animations respecté. Le format sera fixé par S6.2 avec S7.
