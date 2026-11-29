# La nuit et les monstres de nuit (D-32)

> Session 2, le 2026-11-29. Pour la phase finale de la version complète (`docs/VERSION-COMPLETE.md` : « seulement une fois tout le reste solide »). Lecteurs : S1 (moteur, intégration), S3 (IA), S6 (modèles des monstres et allure de la nuit, D-33).
> Choix pris sans question (D-38), au plus près des décisions. La nuit est une mécanique de jeu (D-32), entièrement déterminée : aucun hasard pendant la partie (D-23). Les monstres et les noms sont inventés ici (D-03). Une seule monnaie (D-23). L'IA voit ce que voit le joueur (VE-049).
> Les chiffres sont des valeurs de départ, à régler par parties simulées comme pour la durée (`reglage-duree.md`).

## 1. L'idée

Sur les Terres Levées, la brume remonte chaque soir de la mer. La nuit, on voit moins loin, et des créatures sortent de leurs antres pour rôder autour. Elles s'en prennent à toutes les unités qui passent, sans distinction de clan, puis se dissipent à l'aube.
La nuit change le rythme de la partie : il faut décider avant le soir où abriter ses unités. Elle offre aussi des cibles qui rapportent, et pénalise l'armée qui s'aventure trop loin.

## 2. Le cycle

| Donnée | Valeur | Remarque |
|---|---|---|
| `night_first_turn` | 7 | Le début de partie reste calme |
| `night_cycle` | 8 tours : 6 de jour, 2 de nuit | Nuits aux tours 7-8, 15-16, 23-24, 31-32… |
| `night_announce` | 1 tour avant | « Le soir tombe » au début du tour 6, puis du 14, etc. ; « L'aube se lève » au début du premier tour de jour |

- Un tour est un passage de tous les joueurs (comme au § 9.4 de `regles-v1.md`).
- Le cycle ne dépend que du numéro du tour : il est le même pour tous et se lit dans l'état.
- Réglage de partie `nights` : activé par défaut ; on peut le désactiver dans « Nouvelle partie ». Désactivé, la partie suit exactement les règles de la première version.

## 3. Ce qui change la nuit

| Effet | Règle |
|---|---|
| Vision des unités | −1, sans descendre sous 1. Les Vents-Errants n'ont pas ce malus : ils connaissent la brume |
| Vision des villes | Inchangée (les feux des villes) |
| Déplacements, combat, économie | Inchangés |
| Monstres | Ils apparaissent au début de chaque tour de nuit et disparaissent au début du premier tour de jour (§ 4) |

## 4. Les monstres de nuit

### 4.1 Les antres
- Créés avec la carte, à partir de la graine, sur des cases franchissables. Il y a 2 antres à 2 joueurs, 3 à 3 joueurs et 4 à 4 joueurs.
- Un antre est à une distance d'au moins 4 de toute capitale et d'au moins 2 de tout village. Les départs équitables (`regles-v1.md` § 2.3) comptent aussi la distance au plus proche antre, à 2 près de la moyenne des joueurs.
- Un antre est visible comme un lieu remarquable : on le garde en mémoire une fois vu, comme le terrain.
- **Combler un antre** : une unité qui se trouve sur un antre depuis le début du tour de son joueur, de jour, et qui n'a encore rien fait, peut le combler. C'est une action, comme rallier un village. L'antre disparaît, et le joueur gagne **8 vivres** et **2 points acquis**. On ne peut pas combler un antre la nuit.

### 4.2 Apparition
- Au début de chaque tour de nuit, avant le premier joueur, chaque antre fait apparaître un monstre sur sa case si elle est libre, sinon sur la case libre voisine la plus basse dans l'ordre des cases. Un antre n'a pas plus de 2 monstres en vie à la fois.
- Le type de monstre est fixé sans hasard : pour la nuit numéro `n` (1 pour la première) et l'antre numéro `i` (dans l'ordre de création), type = `(n + i) mod 3` dans la table du § 4.4.

### 4.3 Le tour des monstres
Après le dernier joueur de chaque tour de nuit, les monstres jouent, chacun à son tour, dans l'ordre de leurs cases. Leur comportement est entièrement déterminé :
1. **Cible** : l'unité de joueur la plus proche, visible ou non. À égalité de distance, celle qui a le moins de points de vie, puis celle de la case la plus basse. Seules comptent les cibles à une distance de 5 ou moins de son antre (ou de sa case d'apparition si l'antre a été comblé).
2. **S'il a une cible** : il avance vers elle par le chemin le moins cher, dans la limite de ses points de mouvement, selon les règles de déplacement normales (zone de contrôle comprise). Il ne s'éloigne jamais à plus de 5 de son antre. Puis il attaque, si la cible est à portée.
3. **Sans cible** : il ne bouge pas.
4. Les monstres n'entrent jamais dans une ville et n'en prennent aucune. Ils attaquent les unités qui s'y trouvent, qui profitent de la défense de ville et des remparts.
5. **À l'aube**, tous les monstres disparaissent, même blessés.

Le combat suit la formule de `regles-v1.md` § 6.3, avec riposte. Les monstres n'ont pas de place dans le triangle des unités.

### 4.4 Les trois monstres

| `id` | Nom affiché | Idée | `hp` | `attack` | `defense` | `move` | `range` | `vision` | Capacité |
|---|---|---|---|---|---|---|---|---|---|
| `mist_prowler` | Rôdeur de brume | Rapide et fragile, il harcèle les éclaireurs isolés | 6 | 3 | 1 | 2 | 1 | 2 | — |
| `tide_howler` | Hurle-marée | Lourd et lent, une vraie menace pour une armée en campagne | 12 | 4 | 3 | 1 | 1 | 2 | — |
| `glow_eater` | Mange-lueur | Il rôde près des villes et vole leur lumière | 8 | 2 | 2 | 1 | 1 | 2 | `steal_food:2` : à la fin de son tour, s'il est voisin d'une ville, son propriétaire perd 2 vivres (sans descendre sous 0) |

Une unité qui se tient sur une colline ou dans une ville défend comme d'habitude. Lancier contre Hurle-marée en plaine : 4 + 3 − 3 = 4 dégâts, riposte (4 + 4 − 3) / 2 = 2.

### 4.5 Ce qu'ils rapportent
- Abattre un monstre compte comme abattre une unité ennemie : **1 point acquis**. La Razzia des Crocs-Rouges s'applique (+2 vivres).
- En plus, **+2 vivres** pour qui l'abat (`monster_food`).
- Les monstres ne comptent pas dans la limite d'unités de personne et n'ont pas de score.

## 5. Les clans et la nuit

| Clan | Ce que la nuit lui fait |
|---|---|
| Crocs-Rouges | Les monstres sont des proies : Razzia en plus du gain du § 4.5 |
| Murailliers | Leurs remparts protègent leurs unités ; le Porte-pavois garde ses voisins |
| Veilleurs d'Astres | La lunette de l'Astronome n'est pas touchée par la nuit : ils voient venir les monstres |
| Vents-Errants | Aucun malus de vision la nuit ; c'est aussi un petit coup de pouce pour le clan le plus faible |

## 6. Information et IA (pour S3)

- Les monstres sont des unités d'un camp neutre, « la nuit », numéroté à part des joueurs. Ils figurent dans la vue d'un joueur seulement s'ils sont dans sa vision ; les antres sont des lieux, connus une fois vus.
- Le tour des monstres n'est pas un joueur : c'est une étape automatique du moteur, sans action à choisir. Elle ne change pas l'espace d'actions.
- Une seule action nouvelle : **Combler l'antre** (unité), avec son numéro fixe.
- Pour le codage de l'état : un plan « monstres visibles » (par type ou par force), un plan « antres connus », et dans le vecteur la phase (jour ou nuit) et le nombre de tours avant le prochain changement.
- Tout reste reproductible : le cycle se lit dans le numéro du tour, l'apparition dans la table, le comportement dans le § 4.3.
- Le caractère des clans (IA-008) peut jouer de la nuit : les Crocs-Rouges chassent les monstres, les Murailliers rentrent leurs unités.

## 7. Pour S6 (modèles et allure)

- Trois monstres à modéliser dans le style retenu (low poly, D-36 et D-37), avec des silhouettes bien distinctes. Le Rôdeur est bas et allongé, le Hurle-marée massif et voûté, le Mange-lueur flottant et rond. Tous originaux (D-03).
- Un antre, en lieu sur le plateau : une fissure ou une grotte basse d'où sort de la brume.
- L'allure de la nuit sur le plateau, distincte de la palette « Nuit » de l'interface (D-33). Il faut la lisibilité de la vision réduite, l'annonce « Le soir tombe » / « L'aube se lève », et les monstres visibles même dans le noir (contour clair).

## 8. Tables de données

| Clé | Valeur |
|---|---|
| `nights` (réglage, par défaut) | activé |
| `night_first_turn` | 7 |
| `night_day_turns` | 6 |
| `night_night_turns` | 2 |
| `night_unit_vision_malus` | 1 (vision minimale 1) |
| `night_vision_immune_clan` | `wind_wanderers` |
| `lair_count` (2 / 3 / 4 joueurs) | 2 / 3 / 4 |
| `lair_min_distance_capital` | 4 |
| `lair_min_distance_village` | 2 |
| `lair_max_monsters` | 2 |
| `monster_leash` | 5 |
| `monster_food` | 2 |
| `lair_fill_food` | 8 |
| `lair_fill_points` | 2 |

## 9. Cas limites

1. **Une unité se tient sur un antre quand vient la nuit** : le monstre apparaît sur la case libre voisine la plus basse. S'il n'y en a pas, aucun monstre n'apparaît.
2. **La partie se gagne pendant la nuit** (seuil ou capitale) : les règles de victoire ne changent pas.
3. **Annuler** : l'apparition et le tour des monstres sont des étapes automatiques, qui ne s'annulent pas. Une action d'un joueur reste annulable tant qu'elle n'a rien révélé, monstre compris.
4. **Le monstre ne trouve aucun chemin vers sa cible** : il s'approche autant qu'il peut, sinon il reste sur place.
5. **Un monstre est tué par la riposte** pendant son attaque : le défenseur gagne le point et les vivres.
6. **Limite de sécurité au tour 80** : inchangée.
7. **Partie guidée** : sans nuits, pour garder l'apprentissage simple (réglage `nights` désactivé).

## 10. À mesurer avant d'activer par défaut (S2 avec S3)

- La durée des parties reste entre 25 et 35 tours, avec moins de 5 % de nulles.
- L'équilibre entre clans reste entre 40 et 60 % à deux.
- La nuit doit compter dans la partie sans en décider seule : moins d'une unité perdue par nuit et par joueur en moyenne, et au moins un antre comblé par partie.

## 11. Suivi

- 2026-11-29 : S6 a livré les modèles sur `s6-direction-artistique` (7b83bfc) : Rôdeur de brume, Hurle-marée, Mange-lueur, l'antre, le voile de la nuit, et les icônes du soir, de l'aube et de « combler ». Maquette : `docs/direction-artistique/apercus/DA-033-nuit-du-jeu.png`. Les noms des sprites reprennent les identifiants du § 4.4 (`monstre_<id>`, `antre`). C'est transmis à S1.
