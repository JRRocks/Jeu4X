# Guide « Pouce » en 3D (D-38), pour S1

Ce guide adapte la disposition « Pouce » (DA-024, `guide-v1.md`) au style 3D retenu (D-37). Les mesures, les places et l'ordre des boutons ne changent pas ; ce qui change : les pictogrammes plats laissent la place aux icônes 3D de `art/icones/`, et les sprites 3D servent de portraits dans les panneaux.

Maquettes : `apercus/DA-030-guide3d-jeu.png` (unité choisie, ville, évolution, nuit) et `apercus/DA-031-guide3d-autres-ecrans.png` (combat, accueil, menu en jeu, fin de partie). Planche des fichiers : `apercus/DA-032-icones-effets.png`. Source des maquettes : `source/guide3d.html`.

Les maquettes sont des aperçus : les noms de ville, les chiffres et les intitulés sont des exemples. Les textes réels viennent des règles et des ressources de l'application.

## 1. Écran de jeu

| Élément | Mesure | Contenu |
|---|---|---|
| Barre du haut | 62 dp de haut, marges 10 dp, coins 20 dp | `clan_<clan>` 40 dp, « Tour » et son numéro, `icone_vivres` 28 dp + stock + revenu, `icone_points` 28 dp + points / seuil, bouton menu 48 dp |
| Plateau | tout l'écran, sous la barre et le panneau | sprites de `art/sprites/…`, table kraft `#E2C9A0` de jour, `#0C1018` de nuit |
| Panneau du bas | coins 24 dp, poignée 40 × 5 dp | carte de l'objet touché, actions, « Fin du tour » |
| Bouton « Fin du tour » | 58 dp de haut, pleine largeur | `icone_fin_tour` 36 dp + texte ; couleur `btn` de la palette |

Repères sur le plateau (inchangés, en 2D par-dessus les sprites) : losange blanc de 3,5 dp autour de la case choisie ; point blanc sur les cases atteignables ; losange d'alerte (`alert`, fond à 25 %) sur une cible ; l'unité choisie monte de 5 dp.

## 2. Panneaux

- **Unité** : portrait = le sprite `unite_<clan>_<type>` recadré sur le personnage (64 dp), nom, barre de vie 7 dp, puis attaque, défense, pas avec `icone_attaquer`, `icone_fortifier`, `icone_deplacer` en 20 dp. Trois actions au plus par ligne, carrés de 64 dp : icône 34 dp et mot dessous (`icone_fortifier`, `icone_soigner`, `icone_renvoyer`, `icone_lunette`, `icone_prendre`, `icone_exploiter`, `icone_rallier` selon l'unité).
- **Ville** : le panneau monte jusqu'à 530 dp, la case reste visible au-dessus. En tête, le sprite `ville_<clan>_<n>` en portrait. Section « Produire » : une ligne de 54 dp par unité, portrait 44 dp, effet en une ligne, bouton prix (`icone_vivres` 24 dp + coût) ; grisé (`line`) avec la raison quand c'est impossible. Section « Grandir et bâtir » : `icone_agrandir`, `batiment_walls`, `batiment_market`, `exploitation_*` en 40 dp.
- **Évolution** : plein écran sur fond `bg`. L'avancée de départ du clan en tête, puis trois colonnes Fer `#B5452E`, Terre `#3F7F31`, Souffle `#2F6BBE` (fond de colonne à 10 %). Ronds de 62 dp, icône `avancee_<id>` 50 dp ; au rang 3, les deux avancées exclusives côte à côte (ronds 44 dp) séparées par « ou ». États : bord vert `#2E8B57` et ✓ = acquise ; pastille prix = disponible ; gris à 40 % = fermée par le choix.
- **Combat** : face-à-face en portraits 70 dp, PV avant ➜ après, barre de vie avec la perte en rose `#F2B8B0`. Annuler (`icone_annuler`) un tiers, Attaquer deux tiers en couleur `alert`.

## 3. Hors du tour

- **Accueil** : `art/application/accueil_<jour|nuit>.webp` (1080 × 1350, fond transparent) en haut, sur la couleur de table ; le titre au-dessus ; les boutons dans le tiers bas : « Continuer » (`btn`) en premier, puis Nouvelle partie, Défi du jour, Spectateur, Carnet, Réglages, et « Comment jouer » en dernier. Les icônes de ces boutons sont des propositions, à remplacer si S1 préfère.
- **Menu en jeu** : bouton ☰ ; voile `#0006` sur le plateau ; feuille du bas : Reprendre (`btn`), Recommencer, Abandonner, Réglages. Boutons de 56 dp.
- **Fin de partie** : titre, décor d'accueil réduit, puis le classement (emblème `clan_<clan>` 44 dp, villes et avancées, points), « Revoir la partie » et « Rejouer ».

## 4. Fichiers et leur usage

| Dossier | Contenu | Usage |
|---|---|---|
| `art/icones/<64|96|128>/` | 52 icônes PNG transparentes + `icones.json` | 96 px pour les icônes de 24 à 48 dp (demande de S1), 64 et 128 px au besoin. Ajoutées pour S1 : `icone_ville`, `icone_savoir`, `icone_defense` (le même écu que `icone_fortifier`), `icone_menu`, `icone_recommencer`. Le liseré sombre fait partie de l'image : pas de fond à ajouter, de jour comme de nuit |
| `art/application/ic_launcher_foreground_<dpi>.png` | premier plan adaptatif, 108 dp | `mipmap-<dpi>/ic_launcher_foreground.png` ; fond = couleur `#E2C9A0` |
| `art/application/ic_launcher_monochrome_<dpi>.png` | silhouette pour les icônes à thème (Android 13) | `mipmap-<dpi>/ic_launcher_monochrome.png` |
| `art/application/ic_launcher_<dpi>.png` | icône classique 48 dp, carré arrondi | `mipmap-<dpi>/ic_launcher.png` (appareils sans icône adaptative) |
| `art/application/icone_512.png` | 512 px | fiche de l'application, page de pré-version |
| `art/application/lancement_<jour|nuit>.webp` | 960 px = 240 dp en xxxhdpi | écran de lancement Android 12+ : `windowSplashScreenAnimatedIcon`, fond `#E2C9A0` de jour, `#0C1018` de nuit |
| `art/application/accueil_<jour|nuit>.webp` | décor de l'accueil | voir § 3 |
| `art/effets/192/` | 6 bandes de 8 images 192 × 240 + `effets.json` | voir § 5 |

Icône adaptative, à mettre dans `mipmap-anydpi-v26/ic_launcher.xml` :

```xml
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
```

avec `<color name="ic_launcher_background">#E2C9A0</color>`. La version d'essai (D-17) peut garder la même icône ; un bandeau « essai » reste au choix de S1.

## 5. Effets

Chaque effet est une bande horizontale de 8 images de 192 × 240, de la même taille et avec la même ancre que les sprites 192 (`ancre_px` dans `effets.json`) : on pose l'image sur la case comme un sprite, au-dessus de l'unité (ordre 9), à 16 images par seconde, une seule fois, puis on l'efface. Pour une autre taille de case, on met à l'échelle.

| Effet | Quand |
|---|---|
| `impact` | l'attaque touche (sur la case de la cible) |
| `degats` | la cible perd des PV (après `impact`, ou seul pour une riposte) |
| `detruit` | une unité disparaît |
| `capture` | une ville ou un village change de clan |
| `construction` | exploitation, bâtiment ou merveille posés |
| `croissance` | une ville monte de niveau |

## 6. Poids

Icônes (64, 96 et 128) 1,3 Mo, application 0,4 Mo, effets 0,2 Mo, soit 1,9 Mo de plus que les sprites. Si l'APK serre, ne garder que les icônes 96 et laisser Android réduire.

## 7. La nuit du jeu (règles : S2, `docs/game-design/nuit.md`)

Maquette : `apercus/DA-033-nuit-du-jeu.png`. La nuit du jeu s'ajoute à la palette choisie (Jour franc ou Nuit, D-33) ; elle ne la remplace pas.

| Sprite (dans chaque dossier `sprites/…/<palette>/<taille>/`) | Rôle | Ordre de dessin |
|---|---|---|
| `antre` | Antre des monstres, lieu gardé en mémoire une fois vu | 4 (comme un lieu) |
| `lueur_ville` | Halo chaud sous une ville, la nuit seulement | 3,5 (avant la ville) |
| `voile_nuit` | Voile bleu de la nuit, sur chaque case ; deux fois sur une case hors de vue (à la place de `calque`) et sur les nuages | 6 (à la place de `calque`) |
| `monstre_mist_prowler`, `monstre_tide_howler`, `monstre_glow_eater` | Rôdeur de brume, Hurle-marée, Mange-lueur ; contour clair compris | 8 (comme une unité, sans anneau) |

- La nuit, la table passe de `#E2C9A0` à `#4A4A5E` (palette Jour franc) ou de `#0C1018` à `#05070D` (palette Nuit). Transition : 0,5 s.
- Barre du haut, la nuit : `icone_soir` et « Nuit 1/2 », « Nuit 2/2 ».
- Annonces : carte centrée, `icone_soir` ou `icone_aube` en 96 dp, titre « Le soir tombe » ou « L'aube se lève », une phrase ; elle part au premier toucher ou après 2,5 s. À l'aube, les monstres s'effacent avec l'effet `detruit`.
- Action « Combler un antre » : `icone_combler`.
- Les noms des monstres et les textes des annonces viennent des ressources de l'application.
