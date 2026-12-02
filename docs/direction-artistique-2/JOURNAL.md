# Journal de la session S6.2

> Entrée la plus récente en haut. Gabarit de `docs/JOURNAL.md`.

## 2026-12-02 · Animations Art déco et Faïence produites (D-57)

- **Agent** : Claude, session S6.2.
- **Réalisé** :
  - `art/themes/art-deco/scripts/animations_lisses.py`, commun aux deux thèmes lisses. Il découpe les modèles de `formes.py` en pièces articulées et reprend les gestes, les courbes et le format du Voxel.
    - Les personnages lisses n'ont pas de bras : les gestes passent par l'arme et le corps.
    - Les lames du Coureur tiennent lieu de bras.
  - 24 bandes, 2 projectiles et `animations.json` par thème, dans `art/themes/art-deco/animations/192/` (0,88 Mo) et `art/themes/faience/animations/192/` (0,87 Mo). Chaque `theme.json` gagne une rubrique « animations ».
  - Correctif : une chaîne mal fermée dans `animations_voxel.py` (commit f8b07ab), le texte de l'élan. Les fichiers livrés n'étaient pas touchés, seul le script ne se lançait plus.
  - Le script peut maintenant être importé (`if __name__`).
- **Poids des trois thèmes** : 1,36 + 0,88 + 0,87 = 3,1 Mo.
- **Vérifié** : les planches des deux thèmes, regardées sur le PC.
- **Non vérifié** : l'affichage dans le jeu. La flèche encochée est peu visible dans les thèmes lisses, car elle est fine.

## 2026-12-02 · Animations Voxel produites (D-57)

- **Agent** : Claude, session S6.2.
- **Demande** : de la session maître (D-57). L'allure est gardée, le rythme est jugé trop lent. Il faut les neuf types en Voxel au format arrêté avec S7, puis Art déco et Faïence.
- **Réalisé** :
  - `animations_voxel.py` est réécrit. Il couvre les neuf types en pièces articulées, avec 12 images au plus (0,75 s). Il sort une bande par type et par clan, en WebP qualité 90.
  - `animations.json` donne l'élan, l'image du coup, celle du tir et les projectiles.
  - `art/themes/voxel/animations/192/` : 24 bandes, 2 projectiles et le json. Le tout pèse 1,36 Mo, soit le plafond de S7 à 5 % près.
  - `theme.json` gagne une rubrique « animations ».
- **Vérifié** : planche de toutes les bandes regardée sur le PC. La lunette de l'Astronome a été reprise deux fois : elle pendait, puis visait vers l'arrière.
- **Non vérifié** : l'affichage dans le jeu et le retournement.
- **Suite** : Art déco, puis Faïence.

## 2026-12-01 · Format des animations arrêté avec S7 (D-56)

- **Agent** : Claude, session S6.2.
- **Réalisé** : accord avec S7, noté dans `animations.md` § 5.
  - Bandes d'attaque de 12 images au plus, 192 × 240, WebP qualité 90 (alpha 100).
  - Jour seulement, couleur du clan peinte d'avance.
  - Coup reçu, mort, déplacement, élan et projectiles faits par l'application.
  - 1,3 Mo par thème au plus.
- **En attente** :
  - le « oui » de l'utilisateur sur l'aperçu ;
  - la décision de la session maître sur PE-14 (thème choisi seul complet dans l'APK) ;
  - l'envoi direct à la session maître a été refusé (appareil de confiance exigé), le rapport est dans `RAPPORT-D56.md`.

## 2026-12-01 · Animations des unités : aperçu Voxel (D-56)

- **Agent** : Claude, session S6.2.
- **Demande** : de la session maître (D-56). Une attaque propre à chaque type, le coup reçu, la mort et le déplacement. Aperçu en Voxel rendu dans Blender (Lancier, Archer, Catapulte, Cavalier), puis le format à arrêter avec S7.
- **Réalisé** :
  - `docs/direction-artistique-2/animations.md` : le jeu d'animations des neuf types, d'après les spécialités de S2, et le format proposé avec ses poids.
  - `art/themes/voxel/scripts/animations_voxel.py` : les unités en pièces articulées (mêmes voxels que les sprites fixes), une pose par image, rendu Cycles avec la caméra, le soleil et l'ombre du contrat. Deux modes : l'aperçu (attaquant et cible sur une rangée de cases, effet d'impact du jeu posé dessus) et la bande du jeu (`--bande`, l'unité seule sur sa case).
  - L'aperçu est dans `docs/direction-artistique-2/animations/`. Il compte quatre GIF à la taille du jeu (192 px par case) et quatre en double taille (384 px), à 16 images par seconde.
  - Les gestes :
    - le Lancier pique ;
    - l'Archer tend son arc, et la flèche vole jusqu'à la cible à 2 cases ;
    - la Catapulte lance une pierre en cloche jusqu'à la cible à 3 cases ;
    - le Cavalier se cabre, charge et revient.
- **Mesuré** (PC) : bandes 192 × 240 de 12 à 20 images, de 107 à 284 Ko sans perte et de 47 à 122 Ko en WebP avec perte. Pour cinq thèmes, on dépasse la marge de l'APK. Trois pistes sont envoyées à S7.
- **Non vérifié** : le rendu sur le téléphone, la fluidité, le retournement pour une cible à gauche.
- **En attente** : le « oui » de l'utilisateur sur l'aperçu, et l'avis de S7 sur le format.

## 2026-11-30 · Logos et écarts renommés comme chez S6 (D-48)

- **Agent** : Claude, session S6.2.
- **Demande** : de S1, garder le même code pour les cinq thèmes.
- **Réalisé** :
  - `specialite_<type>` devient `logo_<id>`, avec l'id de `specialites.json` : logo_scout, logo_spearman, logo_archer, logo_rider, logo_catapult, logo_ridge_runner, logo_shield_bearer, logo_astronomer, logo_glider_scout.
  - `ecart_<x>` devient `icone_<x>`.
  - Les tables `logos_de_specialite` (clé : id d'unité) et `ecarts` d'`icones.json` sont mises à jour.
  - Les anciens fichiers sont supprimés et les icônes rendues de nouveau. Les dessins ne changent pas.
- **Rectification** : l'entrée précédente parle des logos `specialite_<type>` et des icônes `ecart_<écart>`. Ces noms ne valent plus : voir les noms ci-dessus.

## 2026-11-30 · Icône de mise à jour (D-50)

- **Agent** : Claude, session S6.2.
- **Demande** : de S1, `icone_mise_a_jour` (« nouvelle version à installer »), distincte d'`icone_importer` et d'`icone_exporter`, affichée en 64 dp et en 28 dp.
- **Réalisé** : une pastille turquoise portant un double chevron blanc qui monte et une petite étoile d'or, dans les trois thèmes. Le modèle est dans `icones_d48.py`. Chaque `icones.json` compte maintenant 138 icônes, avec le nom TalkBack « Nouvelle version à installer ».
- **Vérifié** : l'icône est contrôlée réduite à 24 dp, sur fond clair et sur fond sombre. Pour Voxel, les deux chevrons ont dû être écartés, car ils se touchaient.
- **Non vérifié** : affichage dans l'application.

## 2026-11-30 · Logos de spécialité et icônes des écarts (D-48)

- **Agent** : Claude, session S6.2.
- **Demande** : de S2 (`docs/game-design/specialites.md`, 64cd630). Neuf logos de spécialité, un par type d'unité, et treize icônes d'écart, pour Voxel, Art déco et Faïence.
- **Réalisé** :
  - `art/themes/voxel/scripts/icones_d48.py`, commun aux trois thèmes.
    - Logos `specialite_<type>` : une pastille à la couleur de la famille (exploration turquoise, mêlée rouge, tir orange, monture brune, soutien bleue) et un signe blanc. Les signes : boussole, pointe de lance, arc, fer à cheval, rempart fendu, flèche aller-retour, bouclier, lunette et étoile, planeur au-dessus d'un sommet.
    - Écarts : 9 icônes nouvelles `ecart_<écart>`. Les quatre autres reprennent des icônes des menus : vision (`icone_spectateur`), portée (`icone_portee`), lunette (`icone_lunette`) et montagne (`icone_montagne`).
  - `icones.json` donne les noms TalkBack, ainsi que les tables `logos_de_specialite` (type d'unité vers fichier) et `ecarts` (champ `icon` de `specialites.json` vers fichier).
  - Poids : environ 0,1 Mo de plus par thème.
  - Contrôle réduit à 24 dp, sur fond clair et sur fond sombre. Deux signes ont été corrigés : la boussole (aiguille agrandie) et le planeur (oiseau en V au-dessus du sommet).
- **Non vérifié** : affichage dans l'application et sur un téléphone.

## 2026-11-29 · Icônes des menus (D-43) dans les trois thèmes

- **Agent** : Claude, session S6.2.
- **Demande** : de S1, d'après son inventaire (`docs/environnement/d43/inventaire-icones.md`, s1-environnement 070390d) : 62 icônes nouvelles et 7 à redessiner, pour Voxel, Art déco et Faïence. 96 px, WebP sans perte, lisibles à 24 dp, avec un nom pour TalkBack.
- **Réalisé** :
  - `art/themes/voxel/scripts/icones_d43.py` : les 69 modèles, communs aux trois thèmes. Les pictogrammes simples sont des pastilles (disque coloré et signe en relief, deux couleurs). Les terrains, le village, la ruine et la capitale reprennent les modèles du plateau. J'ai ajouté `icone_coup_precedent` et `icone_tour_precedent`, en miroir des icônes « suivant ».
  - Chaque thème a 119 icônes dans `icones/96/`. Son `icones.json` donne aussi `noms` (le libellé TalkBack en français) et `se_lit_a_24dp`.
  - Voxel : la grille de voxels est maintenant alignée sur le plan des pictogrammes, tournée de 45°. Sur la grille droite, les plaques en biais remplissaient les trous, par exemple celui du signe « interdit ». Le remplissage par parité est retiré : la coque des formes suffit.
  - Contrôle à la taille réelle de 24 dp (63 px), sur fond clair et sur fond sombre. Trois icônes corrigées après ce contrôle : `repos`, `nulle` et `menu`, dont les barres se collaient.
  - Poids des icônes : 0,9 Mo pour Voxel, 0,8 Mo pour Art déco, 0,8 Mo pour Faïence.
  - Planches : `themes/<thème>-icones.png`.
- **Non vérifié** : affichage dans l'application et sur un téléphone.

## 2026-11-29 · theme.json d'Art déco et de Faïence alignés sur le format de S1

- **Agent** : Claude, session S6.2.
- **Demande** : de S1, qui a pris le `theme.json` de Voxel comme référence : mêmes clés de couleurs, `formes.rayon_coins` et `biseau`, et `police.famille`, `police.majuscules`, `police.fichiers`, avec les TTF dans `polices/`.
- **Réalisé** :
  - Les couleurs de jour et de nuit portent les clés de S1. Les anciennes valeurs décoratives (rayons, motifs, dégradés) sont gardées sous `_decor`, et le détail des formes et des polices sous `_detail`.
  - Contrastes calculés pour chaque clé, tous conformes, de jour comme de nuit : texte au moins 4,5:1, boutons au moins 3:1. Ils sont reportés dans `contrastes_wcag`.
  - `rayon_coins` vaut 0 pour Art déco (ses coins sont coupés) et 15 dp pour Faïence. La clé `biseau` est absente : l'application la teste par sa seule présence (`has`).
  - Polices OFL téléchargées depuis Google Fonts, avec leur texte de licence (`polices/OFL.txt`, droits d'auteur tirés des fichiers) : Josefin Sans 600 et 700, Limelight à part dans `titres/` ; Playfair Display 600 et 700, Playfair Display SC à part. Poids : 0,26 Mo et 0,38 Mo.
- **Vérifié** : les quatre jeux de couleurs passent le contrôle de contraste du script.
- **Non vérifié** : la lecture des fichiers par l'application.

## 2026-11-29 · Icônes des trois thèmes

- **Agent** : Claude, session S6.2.
- **Demande** : de la session maître, faire les icônes de l'interface dans la matière de chaque thème, avec les mêmes noms qu'`art/icones/`. Prévenir S1 dès que les icônes Voxel sont poussées.
- **Réalisé** :
  - 55 icônes par thème, en WebP sans perte de 96 px (la taille que S1 emploie), avec leur `icones.json`.
  - Voxel : les modèles d'`art/blender/icones.py` sont passés en voxels de 20 cubes de large (`icones_voxel.py`). Poussées au commit 2c7e5ae ; S1 prévenue directement.
  - Art déco et Faïence : les mêmes modèles, habillés de la matière du thème (`icones_lisses.py`). Liseré bleu nuit pour Art déco, cobalt pour Faïence.
  - Poids : 0,4 Mo par thème, soit 1,2 Mo pour les trois.
  - Planches : `themes/<thème>-icones.png`.
- **Vérifié** : planches relues sur fond clair et sur fond sombre.
- **Non vérifié** : intégration et téléphone.

## 2026-11-29 · Thème Faïence produit : mission 2 terminée (D-41)

- **Agent** : Claude, session S6.2.
- **Réalisé** :
  - `art/themes/faience/` : 86 sprites de jour et 86 de nuit en WebP sans perte de 192 px, avec `sprites.json`, `theme.json`, `README.md` et `scripts/faience.py`.
  - Le thème réutilise les modèles et le rendu d'Art déco (`formes.py`, `rendu.py --theme faience`). Matière en émail verni ; socle blanc à bande de cobalt, dessus d'émail coloré ; fleurs peintes, arbres à bouton d'or.
  - Retouche de contraste : le gain du tour passe de l'or clair de l'aperçu (2,4:1) à un or foncé (6,4:1) de jour.
  - Poids : 1,5 Mo pour le jour et la nuit.
  - Planche : `themes/faience-planche.png`.
- **Vérifié** : planche de jour et de nuit relue, et petit plateau monté avec les sprites.
- **Non vérifié** : intégration et téléphone.
- **Reste** : aucun thème n'a encore de jeu d'icônes à lui ; les `theme.json` gardent `art/icones/`, recolorées.

## 2026-11-29 · Thème Art déco produit (D-41)

- **Agent** : Claude, session S6.2.
- **Réalisé** :
  - Dans `art/themes/art-deco/` : 86 sprites de jour et 86 de nuit en WebP sans perte de 192 px, `sprites.json`, `theme.json`, `README.md`.
  - Scripts : `formes.py`, modèles communs aux thèmes lisses, que Faïence réutilisera ; `art_deco.py`, palette, dégradé vertical, or métallique, cyprès, montagnes à facettes, nuages étagés ; `rendu.py`.
  - Même contrat que les sprites du jeu, même distinction des clans par la forme. Le libellé « Nuit 1/2 », en or sur le bleu nuit, atteint 7,9:1.
  - Poids : 1,6 Mo pour le jour et la nuit.
  - Planche : `themes/art-deco-planche.png`.
- **Corrigé en cours de route** : sur la case d'eau, le filet d'or du socle recouvrait la surface. L'erreur a été vue sur la planche ; le socle est maintenant plus bas sous l'eau.
- **Vérifié** : planche de jour et de nuit relue, petit plateau monté avec les sprites.
- **Non vérifié** : intégration et téléphone.

## 2026-11-29 · Mission 2 : thème Voxel produit (D-41)

- **Agent** : Claude, session S6.2.
- **Demande** : produire en entier le style choisi, DB-006 Voxel, selon le contrat des sprites (`art/README.md`), au format PE-04 (192 px, WebP sans perte), avec un `theme.json` pour l'interface ; puis Art déco et Faïence.
- **Réalisé** :
  - `art/themes/voxel/` : 86 sprites de jour et 86 de nuit (la liste de `art/sprites/*/sprites.json`, mêmes noms), avec leurs `sprites.json`, `theme.json`, `README.md` et les scripts (`voxel.py` pour les modèles, `rendu_voxel.py` pour le rendu, `planche.py` pour la planche de contrôle).
  - Caméra, ancre et soleil repris d'`art/blender/lib.py`. Les maillages ne gardent que les faces visibles, avec une matière par couleur.
  - Les retouches de S6.6 sont appliquées. Les clans se distinguent par la forme : coiffe et monument de ville dès la taille 3. Le libellé « Nuit 1/2 » atteint 12,4:1. Contrastes dans `theme.json`.
  - Le monstre a un contour clair. La nuit, les fenêtres sont allumées et les yeux brillent.
  - Poids : 2,2 Mo de sprites pour le jour et la nuit, contre 2,6 Mo pour le seul 192 px de D-37 en PNG.
  - Planche des pièces et petit plateau monté : `themes/voxel-planche.png`.
- **Vérifié** : planche relue pièce par pièce, de jour et de nuit, et petit plateau monté avec les vrais sprites (ancre, ombres, anneau sous l'unité, surcouche de capitale).
- **Non vérifié** : intégration dans l'application (S1) ; rien n'a été vu sur un téléphone.
- **Reste** : il n'y a pas encore de jeu d'icônes en voxels ; l'interface garde `art/icones/`, recolorées. Viennent ensuite Art déco, puis Faïence.

## 2026-11-29 · Dix styles visuels livrés (DB-001 à DB-010)

- **Agent** : Claude, session S6.2.
- **Demande** : créer 8 à 10 styles visuels nettement différents, inspirés de ce qui se fait de beau sur internet, montrés sur la scène témoin de l'essai 0.1.48 (D-39, `docs/STYLES.md`).
- **Réalisé** :
  - Scène témoin relevée sur les captures `essai-0.1.48` (plateau et nuit) et décrite dans `source/scene.json` : 8 × 8 cases, relief, villages, ruine, capitale des Crocs-Rouges, unités, brouillard ; la nuit ajoute la ville des Murailliers, un Rôdeur de brume et son antre (absents de la capture, demandés par `STYLES.md`). Le relevé est fait à l'œil sur des captures de 320 × 640 : la disposition est fidèle, pas chaque case.
  - Deux chaînes de rendu, mêmes cadrage et projection 2:1 que le plateau (`Perspective.kt`) :
    - dessin par le code en SVG (`source/iso.js`, `source/styles.js`), rendu par Playwright : DB-002 à DB-005, DB-007, DB-009 ;
    - modèles Blender par script (`source/blender3d.py`, Blender 5.3 en module Python, Cycles sur processeur, 32 à 40 échantillons, débruitage) : DB-001, DB-006, DB-008, DB-010.
  - Interface commune (`source/ui.js`, `source/page.html`) : mêmes éléments et mêmes textes que l'essai, habillés par chaque style (police libre de Google Fonts, couleurs, formes des boutons).
  - Recherche : 25 sources citées dans `sources.md` ; aucune image venue d'internet dans le dépôt.
  - Contrastes vérifiés par calcul (WCAG) : texte courant entre 5,7:1 et 16,5:1 ; gros boutons au moins 3:1 (règle des grands textes). Bouton « Fin du tour » assombri pour DB-005 et DB-006 après contrôle.
- **Vérifié** : les 30 images regardées une à une après rendu (scène lisible, textes entiers, nuit avec voile, halos, monstre et antre).
- **Non vérifié** : rien n'a été vu sur un téléphone ; la lisibilité au vrai zoom et la fluidité des effets (lavis, halo du vitrail) restent à juger sur l'appareil, à la production du style choisi.
- **Limites connues** : unités, villes et monstres partagent la même silhouette d'un style à l'autre (seuls matière, trait et couleur changent) ; c'est voulu pour comparer les styles à scène égale, et chaque style redessinera ses pièces en production.
- **Dépôt public** : contrôle `depot-public` passé ; un seul signalement, quatre octets « SEFT » tombés par hasard dans les données compressées de `DB-008/planche.png` (image générée, sans métadonnée) ; image réenregistrée avec une autre compression.
- **Pour reprendre** : `node source/rendu.js DB-00x jour,nuit,planche <sortie> [dossier des rendus Blender]` (avec `NODE_PATH` vers les modules globaux) ; pour les styles 3D, d'abord `python source/blender3d.py DB-00x plateau_jour|plateau_nuit|pieces <dossier>`.
