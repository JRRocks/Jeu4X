# Journal de la session 3 : IA évolutive

> Entrée la plus récente en haut. Gabarit de `docs/JOURNAL.md`.

## 2026-11-29 · Règles 6 : IA requalifiée, équilibre final dans les cibles

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (règles 6, équilibre avec la nuit de S2 38ba020)
- **Réalisé** :
  - Variante f1 de S2 confirmée sur une copie (graine 9) avant son intégration.
  - Galerie des règles 6 : `utilite-r6-v1` admise (79,2 % contre `simple-r6`), puis `utilite-r6-v2`, l'IA de nuit, admise et en service (78,3 % contre v1).
  - Résultats JSON et rapports mis à jour.
- **Vérifications** :
  - `cargo test --release --workspace` vert, avec les 200 parties automatiques de S1.
  - Équilibre (1 200 parties par format) : 25,2 à 25,6 tours en moyenne ; 1 à 3 % de nulles ; victoires à deux de 44 à 56 % selon le clan ; à 4 joueurs, de 23 à 29 %.
  - Tournoi des niveaux : difficile contre normal 76-4-20, normal contre facile 96-0-4. Le difficile fait jeu égal avec la même IA sans préparation (50-3-47), comme attendu.
- **Non vérifié sur téléphone** : le temps de réflexion des niveaux.

## 2026-11-29 · IA de nuit admise, niveaux réespacés

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Réalisé** :
  - Évolution courte des poids, à critères 5 (nuit) : 25 générations, 24 minutes sur le PC de session. Elle donne `utilite-r5-v8`, admise et en service : 78,7 % contre `utilite-r5-v1`, 85,5 % contre `simple-r5`, 99,8 % contre le hasard, sur 400 parties.
  - Avec une IA aussi forte, le tour préparé n'ajoutait plus rien : le difficile ne gagnait que 51 % contre la même IA sans préparation. Le niveau normal prend donc maintenant l'IA admise juste avant l'IA en service (`ia_du_niveau`).
  - Notice de l'adversaire mise à jour ; nouveau rapport d'équilibre de nuit.
- **Décisions** : développeur, normal = l'IA admise juste avant l'IA en service, pour garder trois niveaux espacés.
- **Vérifications** :
  - Tournoi des niveaux : 2 100 parties rejouées et conformes. Difficile contre normal : 79 parties gagnées sur 100. Normal contre facile : 96 sur 100.
  - `chrono` sur PC : normal 30 ms au pire, difficile 64 ms au pire.
  - Équilibre (1 200 parties par format) : 0 % de nulles, 21,6 à 22,6 tours, sous la cible de 25. À deux, les victoires sont de 54/58/51/37 % : les Vents-Errants passent sous 40 %. Transmis à S2.
  - Tests `ia` verts.

## 2026-11-29 · IA requalifiée pour les règles 5 (la nuit)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (0d35053, règles 5)
- **Réalisé** :
  - Galerie des règles 5 : `hasard-r5`, `simple-r5`, puis `utilite-r5-v1` (les poids de `utilite-r4-v1`), admise avec 74,5 % contre `simple-r5` et 99,8 % contre le hasard, sur 400 parties.
  - Critères version 5 : ceux de la version 3, plus le danger de nuit (monstres vus à 3 cases ou moins, unités hors ville près d'un antre quand la nuit tombe) et l'approche des antres de jour, pour aller les combler.
  - Caractère de nuit : les Crocs-Rouges craignent deux fois moins les monstres et les Murailliers une fois et demie plus (`nuit.md`, § 6).
- **Vérifications** :
  - Candidates à critères de nuit, sur 200 à 600 parties : avec le danger seul, 52,5 à 55 % contre v1 ; dès qu'elles visent les antres, 36 à 48 %. Aucune n'est admise : combler les antres coûte plus qu'il ne rapporte avec ces poids.
  - Tests `ia` verts.
- **Prochaine étape** : une courte évolution des poids à partir des critères de nuit, en cours.

## 2026-11-29 · IA requalifiée pour les règles 4 (équilibre V1)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (19e4c2f, règles 4)
- **Réalisé** :
  - Galerie des règles 4 : `hasard-r4`, `simple-r4`, puis `utilite-r4-v1` (les poids de `utilite-r3-v3`), admise avec 75 % contre `simple-r4` et 99,8 % contre le hasard, sur 400 parties.
  - Secours d'`ia_en_service` : après un changement de règles, l'IA reprend la dernière IA à utilité au lieu du hasard, ce qui évite le plantage de la CI de S1 constaté ce matin.
  - Résultats pour S4 : `equilibre.json`, `tournoi.json` et `galerie.json`.
  - Rapport d'équilibre : `equilibre/2026-11-29-equilibre-v1.md`.
- **Vérifications** :
  - `cargo test --release --workspace` est vert, test des 200 parties automatiques de S1 compris.
  - Équilibre identique à mon essai sur copie : victoires 47/52/49/44 % à deux, 4 à 5 % de nulles, environ 26 tours.
  - Tournoi : 1 500 parties rejouées et conformes.

## 2026-11-29 · Niveau difficile plus rapide, équilibre V1 de S2 confirmé

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (f3c3b0a)
- **Réalisé** :
  - Le niveau difficile a un budget de 2 500 états notés par tour, sans horloge, pour tenir dans les 200 ms environ demandés par S1 sur téléphone.
  - Les joueurs de niveau sont refaits une fois par tour dans les tournois, comme dans l'application.
  - Le tournoi des niveaux est refait, avec son `tournoi.json`.
  - J'ai confirmé l'équilibre V1 de S2 (d7b7c63) sur une copie : 1 200 parties par format, graine 5. À deux joueurs, 47/52/49/44 % et 4 % de nulles. À 3 joueurs, 5 % de nulles. À 4 joueurs, 4 %. Environ 26 à 27 tours.
- **Vérifications** :
  - `cargo test --release -p ia` est vert (27 tests).
  - Tournoi : 2 100 parties rejouées et conformes. Le difficile gagne 66 parties sur 100 contre le normal.
  - `chrono` sur PC : difficile 14 à 19 ms par tour en moyenne, 55 ms au pire ; normal 28 ms au pire.
- **Non vérifié sur téléphone** : le temps réel des niveaux.

## 2026-11-29 · Phase D-38 : trois niveaux, tour préparé, caractère par clan, JSON

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `main` (plan `docs/VERSION-COMPLETE.md`) et de `s1-environnement`
- **Objectif** : la part IA de la version complète (D-38).
- **Réalisé** :
  - Niveaux facile, normal et difficile ; le difficile prépare son tour en entier (IA-005).
  - Caractère par clan (IA-008), dans `caractere.rs`.
  - Critères version 4, plusieurs versions de critères pouvant coexister dans la galerie.
  - Profils `niveau/n` pour faire jouer les niveaux en tournoi.
  - Sorties JSON des commandes `tournoi`, `duree` et `galerie`, pour S4.
  - Tournois répartis de façon entrelacée sur les fils.
  - Notice de l'adversaire : `docs/ia/adversaire.md`.
- **Décisions** :
  - Le niveau facile est l'IA en service distraite une décision sur trois, et non l'IA au hasard. Choix le plus fidèle à VE-049 : pas de triche, une vraie IA.
  - Le difficile essaie en pensée les 6 meilleurs débuts de tour.
- **Vérifications** :
  - `cargo test --release -p ia` vert (27 tests).
  - Tournoi des niveaux : 2 100 parties, toutes rejouées et conformes. Le difficile marque 89 % des points ; il bat le normal 77 parties sur 100 et l'adversaire provisoire de S1 92 sur 100.
  - Temps sur PC (`chrono`) : difficile 50 à 62 ms par tour en moyenne, 0,6 s au pire à 4 joueurs.
  - Équilibre (`duree`, 400 parties à 2 et 4 joueurs, IA sans caractère) : 3 % de nulles, environ 25 tours. Les Veilleurs d'Astres gagnent 78 % à deux, les Vents-Errants 33 % : signalé à S2 comme réglage de règles.
- **Non vérifié sur téléphone** : le temps du niveau difficile (estimé à 2 ou 3 s au pire).
- **Problèmes et dette** : le caractère de clan ne corrige pas l'écart entre clans de façon stable (il dépend du niveau et varie de ±10 points sur 200 parties).
- **Prochaine étape** : réglages de S2 à rejouer ; signaler la version à S1 ; IA de la nuit quand S2 aura écrit ses règles.

## 2026-11-27 · Réglage de durée de S2 intégré, nouvelle IA en service

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (30f0f6d, réglage de durée de S2)
- **Réalisé** : j'ai fait les essais 1 à 3 des réglages de S2 (`docs/ia/equilibre/`). Avec le réglage retenu, codé par S1, `terrain duree` redonne exactement les chiffres de l'essai 3. `utilite-r3-v3`, issue de l'évolution courte, est admise sous ces règles et passe en service : 60,2 % contre `utilite-r3-v1`, 68,3 % contre `simple-r3`, 99,5 % contre le hasard, sur 400 parties. Rapport du tournoi : `tournois/2026-11-27-regles-3-reglage-duree.md`.
- **Vérifications** : `cargo test --release --workspace` est vert (24 tests `ia`, 30 tests `regles`). Rejeu : 2 000 parties sur 2 000 conformes. `chrono` : 2,5 ms par tour en moyenne, 28 ms au pire à 4 joueurs (PC).
- **Non vérifié sur téléphone** : le temps de réflexion réel.
- **Prochaine étape** : attendre les retours de jeu de l'utilisateur (IA-005 ensuite, sur consigne).

## 2026-11-27 · Mesures d'équilibre pour S2 (durée des parties)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Réalisé** : `moteur/ia/src/mesures.rs` et la commande `terrain duree`. La même IA joue à toutes les places, et les clans tournent pour occuper chaque place. Le rapport donne la durée, la façon dont la partie finit, les victoires par clan et par place, et les points et villes du gagnant. Rapport de référence : `docs/ia/equilibre/2026-11-27-reference.md`, sur 200 parties par format, avec `utilite-r3-v1` puis `simple-r3`.
- **Résultat** : 8 à 10 tours en moyenne, 86 à 98 % des parties gagnées au seuil, et à deux, 64 % de victoires pour le premier joueur.
- **Vérifications** : tests `ia` verts (24 tests).
- **Prochaine étape** : attendre les réglages proposés par S2 ; deux ou trois essais au plus.

## 2026-11-27 · Évolution courte des poids (IA-003)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Réalisé** : `moteur/ia/src/evolution.rs` et la commande `terrain evoluer`, une stratégie (1 + λ) reproductible par graine. J'ai fait deux essais. Le premier dure 73 s (25 générations, 40 parties) et donne `utilite-r3-v2`. Le second dure 218 s (30 générations, 100 parties) et donne `utilite-r3-v3`.
- **Vérifications** : validation sur 400 parties. `utilite-r3-v2` marque 61,5 % des points contre `simple-r3` et 52,7 % contre v1 : refusée. `utilite-r3-v3` marque 66 % contre `simple-r3` et 54 % contre v1 : refusée, car 55 % sont exigés. `utilite-r3-v1` reste en service. Tests `ia` verts.
- **Prochaine étape** : attendre les retours de S1 sur le branchement ; une IA qui prépare son tour entier (IA-005) donnerait un vrai saut de niveau.

## 2026-11-27 · IA pour les règles V1 complètes (règles 3)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (0fa9c01)
- **Réalisé** : critères version 3, onze au total : issue, score D-28, meilleur score adverse, vivres, revenu, armée, armée adverse vue, villes, approche des buts, exploration, unités prêtes à rallier. Ils sont lus sur la vue du joueur. Nouvelle référence `simple`, l'adversaire provisoire de S1 (`regles::ia_simple`). `utilite-r3-v1` est admise et en service : 59,5 % contre `simple-r3`, 100 % contre le hasard. Nouvelle commande `terrain chrono` pour le temps de réflexion. Rapport : `tournois/2026-11-27-regles-3.md`.
- **Vérifications** : `cargo test --release --workspace` est vert (21 tests `ia`, 30 tests `regles`). Rejeu : 600 parties sur 600 conformes. `chrono` (PC, 10 parties par format) : 1 à 2 ms par tour en moyenne, 7,5 ms au pire.
- **Non vérifié sur téléphone** : le temps de réflexion réel ; il devrait rester bien en dessous d'une seconde.
- **Problèmes et dette** : les parties durent environ 10 tours au lieu des 25 à 35 visés par S2 ; c'est un point d'équilibre des règles, à remonter à la session maître.
- **Prochaine étape** : courte évolution automatique des poids (IA-003) contre `simple-r3`.

## 2026-11-27 · IA adaptée aux règles 2 (étape a de S1)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `s1-environnement` (99595a6)
- **Réalisé** : critères version 2, calculés sur la vue du joueur (brouillard respecté) : score provisoire, meilleur score adverse, exploration, menace sur les villes adverses connues. Les tournois et les archives acceptent N scores. Les profils faits pour d'autres règles sont gardés dans la galerie mais ne jouent plus. Galerie : `hasard-r2`, puis `utilite-r2-v1` admise (74,3 % des points). Le rapport est dans `tournois/2026-11-27-regles-2.md`.
- **Vérifications** : `cargo test --release --workspace` est vert (21 tests `ia`, 32 tests `regles`). Rejeu : 200 parties sur 200 conformes.
- **Problèmes et dette** : avec le score provisoire (cases découvertes), environ la moitié des parties finissent à égalité ; les tests comptent donc les points. Le classement n'aura de sens qu'avec la victoire D-28 (étape e).
- **Prochaine étape** : étape b de S1 (villes et vivres).

## 2026-11-27 · Adversaire à brancher dans l'application (D-34), version 0

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : consigne D-34 : un adversaire jouable complet, une fonction simple pour S1.
- **Réalisé** : `moteur/ia/src/adversaire.rs` : `jouer_tour(&Partie, Niveau) -> Vec<Action>` et `jouer_tour_numeros(...) -> Vec<u32>`, avec deux niveaux, facile (hasard) et normal (l'IA en service de la galerie, incluse à la compilation). La fonction ne modifie pas l'état reçu et rend le tour entier, fin du tour comprise.
- **Vérifications** : `cargo test --release -p ia` est vert (22 tests). Des parties IA contre IA vont au bout ; le niveau normal bat le niveau facile (au moins 32 parties sur 40) ; même état, mêmes actions.
- **Problèmes et dette** : règles V1 pas encore poussées par S1 (dernier commit de `s1-environnement` : 1eaba62) ; les critères de l'IA suivront.
- **Prochaine étape** : fusionner `s1-environnement` dès que les règles V1 arrivent, puis adapter les critères (villes, combats, avancées, capitale, points).

## 2026-11-27 · Mission 2 : terrain d'essai des IA et première IA

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`, après fusion de `main` et de `s1-environnement`
- **Objectif** : IA-001, IA-002, IA-004 en code, sans rien d'affiché (D-24, D-29).
- **Réalisé** : bibliothèque Rust `moteur/ia` et commande `terrain` (tournoi, rejouer, valider, galerie). Une IA au hasard et une IA à utilité. Classement Elo, ajusté d'un coup sur toutes les parties. Archive des replays d'un tournoi avec rejeu de contrôle. Galerie et candidates, avec la règle « au moins 55 % contre l'IA en service et au moins 50 % contre chaque ancienne ». `utilite-v1` est admise et en service ; `utilite-v2` et `utilite-recul` sont refusées. Le rapport du premier tournoi est dans `docs/ia/tournois/`, la notice dans `docs/ia/terrain-d-essai.md`. Dans l'espace Cargo, j'ai seulement ajouté le membre `ia` (et `Cargo.lock` en conséquence) ; `moteur/regles` n'a pas été touché.
- **Décisions** : développeur : l'archive des replays n'est pas versionnée, elle se refait avec la même graine.
- **Vérifications** : `cargo test --release --workspace` est vert (18 tests `ia`, 21 tests `regles`). L'IA à utilité gagne 180 parties sur 200 contre le hasard. Les 1 200 parties du tournoi ont été rejouées et sont conformes. Les codes de sortie de `valider` sont vérifiés (0 pour une IA admise, 1 pour une IA refusée). Contrôle `depot-public` fait.
- **Non vérifié sur téléphone** : sans objet, l'IA ne tourne pas encore dans l'application.
- **Problèmes et dette** : `clippy` signale deux boucles indexées dans `main.rs` (style). Les règles actuelles sont sans interaction entre joueurs : l'IA à utilité y est presque parfaite, il faut les règles V1 pour aller plus loin.
- **Prochaine étape** : attendre les règles V1, puis ajouter les critères, la planification du tour (IA-005) et l'évolution des poids (IA-003).

## 2026-11-27 · Fichier de tri pour la page à cocher

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : consigne de la session maître : `catalogue.json` pour la page de tri sur téléphone.
- **Réalisé** : 19 idées en 4 groupes. Recommandations : 8 à garder (IA-001 à IA-008), 9 pour plus tard, 2 à jeter (IA-018, IA-019). Une question sur la location de puissance de calcul. La question sur l'envoi des parties est fusionnée avec celle de S4.
- **Vérifications** : `python3 -m json.tool` valide ; longueurs des titres et résumés contrôlées ; contrôle `depot-public`.
- **Prochaine étape** : attendre le tri.

## 2026-11-27 · Sources vérifiées une à une

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : consigne de la session maître : sources réellement consultées (règle 8).
- **Réalisé** : 24 sources ouvertes (par un sous-agent, pages lues le 2026-11-27). 19 tenaient telles quelles. 3 ont été corrigées : le titre de l'article de Justesen et al. ; le résultat de Tribes, où RHEA est première et MCTS troisième ; LiteRT, qui succède à TensorFlow Lite et n'en est pas un renommage. Une source n'a pas pu être vérifiée : le quota GPU de Kaggle, pour lequel aucun chiffre officiel n'a été trouvé. Une affirmation sans source a été retirée de l'étude et du catalogue : la mention d'AlphaGo. Ajouts : EvoTorch, ainsi que les conditions d'usage de GitHub Actions dans les garde-fous.
- **Décisions** : aucune.
- **Vérifications** : contrôle `depot-public`.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : OpenReview, Science, MIT Press et Springer refusent la lecture automatique ; ces notices ont été lues par Crossref ou par une page miroir.
- **Prochaine étape** : attendre le tri de l'utilisateur.

## 2026-11-27 · Les cas ouverts dans l'architecture (brouillard, hasard, taille)

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : consigne de la session maître : couvrir les deux cas là où ils changent l'architecture.
- **Réalisé** : `architecture.md`, § 7 : information complète ou brouillard, combats avec ou sans hasard, taille de carte et nombre de joueurs.
- **Décisions** : aucune.
- **Vérifications** : contrôle `depot-public`. Les multiplicateurs de coût sont des estimations.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : aucun nouveau.
- **Prochaine étape** : attendre le tri de l'utilisateur.

## 2026-11-27 · Étude de l'IA : méthodes, architecture, catalogue

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : terminer l'étape A de la mission.
- **Réalisé** : `etude.md` (14 méthodes notées, lieux d'apprentissage, contraintes du téléphone, garde-fous, feuille de route R0 à R6) ; `architecture.md` ; `besoins-donnees.md` pour S4 ; `catalogue.md` (IA-001 à IA-019) ; `sources.md` complété.
- **Décisions** : aucune (propositions seulement).
- **Vérifications** : contrôle `depot-public` sans signalement. Aucun essai de calcul : temps d'inférence et coûts d'entraînement sont des estimations.
- **Non vérifié sur téléphone** : temps d'évaluation d'un réseau sur un téléphone moyen (estimé 5 à 20 ms).
- **Problèmes et dette** : sources citées de mémoire, liens à revérifier.
- **Prochaine étape** : attendre le tri de l'utilisateur et le choix de technologie (S1).

## 2026-11-27 · Ce que les règles du jeu doivent offrir à l'IA

- **Auteur** : Claude, session S3
- **Branche et commit** : `s3-ia`
- **Objectif** : livrer en priorité `besoins-moteur.md` pour la comparaison des technologies (session 1).
- **Réalisé** : `besoins-moteur.md` (11 exigences, interface minimale, tableau des langages, recommandation : règles dans un module à part, de préférence en Rust) ; `sources.md` amorcé.
- **Décisions** : aucune (propositions seulement).
- **Vérifications** : aucune mesure ; les vitesses sont des cibles à vérifier sur le premier prototype.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : sources citées de mémoire, liens à revérifier pendant l'étude.
- **Prochaine étape** : rapport à la session maître, puis la suite de l'étude (`etude.md`, `architecture.md`, `besoins-donnees.md`, `catalogue.md`) si elle le confirme.
