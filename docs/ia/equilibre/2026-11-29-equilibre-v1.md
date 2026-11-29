# Équilibre V1 (règles 4), 2026-11-29

> IA en service à toutes les places, sans caractère de clan, 1 200 parties par format, graine 5, clans tournants. Règles de S1 19e4c2f (équilibre V1 de S2, d7b7c63).

## Durée des parties (règles 4)

IA à toutes les places : utilite-r4-v1 (utilité : issue 57899, mon score 113, meilleur score adverse -55, vivres 4, revenu 19, mon armée 13, armée adverse vue -4, mes villes 185, approche 6, exploration 1, prêtes à rallier 138). Commande : `cargo run --release -p ia -- duree --ia utilite-r4-v1 --parties 1200 --graine 5`.

### 2 joueurs (11×11, seuil 58)

1200 parties. Durée : 26.8 tours en moyenne, médiane 25, de 4 à 80 ; 24.6 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 4 % |
| seuil de points | 92 % |
| nulle au tour 80 | 4 % |

| Tours | Parties |
|---|---|
| 0 à 4 | 1 |
| 5 à 9 | 6 |
| 10 à 14 | 20 |
| 15 à 19 | 20 |
| 20 à 24 | 415 |
| 25 à 29 | 680 |
| 30 à 34 | 10 |
| 40 à 44 | 1 |
| 80 à 84 | 47 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 600 | 47 % |
| Murailliers | 600 | 52 % |
| Veilleurs d'Astres | 600 | 49 % |
| Vents-Errants | 600 | 44 % |

| Place | Victoires |
|---|---|
| 1 | 51 % |
| 2 | 45 % |

Parties nulles : le meilleur joueur finit en moyenne avec 54.5 points (de 45 à 57), pour un seuil de 58.

Le gagnant finit en moyenne avec 59.7 points et 5.6 villes.

### 3 joueurs (12×12, seuil 54)

1200 parties. Durée : 26.8 tours en moyenne, médiane 24, de 13 à 80 ; 24.1 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 8 % |
| seuil de points | 87 % |
| nulle au tour 80 | 5 % |

| Tours | Parties |
|---|---|
| 10 à 14 | 1 |
| 15 à 19 | 4 |
| 20 à 24 | 709 |
| 25 à 29 | 415 |
| 30 à 34 | 9 |
| 35 à 39 | 1 |
| 40 à 44 | 2 |
| 70 à 74 | 1 |
| 80 à 84 | 58 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 900 | 35 % |
| Murailliers | 900 | 34 % |
| Veilleurs d'Astres | 900 | 30 % |
| Vents-Errants | 900 | 27 % |

| Place | Victoires |
|---|---|
| 1 | 41 % |
| 2 | 35 % |
| 3 | 19 % |

Parties nulles : le meilleur joueur finit en moyenne avec 51.8 points (de 48 à 53), pour un seuil de 54.

Le gagnant finit en moyenne avec 56.6 points et 5.4 villes.

### 4 joueurs (14×14, seuil 56)

1200 parties. Durée : 26.3 tours en moyenne, médiane 24, de 19 à 80 ; 24.1 tours en moyenne pour les parties gagnées.

| Fin | Part |
|---|---|
| capitale prise (ou dernier debout) | 7 % |
| seuil de points | 89 % |
| nulle au tour 80 | 4 % |

| Tours | Parties |
|---|---|
| 15 à 19 | 4 |
| 20 à 24 | 754 |
| 25 à 29 | 373 |
| 30 à 34 | 16 |
| 35 à 39 | 2 |
| 40 à 44 | 3 |
| 45 à 49 | 1 |
| 70 à 74 | 1 |
| 80 à 84 | 46 |

| Clan | Parties jouées | Victoires |
|---|---|---|
| Crocs-Rouges | 1200 | 28 % |
| Murailliers | 1200 | 26 % |
| Veilleurs d'Astres | 1200 | 23 % |
| Vents-Errants | 1200 | 20 % |

| Place | Victoires |
|---|---|
| 1 | 30 % |
| 2 | 28 % |
| 3 | 18 % |
| 4 | 19 % |

Parties nulles : le meilleur joueur finit en moyenne avec 53.9 points (de 49 à 55), pour un seuil de 56.

Le gagnant finit en moyenne avec 58.4 points et 5.7 villes.

