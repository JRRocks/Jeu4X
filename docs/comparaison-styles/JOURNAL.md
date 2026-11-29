# Journal de la session S6.6 (comparaison des styles)

> Entrée la plus récente en haut. On ne réécrit pas une entrée passée.

---

## 2026-11-29 · Consigne reçue : s'appuyer sur S7 pour le poids

- **Auteur** : Claude, session S6.6
- **Objectif** : prendre en compte le message de la session maître (grille transmise à S6 et S6.2 avec le défaut de daltonisme).
- **Réalisé** : critère C6 de `grille.md` complété : poids et mémoire notés d'après les chiffres de S7 (`s7-performances`, `docs/performances/`) s'ils sont prêts, sinon estimation signalée comme telle.
- **Prochaine étape** : attendre le message « deux séries livrées » ; ne toujours pas regarder les séries.

## 2026-11-29 · Grille et outils de comparaison prêts

- **Auteur** : Claude, session S6.6
- **Branche et commit** : `s6-6-comparaison`, premier commit
- **Objectif** : préparer la comparaison des styles de S6 et S6.2 avant de les voir (mission, points 1 à 5).
- **Réalisé** : `grille.md` (sept critères pondérés, deux éliminatoires : lisibilité et originalité) ; `source/comparer.py` (planche contact, vue à 6 pouces, simulation des trois daltonismes selon Machado 2009, test du gris flou, écarts CIEDE2000 entre clans, contraste WCAG d'une paire ou d'une zone d'image) ; `sources.md` ; étalonnage sur l'essai 0.1.48 : 66,6 / 100 (`etalonnage/notes.md`).
- **Décisions** : aucune décision de projet. Barre interne : un style retenu dépasse 66,6 et au moins 3,5 en beauté.
- **Vérifications** : matrices de daltonisme comparées à celles de `colour-science` (identiques à 10⁻⁶) ; toutes les sous-commandes lancées sur les captures 0.1.48 ; images d'étalonnage regardées.
- **Non vérifié sur téléphone** : sans objet.
- **Problèmes et dette** : constat d'étalonnage à transmettre plus tard — sous deutéranopie, Crocs-Rouges et Muralliers se rapprochent (19,2), et aucun clan n'a de forme propre.
- **Prochaine étape** : « grille prête » à la session maître, puis attendre que les deux séries soient livrées. Ni `s6-2-styles` ni les styles de S6 après DA-033 n'ont été regardés.
