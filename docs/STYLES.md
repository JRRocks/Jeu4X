# Nouveaux styles visuels (D-39)

> Document de travail de la session maître. Supprimé quand l'utilisateur aura choisi son style.

## Le constat

Sur l'essai 0.1.48, l'utilisateur juge tout bon sauf le visuel : « il manque de style, de beauté artistique ». Le style artistique est subjectif : on s'inspire de ce qui se fait sur internet, et c'est lui qui choisit, parmi une dizaine de styles.

## Qui fait quoi

| Session | Rôle | Branche | Dossier | Préfixe |
|---|---|---|---|---|
| S6 | Crée 8 à 10 styles | `s6-direction-artistique` | `docs/direction-artistique/styles/` | `DA-` (suite : DA-034…) |
| S6.2 | Crée 8 à 10 autres styles, en parallèle | `s6-2-styles` | `docs/direction-artistique-2/` | `DB-` |
| S6.6 | Compare les deux séries, en retient une dizaine, classée | `s6-6-comparaison` | `docs/comparaison-styles/` | `DC-` |
| maître | Présente la dizaine de styles à l'utilisateur, qui choisit | `main` | | |

## Ce qu'est un style

Une direction artistique complète et cohérente : terrains, unités des quatre clans, villes, monstres de nuit et leurs antres, brouillard, interface (barre du haut, panneau du bas, boutons, police), écran d'accueil. Chaque style est nettement différent des autres et de l'essai 0.1.48.

## Ce que chaque style livre

1. `jour.png` : la scène témoin de jour, un écran de téléphone entier, 1080 × 2400, interface comprise.
2. `nuit.png` : la scène témoin de nuit, avec le voile de nuit, un monstre et son antre.
3. `planche.png` : les pièces de près. Les cinq terrains, une ville par clan à deux tailles, une unité de chacun des quatre clans, un monstre et son antre, un bouton et un panneau.
4. Une fiche dans `catalogue.md` :
   - numéro, nom, l'idée en une ligne ;
   - les inspirations (liens dans `sources.md`), la palette (codes couleur), la police ;
   - pourquoi c'est beau, ce qui reste lisible sur un téléphone, ce qui le rend original ;
   - le coût pour le produire avec nos outils (S, M ou L) et le poids estimé dans l'APK.

Images sans métadonnées, dans un dossier par style, une ligne par image dans le `README.md` de la session.

## La scène témoin

Tous les styles montrent la même scène, celle des captures de l'essai 0.1.48, dans la pré-version `essai-0.1.48` du dépôt :
- `Jeu4X-essai.0.1.48.emulateur-plateau.png` pour le jour (tour 2) ;
- `Jeu4X-essai.0.1.48.emulateur-nuit.png` pour la première nuit (tour 7).

Mêmes cases, mêmes unités, mêmes villes, mêmes textes d'interface : seule l'allure change.

## S'inspirer d'internet

- Chercher ce qui se fait de beau aujourd'hui : art 3D stylisé (low poly, diorama, voxel, argile, peint à la main, cel shading…), illustration, jeux de plateau et de stratégie, portfolios d'artistes et de concept art.
- Chaque source va dans `sources.md` : lien, date de consultation, ce qu'on en retient.
- S'inspirer n'est pas copier (D-03). On reprend des principes : lumière, matière, palette, contour, rythme. Jamais le dessin d'une œuvre, la palette exacte d'un jeu, ses personnages, ses icônes ni son allure d'ensemble. Aucun style ne ressemble à Polytopia ni à un autre jeu précis.
- Aucune image venue d'internet dans le dépôt (droits d'auteur, dépôt public) : des liens seulement.

## Le cadre

- Tiennent :
  - D-03 : original ;
  - D-36 : tout en 3D ou semblant de 3D ; une vue isométrique peinte ou dessinée qui donne du volume compte ;
  - D-16 : vue en perspective, pas d'adresse visible ;
  - D-31 : brouillard en nuages, combat en pastilles et panneau ;
  - D-32 : nuit et monstres ;
  - D-33 : mode sombre.
- D-37 (dalles épaisses, facettes nettes, unités trapues) reste en place dans le jeu jusqu'au choix de l'utilisateur ; les propositions peuvent s'en écarter.
- Lisible sur un petit écran ; couleurs des clans distinguables par les daltoniens ; texte à 4,5:1 au moins (WCAG).
- Faisable avec nos moyens : scripts Blender (`bpy`, Cycles sur processeur, voir `art/README.md`), sprites en losange 2:1, dessin par le code (SVG, HTML), retouche par script. Pas de logiciel payant, pas d'image générée par un service sans licence claire.
- Rien ne change dans le jeu : ni `art/sprites/`, ni le code.

## Indépendance

S6 et S6.2 travaillent chacune de leur côté et ne regardent pas les propositions de l'autre avant la comparaison : la diversité des deux séries fait la qualité du choix. Ce qui existait avant est commun : le dossier `art/`, les guides, les aperçus jusqu'à DA-033. S6.6 ne regarde les deux séries qu'une fois les deux livrées.

## Le déroulé

1. S6 et S6.2 créent, puis font leur rapport à la session maître.
2. Pendant ce temps, S6.6 prépare sa grille de comparaison et ses outils.
3. Quand les deux séries sont livrées, la session maître prévient S6.6, qui compare et retient une dizaine de styles, classée, avec sa recommandation.
4. La session maître présente cette dizaine à l'utilisateur, sur une page à toucher ; il choisit lui-même.
5. Ensuite seulement : production complète du style choisi, puis intégration par S1.
