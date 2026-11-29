# Journal de la session 4 : regroupement des données

> Entrée la plus récente en haut. On ne réécrit pas le passé : une erreur se corrige par une nouvelle entrée.

---

## 2026-11-29 · Règles 6 sur la page

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Réalisé** : import de `docs/ia/resultats/` (`s3-ia`, b867f09) : tournoi et équilibre en règles 6 (`utilite-r6-v2` en service). Les séries précédentes restent.
- **Vérifications** : `maj.py tout` sans erreur ; page rendue sans erreur à 390 et 1000 px, jour et nuit.
- **Prochaine étape** : réimporter au prochain fichier de S3.

## 2026-11-29 · Règles 5 (la nuit) sur la page

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Réalisé** : import de `docs/ia/resultats/` (`s3-ia`, 836066e) : tournoi en règles 5 (7 IA, `utilite-r5-v8` en tête à 2343, devant `difficile` à 2340) et équilibre en règles 5 (environ 22 tours, quasiment plus de nulles). Les séries en règles 3 et 4 restent.
- **Vérifications** : `maj.py tout` : 2 nouveaux fichiers, 9 en tout, 0 en erreur ; page rendue sans erreur à 390 et 1000 px, jour et nuit.
- **Prochaine étape** : réimporter au prochain fichier de S3.

## 2026-11-29 · Règles 4 et premier équilibre des clans sur la page

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : importer `docs/ia/resultats/` de S3 (`s3-ia`, 23d9be8) : tournoi en règles 4 et premier fichier d'équilibre.
- **Réalisé** : la version des règles entre dans le nom des fichiers importés (`…-tournoi-r3.json`, `…-tournoi-r4.json`), pour qu'un tournoi en règles 4 ne remplace pas celui en règles 3 du même jour ; fichier du 29/11 renommé en conséquence. Section « Équilibre des clans » : clans donnés par leur nom (format de S3) reconnus, fins de partie affichées, trait vertical à la part égale (1 sur le nombre de joueurs).
- **Vérifications** : 8 tests de `maj.py` OK (dont le cas « même nom, autres règles ») ; page à 390 et 1000 px, jour et nuit, sans erreur.
- **Problèmes et dette** : aucun.
- **Prochaine étape** : réimporter à chaque nouveau fichier de S3.

## 2026-11-29 · Premier tournoi JSON de S3 sur la page

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : importer `docs/ia/resultats/` de S3 (`s3-ia`, a93df03).
- **Réalisé** : `tournoi.json` importé (7 IA, des niveaux de l'application au hasard ; « difficile » en tête à 2320). `maj.py tout` revu : comme S3 réécrit ses fichiers sous le même nom, un contenu inchangé est ignoré et un contenu nouveau devient un tournoi daté du jour (l'historique reste). Axe de la courbe en « n° 1… » quand la place manque.
- **Vérifications** : 8 tests de `maj.py` OK ; second `tout` sur les mêmes fichiers : rien de neuf ; page à 390 et 1000 px, jour et nuit, sans erreur ni chevauchement d'étiquettes.
- **Problèmes et dette** : le fichier d'équilibre des clans viendra après le réglage S2-S3.
- **Prochaine étape** : réimporter à chaque nouvelle IA admise par S3.

## 2026-11-29 · Carnet branché par S1

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : noter le retour de S1.
- **Réalisé** : S1 a branché `:donnees` sur `s1-environnement` (Gradle, `:donnees:test` en CI) ; chaque partie finie ou abandonnée entre au carnet, IA notée `utilite-r3-v3_n<niveau>` ; export et import `.jeu4x` dans l'écran Carnet ; revue coup par coup par rejeu des actions. Le texte `jeu4x-replay` n'est pas encore exposé par JNI (champ `replay` à null).
- **Vérifications** : aucune de mon côté (rapport de S1).
- **Non vérifié sur téléphone** : l'écran Carnet, l'export et l'import.
- **Problèmes et dette** : `replay` à null tant que le pont JNI ne l'expose pas : sans gravité, les actions suffisent à rejouer.
- **Prochaine étape** : attendre les résultats de S3 ou une consigne.

## 2026-11-29 · Mise à jour de la page en une commande

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : demande de la session maître : `maj.py` régénère la page en une commande à partir des JSON de S3. Mise en ligne : D-15 gardée ; la session maître créera la branche `pages` à la livraison.
- **Réalisé** : `maj.py tout [dossier]` (par défaut `docs/ia/resultats/`) : importe les fichiers `tournoi` et `equilibre`, garde la date d'un fichier déjà importé, vérifie, régénère l'index.
- **Vérifications** : 8 tests de `maj.py` OK ; `tout` sur un dossier vide et sans dossier : messages clairs.
- **Problèmes et dette** : `docs/ia/resultats/` n'existe pas encore sur `s3-ia`.
- **Prochaine étape** : attendre S1, S3 ou la session maître.

## 2026-11-29 · La page lit le JSON du terrain d'essai de S3

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : S3 a proposé son propre JSON (types « tournoi » et « equilibre », sans date) ; S1 a demandé l'interface du carnet.
- **Réalisé** : `maj.py importer-json` convertit les deux types au format de la page en ajoutant la date ; nouvelle liste `equilibres` dans l'index ; la page montre l'équilibre des clans du fichier « equilibre » le plus récent. Réponse à S1 : interface déjà envoyée, module poussé.
- **Décisions** : on garde le format de S3 tel quel et on convertit chez S4, plutôt que de lui demander le nôtre.
- **Vérifications** : 7 tests de `maj.py` OK ; page rendue avec un fichier d'équilibre d'essai (retiré ensuite), à 390 et 1000 px, de jour et de nuit, sans erreur.
- **Non vérifié sur téléphone** : la page sur un vrai téléphone.
- **Problèmes et dette** : aucun.
- **Prochaine étape** : importer les premiers résultats de `docs/ia/resultats/` dès qu'ils arrivent.

## 2026-11-29 · Carnet des parties et page « Progrès de l'IA » (D-38)

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche) ; `main` fusionnée dans la branche.
- **Objectif** : consigne de la session maître (D-38) : module `donnees/` (carnet, statistiques, export) et page `outils/tableau-ia/` prête pour GitHub Pages ; note pour la copie sur Drive (D-25).
- **Réalisé** :
  - `donnees/` : module Gradle Kotlin/JVM pur, paquet `fr.jeu4x.donnees` : `PartieJouee`, `Joueur`, `Fin`, `Carnet` (un fichier par partie, écriture atomique, liste, lecture, effacement, export et import sans doublon), `Statistiques` (vues du côté des humains), `FormatCarnet` (format `jeu4x-carnet 1`, documenté dans `docs/donnees/format-carnet.md`) ; 15 tests JUnit.
  - `outils/tableau-ia/` : page statique (tuiles, courbe de la meilleure IA par tournoi, classement, face-à-face, clans, liste des tournois ; palette Jour franc et Nuit de S6), `maj.py` (index, vérification, conversion des rapports Markdown de S3) avec 4 tests, et les 4 tournois de S3 du 27/11 convertis en JSON.
  - `docs/donnees/note-drive.md` : ce que l'utilisateur aura à faire dans la console Google.
- **Décisions** (autonomie D-38, choix les plus fidèles aux décisions existantes) : stockage en fichiers texte plutôt qu'en base SQLite, pour rester en Kotlin pur testable sur la JVM ; ordre des parties par rang d'arrivée plutôt que par heure (minimisation) ; la page reste dans `outils/tableau-ia/` et la mise en ligne passe par une branche `pages` (Actions réservé aux tests, D-15).
- **Vérifications** : `./gradlew :donnees:test` dans une copie de `s1-environnement` avec le module ajouté : 15 tests, 0 échec (mille parties de mille actions : statistiques en 0,6 s). `python3 -m unittest` sur `maj.py` : 4 tests OK. Page rendue par Chromium à 390 et 1000 px, jour et nuit : pas de défilement horizontal, aucune erreur dans la console.
- **Non vérifié sur téléphone** : la page sur un vrai téléphone et en ligne ; le carnet branché dans l'application (S1).
- **Problèmes et dette** : le terrain d'essai de S3 n'écrit pas encore de JSON (option `--json` demandée à S3) ; le module n'est pas encore dans le projet Gradle de S1.
- **Prochaine étape** : branchement par S1 ; premier JSON de tournoi écrit par S3.

## 2026-11-27 · Fichier de tri pour la page à cocher

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : demande de la session maître : `catalogue.json` pour la page de tri sur téléphone.
- **Réalisé** : `docs/donnees/catalogue.json` : 21 idées en 5 groupes, avec recommandation (7 à garder, 13 pour plus tard, 1 à jeter : DO-017) et les 4 questions DO-Q1 à DO-Q4 (DO-Q1 couvre aussi l'envoi des parties demandé par S3).
- **Décisions** : aucune.
- **Vérifications** : `python3 -m json.tool` sans erreur ; longueurs des titres, résumés et libellés contrôlées par script.
- **Non vérifié sur téléphone** : rendu de la page (construite par la session maître).
- **Problèmes et dette** : aucun.
- **Prochaine étape** : attendre le tri groupé.

## 2026-11-27 · Étude revue avec les besoins de l'IA, règles de GitHub Actions

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : demandes de la session maître : confronter les hypothèses à `docs/ia/besoins-donnees.md` (S3, commits a3e1385 et 9c5ecd0) ; vérifier ce que GitHub permet pour les tournois IA contre IA.
- **Réalisé** : `schema-donnees.md` reçoit une section « Revue S3 » : champs `replay_hash`, `checks`, `encoding_version`, `think_time` ajoutés ; renommages `player_id` et `rules_version` ; rythme de jeu relevé jusqu'à 10 parties par jour. Volumes et coûts recalculés dans le schéma, l'étude et la recommandation : 0 € jusqu'à environ 1 000 joueurs, jusqu'à 8 $ par mois à 10 000 joueurs très actifs. IA fantôme ajoutée au volet RGPD. Nouvelle section 7 de l'étude sur GitHub Actions, avec la limite à ne pas franchir.
- **Décisions** : aucune (propositions).
- **Vérifications** : conditions et limites GitHub relues sur les pages officielles le 2026-11-27 (`sources.md`).
- **Non vérifié sur téléphone** : rien (étude).
- **Problèmes et dette** : les seuils anti-abus de GitHub ne sont pas publiés.
- **Prochaine étape** : attendre le tri groupé de l'utilisateur.

## 2026-11-27 · Première étude : où regrouper les parties pour suivre l'IA

- **Auteur** : Claude, session S4
- **Branche et commit** : `s4-donnees` (voir le dernier commit de la branche)
- **Objectif** : mission `docs/donnees/MISSION.md` : quoi regrouper, où, à quel coût, comment voir l'évolution de l'IA, comment les modèles reviennent aux téléphones, recommandation par étapes.
- **Réalisé** : `etude.md` (comparatif de 8 formules), `recommandation.md` (3 étapes), `schema-donnees.md` (replay compact ≈ 2 Ko, volumes), `catalogue.md` (DO-001 à DO-021), `sources.md`.
- **Décisions** : aucune ; propositions seulement (D-11). Hypothèses H1 à H8 écrites dans `schema-donnees.md`.
- **Vérifications** : tarifs relevés sur les pages officielles le 2026-11-27 (`sources.md`) ; chiffres non vérifiés signalés comme tels. Aucun code, aucun compte, aucune dépense.
- **Non vérifié sur téléphone** : rien (étude).
- **Problèmes et dette** : `docs/ia/besoins-donnees.md` (S3) n'existait pas encore (la branche `s3-ia` ne porte encore que `besoins-moteur.md`, dont l'hypothèse de ≈ 1 000 actions par partie confirme H2) : à reprendre dès qu'il arrive.
- **Prochaine étape** : attendre le tri de l'utilisateur et les besoins de S3.
