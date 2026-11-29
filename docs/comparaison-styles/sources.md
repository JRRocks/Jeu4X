# Sources (S6.6)

> Tout consulté le 2026-11-29. On résume, on ne recopie pas. Aucune image venue d'internet dans le dépôt.

## Lisibilité des jeux, art de jeux

| Source | Ce qu'on en retient |
|---|---|
| [Reducing Visual Confusion In Your Game (Icewyrm Games)](https://icewyrmgames.github.io/research/reducing-visual-confusion-in-your-game) ; [même texte sur Game Developer](https://gamedeveloper.com/design/how-to-reduce-visual-confusion-in-your-game) | Le contraste attire l'œil : trop de contraste partout, et plus rien ne ressort. Fonde la sous-note « hiérarchie » de C1 et la ligne « fatigue » de C7. |
| [Readable game art: why clarity beats detail (Bugnet)](https://bugnet.io/blog/readable-game-art-why-clarity-beats-detail) | La silhouette se lit avant la couleur ; les éléments de jeu dans une autre bande de valeur que le fond ; vérifier en gris et en plissant les yeux. Fonde C2 (points 2 et 5) et la vue « gris flou » de l'outil. |
| [Lessons from Age of Magic (Mobidictum)](https://mobidictum.com/good-game-art-lesssons-age-of-magic/) | Sur téléphone, un personnage qui ne se lit plus réduit à sa taille de jeu n'est pas fini ; le détail fin disparaît. Fonde la vue à taille réelle (`ecran6`). |
| [Character Readability in Team Fortress 2 and Overwatch (Medium)](https://medium.com/@xavierck/character-readability-in-team-fortress-2-and-overwatch-68c41d454465) | Silhouette, échelle et tenue disent le rôle. Repère pour lire les unités. |
| [Art Direction in Games: lock a visual style (Juego Studio)](https://www.juegostudio.com/blog/art-direction-in-games) | Un style tient par quelques règles fixées tôt : langage de formes, proportions, logique de couleur et de matière. Fonde la sous-note « unité » de C1. |
| [What makes game art memorable (High on Films)](https://www.highonfilms.com/what-makes-game-art-memorable/) | Formes fortes et hiérarchie claire tiennent mieux à toutes les tailles que le détail ; sans direction forte, de bonnes pièces semblent venir de jeux différents. |
| [Finding a visual style for your game (Unity)](https://unity.com/blog/game-art-styles-guide) | Panorama des familles de styles (low poly, peint, cel shading…) : sert à reconnaître une famille de genre, qui n'est pas une ressemblance (C5). |
| [Stylization in video games, a deep dive (80.lv)](https://80.lv/articles/stylization-in-video-games-a-deep-dive-analysis/) | La stylisation choisit ce qu'elle exagère ; repère de vocabulaire pour C1. |

## Daltonisme et accessibilité

| Source | Ce qu'on en retient |
|---|---|
| [Machado, Oliveira, Fernandes 2009, page du projet](https://www.inf.ufrgs.br/~oliveira/pubs_files/CVD_Simulation/CVD_Simulation.html) | Modèle physiologique de simulation des daltonismes ; matrices précalculées par sévérité. Les matrices de sévérité 1,0 sont dans `source/comparer.py`. La tritanopie n'y est qu'approchée. |
| [colour-science, module machado2009](https://colour.readthedocs.io/en/master/_modules/colour/blindness/machado2009.html) | Implémentation de référence ; a servi à vérifier les matrices recopiées dans l'outil (mêmes valeurs à 10⁻⁶). |
| [Game Accessibility Guidelines : aucune information essentielle par la seule couleur](https://gameaccessibilityguidelines.com/ensure-no-essential-information-is-conveyed-by-a-fixed-colour-alone/) | Règle de base : couleur toujours doublée d'une forme, d'un motif ou d'une position. Fonde le point de rattrapage de C3 et le point 3 de C2. |
| [Xbox Accessibility Guideline 103](https://devdocs.xbox.com/gaming/accessibility/xbox-accessibility-guidelines/103) | Même règle ; laisser choisir les couleurs quand on ne peut pas l'éviter (idée pour plus tard, hors grille). |
| [Creative Assembly : Designing for Colour-Blindness](https://creative-assembly.com/node/8005) | Retour d'un studio de stratégie : l'information portée par la seule couleur devient invisible pour certains joueurs. |

## Contrastes et tailles

| Source | Ce qu'on en retient |
|---|---|
| [WCAG 2.2, critère 1.4.3 Contraste minimum](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) | 4,5:1 pour le texte courant, 3:1 pour le gros texte (18 pt, ou 14 pt gras) ; pas d'arrondi. |
| [WCAG, technique G18](https://www.w3.org/WAI/WCAG22/Techniques/general/G18.html) | Formule de la luminance relative et du rapport (L1 + 0,05) / (L2 + 0,05), reprise dans l'outil. |
| [WCAG 2.1, critère 1.4.11 Contraste des éléments non textuels](https://www.w3.org/WAI/WCAG21/Understanding/non-text-contrast) | 3:1 pour les icônes et contours de commandes. |
| [Android, taille des cibles tactiles](https://support.google.com/accessibility/android/answer/7101858) | Cible tactile de 48 × 48 dp, environ 9 mm : repère pour la taille des cases en C2. |
