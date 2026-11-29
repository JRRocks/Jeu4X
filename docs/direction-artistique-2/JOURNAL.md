# Journal de la session S6.2

> Entrée la plus récente en haut. Gabarit de `docs/JOURNAL.md`.

## 2026-11-29 · Dix styles visuels livrés (DB-001 à DB-010)

- **Agent** : Claude, session S6.2.
- **Demande** : créer 8 à 10 styles visuels nettement différents, inspirés de ce qui se fait de beau sur internet, montrés sur la scène témoin de l'essai 0.1.48 (D-39, `docs/STYLES.md`).
- **Réalisé** :
  - Scène témoin relevée sur les captures `essai-0.1.48` (plateau et nuit) et décrite dans `source/scene.json` : 8 × 8 cases, relief, villages, ruine, capitale des Crocs-Rouges, unités, brouillard ; la nuit ajoute la ville des Murailliers, un Rôdeur de brume et son antre (absents de la capture, demandés par `STYLES.md`). Le relevé est fait à l'œil sur des captures de 320 × 640 : la disposition est fidèle, pas chaque case.
  - Deux chaînes de rendu, mêmes cadrage et projection 2:1 que le plateau (`Perspective.kt`) :
    - dessin par le code en SVG (`source/iso.js`, `source/styles.js`), rendu par Playwright : DB-002 à DB-005, DB-007, DB-009 ;
    - modèles Blender par script (`source/blender3d.py`, Blender 5.3 en module Python, Cycles sur processeur, 32 à 40 échantillons, débruitage) : DB-001, DB-006, DB-008, DB-010.
  - Interface commune (`source/ui.js`, `source/page.html`) : mêmes éléments et mêmes textes que l'essai, habillés par chaque style (police libre de Google Fonts, couleurs, formes des boutons).
  - Recherche : 25 sources citées dans `sources.md` ; aucune image venue d'internet dans le dépôt.
  - Contrastes vérifiés par calcul (WCAG) : texte courant entre 5,7:1 et 16,5:1 ; gros boutons au moins 3:1 (règle des grands textes). Bouton « Fin du tour » assombri pour DB-005 et DB-006 après contrôle.
- **Vérifié** : les 30 images regardées une à une après rendu (scène lisible, textes entiers, nuit avec voile, halos, monstre et antre).
- **Non vérifié** : rien n'a été vu sur un téléphone ; la lisibilité au vrai zoom et la fluidité des effets (lavis, halo du vitrail) restent à juger sur l'appareil, à la production du style choisi.
- **Limites connues** : unités, villes et monstres partagent la même silhouette d'un style à l'autre (seuls matière, trait et couleur changent) ; c'est voulu pour comparer les styles à scène égale, et chaque style redessinera ses pièces en production.
- **Dépôt public** : contrôle `depot-public` passé ; un seul signalement, quatre octets « SEFT » tombés par hasard dans les données compressées de `DB-008/planche.png` (image générée, sans métadonnée) ; image réenregistrée avec une autre compression.
- **Pour reprendre** : `node source/rendu.js DB-00x jour,nuit,planche <sortie> [dossier des rendus Blender]` (avec `NODE_PATH` vers les modules globaux) ; pour les styles 3D, d'abord `python source/blender3d.py DB-00x plateau_jour|plateau_nuit|pieces <dossier>`.
