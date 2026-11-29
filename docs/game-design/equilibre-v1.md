# Équilibre de la première version (D-38)

> Session 2, le 2026-11-29. Cibles de `docs/VERSION-COMPLETE.md` : moins de 5 % de nulles, chaque clan entre 40 et 60 % de victoires à deux, des parties de 25 à 35 tours entre IA.
> Mesures faites par S2 avec la commande `duree` de S3 (`cargo run --release -p ia -- duree`), avec l'IA en service `utilite-r3-v3`, sur une copie de travail du moteur de `s3-ia` (commit 123c717), hors dépôt. Les clans tournent, chacun passant à chaque place. Confirmation demandée à S3.
> Seules des valeurs changent. La seule règle touchée est la réduction des Veilleurs d'Astres, qui passe d'un prix aux 4/5 à −1 sur le dernier étage.

## 1. Point de départ (réglage D-35, nouvelle IA de S3)

200 parties par format, graine 1.

| Joueurs | Durée moyenne | Nulles | Crocs-Rouges | Murailliers | Veilleurs | Vents-Errants |
|---|---|---|---|---|---|---|
| 2 | 26,4 | 4 % | 36 % | 39 % | **81 %** | 36 % |
| 3 | 27,7 | 6 % | 23 % | 15 % | 74 % | 13 % |
| 4 | 24,1 | 2 % | 16 % | 10 % | 65 % | 8 % |

L'IA en service se sert enfin des avancées, et la réduction des Veilleurs d'Astres (prix aux 4/5) suffit à les rendre dominants. Sans aucune réduction, ils tombent à 37 % à deux.

## 2. Les essais

Victoires à deux, en %, dans l'ordre Crocs-Rouges / Murailliers / Veilleurs / Vents-Errants.

| Essai | Changement | Parties | À deux | Nulles 2 / 3 / 4 joueurs |
|---|---|---|---|---|
| Veilleurs 9/10 | prix aux 9/10 | 200 | 38/41/77/36 | 4/8/2 |
| Veilleurs sans réduction | aucune réduction | 200 | 55/52/37/49 | — |
| Veilleurs −1 | −1 sur toute avancée | 200 | 48/47/57/40 | 4/12/4 |
| c1 | −1 ; ruines des Vents à 16 ; seuil à 3 joueurs : 54 | 600 | 51/46/61/39 | 2/4/4 |
| c2 | c1, avec −1 à partir du 2ᵉ étage ; Guetteur-planeur à 4 | 600 × 2 graines | 51/43/59/42 et 43/42/61/48 | 3/4/4 |
| c3 | c2, avec −1 aux 3ᵉ et 4ᵉ étages ; Porte-pavois à 4 | 1 200 | 42/47/64/42 | 3/4/4 |
| **c4 (retenu)** | c3, avec −1 au 4ᵉ étage seulement | **1 200** | **46/52/52/46** | **3/4/4** |

## 3. Valeurs retenues (c4)

| Donnée | Avant (D-35) | Retenu | Pourquoi |
|---|---|---|---|
| Lecture du ciel (Veilleurs d'Astres) | prix des avancées aux 4/5 | **−1 vivre sur les avancées du 4ᵉ étage** (14 → 13) | Dominants à 81 % |
| Coût du Porte-pavois (`shield_bearer`) | 5 | **4** | Murailliers faibles |
| Coût du Guetteur-planeur (`glider_scout`) | 5 | **4** | Vents-Errants faibles |
| Trésor « Réserve » d'une ruine pour les Vents-Errants | 12 | **16** | Vents-Errants faibles |
| Seuil de points à 3 joueurs | 56 | **54** | 12 % de nulles à 3 joueurs |
| Reste (coûts des villes, revenus, points, seuils de 58 à 2 joueurs et 56 à 4) | D-35 | inchangé | — |

Résultat (1 200 parties par format, graine 21) :

| Joueurs | Durée moyenne (médiane) | Fins : capitale / seuil / nulle | Crocs-Rouges | Murailliers | Veilleurs | Vents-Errants |
|---|---|---|---|---|---|---|
| 2 | 25,9 (25) | 6 / 91 / **3 %** | **46 %** | **52 %** | **52 %** | **46 %** |
| 3 | 26,6 (24) | 7 / 89 / **4 %** | 38 % | 34 % | 29 % | 27 % |
| 4 | 26,4 (24) | 7 / 89 / **4 %** | 28 % | 25 % | 24 % | 19 % |

Les trois cibles sont atteintes. À trois et à quatre joueurs, une part égale vaut 33 % et 25 % : les Vents-Errants y restent un peu en dessous (27 % et 19 %), à surveiller.

## 4. Remarques

- Le résultat varie selon la graine : jusqu'à 13 points pour un même clan sur 300 parties. Il faut au moins 1 200 parties pour trancher.
- Texte d'aide ajusté : `aide/strings_aide.xml`, clans, « les avancées du dernier étage leur coûtent moins cher ».
- `regles-v1.md` § 7 et § 12 restent la référence des règles, avec ces valeurs en plus (même principe que le § 17).

## 5. Confirmation par S3 (2026-11-29)

S3 a rejoué ces valeurs sur d'autres cartes (graine 5), avec son IA en service sans caractère de clan, sur 1 200 parties par format.

| Joueurs | Durée (médiane) | Nulles | Crocs-Rouges | Murailliers | Veilleurs | Vents-Errants |
|---|---|---|---|---|---|---|
| 2 | 26,8 (25) | 4 % | 47 % | 52 % | 49 % | 44 % |
| 3 | 26,8 | 5 % | 35 % | 34 % | 30 % | 27 % |
| 4 | 26,3 | 4 % | 28 % | 26 % | 23 % | 20 % |

Les valeurs sont confirmées. À surveiller : les nulles à 3 joueurs, juste à la limite de 5 %, et les Vents-Errants un peu bas à 4 joueurs.

## 6. Intégration

S1 a intégré ces valeurs dans les règles 4 (`s1-environnement`, 19e4c2f). Le tournoi de S3 sur la vraie branche redonne les mêmes chiffres : 47/52/49/44 % à deux, 4 % de nulles à 2 et 4 joueurs, 5 % à 3, environ 26 tours (`docs/ia/equilibre/2026-11-29-equilibre-v1.md` sur `s3-ia`).

## 7. Avec la nuit (règles 5 de S1, nouvelle IA de S3), 2026-11-29

Mesure de S3 (règles 5, `s1-environnement` 0d35053 ; IA `utilite-r5-v8`, qui sait jouer la nuit ; 1 200 parties par format, graine 5) : plus aucune nulle, mais 22,6 / 21,7 / 21,6 tours, et les Vents-Errants à 37 % à deux. L'IA plus forte atteint le seuil plus vite.

Essais de S2, avec `duree` sur une copie de travail de `s3-ia` (836066e), hors dépôt, sur 1 200 parties par format avec la graine 5 :

| Essai | Changement | Durée 2 / 3 / 4 | Nulles 2 / 3 / 4 | À deux (Crocs / Murailliers / Veilleurs / Vents) | Vents à 4 |
|---|---|---|---|---|---|
| Départ (S3) | — | 22,6 / 21,7 / 21,6 | 0 / 0 / 0 | 54/58/51/37 | 20 % |
| d1 | seuils 61 / 57 / 59, trésor des Vents 20 | 23,5 / 22,5 / 22,5 | 0 / 0 / 0 | 52/58/52/38 | 20 % |
| d2 | seuils 63 / 59 / 61, trésor des Vents 20 | 25,1 / 23,3 / 23,3 | 2 / 1 / 0 | 51/58/51/36 | 19 % |
| e1 | seuils 67 / 63 / 65, trésor 20, Guetteur-planeur 9 PV et attaque 3 | 28,6 / 25,3 / 25,4 | 6 / 1 / 1 | 48/56/49/36 | 19 % |
| f2 | seuils 64 / 63 / 65, Vents +5 vivres au départ | 25,7 / 25,4 / 25,4 | 3 / 2 / 1 | 48/55/50/42 | 19 % |
| **f1 (retenu)** | **seuils 64 / 63 / 65, capitale des Vents +1 vivre par tour** | **25,6 / 25,2 / 25,5** | **3 / 1 / 1** | **46/56/48/44** | **23 %** |

Constats :
- Le seuil allonge peu les parties, environ un tour pour deux points. Au-delà de 64 à deux joueurs, les nulles remontent, par le palier de score.
- Le trésor et la force du Guetteur-planeur n'aident pas les Vents-Errants. Leur faiblesse est économique : +1 vivre par tour dans leur capitale suffit.

Valeurs retenues, à appliquer sur les règles 5 :

| Donnée | Règles 5 | Retenu |
|---|---|---|
| Seuil de points à 2 / 3 / 4 joueurs | 58 / 54 / 56 | **64 / 63 / 65** |
| Revenu de la capitale des Vents-Errants | bonus de capitale +2 | **+3** (un vivre de plus) |
| Trésor des Vents-Errants, Guetteur-planeur | 16 ; 6 PV, attaque 2 | inchangés |

Texte d'aide ajusté (`aide_clans_texte`, Vents-Errants).

Confirmation de S3 (graine 9, 1 200 parties par format) : 25,6 / 25,5 / 25,7 tours ; 3 / 2 / 1 % de nulles ; à deux, 50/51/43/50 % ; à quatre, 26/25/23/24 %. Toutes les cibles sont tenues.
