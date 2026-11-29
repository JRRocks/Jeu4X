# Mission de la session S6.2 : de nouveaux styles visuels

> Session de travail créée le 2026-11-29 (D-39). Branche `s6-2-styles`, dossier `docs/direction-artistique-2/`, préfixe `DB-`.

## Ton rôle

Créer 8 à 10 styles visuels pour Jeu4X, en parallèle avec S6 et sans regarder ses propositions. Le détail commun est dans `docs/STYLES.md` : ce qu'est un style, ce qu'il livre, la scène témoin, le cadre. Lis-le en entier.

## Pour commencer

1. Lis `CLAUDE.md`, `docs/ORGANISATION.md` (règles communes), `docs/STYLES.md`, et dans `docs/DECISIONS.md` : D-03, D-16, D-31 à D-33, D-36 et D-37.
2. Regarde le jeu tel qu'il est :
   - les captures de la pré-version `essai-0.1.48` ;
   - `art/README.md` (contrat des sprites) et `art/blender/` (scripts des modèles actuels) ;
   - `docs/direction-artistique/guide-pouce-3d.md`.
3. Installe ce qu'il te faut : Blender en module Python (`pip install bpy`), comme S6 (son journal, 2026-11-28). Playwright est déjà là pour les rendus HTML et SVG.
4. Cherche sur internet ce qui se fait de beau aujourd'hui (voir `docs/STYLES.md`), puis choisis 8 à 10 directions très différentes entre elles.

## Ce que tu livres

Dans `docs/direction-artistique-2/` :
- un dossier par style (`DB-001/`, `DB-002/`…) avec `jour.png`, `nuit.png` et `planche.png` ;
- `catalogue.md` : un tableau résumé en tête, puis une fiche par style ;
- `README.md`, `sources.md`, `JOURNAL.md` ;
- tes scripts dans `source/`.

## Rapport

Message court à la session maître : la liste des styles (numéro, nom, l'idée en une ligne), le commit, ton préféré et pourquoi. Puis attendre.
