# Plan

> Statuts : ⬜ à faire · 🔄 en cours · ✅ terminé (critère vérifié, vérification écrite au journal) ·
> 📱 fait, à vérifier sur le téléphone · ⛔ bloqué (avec la raison).
> Aucune idée « pour plus tard » ici : elles vont dans `docs/idees-futur.md`.

## But

Poser les fondations d'un jeu de stratégie 4X original pour Android : un plateau de cases repérées comme aux échecs, des déplacements au tour par tour et de petits graphismes. En parallèle, réunir la matière de game design, d'IA, de données, de veille et de direction artistique que l'utilisateur triera.

## Tâches

| N° | Tâche | Critère que l'utilisateur peut observer | Qui | Statut |
|---|---|---|---|---|
| P1.1 | Comparer les technologies, domaine par domaine | Un comparatif court avec une recommandation, présenté par la session maître ; le choix noté dans les décisions | S1 | ✅ D-14 |
| P1.2 | Application vide qui s'installe, avec sa chaîne de livraison | Un `Jeu4X.<version>.apk` qui s'installe et s'ouvre sur le téléphone | S1 | 🔄 essai 0.1.48 installé par-dessus sur le téléphone (R3) ; vrai APK : clé à créer |
| P1.5 | Test automatique sur émulateur Android dans la CI, à chaque version (D-19) | Une capture de l'émulateur jointe à chaque pré-version d'essai, troisième ligne « contrôle réussi » | S1 | ✅ essai 0.1.6, exécution 6 |
| P1.3 | Aperçus du plateau, avec variantes | Des images du plateau (cases adressées A1, B2…) ; une variante choisie | S1 | ✅ variante C, adresses internes (D-16) |
| P1.4 | Plateau, déplacements au tour par tour, petits graphismes | Sur le téléphone : toucher une unité, voir où elle peut aller, la déplacer, passer le tour | S1 | ✅ essai 0.1.48, gestes et vue validés sur le téléphone (R5 à R7) |
| P2.1 | Catalogue de game design : arbre d'évolution, clans, styles de jeu | Un catalogue `GD-` à trier | S2 | ✅ 54 idées |
| P3.1 | Étude de l'IA évolutive et de ses besoins envers le moteur | Une étude et un catalogue `IA-` à trier | S3 | ✅ 19 idées |
| P4.1 | Étude du regroupement des données | Un comparatif, une recommandation et un catalogue `DO-` | S4 | ✅ 21 idées |
| P5.1 | Veille : idées venues du monde du jeu vidéo | Un catalogue `VE-` à trier | S5 | ✅ 80 idées |
| P6.1 | Direction artistique : styles graphiques, palettes, interface | Des aperçus en images, plusieurs variantes de chaque | S6 | ✅ 12 propositions |
| P2.2 | Règles précises de la première version, d'après le tri (D-23, D-28) | Un résumé d'une page, validé par l'utilisateur | S2 | ✅ validé (D-30) |
| P6.2 | Deuxième série d'images : papier découpé en perspective, palette Jour franc et Nuit, interface Pouce (D-27) | Des images avec variantes ; un choix de l'utilisateur | S6 | ✅ choix faits (D-31 à D-33) |
| P3.2 | Terrain d'essai des IA et première IA simple, sans rien d'affiché (D-24) | Un tournoi d'IA lancé par une commande, son résultat écrit | S3 | ✅ terrain d'essai et IA à utilité (s3-ia, 4762d74) |
| P6.3 | Guide de style pour S1 : couleurs, formes et dimensions du papier découpé retenu, de jour et de nuit | S1 peut dessiner le style sans deviner ; l'utilisateur voit le jeu dans le style choisi | S6 | ✅ livré (e796775), remplacé par la 3D (D-36) |
| P6.4 | Modèles 3D low poly dans Blender, rendus en sprites pour le plateau (D-36) | Des scènes de jeu en images, avec variantes ; un choix de l'utilisateur avant toute intégration | S6 | ✅ choix faits (D-37) |
| P1.6 | Version jouable complète (D-34) : toutes les règles de la première version, adversaire tenu par l'ordinateur, graphismes provisoires | Sur l'essai : une partie entière, de la nouvelle partie à la victoire, contre l'ordinateur | S1 et S3 | ✅ essai 0.1.48 : partie entière jouée sur le téléphone (R8) |
| P1.7 | Intégrer le style 3D (sprites de S6, D-37), de jour et de nuit | Sur l'essai : plateau, unités et villes en 3D low poly ; captures de l'émulateur de jour et de nuit | S1 | ✅ essai 0.1.48, validé sur le téléphone ; le style est à refaire (P6.5, D-39) |
| P9.1 | Version complète en autonomie (D-38) | Une version d'essai complète et solide, livrée en une fois | toutes | ✅ essai 0.1.48, validé sur le téléphone le 2026-11-29 (R2 à R17 bons) |
| P6.5 | Nouveaux styles visuels (D-39) : S6 et S6.2 en créent chacune 8 à 10, S6.6 en retient une dizaine | L'utilisateur choisit son style parmi une dizaine, sur une page à toucher | S6, S6.2, S6.6 | ✅ choisi le 2026-11-29 : DB-006 Voxel, et quatre thèmes au choix (D-41) |
| P7.1 | Images rendues à l'avance ou 3D calculée sur le téléphone : poids, mémoire, fluidité, batterie (D-40) | Un tableau de chiffres et une recommandation, présentés par la session maître ; si besoin, un petit APK de mesure à lancer sur le téléphone | S7 | 📱 comparaison livrée (`s7-performances`, 74c3b5d), recommandation PE-04 ; temps d'image et batterie à mesurer sur le téléphone (R18) |
| P6.6 | Produire le style Voxel en entier, puis les thèmes Art déco et Faïence (D-41) | Une planche de toutes les pièces, de jour et de nuit, pour chaque thème | S6.2 | ✅ Voxel 0d91d17, Art déco 236ea33, Faïence 6f07e69, icônes 2c7e5ae et f3d9294 (`s6-2-styles`) |
| P6.7 | Produire les thèmes Jouet de bois et Miniature dorée (D-41) | Une planche de toutes les pièces, de jour et de nuit, pour chaque thème | S6 | ✅ Jouet de bois et Miniature dorée, 1b9fe6a (`s6-direction-artistique`) |
| P1.8 | Le jeu en Voxel, et une application prête pour plusieurs thèmes (D-41) | Sur l'essai : plateau, unités, villes et interface en Voxel, de jour, de nuit et en mode sombre | S1 | 📱 essai 0.1.57 (22,8 Mo) : Voxel par défaut et finitions des cinq thèmes, vert à l'émulateur ; à voir sur le téléphone (R19, R21, R22) |
| P1.9 | Choisir son thème dans le jeu (D-41) | Des aperçus avec variantes, le « oui » de l'utilisateur, puis le choix du thème sur l'essai | S1 | 📱 essai 0.1.57 : rubrique « Thème » des Réglages, choix gardé après relance (émulateur) ; à toucher sur le téléphone (R20) |
| P1.10 | Navigation des menus et menus en jeu, avec Impeccable ; des icônes à la place des mots (D-43) | Des aperçus avant et après, avec variantes ; le « oui » de l'utilisateur ; puis un essai | S1 | 📱 essai 0.1.64 (24,6 Mo) : navigation A, arbre à onglets, icônes partout, vert à l'émulateur ; à essayer sur le téléphone (R23 à R25) |
| P1.11 | Animations du combat et de la mort ; nouveau visuel du déplacement (D-46) | Des aperçus animés avec variantes ; le « oui » de l'utilisateur ; puis un essai | S1 | 📱 essai 0.1.74 : variantes à essayer dans « Essais d'animation » (combat, mort, cases), trajet C avec le coût des cases ; choix de l'utilisateur attendu (R26) |
| P1.12 | Mise à jour depuis le jeu, brique `maj-auto-github` (D-47) | Des aperçus avec variantes ; le « oui » ; puis, sur le téléphone, une mise à jour faite depuis le jeu, données gardées | S1 | 📱 essai 0.1.74 : fenêtre de mise à jour, passage 74 → 75 réussi à l'émulateur ; vraie mise à jour depuis GitHub à faire sur le téléphone (R27) |
| P2.3 | Spécialités des unités : unité classique, une spécialité par type, ce qui est spécifique (D-48) | `specialites.md` et `specialites.json` | S2 | ✅ livré (`s2-game-design` 64cd630) : unité classique, neuf spécialités en cinq familles, écarts seuls |
| P6.9 | Logos de spécialité dans chaque thème (D-48) | Une planche des logos par thème | S6, S6.2 | ✅ logos et icônes d'écart dans les cinq thèmes (S6 f44713f, S6.2 917a4a6) |
| P1.13 | Logos de spécialité et fiche des spécialités dans le jeu ; « Porte-pavois » coupé au milieu du mot (D-48) | Des aperçus avec variantes, le « oui », puis un essai | S1 | 📱 essai 0.1.74 : logo dans le coin, fiche par appui long, valeurs du moteur ; « Porte- / pavois » ; à voir sur le téléphone (R28) |
| P1.14 | Fin du tour : montrer les unités qui peuvent encore agir (D-52) | Des aperçus avec variantes, le « oui », puis un essai | S1 | 📱 essai 0.1.78 : portraits dans la fenêtre, anneau et « ! » sur le plateau ; libellés de boutons contrôlés ; à toucher sur le téléphone (R29) |
| P1.15 | Unités trop chères en grisé dans la ville, fiche par appui long ; nouveautés écrites pour chaque version (D-55) | Sur l'essai : les unités trop chères visibles en grisé ; « Ce qui change » juste à chaque version | S1 | 📱 essai 0.1.80 : cartes trop chères grisées, vues à l'émulateur de l'utilisateur ; nouveautés par version |
| P1.17 | Toucher fiable : panneau et barre qui absorbent le toucher, case visée avant la silhouette, monstres et villes touchables, deuxième toucher pour attaquer (rapport « Jeu4X local », 0.1.80) | Sur l'essai : chaque toucher agit sur ce qu'on voit sous le doigt | S1 | 📱 essai 0.1.81 et 0.1.82 : toucher corrigé (T1 à T5), vert à l'émulateur ; à vérifier sur le téléphone et par « Jeu4X local » |
| P1.16 | Cible d'attaque en case rouge ; défaut des variantes de combat ; lecture des animations rendues (D-56) | Aperçus de la case rouge, le « oui », puis un essai | S1 | 🔄 case rouge A choisie (D-57) ; combats A, B, C abandonnés ; lecture des animations rendues en préparation |
| P6.10 | Animations des unités rendues dans Blender, typiques de chaque type (D-56) | Aperçu en Voxel (Lancier, Archer, Catapulte, Cavalier), le « oui », puis les neuf types dans les cinq thèmes | S6.2, S6 | 🔄 aperçu validé (D-57), attaques à raccourcir ; neuf types en Voxel puis Art déco et Faïence (S6.2), Jouet de bois et Miniature dorée (S6) |
| P7.3 | Poids et format des animations rendues (D-56) | Un format chiffré, sous le plafond de l'APK | S7 | ✅ format arrêté avec S6.2 (`s7-performances` 1b0fd65) : attaque seule rendue, 12 images au plus, environ 1,3 Mo par thème |
| P7.2 | Alléger l'APK sans rien changer à l'écran | Des gains mesurés, sans un pixel changé | S7 | ✅ 5,9 Mo de gain sans pixel changé (`s7-performances` 95d112e) : R8, icônes en double, recompression, doublon, effets en WebP ; appliqué par S1 |
| P6.8 | Les icônes des menus dans chacun des cinq thèmes (D-43) | Une planche des nouvelles icônes par thème, sur fond clair et sombre | S6, S6.2 | ✅ icônes validées (D-45) : 119 par thème ; flèche du combat en Voxel à renforcer |
| P0.1 | Tri des idées avec l'utilisateur, sur une page à cocher (D-13) | Le retenu entre dans les décisions et le plan, le reste dans `docs/idees-futur.md` | maître | ✅ D-22, détail dans `docs/TRI.md` |

## À vérifier sur le téléphone

| N° | Depuis la version | Ce qu'il fait | Ce qu'il doit voir | État |
|---|---|---|---|---|
| R1 | essai 0.1.4 | Installe « Jeu4X essai » depuis le lien de la pré-version `essai-0.1.4`, puis l'ouvre | Trois lignes : « Jeu4X », « Version 0.1.4 », « Moteur de règles 1 : contrôle réussi » ; en cas d'arrêt, l'écran « Jeu4X s'est arrêté » avec Copier et Partager | remplacé par le test à l'émulateur (D-19, P1.5) |
| R2 | essai 0.1.6 | Ouvre « Jeu4X essai » sur son téléphone (vrai processeur ARM) | « Moteur de règles 1 : contrôle réussi » | remplacé par R12 : l'essai 0.1.48 s'ouvre sur l'accueil du jeu |
| R3 | essai suivant | Installe un nouvel essai par-dessus le précédent | Installation sans désinstaller | bon (2026-11-29, essai 0.1.48) |
| R4 | essai 0.1.6 | Sur l'écran « Jeu4X s'est arrêté », touche Copier puis Partager | Le rapport se copie et se partage | bon (2026-11-29, essai 0.1.48) |
| R5 | essai 0.1.10 | Passe le tour plusieurs fois | La vue glisse en douceur vers les unités du joueur suivant | bon (2026-11-29, essai 0.1.48) |
| R6 | essai 0.1.10 | Fait glisser la vue, pince pour zoomer et dézoomer, touche une unité puis une case jaune | Les gestes répondent, la case touchée est la bonne | bon (2026-11-29, essai 0.1.48) |
| R7 | essai 0.1.10 | Joue quelques tours | Les cases et les unités se lisent bien au zoom de départ | bon (2026-11-29, essai 0.1.48) |
| R8 | essai 0.1.17 | Joue une partie entière contre l'ordinateur, de « Nouvelle partie » à l'écran de fin | La partie se joue sans blocage ; les panneaux (ville, évolution, combat) se lisent sur le téléphone | bon (2026-11-29, essai 0.1.48) |
| R9 | essai 0.1.48 | Lance une partie à 4 joueurs au niveau difficile et joue quelques tours | Chaque tour de l'ordinateur passe sans attente gênante | bon (2026-11-29) |
| R10 | essai 0.1.48 | Joue jusqu'à la nuit, vers le tour 7 | Le voile de nuit, les monstres et leurs antres se voient bien ; on comprend ce qui arrive | bon (2026-11-29) |
| R11 | essai 0.1.48 | Écoute les sons et la musique, coupe le son dans les Réglages, passe à une autre appli puis reviens | Des sons agréables ; la coupure marche ; la musique se tait quand le jeu est caché | bon (2026-11-29) |
| R12 | essai 0.1.48 | Regarde l'icône « Jeu4X essai », puis ouvre le jeu | Une icône nette, un lancement propre, puis l'accueil du jeu | bon (2026-11-29) |
| R13 | essai 0.1.48 | Redémarre le téléphone en pleine partie, puis rouvre le jeu | « Continuer la partie » reprend au même tour | bon (2026-11-29) |
| R14 | essai 0.1.48 | Dans le carnet, exporte le carnet, puis importe le fichier | Le fichier s'enregistre puis se relit ; les parties sont toujours là | bon (2026-11-29) |
| R15 | essai 0.1.48 | Lance une partie à 2 joueurs sur le même téléphone | Entre deux joueurs, l'écran « À moi de jouer » cache le plateau | bon (2026-11-29) |
| R16 | essai 0.1.48 | Joue une longue partie | La batterie baisse normalement ; le téléphone ne chauffe pas | bon (2026-11-29) |
| R17 | essai 0.1.48 | Passe le téléphone en mode sombre pendant une partie | Le jeu passe en sombre ; les textes du haut et du bas restent lisibles | bon (2026-11-29) |
| R18 | banc 0.4 | Installe « Jeu4X banc », débranche le chargeur, ouvre-le et touche « Lancer », pose le téléphone 3 minutes, écran allumé, puis touche « Copier les résultats » et colle le texte dans la conversation | Les six mesures se déroulent, puis les résultats s'affichent et se copient | à essayer |
| R19 | essai 0.1.57 | Installe l'essai 0.1.57 par-dessus le précédent (0.1.48 ou 0.1.56), puis ouvre-le | Il s'installe sans désinstaller ; la partie en cours est gardée ; le jeu s'affiche en Voxel | à essayer |
| R20 | essai 0.1.57 | Dans les Réglages, rubrique « Thème », touche chacune des cinq vignettes, puis ferme et rouvre le jeu | L'allure change tout de suite, sans à-coup ; le thème choisi est gardé | à essayer |
| R21 | essai 0.1.57 | Joue quelques tours dans chaque thème, au soleil puis dans le noir | Les cases, les unités et les textes restent lisibles dans les cinq thèmes, y compris les petits chiffres de la barre du haut en Art déco | à essayer |
| R22 | essai 0.1.57 | En Miniature dorée, fais glisser la vue et zoome pendant quelques tours | Le plateau glisse sans saccade ; les bords flous suivent | à essayer |
| R23 | essai 0.1.64 | En partie, ouvre et ferme le menu, l'arbre d'évolution et un combat : par le bouton Retour, par un toucher sur le voile, par la croix | Chaque tiroir s'ouvre depuis le bas et se ferme de la même façon ; les onglets Fer, Terre et Souffle répondent au doigt | à essayer |
| R24 | essai 0.1.64 | Fais un appui long sur une icône, par exemple dans la barre du haut ; essaie aussi TalkBack si tu veux | Le nom de l'icône s'affiche ; TalkBack le lit | à essayer |
| R25 | essai 0.1.64 | Joue un tour sur ton téléphone (Android 15 ou plus récent) | La barre du haut et « Fin du tour » ne passent pas sous les barres du téléphone ; les icônes se lisent | à essayer |
| R26 | essai 0.1.74 | Dans Réglages, rubrique « Essais d'animation », essaie les trois combats, les trois morts et les trois façons de marquer les cases, et regarde un déplacement en forêt ou en colline | Tu choisis ce que tu préfères ; l'unité montre deux traces de pas sur une case qui coûte deux pas | à essayer |
| R27 | essai 0.1.74 | Ouvre le jeu : il propose la dernière version (0.1.78 ou suivante) ; touche « Mettre à jour », autorise l'installation la première fois | Le jeu se met à jour seul, par-dessus, avec ta partie et tes réglages | à essayer |
| R28 | essai 0.1.74 | Appui long sur une unité à recruter dans la ville, ou sur le portrait d'une unité | La fiche s'ouvre et ne montre que ce qui sort de l'ordinaire ; les logos se lisent | à essayer |
| R29 | essai 0.1.78 | Touche « Fin du tour » quand des unités peuvent encore agir, puis touche un de leurs portraits | La fenêtre, en bas, montre les portraits ; les unités portent un anneau et un « ! » ; la vue glisse jusqu'à l'unité touchée, déjà choisie | à essayer |

Séance guidée de l'essai 0.1.48 : une page privée de l'utilisateur (lien dans la conversation) range ces points dans l'ordre d'un seul parcours, numérotés de 1 à 16. Correspondance : 1 R3 · 2 R12 · 3 R7 · 4 et 5 R6 · 6 R5 · 7 R11 · 8 R17 · 9 R13 · 10 R10 · 11 R8 · 12 R16 · 13 R14 · 14 R9 · 15 R15 · 16 R4. Les réponses copiées depuis la page portent aussi le numéro R.
