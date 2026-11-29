# Page « Progrès de l'IA »

> Session 4, 2026-11-29 (D-25, D-38 ; idées DO-005 à DO-007). Page web statique, sans
> bibliothèque ni service extérieur, qui lit les résultats des tournois entre IA.

## Ce qu'elle montre

- En bref : la meilleure IA du dernier tournoi, sa note, le nombre de parties et de versions essayées.
- La meilleure IA de chaque tournoi : une courbe de sa note Elo (l'IA au hasard vaut 1000 dans chaque tournoi).
- Le classement du tournoi choisi (barres et tableau), le face-à-face entre IA, l'équilibre des clans si le tournoi le donne, la liste des tournois.
- Palette « Jour franc » et « Nuit » de S6 ; elle suit le mode sombre du téléphone (D-33).

Aucune donnée de joueur : seulement des parties IA contre IA (D-25).

## Fichiers

| Fichier | Rôle |
|---|---|
| `index.html`, `style.css`, `app.js` | La page |
| `tournois/index.json` | Listes, du plus ancien au plus récent : `{"format": "jeu4x-tournois-index 1", "tournois": [...], "equilibres": [...]}` |
| `tournois/*.json` | Un tournoi par fichier, format ci-dessous |
| `maj.py` | Régénère l'index, vérifie les fichiers, convertit un rapport Markdown de S3 en JSON |
| `test_maj.py` | Tests de `maj.py` |

## Format d'un tournoi : `jeu4x-tournoi 1`

```json
{"format": "jeu4x-tournoi 1", "date": "2026-11-29", "regles": 3,
 "commande": "cargo run --release -p ia -- tournoi …",
 "reglages": {"joueurs": 2, "taille": 11, "limite_tours": 80},
 "parties_par_paire": 200, "parties": 600, "forfaits": 0,
 "ia": [{"nom": "utilite-r3-v1", "description": "…", "elo": 2077, "points": 0.798, "sorte": "galerie"}],
 "face_a_face": [{"a": "utilite-r3-v1", "b": "simple-r3", "victoires": 119, "egalites": 0, "defaites": 81}],
 "tours_moyens": 34.2,
 "actions_par_partie": 92.6,
 "clans": [{"clan": 0, "parties": 300, "victoires": 160}]}
```

Obligatoires : `format`, `date`, `regles`, `ia` (avec `nom` et `elo` pour chacune). Le reste est
facultatif : la page cache ce qui manque. `points` va de 0 à 1. `clan` : 0 Crocs-Rouges,
1 Murailliers, 2 Veilleurs d'Astres, 3 Vents-Errants (ordre du moteur). Un face-à-face n'a besoin
que d'un sens : la page déduit l'autre.

## Format d'un équilibre : `jeu4x-equilibre 1`

Repris tel quel du type « equilibre » du terrain d'essai, plus la date :
`{"format": "jeu4x-equilibre 1", "date": "…", "regles": 3, "ia": "nom", "formats": [{"joueurs": 2, "parties": 200, "tours_moyenne": 31.4, "clans": [{"clan": 0, "jouees": 100, "victoires_pct": 54}], …}]}`.

## Remettre la page à jour en une commande

```sh
python3 outils/tableau-ia/maj.py tout            # lit docs/ia/resultats/ (JSON de S3)
python3 outils/tableau-ia/maj.py tout <dossier>  # ou un autre dossier
```

Importe tous les fichiers `tournoi` et `equilibre`, puis vérifie tout et régénère l'index. S3
réécrit ses fichiers sous le même nom à chaque nouvelle IA : un contenu inchangé depuis le dernier
import est laissé tel quel ; un contenu nouveau devient un nouveau tournoi daté du jour, pour que la
courbe garde l'historique. Les fichiers `galerie` sont ignorés. Source à jour : faire d'abord
`git fetch origin s3-ia` puis extraire `docs/ia/resultats/` (ou lancer la commande sur une copie de
`s3-ia`).

## Ajouter un tournoi à la main

1. Le terrain d'essai de S3 écrit son propre JSON (`tournoi --json`, `duree --json`, rangés
   dans `docs/ia/resultats/` sur `s3-ia`, sans date). On le convertit au format de la page, en
   ajoutant la date : `python3 outils/tableau-ia/maj.py importer-json --date AAAA-MM-JJ f.json`.
   Un fichier `duree` (type « equilibre ») devient un fichier `jeu4x-equilibre 1` : la page
   affiche l'équilibre des clans du plus récent. À défaut de JSON, on convertit un rapport
   Markdown : `python3 outils/tableau-ia/maj.py importer rapport.md`.
2. Ranger le fichier dans `tournois/`, puis `python3 outils/tableau-ia/maj.py verifier`
   (régénère l'index et contrôle chaque fichier).
3. Pousser. L'ordre de l'index se corrige à la main si besoin ; `maj.py` le garde.

Les quatre premiers tournois (27/11/2026) viennent des rapports de S3 (`docs/ia/tournois/`) ; le cinquième (29/11/2026) de son `tournoi.json` (`s3-ia`, a93df03), avec les niveaux de l'application.

## Essayer en local

Le navigateur refuse de lire les fichiers JSON quand on ouvre `index.html` directement.
Servir le dossier : `cd outils/tableau-ia && python3 -m http.server 8000`, puis ouvrir
`http://localhost:8000`.

## Mettre en ligne sur GitHub Pages (à faire par l'utilisateur)

GitHub Pages ne publie directement que la racine d'une branche ou son dossier `docs/`. La page est
dans `outils/tableau-ia/`, et GitHub Actions ne sert qu'aux tests (D-15). Deux façons :

- **A. Recommandée** : la session maître copie le dossier dans une branche `pages` à la racine
  (commande `git subtree split --prefix outils/tableau-ia -b pages` puis push de `pages`). Dans
  GitHub : *Settings → Pages → Build and deployment → Deploy from a branch*, branche `pages`,
  dossier `/ (root)`. Adresse : `https://jrrocks.github.io/Jeu4X/`. À refaire après chaque nouveau
  tournoi.
- **B.** Si l'utilisateur accepte qu'Actions serve aussi à publier (révision de D-15), un petit
  workflow « Pages » publie le dossier à chaque push sur `main`, sans geste à la main.

Vérifié : rendu à 390 px et 1000 px de large, de jour et de nuit, sans défilement horizontal ni
erreur dans la console (Chromium, 2026-11-29). Non vérifié : sur un vrai téléphone, et en ligne.
