# Sons de Jeu4X

Tenu par la session 5. Bruitages et musique originaux, synthétisés par code (voir `LICENCES.md`).

## Contenu

- `sons/` : 17 bruitages, OGG Vorbis mono, 44,1 kHz, de 0,1 à 4,4 s, 284 Ko en tout.
- `musique/` : 3 boucles sans couture, OGG Vorbis stéréo, 44,1 kHz, 1,9 Mo en tout :
  - `musique_accueil` : 45,7 s, ré majeur, 84 temps par minute, calme ;
  - `musique_partie` : 80 s, ré dorien, 96 temps par minute, discrète, avec percussions légères ;
  - `musique_fin` : 26,7 s, ré majeur, 72 temps par minute, pour le résumé de fin.
- `sons.json` : la liste à lire pour l'intégration (nom, fichier, type, usage, volume conseillé, boucle).
- `outils/fabrique_sons.py` : refabrique tout. `outils/releve.json` : durée, volume et crête mesurés de chaque fichier.

## Pour l'intégration (session 1)

- Tous les sons sont dans la même tonalité (ré) : ils ne détonnent pas sur la musique.
- Volumes déjà homogènes dans les fichiers : bruitages à -18 LUFS, musique à -23 LUFS, crête à -1 dBFS au plus. Le champ `volume` de `sons.json` est un gain conseillé, à multiplier par les réglages du joueur (un pour les bruitages, un pour la musique).
- Bruitages courts (boutons, unités) : un lecteur à faible latence (sur Android, `SoundPool`) chargé au démarrage. Musique : un lecteur en continu en boucle (`MediaPlayer` ou `ExoPlayer` avec la boucle activée).
- Les boucles ont leur nombre exact d'échantillons ; la fin raccorde au début (réverbération repliée). Vérifié après décodage : le saut à la couture est plus petit que les variations normales à l'intérieur du morceau.
- `victoire` et `defaite` sont des jingles d'environ 4 s : couper la musique de partie, jouer le jingle, puis lancer `musique_fin`.
- `fin_tour`, `ville_prise`, `ruine_decouverte` ont une traîne de réverbération de 2 à 3 s : ne pas attendre la fin du son pour continuer.
- `bouton_refus` sert quand une action est impossible ; il n'était pas demandé, il est en plus.

## Refabriquer

```bash
pip install numpy scipy pyloudnorm   # et ffmpeg avec libvorbis
python3 audio/outils/fabrique_sons.py
```

Même script, même graine : mêmes fichiers, octet pour octet (vérifié sur ffmpeg 6.1.1).

## À venir

Les sons de la nuit (D-32), quand la session 2 aura écrit ses règles.
