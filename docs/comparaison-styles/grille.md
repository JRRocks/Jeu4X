# Grille de comparaison des styles (S6.6, D-39)

> Tenue par Claude, session S6.6. Écrite le 2026-11-29, avant d'avoir vu un seul des nouveaux styles, pour que le jugement ne se règle pas sur eux.
> Outils : `source/comparer.py`. Sources qui fondent les critères : `sources.md`.

## Principe

Chaque style reçoit une note de 0 à 5 sur sept critères. Chaque note est multipliée par le poids du critère ; le total est ramené sur 100.
Deux critères sont **éliminatoires** : un style qui y obtient moins de 2 ne peut pas être retenu, quel que soit son total (on peut le citer pour un croisement).

| N° | Critère | Poids | Éliminatoire |
|---|---|---|---|
| C1 | Beauté et caractère | 30 | non |
| C2 | Lisibilité sur un téléphone à taille réelle | 20 | oui, sous 2 |
| C3 | Daltonisme et contrastes | 12 | non, mais voir plus bas |
| C4 | Cohérence du jour, de la nuit et du mode sombre | 10 | non |
| C5 | Originalité (D-03) | 12 | oui, sous 2 |
| C6 | Faisabilité avec nos outils, poids dans l'APK | 8 | non |
| C7 | Tenue sur une partie entière à quatre clans | 8 | non |
| | **Total** | **100** | |

Score = Σ (note × poids) / 5.

**Pourquoi ces poids.** L'utilisateur a jugé tout l'essai 0.1.48 bon sauf le visuel, qui « manque de style, de beauté artistique » : la beauté pèse le plus. Mais un beau style qu'on ne lit pas sur un téléphone ne sert pas le jeu, d'où la lisibilité en second et éliminatoire. L'originalité est une règle du projet (D-03) : éliminatoire. La faisabilité pèse peu : un style coûteux mais très beau peut rester dans la sélection, son coût sera dit.

**Barre de comparaison.** L'essai 0.1.48 (D-37) est noté avec la même grille ; il sert d'étalon (`etalonnage/`). Un style retenu doit le dépasser nettement en C1 sans le perdre en C2.

## Les critères, et comment chacun se mesure

### C1 · Beauté et caractère (30)

Trois sous-notes, chacune de 0 à 5, moyenne arrondie au demi-point :
- **Premier regard** : la planche contact, vignettes à 600 px de haut, vue trois secondes. Donne-t-elle envie de toucher l'écran ? A-t-elle une humeur reconnaissable ?
- **Unité** : un seul langage de formes (rond, anguleux, facetté…), une seule logique de lumière et de matière, une palette tenue. Terrains, unités, villes, monstres et interface semblent venir du même monde. Défaut typique : un plateau soigné sous une interface générique.
- **Finition** : bords propres, pas de pixels baveux ni d'aliasing visible à l'échelle 1, ombres cohérentes, hiérarchie claire (l'œil va d'abord aux unités et aux villes, ensuite aux terrains, enfin au décor).

Repères : 5 = image qu'on montrerait sur la fiche du jeu ; 3 = propre mais sans âme, ou belle mais inégale ; 1 = maquette.

### C2 · Lisibilité sur un téléphone à taille réelle (20, éliminatoire sous 2)

Mesuré sur `jour.png` et `nuit.png` réduits à la taille réelle d'un téléphone de 6 pouces (`comparer.py ecran6`, environ 62 × 139 mm), et sur la version « plissée » (gris flouté) de `comparer.py daltonisme`.

Points vérifiés, un point de note par ligne réussie (5 lignes) :
1. **Cases** : les cinq terrains se distinguent entre eux, en couleur et en valeur (gris). Une case fait au moins 5 mm de large à l'écran (l'essai 0.1.48 : environ 5 mm ; un doigt : environ 9 mm, repère Android 48 dp).
2. **Unités** : chaque unité se détache de sa case par la silhouette et la valeur, pas seulement par la teinte ; on la voit encore sur la version plissée.
3. **Clans** : on dit à qui est chaque unité et chaque ville sans lire de texte (couleur + forme, socle, fanion ou motif).
4. **Villes** : la taille d'une ville se lit (la planche montre deux tailles) ; une ville se distingue d'une unité.
5. **Nuit et brouillard** : sous le voile de nuit, unités, monstre et antre restent lisibles ; le brouillard ne se confond avec aucun terrain (neige, montagne, eau claire).

### C3 · Daltonisme et contrastes (12)

Mesures, toutes faites par `comparer.py` :
- **Couleurs des clans** (`ecarts`, codes pris dans la fiche du catalogue, ou relevés sur la planche) : écart minimal CIEDE2000 entre deux clans, en vision normale et sous protanopie, deutéranopie et tritanopie (modèle de Machado 2009).
  - plus de 20 partout : 3 points ; plus de 12 partout : 2 points ; plus de 8 : 1 point ; sinon 0.
  - Étalon 0.1.48 : 35,6 en vision normale, mais 19,2 sous deutéranopie (Crocs-Rouges et Muralliers deviennent olive et jaune) : 2 points.
  - Une forme ou un motif propre à chaque clan, visible sur l'unité, rattrape 1 point (dans la limite de 3) : la couleur ne doit jamais être le seul signe (Game Accessibility Guidelines).
- **Texte de l'interface** (`contraste --image … --zone …`) : barre du haut, panneau du bas, bouton principal, de jour et de nuit.
  - tout texte courant ≥ 4,5:1 : 2 points ; seul le gros texte (≥ 18 pt, ou 14 pt gras) entre 3 et 4,5 : 1 point ; un texte sous 3:1 : 0.
  - Les icônes et contours de boutons visent 3:1 (WCAG 1.4.11) : relevé, sans point.

Un texte courant sous 4,5:1 n'élimine pas le style (on corrige une couleur d'interface sans toucher au style), mais il est signalé dans la comparaison.

### C4 · Cohérence du jour, de la nuit et du mode sombre (10)

Comparaison côte à côte de `jour.png` et `nuit.png` (planche contact) :
- la nuit appartient au même monde que le jour : mêmes formes, même matière, palette déplacée et non remplacée (2 points) ;
- la nuit a sa propre humeur, inquiétante ou belle, et le monstre comme l'antre sont du style, pas des pièces rapportées (2 points) ;
- l'interface a une déclinaison sombre lisible (D-33), montrée ou décrite par une palette dans la fiche (1 point).

### C5 · Originalité (12, éliminatoire sous 2)

D-03 : ne ressemble à aucun jeu précis. Mesure, sans aller chercher d'images de jeux pour le dépôt :
- **Test des trois secondes** : en voyant la planche, pense-t-on « c'est tel jeu » ? Si oui, le style tombe à 1 ou 0. Le genre (losanges, low poly, isométrique) n'est pas une ressemblance ; l'allure d'ensemble d'un jeu précis, oui (palette exacte, silhouettes d'unités, ciel, interface).
- **Les inspirations déclarées** dans la fiche sont lues : principes repris (lumière, matière, contour) = bon ; une seule source dominante dont on reprend la palette et les formes = mauvais.
- **Écart avec l'essai 0.1.48** : `docs/STYLES.md` demande un style nettement différent. Un simple ré-éclairage de D-37 plafonne à 2.
- **Écart avec les autres styles de la série** : deux styles presque jumeaux ne sont pas retenus tous les deux ; le meilleur des deux l'est.

Repères : 5 = on n'a jamais vu ce jeu ; 3 = familier par le genre mais à lui ; 1 = rappelle un jeu précis.

### C6 · Faisabilité et poids dans l'APK (8)

Pris dans la fiche (coût S, M, L ; poids estimé), et vérifié :
- **Outils** : Blender par scripts (`bpy`, Cycles sur processeur), sprites en losange 2:1, dessin par le code (SVG, HTML), retouche par script. Aucune main d'artiste requise, aucun logiciel payant, aucune image générée sans licence claire. Un style qui ne se fabrique qu'à la main : 0.
- **Coût** : S = 3 points, M = 2, L = 1.
- **Poids** : moins de 10 Mo d'images pour tout le jeu : 2 points ; 10 à 25 Mo : 1 ; plus : 0. Le poids se recompte en ordre de grandeur sur la planche : nombre de pièces × variantes (clans, tailles, jour et nuit) × taille d'un sprite.
- **Chiffres de S7** (branche `s7-performances`, dossier `docs/performances/`) : S7 mesure ce que coûtent en mémoire des images précalculées par case et par élément (angle, moment de la journée, luminosité) face à de la 3D calculée sur le téléphone. Si ses chiffres sont prêts au moment de comparer, le poids et la mémoire se notent d'après eux ; sinon, mon estimation est notée et signalée comme telle dans `comparaison.md` (consigne de la session maître, 2026-11-29).
- Effets qui demandent un rendu en temps réel (lumière dynamique, shader) : dit en clair, sans point retiré si une version précalculée en sprites existe.

### C7 · Tenue sur une partie entière à quatre clans (8)

Une scène témoin ne montre que deux clans en début de partie. On juge à partir de la planche (quatre clans, deux tailles de ville) ce que donnera le tour 30 :
- **Quatre clans côte à côte** : les quatre unités et les quatre villes de la planche, mises ensemble, restent distinctes et équilibrées, aucun clan ne crie plus que les autres (2 points).
- **Plateau chargé** : beaucoup d'unités, de villes et de frontières sur les mêmes cases ne font pas de bouillie ; le détail du style supporte la répétition (2 points). Vérifié par le plissement d'yeux sur la scène de nuit, la plus chargée.
- **Fatigue** : une palette très saturée ou très contrastée lasse sur trente minutes ; une palette sourde endort. Le juste milieu : 1 point.

## Ce qui se produit pour chaque style

Pour chaque style, `comparer.py fiche <dossier> --sortie analyse/<n°>` produit :
- `<n°>-jour-daltonisme.png` et `<n°>-nuit-daltonisme.png` : normale, trois daltonismes, gris, gris flou ;
- `<n°>-jour-6pouces.png` et `<n°>-nuit-6pouces.png` : la taille réelle sur un écran à 96 ppp.

Puis `comparer.py planche` fait la planche contact de tous les styles, de jour et de nuit, et `comparer.py ecarts` et `contraste` donnent les chiffres de C3.

Les notes, les chiffres et une ligne de justification par critère vont dans `comparaison.md`, sous la forme :

| Style | C1 | C2 | C3 | C4 | C5 | C6 | C7 | Score | Remarque |
|---|---|---|---|---|---|---|---|---|---|

## La sélection

1. Écarter les styles éliminés (C2 ou C5 sous 2).
2. Classer les autres par score. À un point près, départager par C1, puis par C2.
3. Diversité : la sélection montre à l'utilisateur des directions différentes. Si deux styles retenus sont trop proches (même famille de forme et de palette), garder le mieux noté, citer l'autre en croisement.
4. Retenir au plus 10 styles, moins si la qualité n'y est pas : un style dont le score ne dépasse pas l'étalon 0.1.48 n'est pas retenu.
5. Pour chaque style retenu : rang, score, deux lignes sur ce qui le fait retenir, le chemin de ses trois images sur sa branche.
6. Recommandation : le style que je juge le meilleur, et pourquoi en trois lignes.
7. Croisements possibles, une ligne chacun, sans les fabriquer.

## Limites de la méthode

- Je juge sur des images fixes : la fluidité, le geste et le rendu réel sur l'écran du téléphone restent à voir sur l'appareil.
- La simulation de tritanopie de Machado est une approximation ; protanopie et deutéranopie sont fiables. Les daltonismes partiels (anomalies) sont moins sévères que les simulations à sévérité 1,0 utilisées ici.
- La beauté est subjective : C1 donne mon avis, argumenté ; l'utilisateur tranche.
- La vue à taille réelle dépend de l'écran qui l'affiche : régler `--ppp-ecran` sur l'écran utilisé.
