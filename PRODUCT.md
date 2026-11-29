# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Une personne qui joue seule contre l'ordinateur sur son téléphone, par parties courtes : dans les transports, en attendant, le soir. Parfois deux personnes sur un même téléphone, qui se le passent. Elle tient le téléphone d'une main et joue au pouce.

## Product Purpose

Jeu4X est un jeu de stratégie 4X original au tour par tour, sur de petites cartes, avec des règles simples et lisibles sur un téléphone. Les parties durent de 15 à 20 minutes. L'ordinateur s'améliore au fil des parties : il est entraîné sur le moteur de règles, qui joue des parties entières sans écran.

Une partie est réussie quand on la comprend d'un coup d'œil, qu'on joue chaque tour en quelques touchers et qu'on a envie d'en relancer une.

## Positioning

Clans, noms, univers et dessins sont inventés pour ce jeu (D-03). The Battle of Polytopia n'est qu'une référence de genre : on ne reprend rien de ce qui lui est propre.

L'allure du jeu se choisit parmi cinq thèmes : Voxel, Art déco, Faïence, Jouet de bois et Miniature dorée. Chaque thème dessine ses propres sprites, icônes et polices, et a ses propres couleurs. Les règles ne changent pas d'un thème à l'autre.

## Operating Context

- Petit écran, à la verticale, une main. Gestes : toucher, glisser, pincer pour zoomer.
- Disposition « Pouce » (D-27) : le plateau occupe tout l'écran. Une barre en haut, un panneau en bas, et le bouton « Fin du tour » à portée du pouce.
- Mode sombre du téléphone (D-33) ; nuit du jeu (D-32).
- Parcours : accueil, nouvelle partie, partie, fin de partie et carnet des parties. S'y ajoutent les Réglages, le défi du jour, le mode spectateur, l'aide « Comment jouer » et une partie guidée.

## Capabilities and Constraints

- Application Kotlin + Jetpack Compose (Material 3). Le moteur de règles est en Rust, sans écran, et reproductible à partir d'une graine.
- Interface en français, avec les accents, dans les fichiers de ressources (`app/src/main/res/values/strings.xml`).
- Thèmes dans `app/src/main/assets/themes/<id>/` : `theme.json`, sprites de jour et de nuit, icônes, polices. Le code les lit par `Habillage` et `LocalHabillage`.
- Les icônes de l'interface portent les noms d'`art/icones/` (`icone_*`, `avancee_*`, `batiment_*`, `exploitation_*`, `clan_*`). Chaque thème les dessine dans sa matière.
- Rien de visible ne change sans aperçu et sans le « oui » de l'utilisateur.

## Brand Commitments

- Thème par défaut : Voxel (D-41). Les quatre autres thèmes se choisissent dans les Réglages (D-42).
- Aucun émoji dans l'interface : les pictogrammes sont des icônes dessinées dans chaque thème (D-43).
- Pas de nom, de dessin ni d'allure empruntés à un autre jeu.

## Evidence on Hand

- Captures de l'application : `docs/environnement/captures/`. Captures de l'émulateur : dans chaque pré-version `essai-0.1.<n>`.
- Planches des thèmes : `art/themes/<id>/`, `docs/direction-artistique/`, `docs/direction-artistique-2/`.

## Product Principles

1. Lisible d'un coup d'œil sur un petit écran : une icône plutôt qu'une phrase, chaque fois qu'elle suffit.
2. Tout se joue au pouce, sans viser.
3. Les règles d'abord : l'écran montre ce que le moteur permet, sans rien cacher ni inventer.
4. Le thème habille, il ne change pas la structure : mêmes écrans et mêmes gestes dans les cinq thèmes.

## Accessibility & Inclusion

- Contrastes WCAG : au moins 4,5:1 pour le texte, 3:1 pour les gros boutons, dans chaque thème, de jour et en mode sombre. Un test vérifie ces seuils.
- Une icône seule reste compréhensible : son nom s'entend avec TalkBack et s'affiche par un appui long.
- Zones de toucher de 48 dp au moins.
