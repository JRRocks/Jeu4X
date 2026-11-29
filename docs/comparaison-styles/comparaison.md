# Comparaison des styles de S6 et S6.2 (D-39)

> Claude, session S6.6, 2026-11-29. Grille : `grille.md`. Étalon : l'essai 0.1.48, 66,6 / 100 (`etalonnage/notes.md`).
> Séries comparées : S6, `s6-direction-artistique` à 9d1d76d (images de d0abffc, seul le catalogue a changé depuis), DA-034 à DA-043 ; S6.2, `s6-2-styles` à de79d6b, DB-001 à DB-010.
> Poids et mémoire (C6) : chiffres de S7 (`s7-performances`, 74c3b5d, `docs/performances/comparaison-rendu.md`).
> Planches contact : `planches/tous-jour.png`, `planches/tous-nuit.png`, `planches/selection.png`.

## La sélection, classée

| Rang | Style | Score | En deux lignes |
|---|---|---|---|
| 1 | **DB-007 Art déco** | 87,6 | Le plus fort caractère : affiche de voyage, soleil puis lune rayonnants, filets d'or, cyprès. Jour et nuit sont deux affiches du même monde, et l'interface bleu nuit et or en fait partie. |
| 2 | DB-003 Taille-douce | 86,0 | La plus belle image et la plus originale : une carte d'explorateur gravée, rose des vents, cartouches. Sa nuit en gravure claire sur papier bleu est superbe ; les hachures fines restent à vérifier sur l'écran du téléphone. |
| 3 | DB-002 Ligne claire | 85,6 | La plus lisible : trait noir égal autour de chaque pièce, aplats francs ; tout se lit à taille réelle, de jour comme de nuit. Moins de magie que les deux premiers, mais un choix très sûr. |
| 4 | DB-008 Faïence | 82,4 | De la 3D douce avec une vraie identité : émail blanc cerclé de cobalt, interface blanche à filets d'or ; nuit chaude, villes éclairées. Représente la famille « matière 3D » (voir DB-010 et DB-001). |
| 5 | DB-006 Voxel | 82,0 | Net et joyeux, une seule île continue de cubes sur un ciel clair ; très lisible, unités bien détachées. Le voxel est un procédé répandu : original par le socle d'ardoise et l'interface, pas par le principe. |
| 6 | DB-004 Vitrail | 71,0 | Le plus spectaculaire la nuit, villes comme des verrières éclairées. Le fond de vitres et le quadrillage des plombs chargent l'image : à alléger avant production. |
| 7 | DB-009 Aquarelle | 70,2 | Le plus doux : lavis transparents, crayon léger, papier. Très beau de jour, nuit trop sourde et coût le plus élevé (lavis à figer pièce par pièce). |
| 8 | DA-039 Jouet de bois | 69,4 | Le meilleur de la série S6 : pièces de bois verni sur une table d'atelier, chaudes et tactiles. Garde les formes de D-37 et un grand champ de nuages ; sa nuit, très sombre, perd le plateau. |

Huit styles, pas dix : les autres ne dépassent pas l'étalon, ou doublent un style mieux noté (D-39 : « moins si la qualité n'y est pas » ; consigne de diversité de la session maître).

**Ma recommandation : DB-007 Art déco.** C'est le seul style qui donne au jeu une signature qu'on reconnaît d'un coup d'œil, sans rien emprunter à un jeu de stratégie connu, tout en restant lisible à taille réelle. Le passage jour-nuit (soleil, puis lune) sert la mécanique de la nuit (D-32) au lieu d'un simple voile. Il se fabrique avec nos moyens : dessin par le code, exporté en sprites, et un fond rayonnant tracé par l'application. Si l'utilisateur préfère la sécurité de la lecture à l'éclat, DB-002 Ligne claire ; s'il veut l'image la plus rare, DB-003 Taille-douce.

## Les vingt styles notés

Notes de 0 à 5 ; score = Σ note × poids / 5 (poids : C1 30, C2 20, C3 12, C4 10, C5 12, C6 8, C7 8).

| Style | C1 Beauté | C2 Lisibilité | C3 Dalto. et contrastes | C4 Jour, nuit, sombre | C5 Originalité | C6 Faisabilité | C7 Quatre clans | Score | Sort |
|---|---|---|---|---|---|---|---|---|---|
| DB-007 Art déco | 4,5 | 4 | 5 | 4,5 | 4,5 | 4 | 4 | **87,6** | retenu, 1er |
| DB-003 Taille-douce | 4,5 | 3,5 | 5 | 4,5 | 5 | 4 | 3,5 | **86,0** | retenu, 2e |
| DB-002 Ligne claire | 4 | 5 | 4 | 4 | 4 | 5 | 4 | **85,6** | retenu, 3e |
| DB-008 Faïence | 4 | 4 | 5 | 4 | 4 | 4 | 4 | **82,4** | retenu, 4e |
| DB-006 Voxel | 4 | 4,5 | 5 | 4 | 3 | 4 | 4 | **82,0** | retenu, 5e |
| DB-010 Feutrine | 4 | 4 | 5 | 4 | 4 | 4 | 3,5 | 81,6 | cité : jumeau de DB-008 |
| DB-001 Pâte à modeler | 4 | 4 | 5 | 4 | 3,5 | 4 | 4 | 81,2 | cité : jumeau de DB-008 |
| DA-041 Ligne claire | 3,5 | 4,5 | 5 | 3,5 | 3 | 5 | 4 | 79,6 | cité : jumeau de DB-002 |
| DB-004 Vitrail | 3,5 | 3 | 4 | 4 | 4,5 | 3 | 3 | **71,0** | retenu, 6e |
| DB-009 Aquarelle | 3,5 | 3 | 5 | 3 | 4 | 3 | 3 | **70,2** | retenu, 7e |
| DA-039 Jouet de bois | 3,5 | 3 | 4 | 3 | 3 | 5 | 3,5 | **69,4** | retenu, 8e |
| DA-034 Miniature dorée | 3,5 | 3 | 4 | 3 | 3,5 | 3 | 3 | 66,6 | non : égale l'étalon ; cité en croisement |
| DA-037 Encre et lavis | 3 | 3 | 5 | 2,5 | 3,5 | 4 | 3 | 66,6 | non : beauté sous 3,5 |
| *Étalon 0.1.48* | *2,5* | *4* | *4* | *3* | *3* | *5* | *3* | *66,6* | |
| DA-036 Cubes | 3 | 3,5 | 4 | 3 | 2,5 | 5 | 3 | 66,4 | non : sous l'étalon, jumeau de DB-006 |
| DB-005 Risographie | 3,5 | 2 | 5 | 3 | 4,5 | 3 | 2 | 65,8 | non : nuit illisible ; cité en croisement |
| DA-040 Papier découpé | 3 | 3,5 | 3 | 3 | 2 | 5 | 3 | 62,8 | non : retour au papier quitté par D-36 |
| DA-043 Gravure d'atlas | 3 | 2 | 5 | 2,5 | 3,5 | 4 | 2,5 | 61,8 | non : unités noyées ; jumeau de DB-003 |
| DA-035 Pâte à modeler | 3 | 3 | 3 | 3 | 2,5 | 4 | 3 | 60,4 | non : sous l'étalon |
| DA-038 Gouache | 2,5 | 3 | 4 | 3 | 2,5 | 4 | 3 | 59,8 | non : ne paraît pas peint |
| DA-042 Pixel | 2 | 2,5 | 5 | 3 | 2,5 | 5 | 2,5 | 58,0 | non : bouillie de pixels à taille réelle |

Aucun style n'est éliminé par C2 ou C5 (aucune note sous 2).

## Ce qui ressort

- **Les deux séries ne partent pas du même point.** S6 garde les modèles, le cadrage et le grand champ de nuages de l'essai 0.1.48 et change la matière, la lumière et l'interface. S6.2 redessine aussi les formes (unités en cône, coiffes), resserre le cadrage et fait de la nuit une vraie scène (villes éclairées, monstre visible). C'est ce qui creuse l'écart : à taille réelle, les cases de S6.2 font environ 12 mm de large contre environ 9 mm chez S6 ; les nuages de S6 couvrent près de la moitié de l'écran et ses nuits noient le plateau (DA-034, DA-039, DA-043 en gris flou).
- **Les styles de S6 gagneraient à redessiner leurs formes et leur cadrage** (consigne « Formes » de la session maître) : DA-039 et DA-034 surtout, dont la matière et la lumière sont belles mais portées par les pièces de D-37 et un plateau trop petit.
- **Jumeaux** : Ligne claire (DB-002 devant DA-041), Voxel (DB-006 devant DA-036), Gravure (DB-003 devant DA-043), Pâte à modeler (DB-001 devant DA-035). DB-001, DB-008 et DB-010 partagent les mêmes modèles, la même caméra et la même nuit : seule la matière change ; je n'en garde qu'un, DB-008, le plus marqué. Si l'utilisateur veut plus de choix dans cette famille, DB-010 Feutrine entrerait 9e.

## Mesures

### C3, couleurs des clans (`comparer.py ecarts`, codes des catalogues)

Écart minimal CIEDE2000 entre deux clans, sous deutéranopie (le cas le plus serré dans tous les styles) : DB-001 20,0 ; DB-002 21,3 ; DB-003 20,1 ; DB-004 24,3 ; DB-005 22,1 ; DB-006 21,7 ; DB-007 18,2 ; DB-008 25,0 ; DB-009 18,6 ; DB-010 21,0 (étalon 0.1.48 : 19,2). En vision normale, protanopie et tritanopie, tous au-dessus de 20. La paire la plus proche est toujours rouge et or. Les deux séries distinguent en plus les clans par la coiffe et le socle : le point de rattrapage s'applique partout. S6 ne donne pas de codes de clan par style ; ses rouge et or sont dits « de clarté très différente », et la simulation sur les captures le confirme (olive foncé contre jaune clair).

### C3, textes (`comparer.py contraste --image … --zone …`)

Estimation par zone (consigne du panneau, bouton « Fin du tour », rangée de boutons, barre du haut), de jour et de nuit, 80 mesures. Texte courant entre 5 et 19:1 partout. À reprendre à la production :
- barre du haut de nuit, petit libellé « Nuit 1/2 » : 2,5:1 sur DA-035 et DA-040, 3,5 à 3,7:1 sur DA-034, DA-036, DA-038, 4,1 à 4,4:1 sur DA-039, DB-002, DB-004 ;
- bouton « Fin du tour » de DB-006 et DB-010 (jour) : 4,0 à 4,1:1, admis comme gros texte gras (≥ 3:1), et DB-009 : 4,7:1.
La mesure prend les 3 % de pixels les plus clairs et les plus sombres de la zone : c'est une estimation, pas un relevé de couleur exact.

### C2, lisibilité à taille réelle (`comparer.py ecran6`, 110 ppp) et plissement d'yeux

Vues des huit styles retenus regardées à la taille d'un téléphone de 6 pouces, de jour et de nuit. Sous le gris flou, les villes éclairées de S6.2 (halos) se repèrent encore ; chez S6, le plateau de nuit devient une tache sombre. DB-005 : contours bleus sur aplats bleus et nuit rose, les unités ne se détachent plus. DB-003 : à taille réelle les hachures se tiennent, mais les traits fins des unités pâlissent la nuit : à surveiller sur le téléphone.

### C6, faisabilité (chiffres de S7)

S7 recommande des sprites rendus une fois, jour et nuit, à 192 px, en WebP sans perte, et l'aube et le soir par une teinte posée à l'affichage (PE-04) : 172 images, environ 1,5 Mo, 15 Mio de mémoire. Tous les styles retenus entrent dans ce cadre, y compris ceux de S6.2 dessinés par le code (SVG exportés en sprites). Les estimations de 5 à 12 Mo des catalogues comptent trois tailles et du PNG : avec PE-04, chaque style tient sous 3 Mo de sprites (estimation à partir des mesures de S7, à confirmer style par style).

Ce qui coûte plus que des images figées :
- **DA-034** : le flou des bords est un effet calculé en direct (`RenderEffect`, Android 12 et plus seulement ; le jeu vise Android 8). Parade possible : un dégradé de flou figé dans l'image de fond, sans flou sur les pièces qui bougent. Note C6 réduite d'un point.
- **DB-004** : le halo lumineux est un filtre ; à figer dans les sprites de nuit.
- **DB-005** : grain sur tout l'écran et contour décalé : une texture répétée suffit pour le grain.
- **DB-009** : le lavis doit être figé pièce par pièce (coût L).
- **DB-007** : le fond rayonnant et le disque du soleil se dessinent par l'application (formes simples, sans filtre) ; rien en direct d'autre.

## Croisements possibles (sans les fabriquer)

- La lumière rasante d'heure dorée de DA-034 sur les pièces de DB-008 Faïence : de l'émail au soleil couchant.
- Le cadrage serré et la nuit éclairée de S6.2 appliqués à DA-039 Jouet de bois : sa matière avec une scène qui se lit.
- Les filets d'or et l'interface de DB-007 sur le plateau de DB-003 : une carte gravée avec une interface plus nette que les cartouches.
- Les trames de points de DB-005 seulement pour la nuit de DB-002 Ligne claire : la BD qui passe en impression bleue.
- La couture de DB-010 comme bord de case de DB-008 : les cases se séparent sans trait noir.

## Les images des styles retenus

| Rang | Style | Branche | Images |
|---|---|---|---|
| 1 | DB-007 | `s6-2-styles` | `docs/direction-artistique-2/DB-007/jour.png`, `nuit.png`, `planche.png` |
| 2 | DB-003 | `s6-2-styles` | `docs/direction-artistique-2/DB-003/jour.png`, `nuit.png`, `planche.png` |
| 3 | DB-002 | `s6-2-styles` | `docs/direction-artistique-2/DB-002/jour.png`, `nuit.png`, `planche.png` |
| 4 | DB-008 | `s6-2-styles` | `docs/direction-artistique-2/DB-008/jour.png`, `nuit.png`, `planche.png` |
| 5 | DB-006 | `s6-2-styles` | `docs/direction-artistique-2/DB-006/jour.png`, `nuit.png`, `planche.png` |
| 6 | DB-004 | `s6-2-styles` | `docs/direction-artistique-2/DB-004/jour.png`, `nuit.png`, `planche.png` |
| 7 | DB-009 | `s6-2-styles` | `docs/direction-artistique-2/DB-009/jour.png`, `nuit.png`, `planche.png` |
| 8 | DA-039 | `s6-direction-artistique` | `docs/direction-artistique/styles/DA-039/jour.png`, `nuit.png`, `planche.png` |

## Limites

- Jugé sur des images fixes ; la fluidité, le geste et le rendu de l'écran réel restent à voir sur le téléphone.
- La beauté (C1) est mon avis argumenté ; l'utilisateur tranche.
- Les vues « taille réelle » sont réglées pour un écran à 110 ppp.
- Les contrastes de texte sont estimés par zone, pas relevés couleur par couleur.
