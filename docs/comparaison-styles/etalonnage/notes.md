# Étalon : l'essai 0.1.48 (D-37) noté avec la grille

> Claude, session S6.6, 2026-11-29. Captures de la pré-version `essai-0.1.48` (320 × 640, émulateur), pas en 1080 × 2400 : les mesures de taille sont donc approchées.

| Critère | Note /5 | Pourquoi |
|---|---|---|
| C1 Beauté | 2,5 | Propre et net, dalles et facettes bien tenues ; mais lumière plate, palette de jouet sans humeur, interface générique (cartes blanches arrondies) qui ne parle pas le même langage que le plateau. C'est le « manque de style » relevé par l'utilisateur. |
| C2 Lisibilité | 4 | Cases d'environ 5 mm, cinq terrains distincts en couleur et en gris ; unités détachées par leur socle ; villes lisibles. Clans par la seule couleur (point 3 manqué). |
| C3 Daltonisme, contrastes | 4 | Clans : écart minimal 35,6 en vision normale, 19,2 sous deutéranopie (rouge et jaune virent à l'olive et au jaune) : 2 points ; pas de forme propre à chaque clan : pas de rattrapage. Textes : 5,0:1 (« Tour », gris sur blanc) à 16,7:1 : 2 points. |
| C4 Jour, nuit, sombre | 3 | Nuit du même monde (voile bleu, palette déplacée) ; monstres et antre peu distincts du reste ; pas de mode sombre de l'interface montré. |
| C5 Originalité | 3 | Familier par le genre (low poly isométrique, nuages blancs), à lui par ses dalles à strates. |
| C6 Faisabilité | 5 | Déjà produit et intégré, APK léger. |
| C7 Partie à quatre | 3 | Clans de même famille de saturation ; la nuit chargée reste lisible mais les socles rouges dominent. |

Score : (2,5 × 30 + 4 × 20 + 4 × 12 + 3 × 10 + 3 × 12 + 5 × 8 + 3 × 8) / 5 = **66,6 / 100**.

Mesures :
- `comparer.py ecarts "#E03A2A" "#E8B820" "#5A5AF0" "#2FB8D0"` (couleurs des clans dans `EcranPartie.kt`) : normale 35,6 ; protanopie 24,0 ; deutéranopie 19,2 ; tritanopie 23,8.
- `comparer.py contraste --image jour.png --zone …` : « Fin du tour » 6,1:1 ; libellé « Tour » 5,0:1 ; consigne du panneau 9,4:1 ; libellés des boutons 15,2:1 ; bandeau des clans 16,7:1.

Barre : un style retenu doit dépasser **66,6**, et nettement l'étalon en C1 (au moins 3,5) sans tomber sous 3 en C2.
