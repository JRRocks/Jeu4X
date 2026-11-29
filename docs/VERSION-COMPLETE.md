# Version complète, en autonomie (D-38)

> Plan de travail écrit par la session maître le 2026-11-29. Document de travail : il se supprime quand la version complète est livrée.

L'utilisateur trouve le pas à pas trop lent. Il demande que le jeu aille jusqu'à une version complète et soignée sans validations intermédiaires. Il ne veut être sollicité qu'à la livraison d'une version solide.
Le jeu reste original (D-03) : on garde les mécaniques du genre, et rien n'est copié d'un jeu existant (ni visuels, ni interface, ni textes, ni sons).

## Règles de travail pendant cette phase

1. **Aucune question à l'utilisateur** avant la livraison. Quand un choix n'est pas tranché, prends l'option la plus fidèle aux décisions existantes (D-01 à D-38). Note-la dans ton journal et dans ton rapport final.
2. **Les sessions se parlent directement** pour se coordonner (identifiants transmis dans la consigne de chacune, jamais dans ce dépôt). Écris à la session maître seulement pour un blocage réel ou quand ta part est finie.
3. **Chacun ses dossiers**, sur sa branche :
   - S1 : `app/`, `moteur/regles/`, `moteur/android/`, la CI, `docs/environnement/` ; `s1-environnement` est la branche d'intégration ;
   - S2 : `docs/game-design/` ;
   - S3 : `moteur/ia/` et `docs/ia/` ;
   - S4 : `donnees/` (module à part) et `outils/tableau-ia/`, plus `docs/donnees/` ;
   - S5 : `audio/` et `docs/veille/` ;
   - S6 : `art/` et `docs/direction-artistique/`.
   S1 fusionne les branches des autres dans la sienne. Une valeur de règle à changer passe par S1.
4. **Rien de privé** (dépôt public, skill `depot-public`), aucun secret, et uniquement des ressources faites par nous, ou sous licence CC0 avec la source et la licence notées.
5. **Tests légers mais réels** (D-34) : reproductibilité, parties automatiques sans erreur, et passage à l'émulateur de chaque essai (D-19). GitHub Actions ne sert qu'aux tests (D-15).

## Ce que doit contenir la version complète

| Bloc | Contenu | Qui |
|---|---|---|
| Accueil et menus | Écran d'accueil (Continuer, Nouvelle partie, Défi du jour, Spectateur, Carnet, Réglages, Comment jouer), menu en jeu (reprendre, recommencer, abandonner) | S1, visuels S6 |
| Nouvelle partie | 2 à 4 joueurs, clans, niveau de l'ordinateur (facile, normal, difficile), place de chacun, à plusieurs sur le même téléphone | S1, S3 |
| Partie | Règles de la première version (D-23, D-28, D-30, D-35), annuler un coup tant que rien de caché n'est révélé, recommencer son tour une fois par partie, sauvegarde et reprise automatiques | S1 |
| Interface | Disposition « Pouce » (D-27, maintenue par D-36), icônes 3D, panneaux ville, unité, évolution et combat soignés, résumé de fin de partie | S1, S6 |
| Animations | Déplacement, attaque et dégâts, capture, croissance de ville, construction, changement de tour | S1, effets S6 |
| Son | Bruitages et musique originaux ou CC0, réglables | S5, intégration S1 |
| IA | Trois niveaux sans triche (même information que le joueur, VE-049), caractère par clan (IA-008), tour préparé en entier (IA-005), rapide sur téléphone | S3 |
| Équilibre | Moins de 5 % de nulles, chaque clan entre 40 et 60 % de victoires à deux, parties de 25 à 35 tours entre IA | S2, S3 |
| Défi du jour et code de carte | Carte datée sans réseau, on compare le nombre de tours pour gagner (D-30) ; code de carte à partager et à rejouer | S1 |
| Spectateur et carnet | IA contre IA à regarder, avec un compteur de parties ; carnet des parties jouées, à revoir coup par coup et à exporter dans un fichier | S1, S4, S3 |
| Aide | « Comment jouer » et une première partie guidée | S2 (textes), S1 |
| Image | Icône de l'application et écran de lancement en 3D | S6 |
| Suivi de l'IA | Page web statique des tournois (prête pour GitHub Pages, D-25) | S4, S3 |
| La nuit (D-32) | Seulement une fois tout le reste solide : règles (S2), monstres de nuit (S6), IA (S3), intégration (S1) | tous |

Hors de portée sans l'utilisateur : la copie automatique sur son Google Drive (il faut son projet Google), et le vrai jeu signé de sa clé (`signature.md`). La version complète est livrée en essai.

## Ce qui veut dire « solide »

- Une partie complète se joue de l'accueil à l'écran de fin, contre l'ordinateur et à plusieurs, sans plantage.
- 200 parties automatiques passent sans erreur ; le test à l'émulateur passe le parcours principal (nouvelle partie, quelques tours, sortie puis reprise, fin de partie).
- APK de 25 Mo au plus ; contrastes conformes ; le jeu reste fluide à l'émulateur.
- Journal, décisions, `CLAUDE.md` et plan à jour ; la liste de ce qui reste à vérifier sur le téléphone est prête.
