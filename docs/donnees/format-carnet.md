# Format du carnet des parties : `jeu4x-carnet 1`

> Session 4, 2026-11-29 (DO-001 à DO-003). Code : module `donnees/` (`fr.jeu4x.donnees`).

Texte UTF-8, une information par ligne : une clé, une espace, les valeurs séparées par des espaces.
Le même bloc sert pour un fichier de partie du carnet (`<id>.partie`, sur le téléphone) et, mis
bout à bout, pour un export (`.jeu4x`).

## Fichier d'export

```text
jeu4x-carnet 1
parties 2
partie 1
…
fin-partie
partie 1
…
fin-partie
```

Les parties y sont de la plus ancienne à la plus récente.

## Une partie

```text
partie 1
id 3f2c9a1e-…              lettres, chiffres, « - », « _ » ; 64 au plus ; tiré au hasard
numero 12                  rang d'arrivée dans le carnet (ordre sans heure)
jour 2026-11-29            date au jour près, jamais l'heure
regles 3                   version des règles du moteur
codage 3                   version du codage des actions
graine 42                  graine de la partie (entier signé 64 bits)
taille 11                  côté du plateau
limite 80                  limite de tours
joueur 0 humain 2 -        place, humain|ia, clan (0 à 3), nom de l'IA ou « - »
joueur 1 ia 1 utilite-r3-v1
actions 0 245 0 17 …       numéros d'actions appliqués, dans l'ordre, IA comprises
gagnant 0                  place du gagnant, ou « - »
scores 58 30               score de chaque place, dans l'ordre des places
tours 27
fin VICTOIRE_CAPITALE      VICTOIRE_CAPITALE, VICTOIRE_POINTS, DERNIER_DEBOUT, NULLE, ABANDON
duree 912                  secondes de jeu
replay 8                   facultatif : nombre de lignes du texte jeu4x-replay du moteur qui suit
jeu4x-replay 3
…
fin-partie
```

## Règles de lecture

- `graine`, les réglages et `actions` suffisent pour rejouer la partie avec le moteur de la même
  version des règles ; le bloc `replay` ajoute les empreintes de contrôle du moteur (anti-triche,
  `moteur/regles/src/replay.rs`).
- Une clé inconnue est ignorée : une version plus ancienne du jeu relit un fichier plus récent.
- Un en-tête `jeu4x-carnet` ou `partie` de version plus haute que celle du jeu est refusé.
- Une partie sans `fin-partie`, ou dont un champ obligatoire manque, est refusée ; dans le carnet,
  le fichier est sauté sans empêcher la lecture des autres.
- À l'import, une partie dont l'`id` existe déjà est laissée telle quelle ; les nouvelles prennent
  rang après les parties du carnet.

## Ce que le format ne contient jamais

Nom, compte, adresse e-mail, modèle ou identifiant du téléphone, position, heure précise, texte
libre. Le carnet reste sur le téléphone ; il n'en sort que par l'export que le joueur déclenche.
