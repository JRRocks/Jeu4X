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
| P1.2 | Application vide qui s'installe, avec sa chaîne de livraison | Un `Jeu4X.<version>.apk` qui s'installe et s'ouvre sur le téléphone | S1 | 🔄 essai vérifié à l'émulateur (0.1.6) ; vrai APK : clé à créer |
| P1.5 | Test automatique sur émulateur Android dans la CI, à chaque version (D-19) | Une capture de l'émulateur jointe à chaque pré-version d'essai, troisième ligne « contrôle réussi » | S1 | ✅ essai 0.1.6, exécution 6 |
| P1.3 | Aperçus du plateau, avec variantes | Des images du plateau (cases adressées A1, B2…) ; une variante choisie | S1 | ✅ variante C, adresses internes (D-16) |
| P1.4 | Plateau, déplacements au tour par tour, petits graphismes | Sur le téléphone : toucher une unité, voir où elle peut aller, la déplacer, passer le tour | S1 | 📱 essai 0.1.10 : jouable, cadrage au lancement (D-20) et vue qui suit le tour (D-21), vérifié à l'émulateur ; gestes à voir sur le téléphone |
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
| P1.6 | Version jouable complète (D-34) : toutes les règles de la première version, adversaire tenu par l'ordinateur, graphismes provisoires | Sur l'essai : une partie entière, de la nouvelle partie à la victoire, contre l'ordinateur | S1 et S3 | 📱 essai 0.1.48 : partie entière jusqu'à l'écran de fin à l'émulateur ; à jouer sur le téléphone (R8) |
| P1.7 | Intégrer le style 3D (sprites de S6, D-37), de jour et de nuit | Sur l'essai : plateau, unités et villes en 3D low poly ; captures de l'émulateur de jour et de nuit | S1 | 📱 essai 0.1.48, captures de l'émulateur de jour, de nuit et en mode sombre ; lisibilité à voir sur le téléphone (R7, R10, R17) |
| P9.1 | Version complète en autonomie (D-38) | Une version d'essai complète et solide, livrée en une fois | toutes | 📱 essai 0.1.48 (13,2 Mo), « solide » vérifié par la session maître ; essai guidé sur le téléphone (R2 à R17) |
| P0.1 | Tri des idées avec l'utilisateur, sur une page à cocher (D-13) | Le retenu entre dans les décisions et le plan, le reste dans `docs/idees-futur.md` | maître | ✅ D-22, détail dans `docs/TRI.md` |

## À vérifier sur le téléphone

| N° | Depuis la version | Ce qu'il fait | Ce qu'il doit voir | État |
|---|---|---|---|---|
| R1 | essai 0.1.4 | Installe « Jeu4X essai » depuis le lien de la pré-version `essai-0.1.4`, puis l'ouvre | Trois lignes : « Jeu4X », « Version 0.1.4 », « Moteur de règles 1 : contrôle réussi » ; en cas d'arrêt, l'écran « Jeu4X s'est arrêté » avec Copier et Partager | remplacé par le test à l'émulateur (D-19, P1.5) |
| R2 | essai 0.1.6 | Ouvre « Jeu4X essai » sur son téléphone (vrai processeur ARM) | « Moteur de règles 1 : contrôle réussi » | remplacé par R12 : l'essai 0.1.48 s'ouvre sur l'accueil du jeu |
| R3 | essai suivant | Installe un nouvel essai par-dessus le précédent | Installation sans désinstaller | à essayer, séance guidée 0.1.48 |
| R4 | essai 0.1.6 | Sur l'écran « Jeu4X s'est arrêté », touche Copier puis Partager | Le rapport se copie et se partage | à essayer, séance guidée 0.1.48 |
| R5 | essai 0.1.10 | Passe le tour plusieurs fois | La vue glisse en douceur vers les unités du joueur suivant | à essayer, séance guidée 0.1.48 |
| R6 | essai 0.1.10 | Fait glisser la vue, pince pour zoomer et dézoomer, touche une unité puis une case jaune | Les gestes répondent, la case touchée est la bonne | à essayer, séance guidée 0.1.48 |
| R7 | essai 0.1.10 | Joue quelques tours | Les cases et les unités se lisent bien au zoom de départ | à essayer, séance guidée 0.1.48 |
| R8 | essai 0.1.17 | Joue une partie entière contre l'ordinateur, de « Nouvelle partie » à l'écran de fin | La partie se joue sans blocage ; les panneaux (ville, évolution, combat) se lisent sur le téléphone | à essayer, séance guidée 0.1.48 |
| R9 | essai 0.1.48 | Lance une partie à 4 joueurs au niveau difficile et joue quelques tours | Chaque tour de l'ordinateur passe sans attente gênante | à essayer |
| R10 | essai 0.1.48 | Joue jusqu'à la nuit, vers le tour 7 | Le voile de nuit, les monstres et leurs antres se voient bien ; on comprend ce qui arrive | à essayer |
| R11 | essai 0.1.48 | Écoute les sons et la musique, coupe le son dans les Réglages, passe à une autre appli puis reviens | Des sons agréables ; la coupure marche ; la musique se tait quand le jeu est caché | à essayer |
| R12 | essai 0.1.48 | Regarde l'icône « Jeu4X essai », puis ouvre le jeu | Une icône nette, un lancement propre, puis l'accueil du jeu | à essayer |
| R13 | essai 0.1.48 | Redémarre le téléphone en pleine partie, puis rouvre le jeu | « Continuer la partie » reprend au même tour | à essayer |
| R14 | essai 0.1.48 | Dans le carnet, exporte le carnet, puis importe le fichier | Le fichier s'enregistre puis se relit ; les parties sont toujours là | à essayer |
| R15 | essai 0.1.48 | Lance une partie à 2 joueurs sur le même téléphone | Entre deux joueurs, l'écran « À moi de jouer » cache le plateau | à essayer |
| R16 | essai 0.1.48 | Joue une longue partie | La batterie baisse normalement ; le téléphone ne chauffe pas | à essayer |
| R17 | essai 0.1.48 | Passe le téléphone en mode sombre pendant une partie | Le jeu passe en sombre ; les textes du haut et du bas restent lisibles | à essayer |

Séance guidée de l'essai 0.1.48 : une page privée de l'utilisateur (lien dans la conversation) range ces points dans l'ordre d'un seul parcours, numérotés de 1 à 16. Correspondance : 1 R3 · 2 R12 · 3 R7 · 4 et 5 R6 · 6 R5 · 7 R11 · 8 R17 · 9 R13 · 10 R10 · 11 R8 · 12 R16 · 13 R14 · 14 R9 · 15 R15 · 16 R4. Les réponses copiées depuis la page portent aussi le numéro R.
