# Équilibre avec la nuit (règles 5), 2026-11-29

> IA en service `utilite-r5-v8` à toutes les places, sans caractère de clan, 1 200 parties par format, graine 5, clans tournants.

## Durée des parties (règles 5)

IA à toutes les places : utilite-r5-v8 (utilité : issue 73645, mon score 103, meilleur score adverse -59, vivres 6, revenu 23, mon armée 15, armée adverse vue -8, mes villes 281, approche 8, exploration 2, prêtes à rallier 128, danger de nuit -20, approche des antres 1). Commande : `cargo run --release -p ia -- duree --ia utilite-r5-v8 --parties 1200 --graine 5`.

### 2 joueurs (11×11, seuil 58)

1200 parties. Durée : 22.6 tours en moyenne, médiane 23, de 6 à 80 ; 22.5 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 10 % |
| seuil de points | 90 % |
| nulle au tour 80 | 0 % |

| Tours | Parties |
|---|---|
| 5 à 9 | 7 |
| 10 à 14 | 30 |
| 15 à 19 | 88 |
| 20 à 24 | 795 |
| 25 à 29 | 272 |
| 30 à 34 | 4 |
| 60 à 64 | 1 |
| 65 à 69 | 1 |
| 80 à 84 | 2 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 600 | 54 % |
| Murailliers | 600 | 58 % |
| Veilleurs d'Astres | 600 | 51 % |
| Vents-Errants | 600 | 37 % |

| Place | Victoires |
|---|---|
| 1 | 54 % |
| 2 | 46 % |

Parties nulles : le meilleur joueur finit en moyenne avec 54.5 points (de 52 à 57), pour un seuil de 58.

Le gagnant finit en moyenne avec 57.8 points et 5.8 villes.

### 3 joueurs (12×12, seuil 54)

1200 parties. Durée : 21.7 tours en moyenne, médiane 21, de 16 à 80 ; 21.6 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 12 % |
| seuil de points | 88 % |
| nulle au tour 80 | 0 % |

| Tours | Parties |
|---|---|
| 15 à 19 | 190 |
| 20 à 24 | 899 |
| 25 à 29 | 108 |
| 30 à 34 | 2 |
| 80 à 84 | 1 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 900 | 37 % |
| Murailliers | 900 | 33 % |
| Veilleurs d'Astres | 900 | 34 % |
| Vents-Errants | 900 | 29 % |

| Place | Victoires |
|---|---|
| 1 | 48 % |
| 2 | 37 % |
| 3 | 15 % |

Parties nulles : le meilleur joueur finit en moyenne avec 53.0 points (de 53 à 53), pour un seuil de 54.

Le gagnant finit en moyenne avec 56.2 points et 5.4 villes.

### 4 joueurs (14×14, seuil 56)

1200 parties. Durée : 21.6 tours en moyenne, médiane 22, de 16 à 29 ; 21.6 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 14 % |
| seuil de points | 86 % |
| nulle au tour 80 | 0 % |

| Tours | Parties |
|---|---|
| 15 à 19 | 200 |
| 20 à 24 | 897 |
| 25 à 29 | 103 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 1200 | 31 % |
| Murailliers | 1200 | 24 % |
| Veilleurs d'Astres | 1200 | 24 % |
| Vents-Errants | 1200 | 20 % |

| Place | Victoires |
|---|---|
| 1 | 31 % |
| 2 | 33 % |
| 3 | 17 % |
| 4 | 20 % |

Le gagnant finit en moyenne avec 58.0 points et 5.6 villes.

