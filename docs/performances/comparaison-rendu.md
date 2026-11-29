# Images rendues à l'avance, ou 3D calculée sur le téléphone ? (S7, mission 1)

> Claude, session S7, 2026-11-29. Chaque chiffre dit où il a été mesuré :
> **PC** (conteneur de la session cloud, 4 processeurs), **émulateur** (CI GitHub, Android 14, SwiftShader : sans vraie carte graphique),
> **calcul** (à partir de chiffres mesurés), ou **à mesurer** (téléphone, par l'APK de mesure `fr.jeu4x.banc`).

## Résumé

| | Images seules, matrice complète (PE-01) | 3D OpenGL ES sans moteur (PE-02) | 3D avec Filament (PE-03) | **Mélange : images + teinte (PE-04, recommandé)** |
|---|---|---|---|---|
| Ce que c'est | Un rendu Blender par élément × 4 angles × 4 moments × 3 lumières × 3 tailles | Les modèles low poly dessinés en direct | Idem, par le moteur 3D de Google | Les sprites d'aujourd'hui (jour, nuit), une seule taille ; moments et lumières par une teinte calculée |
| Nombre d'images | 12 384 (calcul) | 0 | 0 | 172, comme aujourd'hui (688 si le plateau doit tourner) |
| Poids ajouté à l'APK | **+108 Mo** en WebP sans perte, +44 Mo en WebP avec perte, +176 Mo en PNG (calcul) ; l'APK fait 13,2 Mo aujourd'hui (mesuré) | +0,25 Mo de modèles compressés (PC) ; aucune bibliothèque | +5,8 Mo de bibliothèques arm64 (PC, Filament 1.81.0 et gltfio) + 0,25 Mo de modèles | **−0,8 Mo** si on passe les sprites en WebP sans perte (PC) ; +4,4 Mo avec 4 angles |
| Mémoire vive, pendant le jeu | 15 à 34 Mio de sprites décodés si on ne charge que le moment affiché (calcul) ; le double pendant une transition | ≈ 2 Mo de géométrie (PC) ; mémoire totale de l'appli 29 à 33 Mo dans le banc (émulateur) | à mesurer | 15 Mio pour le jeu complet de sprites (calcul) ; 7,7 Mo pour le plateau d'essai (émulateur) ; mémoire totale de l'appli 26 à 39 Mo dans le banc (émulateur) |
| Temps d'une image | comme aujourd'hui | **à mesurer** ; 10 à 18 ms sur l'émulateur sans carte graphique, sans valeur pour un téléphone | à mesurer | comme aujourd'hui, la teinte ne change presque rien : pas d'écart mesurable sur l'émulateur (0,17 ms d'enregistrement avec ou sans) |
| Batterie | comme aujourd'hui | **à mesurer** ; à dessiner seulement quand quelque chose bouge | à mesurer | à mesurer, attendue comme aujourd'hui |
| Fidélité | parfaite | pas d'ombres portées, pas d'adoucissement des bords sans travail de plus | ombres et matières réalistes possibles | écart moyen de 6 à 14 sur 255 avec un vrai rendu de l'aube, du soir ou de la nuit, contre 26 à 72 sans teinte (PC) |
| Coût de production | 2,6 h de rendu Blender par version des modèles (calcul sur temps mesuré) ; 12 384 images à vérifier, à refaire à chaque retouche d'un modèle | réécrire l'affichage du plateau (S1) : plusieurs jours | idem, plus l'apprentissage du moteur | quelques lignes dans l'affichage (S1) ; rendus comme aujourd'hui (≈ 2 min) |
| Android 8 (minSdk 26) | oui | oui (OpenGL ES 3.0 est sur tous les téléphones Android 8) | oui (Filament demande minSdk 21) | oui |

**Réponse à la question de l'utilisateur.** Non, garder seulement des images ne fait pas exploser la mémoire vive, *à condition de ne charger que les images du moment affiché* : 15 Mio de sprites aujourd'hui, 34 Mio au plus avec les grandes tailles. Ce qui explose, c'est **le poids de l'APK** (de 13 Mo à plus de 120 Mo, au-delà de 360 Mo avec 8 angles en PNG) et **la production** (12 384 images à refaire et à vérifier à chaque retouche). La 3D sur le téléphone, elle, est légère en poids et en mémoire, mais son coût en temps d'image et en batterie ne se mesure que sur un vrai téléphone, et elle demande de réécrire l'affichage.

**Recommandation (PE-04).** Garder les images rendues dans Blender, jour et nuit, en une seule taille (192 px), passées en WebP sans perte ; obtenir l'aube, le soir et les niveaux de lumière par une teinte posée à l'affichage. Ne rendre plusieurs angles que si le jeu fait tourner le plateau. Garder la 3D en temps réel (PE-02, sans moteur) en réserve, pour un style qui en aurait besoin, et trancher avec les mesures du téléphone.

## 1. Images rendues à l'avance

### Inventaire actuel (PC, `outils/perf/inventaire.py`, `mesures/inventaire.json`)

| Dossier | Images | PNG par image | WebP sans perte | WebP qualité 85 | Mémoire décodée par image |
|---|---|---|---|---|---|
| sprites jour 96 px | 86 | 5,0 Ko | 3,4 Ko | 1,7 Ko | 45 Kio |
| sprites jour 192 px (dans l'APK) | 86 | 13,5 Ko | 8,5 Ko | 3,7 Ko | 180 Kio |
| sprites jour 288 px | 86 | 24,8 Ko | 14,8 Ko | 5,7 Ko | 405 Kio |
| sprites nuit 192 px (dans l'APK) | 86 | 13,8 Ko | 8,6 Ko | 3,6 Ko | 180 Kio |
| icônes 96 px | 55 | 6,5 Ko | 4,5 Ko | 1,9 Ko | 36 Kio |
| effets 192 px (bandes de 8 images) | 6 | 31,9 Ko | 21,0 Ko | 11,1 Ko | 1,4 Mio |

- L'APK d'essai 0.1.48 pèse **13,2 Mo** (mesuré sur le fichier de la pré-version) : code 6,1 Mo, musique 1,9 Mo, **sprites 2,3 Mo** (jour et nuit en 192 px), bibliothèque Rust 0,5 Mo par architecture.
- Le ZIP de l'APK ne recompresse pas les PNG (gain mesuré : 1 à 2 %). Le WebP sans perte gagne **37 %**, le WebP avec perte 73 % (avec un léger flou sur les bords nets des facettes).
- Décoder une image de 192 px prend 0,57 ms en PNG et 0,47 ms en WebP sur le PC (Pillow) : l'écart compte peu. Sur le banc à l'émulateur, charger les 26 sprites du plateau d'essai prend 39 à 69 ms.
- L'application charge déjà les sprites à la demande (`Sprites.kt`) et les garde en mémoire.

### La matrice proposée (calcul, `outils/perf/matrice.py`)

86 éléments × angles × moments (aube, jour, soir, nuit) × 3 niveaux de lumière × tailles. Poids par image mesurés ci-dessus ; temps de rendu mesuré : **0,64 s par image de 192 px** (PC, Cycles sur processeur, 48 échantillons, 48 rendus chronométrés), autres tailles au prorata des pixels.

| Cas | Images | APK PNG (Mo) | APK WebP sans perte (Mo) | APK WebP q85 (Mo) | Mémoire, un jeu affiché (Mio) | Mémoire, tout décodé (Gio) | Rendu Blender (h) |
|---|---|---|---|---|---|---|---|
| Aujourd'hui dans l'APK : jour + nuit, 192 px | 172 | 2.3 | 1.5 | 0.6 | 15 | 0.03 | 0.0 |
| Matrice : 4 angles × 4 moments × 3 lumières × 3 tailles | 12 384 | 178.5 | 110.0 | 45.9 | 34 | 2.48 | 2.6 |
| Matrice à 8 angles | 24 768 | 357.0 | 220.0 | 91.8 | 34 | 4.96 | 5.1 |
| Matrice, une seule taille (192 px) | 4 128 | 55.6 | 35.2 | 15.1 | 15 | 0.71 | 0.7 |
| Mélange : 4 angles, jour + nuit rendus, le reste par teinte, 192 px | 688 | 9.3 | 5.9 | 2.5 | 15 | 0.12 | 0.1 |
| Mélange sans rotation du plateau : jour + nuit, teinte, 192 px | 172 | 2.3 | 1.5 | 0.6 | 15 | 0.03 | 0.0 |

Lecture :
- **Mémoire, un jeu affiché** : ce qui reste en mémoire si l'on ne charge que l'angle, le moment et la lumière à l'écran. Elle ne grandit pas avec la matrice. Pendant un passage du jour au soir en fondu, deux jeux à la fois : le double.
- **Tout décodé** : si l'on chargeait tout, ce qui est impossible sur un téléphone (2,5 Gio). La matrice impose donc un chargement à la demande, avec un temps de chargement à chaque changement de moment (≈ 50 ms pour un plateau, d'après l'émulateur).
- Les échantillons rendus par S7 (4 angles × 4 moments, `outils/perf/echantillons_blender.py`) pèsent 31 Ko en sortie de Blender et 12 Ko en WebP sans perte : les PNG du jeu sont déjà mieux compressés que la sortie brute de Blender.
- Les animations (8 images par effet aujourd'hui) multiplieraient encore la matrice.

### Les parades, mesurées

| Parade | Gain | Où |
|---|---|---|
| WebP sans perte au lieu de PNG | −37 % de poids, image identique | PC |
| WebP qualité 85 | −73 % de poids, bords un peu flous | PC |
| Une seule taille (192 px) réduite à l'affichage | ÷ 3,2 sur la matrice | calcul |
| Teinte au lieu d'un rendu par moment et par lumière | ÷ 6 sur la matrice ; écart moyen 6 à 14 sur 255 avec le vrai rendu | PC (`teinte_vs_rendu.py`) |
| Chargement à la demande | mémoire fixe (15 Mio) quelle que soit la matrice | calcul |
| Planches de sprites (atlas) | moins d'ouvertures de fichiers ; pas de gain de poids ; utile seulement si les appels de dessin deviennent le goulot | non mesuré |

## 2. 3D en temps réel sur le téléphone

### Les modèles (PC, `outils/perf/exporter_modeles.py`, `mesures/modeles.json`)

- 83 modèles, **20 754 triangles** en tout ; de 48 à 664 par modèle, médiane 204 (une forêt : 216 ; un lancier : 186 ; la plus grande merveille : 664).
- Le plateau d'essai de 16 × 16 cases avec 59 objets fait **49 020 triangles** : très peu pour une carte graphique de téléphone, même d'entrée de gamme.
- Les modèles en format brut (9 nombres par sommet) font 2,2 Mo, 0,23 Mo compressés : c'est ce qu'ils ajouteraient à l'APK et, à peu près, à la mémoire de la carte graphique.

### Moteur

| Choix | Poids ajouté (arm64) | Mesuré où |
|---|---|---|
| OpenGL ES 3.0 sans moteur (comme le banc) | ≈ 0 (le banc complet pèse 2,0 Mo avec ses sprites) | PC |
| Filament seul | 2,9 Mo de `.so` (stockée non compressée dans l'APK, comme la bibliothèque Rust aujourd'hui) + 0,3 Mo de code | PC |
| Filament + gltfio (chargement de modèles glTF) | 5,8 Mo de `.so` + 0,35 Mo de code | PC |

### Temps d'image et batterie

Mesurés par le banc (`outils/perf/banc`), même plateau, même cadrage :

| Mesure (émulateur, SwiftShader) | Images en continu | Images + teinte | 3D en continu |
|---|---|---|---|
| Images par seconde, banc 0.1 / 0.4 | 53 / 57 | 52 / 58 | 37 / 57 |
| Coût d'une image, médiane, banc 0.1 / 0.4 | dessin complet par le système : 29 / 33 ms | 34 / 31 ms | 18 / 10 ms |
| Mémoire totale de l'appli, banc 0.4 | 30 Mo | 35 Mo | 29 Mo |

Résultats bruts : `mesures/emulateur-banc-0.1.txt` et `mesures/emulateur-banc-0.4.txt` (la série 0.3 est fausse : activité recréée, zéro image ; corrigé en 0.4). D'une exécution à l'autre, la 3D passe de 18 à 10 ms sur le même émulateur. L'émulateur dessine avec le processeur : ces chiffres ne disent **rien** d'un téléphone, ils prouvent seulement que les six mesures tournent. La batterie n'y est pas mesurable (courant fixe, chargeur simulé). **Tout cela est à mesurer sur le téléphone** avec l'APK de mesure.

- **Rendu seulement quand quelque chose bouge.** Le jeu est au tour par tour : en dehors des déplacements et des animations, l'écran ne change pas. Le banc mesure les deux cas (en continu, et une image par seconde). Une 3D dessinée en continu consommerait sans raison ; dessinée à la demande, elle devrait coûter peu.
- Ce que la 3D sans moteur n'a pas : ombres portées (une passe de plus), bords adoucis (multi-échantillonnage, coûteux en mémoire de la carte graphique), lumière d'ambiance du ciel. Pour retrouver l'allure des sprites rendus par Cycles, il faudrait les ajouter, et la 3D deviendrait plus lourde que le banc.

## 3. Le mélange

Images rendues dans Blender, plus des effets calculés à l'affichage :

| Effet | Coût en poids | Coût à l'affichage | Où |
|---|---|---|---|
| Teinte du moment de la journée (multiplication des couleurs) | 0 | pas d'écart mesurable à l'enregistrement | émulateur ; téléphone à mesurer |
| Lumière par cartes de normales | une image de plus par sprite (≈ +1,5 Mo en WebP sans perte) et un petit shader | non mesuré : demande un shader (`RuntimeShader` n'existe qu'à partir d'Android 13 ; en dessous, OpenGL) | calcul |
| Contours | 0 si dessinés au rendu ; un shader sinon | non mesuré | |

La teinte seule rapproche nettement un rendu de jour d'un vrai rendu d'un autre moment (PC, 12 échantillons par moment, écart moyen sur 255 sur les pixels visibles) :

| Moment | Écart sans teinte | Écart avec la meilleure teinte |
|---|---|---|
| Aube | 48,8 | 9,4 |
| Soir | 26,0 | 14,2 |
| Nuit | 71,6 | 6,1 |

Ce qu'elle ne fait pas : déplacer les ombres avec le soleil. Le soir et l'aube gardent les ombres de midi ; c'est là que l'écart reste le plus grand.

## 4. L'outil de rendu : Blender ou Unreal Engine

| | Blender | Unreal Engine |
|---|---|---|
| En session cloud | **Oui** : module `bpy` 5.3 de PyPI, sans écran, Cycles sur processeur ; 0,64 s par image de 192 px (PC) | Non en pratique : plusieurs dizaines de Go, une carte graphique pour le rendu, pas de module Python installable |
| Déjà en place | Oui (`art/blender/`, D-36) | Non |
| Qualité pour des sprites low poly | Suffisante (Cycles, chemin de lumière complet) | Plus de moyens (Lumen), sans gain visible à cette taille d'image |
| Licence | GPL pour le logiciel ; les images rendues appartiennent à leur auteur | Gratuit pour un jeu, 5 % du chiffre d'affaires brut au-delà du premier million de dollars, déclaration à Epic |

Blender reste l'outil (voir `sources.md`).

## 5. Ce qui reste à mesurer sur le téléphone

L'APK de mesure `Jeu4X-banc.0.<n>.apk` (pré-version `banc-0.<n>`) fait six mesures de 30 s sur le même plateau et donne, pour chacune : images par seconde, coût d'une image, images en retard, courant de la batterie (mA et mW), température, mémoire. Il répondra à :

1. le temps d'image réel de la 3D OpenGL ES contre les images ;
2. la consommation de chacun, en continu et à une image par seconde, comparée à l'écran fixe ;
3. la chauffe ;
4. la mémoire, carte graphique comprise.

Limites : le courant n'est pas donné par tous les téléphones ; la mesure n'a de sens que chargeur débranché ; 30 s par mesure donnent un ordre de grandeur, pas une autonomie sur une heure.

## Idées numérotées

| N° | Titre | L'idée en une ligne | Intérêt | Coût |
|---|---|---|---|---|
| PE-01 | Matrice d'images complète | Un rendu par angle, moment, lumière et taille | Fidélité parfaite | L (APK +108 Mo au mieux) |
| PE-02 | 3D OpenGL ES sans moteur | Les modèles low poly dessinés en direct | Rotation, lumière libres ; APK léger | L (réécrire l'affichage) |
| PE-03 | 3D avec Filament | Moteur 3D de Google, ombres et matières | Rendu riche | L (+5,8 Mo, apprentissage) |
| PE-04 | Mélange : sprites + teinte | Jour et nuit rendus, le reste par teinte à l'affichage | Poids et mémoire d'aujourd'hui, moments de la journée gratuits | S |
| PE-05 | Sprites en WebP sans perte | Même image, 37 % plus légère | −0,8 Mo d'APK aujourd'hui | S |
| PE-06 | Angles rendus seulement si le plateau tourne | 4 angles = +4,4 Mo en WebP | À ne faire que si le jeu le demande | M |
| PE-07 | Dessiner seulement quand quelque chose bouge | Pas d'image recalculée quand rien ne change | Batterie | S à M selon l'affichage actuel (à vérifier chez S1) |

## 6. Suite : cinq thèmes (D-41, transmis par la session maître le 2026-11-29)

Réponse de l'utilisateur : le plateau ne tourne pas (un seul angle). Style retenu DB-006 Voxel, plus quatre thèmes au choix, tous en sprites Blender jour et nuit au format PE-04.

Ordre de grandeur (calcul, avec les poids mesurés des sprites actuels ; un style plus détaillé pèsera plus) :

| | Images | APK, WebP sans perte | Mémoire pendant le jeu |
|---|---|---|---|
| Un thème (jour + nuit, 192 px) | 172 | 1,5 Mo | 15 Mio au plus |
| Cinq thèmes | 860 | ≈ 7,4 Mo (≈ 11,7 Mo en PNG) | **15 Mio au plus**, si seul le thème choisi est chargé |

À vérifier chez S1 : ne charger que le thème choisi, et vider le cache des sprites au changement de thème.
