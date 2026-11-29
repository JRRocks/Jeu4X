# L'adversaire de l'application

> Tenu par Claude, session S3. Pour S1, qui l'appelle depuis le pont JNI. Code : `moteur/ia/src/adversaire.rs`.

## L'appel

```rust
ia::adversaire::jouer_tour(&partie, Niveau::depuis_u8(n)) -> Vec<Action>
ia::adversaire::jouer_tour_numeros(&partie, Niveau::depuis_u8(n)) -> Vec<u32>   // pour le pont
```

- Rend tout le tour du joueur courant, fin du tour comprise, sans toucher à `partie`.
  L'application applique les actions une à une (et peut les montrer).
- Même état, même niveau : mêmes actions (aucune horloge, aucun hasard extérieur).
- Aucune triche (VE-049) : l'IA ne lit que `partie.vue(joueur)`, c'est-à-dire ce que voit le
  joueur, plus les scores publics, et ne joue que des actions de `actions_permises()`.
- Mode spectateur (IA contre IA) : appeler `jouer_tour` à chaque place, avec le niveau voulu.

## Les niveaux

| `n` | Niveau | Ce qu'il fait | Force (100 parties par paire) | Temps par tour sur PC |
|---|---|---|---|---|
| 0 | facile | l'IA en service, distraite une décision sur trois (action permise au hasard) | battu par tous les autres | ≈ 2 ms |
| 1 | normal | l'IA en service de la galerie, avec le caractère de son clan | bat l'adversaire provisoire de S1 | ≈ 3 ms, 20 ms au pire |
| 2 | difficile | le tour préparé en entier (IA-005) : les 6 meilleurs débuts de tour sont joués en pensée jusqu'au bout du tour, on garde le meilleur | 73 % contre normal, 90 % contre l'adversaire provisoire (60 parties) | ≈ 55 ms, 0,6 s au pire |

Sur un téléphone, compter quelques fois plus lent qu'un PC : le niveau difficile devrait rester
sous 2 à 3 secondes au pire. **Non mesuré sur téléphone.**

## Le caractère par clan (IA-008)

Choisi tout seul d'après `reglages.clans[joueur courant]`, aux trois niveaux :

| Clan | Caractère |
|---|---|
| Crocs-Rouges | cherche le combat et les villes adverses |
| Murailliers | garde son armée et soigne ses villes |
| Veilleurs d'Astres | vise les points et le revenu |
| Vents-Errants | explore et rallie plus |

Réglage dans `moteur/ia/src/caractere.rs`.
