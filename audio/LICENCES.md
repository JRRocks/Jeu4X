# Licences des sons de Jeu4X

Tous les fichiers de `audio/sons/` et `audio/musique/` sont **faits par nous** : synthétisés par le script `audio/outils/fabrique_sons.py` (oscillateurs, bruit filtré, corde pincée simulée, réverbération calculée). Aucun échantillon, aucune banque de sons, aucune musique extérieure n'est utilisé. Rien n'imite un jeu existant (D-03) : les mélodies sont tirées au sort par le script, sur des gammes et des enchaînements d'accords d'usage courant.

| Fichiers | Origine | Licence |
|---|---|---|
| `audio/sons/*.ogg` (16 bruitages) | Synthèse par `fabrique_sons.py`, graine 4242 | Œuvre originale du projet, sans licence tierce |
| `audio/musique/*.ogg` (3 boucles) | Synthèse et composition par `fabrique_sons.py`, graine 4242 | Œuvre originale du projet, sans licence tierce |
| `audio/outils/fabrique_sons.py` | Écrit pour le projet | Code du projet |

Le dépôt n'a pas encore de licence générale : ces fichiers suivront celle que l'utilisateur choisira pour le projet.

Aucun fichier sous licence CC0 ou autre n'a été ajouté pour l'instant. Si un jour il en entre un, il se note ici : fichier, auteur, lien de la source, date de consultation, licence.

Outils de fabrication (non livrés dans le jeu) : Python avec numpy, scipy et pyloudnorm ; ffmpeg avec l'encodeur libvorbis.
