# Styles de la mission 4 (D-39), série S6

Dix directions artistiques nettement différentes, pour que l'utilisateur choisisse le style du jeu (`docs/STYLES.md`). Rien ne change dans le jeu avant son choix : ni `art/sprites/`, ni le code.

Fiches et comparaison : `catalogue.md`. Sources : `../sources.md`, section « Mission 4 ». Journal : `../JOURNAL.md`.

## Images

Chaque dossier contient trois images, sans métadonnées, réduites à 256 couleurs pour garder le dépôt léger :

| Dossier | Style | `jour.png` | `nuit.png` | `planche.png` |
|---|---|---|---|---|
| `DA-034/` | Miniature dorée | Scène témoin de jour, 1080 × 2400, interface comprise | Première nuit : vue réduite, feux des villes, un Hurle-marée et son antre | Les cinq terrains, une ville par clan aux niveaux 1 et 3, une unité par clan, un monstre et son antre, la palette, un panneau et ses boutons, la police |
| `DA-035/` | Pâte à modeler | idem | idem | idem |
| `DA-036/` | Cubes | idem | idem | idem |
| `DA-037/` | Encre et lavis | idem | idem | idem |
| `DA-038/` | Gouache | idem | idem | idem |
| `DA-039/` | Jouet de bois | idem | idem | idem |
| `DA-040/` | Papier découpé | idem | idem | idem |
| `DA-041/` | Ligne claire | idem | idem | idem |
| `DA-042/` | Pixel | idem | idem | idem |
| `DA-043/` | Gravure d'atlas | idem | idem | idem |

## La scène témoin

Celle des captures de l'essai 0.1.48 (pré-version `essai-0.1.48`) : de jour, la capitale des Crocs-Rouges au tour 1, deux unités, deux villages, une ruine ; de nuit, le tour 7, la capitale et une ville prise, huit unités, une ville des Murailliers vue autrefois. Le moteur ne rejoue pas cette partie à partir d'une graine : les cases ont été relevées sur les captures, une à une (`source/scene.py`). Un Hurle-marée et son antre sont ajoutés de nuit, comme le demande `docs/STYLES.md`.

## Refaire les images

Depuis `source/`, avec le Python où `bpy` est installé (voir `art/README.md`) et le Playwright de la session :

```
python plateau.py --style argile --moment jour --sortie RENDUS/argile_jour.png     # jour, nuit ou planche
node compose.js <node_modules/@fontsource> RENDUS [argile]                          # pose l'interface
python finir.py                                                                     # 256 couleurs, sans métadonnées
```

- `scene.py` : les cases, lieux et unités des deux scènes.
- `styles.py` : chaque style (palette, forme, matière, lumière, trait, retouche).
- `plateau.py` : construit et rend la scène dans Blender, avec les modèles de `art/blender` (sans les modifier).
- `retouche.py` : les retouches (aquarelle, peinture, gravure, pixels, verre, flou de maquette…).
- `themes.js`, `ecran.html`, `compose.js` : l'interface de chaque style et la composition des images.
