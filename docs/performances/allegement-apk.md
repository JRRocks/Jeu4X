# Alléger l'APK sans rien changer à l'écran (S7, mission 2)

> Claude, session S7, 2026-11-30. Base : l'essai **0.1.64** (`Jeu4X-essai.0.1.64.apk`, 24,65 Mo, commit `3141fa8`).
> Chaque gain est mesuré sur l'APK publié ou sur un APK recompilé en session (PC), avec sa preuve et son risque.

## Résumé

| N° | Gain | Poids gagné | Preuve qu'aucun pixel ne change | Risque | À faire par S1 |
|---|---|---|---|---|---|
| PE-08 | **R8** (réduction du code), noms gardés pour les rapports de plantage | **−5,07 Mo** (APK recompilé : 24,65 → 19,58 Mo ; 19,52 Mo sans les noms) | Les 1 770 fichiers hors code (images, polices, sons, ressources) sont identiques à l'octet (CRC) ; essai à l'émulateur des deux APK : 14 vérifications sur 14 réussies, écrans fixes identiques au pixel (§ 1) | Une classe appelée par son nom disparaît : plantage au lancement ou dans un écran. Le pont Rust est protégé par une règle | `isMinifyEnabled = true` + 3 lignes de règles |
| PE-09 | Dossier `assets/icones/` (55 PNG) jamais affiché | **−0,36 Mo** | Les 55 icônes existent dans les 5 thèmes ; `Icones.avecOrigine()` ne lit ce dossier qu'en repli, si le thème n'a pas l'icône | Une icône future ajoutée seulement à la racine (logos D-48) n'aurait plus de repli : chaque thème doit porter toutes ses icônes | supprimer le dossier, ou n'y garder que des icônes absentes des thèmes |
| PE-10 | Recompression des WebP sans perte (effort maximal) | **−0,23 Mo** (1 126 fichiers sur 1 625) | Les 1 625 images décodées comparées au pixel près (RGBA, transparence comprise) : identiques | Aucun : même format, même décodeur | remplacer les fichiers par ceux de `outils/perf/alleger.py` |
| PE-11 | Alias `merveille_veil` = `merveille_tour_veil` (doublons) | **−0,23 Mo** (30 fichiers) | Pixels décodés identiques (empreinte SHA-256 des pixels) | Faible : l'alias doit pointer vers l'autre nom dans le code | un alias dans le code au lieu d'un fichier |
| PE-12 | `effets/*.png` en WebP sans perte | −0,07 Mo (6 fichiers) | Conversion vérifiée au pixel près | Faible : le nom de fichier change dans `Sprites.kt` | changer l'extension |
| — | Polices réduites aux caractères du jeu | −0,18 Mo | **Non prouvé** : des glyphes sortent différents (voir § 4) | Texte légèrement différent : changement visible | **à ne pas faire** sans aperçu |
| — | Doublons entre thèmes (calque, voile de nuit, lueur) | −0,01 Mo | Identiques | Lier les thèmes entre eux | pas la peine |

**Total des gains invisibles retenus (PE-08 à PE-12) : environ −5,9 Mo**, de 24,65 Mo à environ 18,7 Mo.

Hors du champ « écran », pour mémoire :
- la bibliothèque Rust pour l'émulateur (`lib/x86_64`, 0,53 Mo) n'est que dans l'essai, et la CI en a besoin ; le vrai jeu ne la porte pas ;
- la musique (1,88 Mo) se recompresserait, mais cela s'entend : c'est une question pour S5, avec écoute.

## 1. R8 (PE-08)

Recompilation en session du commit de l'essai 0.1.64, avec la bibliothèque Rust reprise de l'APK publié (PC) :

| Partie de l'APK | Sans R8 | Avec R8 |
|---|---|---|
| `classes.dex` + `classes2.dex` (compressés) | 6,18 Mo | 1,05 Mo |
| Profil de démarrage (`assets/dexopt`) | 7 Ko | 5 Ko |
| Tout le reste (1 770 fichiers) | identique à l'octet | identique à l'octet |
| **APK** | **24,65 Mo** | **19,52 Mo** |

Changement dans `app/build.gradle.kts` (type `release`, dont hérite l'essai) :

```kotlin
isMinifyEnabled = true
proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
```

et `app/proguard-rules.pro` : `-keep class fr.jeu4x.app.moteur.Moteur { *; }` (les fonctions Rust s'appellent `Java_fr_jeu4x_app_moteur_Moteur_<méthode>`), plus les deux lignes ci-dessous pour les rapports de plantage.

Le code n'utilise ni sérialisation par réflexion ni `Class.forName` (recherche faite dans `app/src/main/kotlin`). Le pont Rust ne rappelle pas de classe Java par son nom.

Essai à l'émulateur (CI de S7, exécution n° 5, Android 14) : le scénario complet de `outils/essai-emulateur.sh` sur les deux APK. Il couvre l'installation, la partie lancée par le moteur Rust, le tour de l'ordinateur, la reprise d'une partie, la nuit, la partie jouée jusqu'à la fin, le carnet, le plantage provoqué et son rapport, les thèmes. **14 vérifications sur 14 réussies avec et sans R8.**

Comparaison des captures au pixel près, barre d'état écartée :
- les écrans fixes sont **identiques** : menu, Réglages, choix du thème, accueil Faïence ;
- les écrans de partie diffèrent, car chaque nouvelle partie tire une autre carte ;
- le rapport de plantage diffère par son heure.

Résultats bruts : artefact `r8-essai-0.1.64` de l'exécution.

**Rapports de plantage.** Avec R8 tel quel, les noms de nos classes sont raccourcis dans les rapports, qui deviennent illisibles sans le fichier de correspondance (`mapping.txt`). Variante recommandée : ajouter à `proguard-rules.pro`

```
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
```

Les rapports gardent alors les vrais noms et les numéros de ligne. L'APK pèse 19,58 Mo au lieu de 19,52 Mo, mesuré en session : **gain −5,07 Mo au lieu de −5,14**. Cette variante n'a pas repassé l'émulateur. Elle garde plus de choses que la version essayée, mais S1 la verra passer par sa propre CI.

R8 ne touche que le code. `isShrinkResources` (suppression des ressources non référencées) n'est **pas** proposé : les images sont lues par leur nom dans `assets/`, et le gain serait nul.

## 2. Icônes de la racine (PE-09)

`assets/icones/` : 55 PNG, 355 Ko. `Icones.avecOrigine()` (`Sprites.kt`) cherche d'abord `themes/<thème>/icones/<nom>.webp`, puis seulement `icones/<nom>.png`. Les 55 noms existent dans les cinq thèmes (vérifié dans l'APK 0.1.64) : le repli n'est jamais pris, ces fichiers ne s'affichent jamais.

## 3. Recompression et doublons (PE-10, PE-11, PE-12)

`outils/perf/alleger.py` (PC, Pillow, libwebp, `method=6`, `exact=True`) : 1 625 images des assets. Chaque fichier recompressé est relu et ses pixels décodés comparés à l'original ; il n'est gardé que s'il est identique et plus petit.

| | Fichiers | Gain |
|---|---|---|
| WebP recompressés | 1 126 sur 1 564 | 225 Ko (230 Ko une fois dans le ZIP) |
| PNG convertibles en WebP sans perte | 61 (55 icônes de la racine, 6 effets) | 172 Ko, dont 65 Ko pour les effets |
| Doublons exacts (mêmes pixels) | 42 fichiers en trop | 249 Ko, dont 234 Ko pour l'alias `merveille_veil` |

Commande pour S1 : `python3 outils/perf/alleger.py app/src/main/assets SORTIE`, puis copier les `.webp` de `SORTIE` par-dessus ceux des assets.

Mesures : `mesures/alleger-0.1.64.json`.

## 4. Polices : écarté

`outils/perf/polices.py` réduit les 13 polices aux caractères dont le jeu peut avoir besoin : latin, latin-1, latin étendu A, ponctuation française, plus tout caractère trouvé dans les textes du jeu. Gain : 182 Ko une fois compressé.

La preuve échoue. `outils/perf/preuve_glyphes.py` rend chaque glyphe gardé par FreeType (le moteur de texte d'Android), dans les quatre réglages d'adoucissement et à trois tailles, avant et après la réduction. Certains glyphes changent dans les 13 polices :
- accents combinants, ligatures (`tt`, `ff`…), avec l'adoucissement automatique ;
- dans 4 polices, même sans adoucissement : `±`, `¼`, `]`, `%`…

Le détail est dans `mesures/preuve-glyphes-0.1.64.txt`.

Le changement est minime, mais il n'est pas nul. Pour 0,18 Mo, ce n'est pas la peine.
