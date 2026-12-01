# Journal de S7 (performances)

> Entrée la plus récente en haut. On ne modifie pas une entrée passée.

## 2026-12-01 · Mission 3 : accord avec S6.2 sur le format des animations

- **Auteur** : Claude, session S7
- **Réalisé** : mesures de S6.2 reçues, elles concordent avec les miennes (3,8 à 6,8 Ko par image en q90, contre 5,4). Format retenu, PE-13 révisé : seule l'attaque est rendue, en bande WebP q90, 12 images au plus, jour seulement. Le coup, la mort et le déplacement sont faits par l'appli. Budget 1,3 Mo par thème, environ 5,3 Mo pour cinq thèmes (calcul), pour une marge de 5,6 Mo. PE-14 reste la solution durable.
- **Problème** : le message à la session maître a été refusé (« appareil de confiance » requis) ; le texte du rapport a été donné à l'utilisateur. S1 l'a reçu.
- **Prochaine étape** : attendre la session maître ; texte du banc 0.4 toujours attendu.

## 2026-12-01 · Mission 3 : poids des animations rendues dans Blender

- **Auteur** : Claude, session S7
- **Objectif** : chiffrer les animations D-56 (attaque, coup, mort, déplacement ; 9 types, 4 clans, 5 thèmes) avant leur production.
- **Réalisé** :
  - `animations.md` : 84 images d'essai rendues avec les modèles Voxel de S6.2 (`anim_echantillons.py`), mesurées (`anim_poids.py`, `anim_formats.py`, `anim_matrice.py`).
  - Recommandation PE-13 : bandes WebP q90, couleur du clan peinte, nuit par teinte, déplacement par le code, 20 images par unité. Poids : 2,6 Mo par thème, 10,6 Mo pour cinq (calcul).
  - PE-14 : thèmes à télécharger si 25 Mo ne suffit plus. PE-15 : chargement des bandes à la demande.
  - Question envoyée à S6.2 (nombre d'images, cadre, coiffe, nuit, effets).
- **Vérifications** : planche de qualité `mesures/animations/planche-q.png` ; écart q90 de 1,1 sur 255 en moyenne.
- **Non vérifié** : la teinte de nuit sur des unités Voxel, que S6.2 jugera sur son aperçu ; le temps de chargement sur le téléphone.
- **Prochaine étape** : réponse de S6.2, puis rapport à S1 et à la session maître.

## 2026-11-30 · Mission 2 : alléger l'APK sans rien changer à l'écran

- **Auteur** : Claude, session S7
- **Branche et commit** : `s7-performances` (voir le dernier commit de la branche)
- **Objectif** : gains invisibles sur l'essai 0.1.64 (24,65 Mo, plafond 25 Mo).
- **Réalisé** : `allegement-apk.md`. PE-08 R8 −5,07 Mo ; PE-09 icônes de la racine jamais affichées −0,36 Mo ; PE-10 recompression WebP −0,23 Mo ; PE-11 alias `merveille_veil` −0,23 Mo ; PE-12 effets en WebP −0,07 Mo. Total environ −5,9 Mo. Polices réduites écartées : la preuve échoue (glyphes différents sous FreeType). Outils `alleger.py`, `polices.py`, `preuve_polices.py`, `preuve_glyphes.py`, `comparer_captures.py` ; travail `r8` dans `perf.yml`.
- **Vérifications** :
  - essai 0.1.64 recompilé en session sans et avec R8 : 1 770 fichiers hors code identiques (CRC) ;
  - CI n° 5 : scénario de l'émulateur réussi sur les deux APK (14 sur 14), écrans fixes identiques au pixel ;
  - 1 625 images recompressées comparées au pixel : identiques.
  Les tâches `banc` et `r8` de `perf.yml` ne tournent plus que si le commit porte `[banc]` ou `[r8]`.
- **Non vérifié sur téléphone** : l'APK avec R8 (S1 le livrera).
- **Prochaine étape** : rapport à la session maître ; texte du banc 0.4 toujours attendu.

## 2026-11-29 · Avis à S1 sur les thèmes : mémoire et chargement

- **Auteur** : Claude, session S7
- **Réalisé** : réponse à S1, qui prépare cinq thèmes. (1) garder ARGB_8888, puisque RGB_565 n'a pas de transparence ; Bitmap.Config.HARDWARE possible dès l'API 26. (2) pas de LruCache : 15,8 Mio par jeu de sprites, 31,6 Mio pour le jour et la nuit (calcul) ; vider le cache au changement de thème. (3) précharger hors du fil d'affichage : 30 à 70 ms pour 26 sprites à l'émulateur, estimés à 100 à 250 ms pour 90 sprites.
- **Prochaine étape** : texte du banc 0.4, attendu.

## 2026-11-29 · Réponse de l'utilisateur : plateau sans rotation, cinq thèmes

- **Auteur** : Claude, session S7
- **Réalisé** : réponse reçue de la session maître : un seul angle ; style DB-006 Voxel et quatre thèmes au choix (D-41), tous en sprites Blender jour et nuit au format PE-04. Ajout du § 6 de `comparaison-rendu.md` : cinq thèmes ≈ 7,4 Mo d'APK en WebP sans perte, mémoire inchangée si seul le thème choisi est chargé (calcul).
- **Non vérifié sur téléphone** : mesure du banc 0.4, attendue.
- **Prochaine étape** : intégrer le texte du banc dès que la session maître le transmet ; répondre à S1 s'il demande un avis sur la mémoire et le chargement.

## 2026-11-29 · Images rendues à l'avance ou 3D sur le téléphone : comparaison et APK de mesure

- **Auteur** : Claude, session S7
- **Branche et commit** : `s7-performances` (voir le dernier commit de la branche)
- **Objectif** : mission 1 (`MISSION.md`) : comparer la matrice d'images rendues, la 3D en temps réel et le mélange.
- **Réalisé** :
  - `comparaison-rendu.md` : tableau résumé, détail, recommandation PE-04 (sprites jour et nuit + teinte du moment), idées PE-01 à PE-07.
  - Outils `outils/perf/` : inventaire des images (PNG, WebP, mémoire), rendus Blender chronométrés (4 angles × 4 moments, 3 éléments), export des 83 modèles (20 754 triangles), écart teinte / vrai rendu, calcul de la matrice.
  - APK de mesure `fr.jeu4x.banc` (`outils/perf/banc`, projet Gradle à part, clé d'essai publique) : six mesures de 30 s (écran fixe, images en continu, images + teinte, images une par seconde, 3D OpenGL ES en continu, 3D une par seconde), résultats à copier.
  - Workflow `.github/workflows/perf.yml` (branche `s7-performances` seulement) : compile, essaie à l'émulateur, publie la pré-version `banc-0.<n>`.
  - Bpy 5.3 installé par `pip` dans un environnement Python 3.13 de la session ; SDK Android 35 dans le scratchpad (méthode de la Library, rejouée sans changement).
- **Décisions** : aucune (propositions PE- seulement).
- **Vérifications** :
  - `assembleRelease` du banc en session : réussi.
  - CI n° 1 : APK compilé, six mesures à l'émulateur, captures (images et 3D affichent bien le même plateau), pré-version `banc-0.1` publiée. Défaut vu : l'activité relancée par la rotation forcée faisait deux séries de mesures ; corrigé (CI n° 3).
  - Contrôle `depot-public` avant chaque push : seul signalement, les mots de passe de la clé d'essai publique, voulus (D-17, `app/essai/LISEZMOI.md`).
- **Non vérifié sur téléphone** : temps d'image réel, consommation, chauffe, mémoire graphique : tout passe par l'APK de mesure.
- **Problèmes et dette** : les temps de l'émulateur (SwiftShader) n'ont pas de valeur pour un téléphone. Le courant de la batterie n'est pas fourni par tous les téléphones.
- **Suite** : CI n° 4 : six mesures complètes à l'émulateur, une seule série ; pré-version `banc-0.4` à donner à l'utilisateur.
- **Prochaine étape** : recevoir le texte copié depuis le banc et compléter `comparaison-rendu.md` § 2 et le tableau résumé.
