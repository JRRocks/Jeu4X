# Première partie guidée et « Comment jouer »

> Session 2, le 2026-11-29 (D-38). Pour la session 1, qui l'intègre. Textes : `strings_aide.xml`, à copier dans `app/src/main/res/values/`. Données des étapes : `partie-guidee.json`.
> Choix pris sans question, au plus près des décisions : interface « Pouce » (D-27, D-36), aucune adresse de case affichée (D-16), vocabulaire des écrans déjà en place (« Fin du tour », « Évolution », « Rallier le village », « Vivres »).

## 1. « Comment jouer »

- Ouvert depuis l'accueil et depuis le menu en jeu.
- Douze pages courtes, une par écran, dans cet ordre : le but, votre tour, les vivres, les villes, rallier des villages, la brume, combattre, se soigner, l'évolution, les clans, gagner, astuces. Chaque page a un titre et un texte (`aide_<page>_titre`, `aide_<page>_texte`).
- Les boutons « Précédent », « Suivant » et « Fermer » sont en bas, à portée du pouce. La dernière page propose « Jouer la partie guidée ».
- Le seuil de points arrive en paramètre (`aide_gagner_texte`, `%1$d`), lu dans le moteur pour la partie à deux joueurs : le texte reste juste si le réglage change.

## 2. La partie guidée : le cadre

| Élément | Choix |
|---|---|
| Joueurs | 2 : le joueur, qui commence, et l'ordinateur au niveau facile |
| Clans | Murailliers pour le joueur (sa capitale a des remparts, ce qui pardonne les erreurs du débutant) ; Crocs-Rouges pour l'ordinateur |
| Carte | Une graine fixe, choisie par S1 avec les critères du § 3 |
| Lancement | Dernière page de « Comment jouer », ou proposition à la première ouverture du jeu (« Jouer la partie guidée ? » / « Plus tard ») |
| Sortie | « Passer le guide » à chaque bulle : la partie continue normalement, sans bulle |
| Règles | Les règles normales, sans rien de truqué. L'ordinateur reste celui du niveau facile. |
| Après la dernière étape | La partie continue librement jusqu'à la fin, et compte comme une partie ordinaire dans le carnet |
| Une seule fois | Elle se rejoue depuis « Comment jouer » ; elle n'est proposée d'elle-même qu'une fois |

## 3. Critères de la carte (graine)

S1 cherche la plus petite graine qui remplit tous ces critères, au moyen d'un exemple du moteur, comme `essais_carte`, puis la fixe dans les données du guide :
1. Un village neutre à une distance de 2 ou 3 de la capitale du joueur, joignable par l'éclaireur en un tour (3 points de mouvement), par des cases connues dès le départ.
2. Une forêt dans le territoire de la capitale, pour la cueillette.
3. Une ruine à une distance de 4 à 6 de la capitale du joueur, plus proche de lui que de l'adversaire.
4. Le joueur est le premier à jouer, et sa capitale est à une distance de 6 ou plus de la capitale adverse (le moteur les place à 6 à deux joueurs). Graine retenue par S1 : **0** (exemple `graine_guidee.rs`).

## 4. Les étapes

Chaque étape affiche une bulle. Elle peut **mettre en surbrillance** un élément et ne s'arrête qu'une fois sa **condition de fin** remplie. Une étape **bloquante** n'autorise que le geste demandé, plus « Passer le guide » ; une étape **libre** se ferme d'un « Compris » ou dès que sa condition est remplie. Les déclencheurs sont des événements que le moteur et l'écran connaissent déjà.

| N° | Texte | Déclencheur (quand la bulle apparaît) | Surbrillance | Condition de fin | Bloquante |
|---|---|---|---|---|---|
| 1 | `guide_01_bienvenue` | début de partie, tour 1 | capitale et unités du joueur | « Compris » | non |
| 2 | `guide_02_choisir_unite` | après l'étape 1 | éclaireur | éclaireur sélectionné | oui |
| 3 | `guide_03_deplacer` | éclaireur sélectionné | la case d'arrivée qui mène au village (le village lui-même si joignable) | déplacement de l'éclaireur | oui |
| 4 | `guide_04_brume` | après le déplacement, si de nouvelles cases sont visibles | — | « Compris » | non |
| 5 | `guide_05_fin_tour` | tour 1, éclaireur déplacé | bouton « Fin du tour » | fin du tour | oui |
| 6 | `guide_06_rallier` | début du tour 2, éclaireur sur le village et action « Rallier » permise ; sinon, au premier tour où c'est vrai | éclaireur, puis bouton « Rallier le village » | village rallié | oui |
| 7 | `guide_07_ville_neuve` | village rallié | la nouvelle ville | « Compris » | non |
| 8 | `guide_08_vivres` | après l'étape 7 | compteur des vivres | « Compris » | non |
| 9 | `guide_09_exploiter` | premier moment où vivres ≥ 2 et forêt libre dans le territoire de la capitale | la forêt | cueillette posée | oui |
| 10 | `guide_10_evolution` | premier moment où vivres ≥ 5, après l'étape 9 | bouton « Évolution » | arbre ouvert | oui |
| 11 | `guide_11_avancee` | arbre ouvert pendant l'étape 10 | avancée « Champs » | « Champs » acquise | oui |
| 12 | `guide_12_grandir` | premier moment où vivres ≥ coût du niveau 2 de la capitale | capitale, puis bouton « Grandir » | capitale au niveau 2 | non (on peut attendre) |
| 13 | `guide_13_produire` | premier moment où la capitale est libre, vivres ≥ prix du Lancier et limite d'unités non atteinte | capitale, puis bouton du Lancier | lancier produit | non |
| 14 | `guide_14_ruine` | une ruine devient visible pour la première fois | la ruine | ruine fouillée, ou 3 tours écoulés | non |
| 15 | `guide_15_ennemi` | une unité ennemie devient visible pour la première fois | l'unité ennemie | unité ennemie touchée, ou « Compris » | non |
| 16 | `guide_16_annonce` | première ouverture du panneau d'annonce du combat | les pastilles de dégâts et de riposte | « Attaquer » ou « Annuler » | non |
| 17 | `guide_17_soin` | début d'un tour où une unité du joueur est blessée, après l'étape 16 | l'unité blessée | « Compris » | non |
| 18 | `guide_18_score` | début du tour 6, ou plus tôt si toutes les étapes 1 à 13 sont faites | score et seuil en haut | « Compris » | non |
| 19 | `guide_19_fin` | après l'étape 18, et une fois les étapes 14 à 17 vues ou le tour 10 atteint | — | bouton « À vous de jouer » | non |

Règles du déroulé :
- **Une bulle à la fois.** Si deux déclencheurs tombent ensemble, la plus petite étape passe d'abord ; l'autre attend.
- Les étapes 14 à 17 dépendent de la carte et de l'adversaire. Elles apparaissent quand leur événement arrive, même entre d'autres étapes, sans jamais interrompre une étape bloquante. Si leur événement n'arrive pas avant le tour 10, elles sont sautées.
- **Pendant les tours de l'ordinateur**, aucune bulle.
- **Une étape bloquante dont le geste devient impossible**, par exemple un éclaireur détruit ou un village pris par l'adversaire, est sautée.
- **Annuler** un coup ne revient pas en arrière dans le guide.
- **Reprise** : l'étape en cours est rangée dans la sauvegarde de la partie et reprend au retour.

## 5. Ce qui reste du ressort de S1 et S6

- L'allure des bulles, de la surbrillance et de la flèche, à faire dans le style retenu (D-36, D-37) par S6, intégrées par S1.
- Le choix de la graine selon le § 3.
