# Tournoi des IA

Commande : `cargo run --release -p ia -- tournoi --ia hasard-r5,simple-r5,utilite-r5-v1,utilite-r5-v8,facile,normal,difficile --parties 100 --graine 1 --taille 11`

Règles version 5 ; plateau 11×11, 2 joueurs, limite 80 tours. 100 parties par paire, chaque carte jouée des deux côtés ; 2100 parties en tout, 0 forfait(s).

## Classement

Elo ajusté sur toutes les parties (Bradley-Terry), ancré à 1000 pour la première IA de la liste.

| Rang | IA | Elo | Points | Description |
|---|---|---|---|---|
| 1 | utilite-r5-v8 | 2343 | 83.0 % | utilité : issue 73645, mon score 103, meilleur score adverse -59, vivres 6, revenu 23, mon armée 15, armée adverse vue -8, mes villes 281, approche 8, exploration 2, prêtes à rallier 128, danger de nuit -20, approche des antres 1 |
| 2 | difficile | 2340 | 82.7 % | adversaire de l'application, niveau 2 (difficile), avec caractère de clan |
| 3 | normal | 2137 | 62.2 % | adversaire de l'application, niveau 1 (normal), avec caractère de clan |
| 4 | utilite-r5-v1 | 2120 | 60.3 % | utilité : issue 57899, mon score 113, meilleur score adverse -55, vivres 4, revenu 19, mon armée 13, armée adverse vue -4, mes villes 185, approche 6, exploration 1, prêtes à rallier 138 |
| 5 | simple-r5 | 1904 | 39.3 % | adversaire provisoire des règles (S1) |
| 6 | facile | 1673 | 22.5 % | adversaire de l'application, niveau 0 (facile), avec caractère de clan |
| 7 | hasard-r5 | 1000 | 0.0 % | au hasard |

## Face à face

Victoires-égalités-défaites de l'IA de la ligne contre celle de la colonne.

|  | utilite-r5-v8 | difficile | normal | utilite-r5-v1 | simple-r5 | facile | hasard-r5 |
|---|---|---|---|---|---|---|---|
| utilite-r5-v8 | — | 49-0-51 | 80-0-20 | 81-0-19 | 91-0-9 | 97-0-3 | 100-0-0 |
| difficile | 51-0-49 | — | 79-0-21 | 78-0-22 | 90-0-10 | 98-0-2 | 100-0-0 |
| normal | 20-0-80 | 21-0-79 | — | 54-0-46 | 82-0-18 | 96-0-4 | 100-0-0 |
| utilite-r5-v1 | 19-0-81 | 22-0-78 | 46-0-54 | — | 78-0-22 | 97-0-3 | 100-0-0 |
| simple-r5 | 9-0-91 | 10-0-90 | 18-0-82 | 22-0-78 | — | 77-0-23 | 100-0-0 |
| facile | 3-0-97 | 2-0-98 | 4-0-96 | 3-0-97 | 23-0-77 | — | 100-0-0 |
| hasard-r5 | 0-0-100 | 0-0-100 | 0-0-100 | 0-0-100 | 0-0-100 | 0-0-100 | — |

## Vitesse (seule partie qui varie d'une machine à l'autre)

2100 parties, 589465 actions, en 91.54 s sur 4 fils : 23 parties/s.

Toutes les parties sont rejouables : `cargo run --release -p ia -- rejouer target/nuit.txt`.
