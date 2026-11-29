# Équilibre final (règles 6), 2026-11-29

> IA en service `utilite-r6-v2` à toutes les places, sans caractère de clan, 1 200 parties par format, graine 5, clans tournants. Règles de S1 avec l'équilibre avec la nuit de S2 (38ba020).

## Durée des parties (règles 6)

IA à toutes les places : utilite-r6-v2 (utilité : issue 73645, mon score 103, meilleur score adverse -59, vivres 6, revenu 23, mon armée 15, armée adverse vue -8, mes villes 281, approche 8, exploration 2, prêtes à rallier 128, danger de nuit -20, approche des antres 1). Commande : `cargo run --release -p ia -- duree --ia utilite-r6-v2 --parties 1200 --graine 5`.

### 2 joueurs (11×11, seuil 64)

1200 parties. Durée : 25.6 tours en moyenne, médiane 24, de 6 à 80 ; 23.9 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 10 % |
| seuil de points | 87 % |
| nulle au tour 80 | 3 % |

| Tours | Parties |
|---|---|
| 5 à 9 | 6 |
| 10 à 14 | 40 |
| 15 à 19 | 65 |
| 20 à 24 | 567 |
| 25 à 29 | 446 |
| 30 à 34 | 14 |
| 35 à 39 | 5 |
| 40 à 44 | 11 |
| 45 à 49 | 4 |
| 50 à 54 | 3 |
| 65 à 69 | 2 |
| 70 à 74 | 1 |
| 80 à 84 | 36 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 600 | 46 % |
| Murailliers | 600 | 56 % |
| Veilleurs d'Astres | 600 | 48 % |
| Vents-Errants | 600 | 44 % |

| Place | Victoires |
|---|---|
| 1 | 54 % |
| 2 | 43 % |

Parties nulles : le meilleur joueur finit en moyenne avec 61.5 points (de 56 à 63), pour un seuil de 64.

Le gagnant finit en moyenne avec 63.0 points et 5.9 villes.

### 3 joueurs (12×12, seuil 63)

1200 parties. Durée : 25.2 tours en moyenne, médiane 23, de 16 à 80 ; 24.4 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 12 % |
| seuil de points | 86 % |
| nulle au tour 80 | 1 % |

| Tours | Parties |
|---|---|
| 15 à 19 | 55 |
| 20 à 24 | 705 |
| 25 à 29 | 340 |
| 30 à 34 | 41 |
| 35 à 39 | 18 |
| 40 à 44 | 7 |
| 45 à 49 | 6 |
| 55 à 59 | 1 |
| 60 à 64 | 2 |
| 65 à 69 | 4 |
| 70 à 74 | 3 |
| 75 à 79 | 1 |
| 80 à 84 | 17 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 900 | 35 % |
| Murailliers | 900 | 33 % |
| Veilleurs d'Astres | 900 | 31 % |
| Vents-Errants | 900 | 33 % |

| Place | Victoires |
|---|---|
| 1 | 46 % |
| 2 | 35 % |
| 3 | 18 % |

Parties nulles : le meilleur joueur finit en moyenne avec 58.8 points (de 54 à 62), pour un seuil de 63.

Le gagnant finit en moyenne avec 64.8 points et 5.6 villes.

### 4 joueurs (14×14, seuil 65)

1200 parties. Durée : 25.5 tours en moyenne, médiane 24, de 17 à 80 ; 25.0 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 13 % |
| seuil de points | 86 % |
| nulle au tour 80 | 1 % |

| Tours | Parties |
|---|---|
| 15 à 19 | 37 |
| 20 à 24 | 684 |
| 25 à 29 | 366 |
| 30 à 34 | 37 |
| 35 à 39 | 19 |
| 40 à 44 | 19 |
| 45 à 49 | 10 |
| 50 à 54 | 7 |
| 55 à 59 | 6 |
| 60 à 64 | 1 |
| 70 à 74 | 3 |
| 80 à 84 | 11 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 1200 | 29 % |
| Murailliers | 1200 | 24 % |
| Veilleurs d'Astres | 1200 | 23 % |
| Vents-Errants | 1200 | 23 % |

| Place | Victoires |
|---|---|
| 1 | 29 % |
| 2 | 33 % |
| 3 | 17 % |
| 4 | 20 % |

Parties nulles : le meilleur joueur finit en moyenne avec 61.4 points (de 57 à 65), pour un seuil de 65.

Le gagnant finit en moyenne avec 66.7 points et 5.9 villes.

