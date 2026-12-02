# Les animations des unités (D-56)

> Session S6.2, le 2026-12-01. Rédigé d'après les spécialités de S2 (`docs/game-design/specialites.md`, règles 6).
> Rendu dans Blender (Cycles), avec la caméra, le soleil et l'ombre du contrat des sprites (`art/README.md`).
> Script : `art/themes/voxel/scripts/animations_voxel.py`. Aperçu : `docs/direction-artistique-2/animations/`.

## 1. Principes

- **Chaque type a son geste.** On reconnaît l'unité à sa façon de frapper, même sans voir son dessin.
- **Le coup porte sur une image précise.** C'est l'image du « coup » : l'application y lance l'effet d'impact (`effet_impact`) et le coup reçu par la cible.
- **16 images par seconde**, comme les effets déjà en place (`art/effets/`). Une attaque dure entre 0,75 et 1,25 seconde.
- **Le modèle reste celui du sprite fixe.** Mêmes voxels, découpés en pièces articulées : corps, bras, arme, pattes, bras de la catapulte.
- **L'unité regarde vers la droite et le bas de l'écran.** Pour une cible à gauche, l'image est retournée (voir le format, § 4).
- **Le jeu ne ralentit pas.** Le réglage « Animations » de l'application les coupe. La « vitesse » les accélère.

## 2. L'attaque de chaque type

| Type | Geste | Images | Coup sur l'image | Ce que l'application ajoute |
|---|---|---|---|---|
| **Lancier** · Garde | Abaisse la lance à l'horizontale, la ramène en arrière, se fend d'un pas et pique droit devant, puis se redresse. | 12 | 5 | Un élan de ¼ de case vers la cible. |
| **Archer** · Tir | Tourne l'arc vers la cible, tend la corde (la flèche encochée recule), lâche. L'arc tressaute. | 16 | 12 (arrivée de la flèche) | La flèche, qui vole en légère courbe jusqu'à la vraie cible, à 1 ou 2 cases. |
| **Catapulte** · Siège | Arme son bras vers l'arrière, le lâche d'un coup. Le chevalet saute et la pierre part en cloche. | 20 | 16 (chute de la pierre) | La pierre, sur une haute cloche jusqu'à la cible, à 2 ou 3 cases, puis une poussière. |
| **Cavalier** · Charge | Le cheval se cabre, le cavalier couche sa lance. Ils chargent au galop, frappent, puis reviennent au trot. | 18 | 8 | L'élan de la charge (½ case), puis le retour. |
| **Porte-pavois** · Protection | Lève le grand bouclier, avance d'un pas et frappe du bouclier (coup de pavois). Puis il le replante devant lui. | 12 | 5 | Un élan de ¼ de case. |
| **Coureur de crête** · Harcèlement | Bondit, frappe des deux lames en croix et repart en arrière d'un saut : c'est son « frappe et repli ». | 14 | 5 | Un élan aller-retour d'une demi-case. |
| **Éclaireur** · Reconnaissance | Frappe vive du bout de la hampe de son fanion, en sautillant. C'est un coup léger, pas un combattant. | 10 | 4 | Un petit élan. |
| **Guetteur-planeur** · Vol | S'élève sur ses ailes de toile, pique sur la cible et remonte. | 14 | 7 | Un élan d'une demi-case, en hauteur. |
| **Astronome** · Observation | Il **n'attaque pas** : pas d'attaque. Pour la **lunette**, il lève sa longue-vue, et l'étoile de son bâton brille. | 12 | — | Le carré révélé s'éclaire sur la carte (effet à part). |

La riposte reprend l'attaque du type. Le coup reçu de l'attaquant suit (§ 3).

## 3. Les animations communes à tous les types

Elles ne demandent **aucune image de plus** : l'application les fait en déplaçant, penchant et teintant le sprite fixe.

| Animation | Ce qu'on voit | Durée | Fait par |
|---|---|---|---|
| **Coup reçu** | La cible est repoussée à l'opposé du coup, vacille deux fois et revient. Un éclair blanc rapide passe sur elle, puis l'effet « dégâts » (le chiffre) apparaît. | 0,5 s | l'application, avec le sprite fixe et `effet_degats` |
| **Mort** | L'unité bascule vers l'arrière et tombe à plat. Elle se défait en petits cubes qui s'éparpillent (en Voxel) et s'efface, avec l'effet `effet_detruit`. | 0,6 s | l'application, avec le sprite fixe et `effet_detruit` |
| **Déplacement** | De case en case, par petits bonds : un léger saut, un écrasement à l'atterrissage. Le Cavalier galope (bonds plus longs, plus bas). Le Guetteur-planeur glisse sans bondir, un peu plus haut. Le Catapulte roule en tanguant. | 0,25 s par case | l'application |
| **Au repos** (facultatif) | Une respiration à peine visible (le sprite s'étire de 2 %), décalée d'une unité à l'autre. | boucle de 2 s | l'application |

L'aperçu montre le coup reçu de la cible, rendu dans Blender, pour en juger l'allure. Dans le jeu, l'application le refait avec le sprite fixe.

## 4. Format proposé (à arrêter avec S7, puis à donner à S1)

- **Une bande par type et par clan**, seulement pour l'attaque.
  - Elle contient 192 × 240 images, posées côte à côte, avec la même ancre que les sprites (96 ; 163,2).
  - L'unité reste sur sa case : l'élan vers la cible est un décalage que fait l'application.
  - Exemple : `animations/192/attaque_<clan>_<type>.webp`.
- **Les projectiles sont des sprites à part** : `projectile_fleche` (en 8 caps) et `projectile_pierre`. L'application les fait voler de l'attaquant à la vraie cible, quelle que soit la distance. Le moment du tir et celui du coup viennent d'un fichier `animations.json`.
- **La couleur du clan est peinte d'avance.** Les clans se distinguent aussi par la forme de la coiffe, ce qu'une teinte ne peut pas rendre.
- **Le sens.** La bande regarde vers la droite et le bas. Elle est retournée pour une cible à gauche. Une cible vers le haut garde la même bande : pas de vue de dos, pour ne pas doubler le poids.
- **Le jour seulement.** La nuit, l'application pose sur la bande la même teinte bleutée que le voile de nuit.
- **Poids mesuré** (bandes du Voxel, clan des Crocs-Rouges, sur le PC) :

| Bande | Images | WebP sans perte | WebP avec perte, qualité 90 | Qualité 80 |
|---|---|---|---|---|
| Lancier | 12 | 107 Ko | 54 Ko | 47 Ko |
| Archer | 16 | 108 Ko | 60 Ko | 51 Ko |
| Catapulte | 20 | 186 Ko | 86 Ko | 71 Ko |
| Cavalier | 18 | 284 Ko | 122 Ko | 105 Ko |

Pour un thème, on compte 24 bandes (cinq types × quatre clans, plus quatre unités propres) d'environ 15 images chacune :
- sans perte, il faut **4 Mo environ** ;
- en qualité 90, **1,8 Mo** ;
- en qualité 80, **1,6 Mo**.

Pour cinq thèmes, on arrive à **8 à 9 Mo** même avec perte. C'est plus que les 5,6 Mo qui restent sous le plafond de 25 Mo. Réduire la taille des images gagne peu (144 px : −10 % seulement, la transparence pèse).

Choix à faire avec S7 :
1. **Seul le thème choisi est complet dans l'APK.** Les animations des autres thèmes se téléchargent quand on les choisit. *Recommandé.*
2. **Moins d'images.** Il y a 8 poses clés par attaque, et l'application glisse entre elles. Cela coûte environ −45 %, mais le mouvement est moins vif.
3. **Les animations seulement pour les unités communes.** Les quatre unités propres reçoivent l'élan et le coup reçu, sans bande. Cela coûte environ −15 %.

## 5. Format retenu avec S7 (2026-12-01)

> Accord du 2026-12-01 avec S7 (`docs/performances/animations.md`, § Accord avec S6.2). Il reste à le faire valider par la session maître.

- **Une bande par attaque** : type × clan, 192 × 240, en WebP avec perte, qualité 90, alpha 100. Ancre du contrat.
- **12 images au plus.** Le Cavalier passe de 18 à 12 images, la Catapulte de 20 à 12 : la pierre en vol est faite par l'application. L'application peut glisser entre les poses.
- **Ce que fait l'application** : le coup reçu, la mort, le déplacement, l'élan et les projectiles.
- **Couleurs et sens** : la couleur du clan est peinte d'avance. Seul le jour est rendu, la nuit est une teinte. La bande est retournée pour une cible à gauche.
- **Poids** : 1,3 Mo par thème au plus. Pour les cinq thèmes, cela fait environ 5,3 Mo, ce qui tient de justesse dans les 5,6 Mo de marge.
- **Thème téléchargé** : seul le thème choisi serait complet dans l'APK, les autres seraient téléchargés (PE-14). C'est la solution durable, à trancher par la session maître.
- **Unités propres** : la piste 3 est écartée. Chaque type garde son attaque.
- **Ce qui reste à faire** : l'aperçu (§ 2) garde ses 12 à 20 images. Les bandes du jeu seront ramenées à 12 images après le « oui » de l'utilisateur.

## 6. Production Voxel (D-57, 2026-12-02)

L'utilisateur garde l'allure de l'aperçu, mais trouve le rythme trop lent. Les gestes sont donc resserrés : 12 images au plus, soit 0,75 s à 16 images par seconde, avec un élan court et un coup franc.

| Type | Images | Coup | Tir | Projectile |
|---|---|---|---|---|
| Éclaireur | 10 | 3 | — | — |
| Lancier | 12 | 4 | — | — |
| Archer | 12 | 11 | 6 | flèche, 5 images de vol |
| Cavalier | 12 | 5 | — | — |
| Catapulte | 12 | 11 | 5 | pierre, 6 images de vol |
| Coureur de crête | 12 | 4 | — | — |
| Porte-pavois | 12 | 5 | — | — |
| Astronome (lunette) | 12 | — | — | — |
| Guetteur-planeur | 12 | 6 | — | — |

- **Ce qui est livré** : 24 bandes dans `art/themes/voxel/animations/192/`, avec `animations.json` et les sprites `projectile_fleche` et `projectile_pierre`. Le tout pèse 1,36 Mo.
- **Ce que donne `animations.json`** : l'élan image par image (avance et hauteur, en cases), l'image du coup, celle du tir, et le vol des projectiles.
- **L'Astronome n'attaque pas** : sa bande s'appelle `lunette_veil_astronome`. Il porte la longue-vue à l'œil, et l'étoile de son bâton s'allume.
