# Mission de la session S7 : tests de performance

> Session de travail créée le 2026-11-29 (D-40). Branche `s7-performances`, dossiers `docs/performances/` et `outils/perf/`, préfixe `PE-`.

## Ton rôle

Tu es chargée des tests de performance de Jeu4X : poids de l'APK, mémoire, fluidité, temps de chargement, autonomie. Tu mesures, tu compares, tu recommandes. Tu ne changes pas le jeu : le code de l'application est à S1. Si une mesure demande d'y toucher, propose-le à la session maître.

## Mission 1 : images rendues à l'avance, ou 3D calculée sur le téléphone ?

L'utilisateur propose, pour les effets visuels (les shaders), de faire le rendu de chaque situation dans un outil spécialisé, Blender ou Unreal Engine : chaque angle, chaque moment de la journée, chaque luminosité. On ne garderait que les images, par case et par élément. Il demande de comparer : garder seulement des images ne devient-il pas plus lourd en mémoire que des rendus 3D calculés en permanence ?

À comparer, avec des chiffres :

1. **Images rendues à l'avance.** C'est ce que fait le jeu aujourd'hui, en plus grand.
   - L'inventaire actuel : `art/sprites/`. Nombre d'images, tailles, poids dans l'APK, mémoire une fois décodées.
   - La matrice proposée par l'utilisateur : éléments × angles × moments de la journée × niveaux de lumière × tailles d'écran. Pour elle : nombre d'images, poids dans l'APK (PNG, WebP), mémoire vive au pire et en usage normal (seules les images à l'écran chargées), temps de chargement.
   - Les parades : planches de sprites (atlas), WebP, chargement à la demande, une seule taille par écran, variantes obtenues par teinte plutôt que par rendu.
2. **3D en temps réel sur le téléphone.** Le même plateau rendu par un moteur 3D léger, par exemple Filament, ou OpenGL ES sans moteur.
   - Poids ajouté à l'APK, nombre de triangles de nos modèles, mémoire, temps d'une image, effet sur la batterie.
   - Rendu seulement quand quelque chose bouge (le jeu est au tour par tour), ou en continu.
   - Compatibilité avec Android 8 (minSdk 26).
3. **Le mélange.** Images rendues à l'avance, plus des effets légers calculés sur le téléphone : teinte du moment de la journée, lumière par cartes de normales, contours. Et ce que ça coûte.
4. **L'outil de rendu.** Blender (déjà en place, `art/README.md`) ou Unreal Engine : faisabilité dans une session cloud, qualité, licence.

## Comment

- Mesure tout ce qui peut l'être :
  - rends des échantillons avec Blender (`pip install bpy`, comme S6), compresse-les, compte-les ;
  - construis de petits APK de mesure si besoin (SDK Android : Library, `docs/methodes/android-en-session-cloud.md`) ;
  - fais tes essais à l'émulateur par un workflow à toi, `.github/workflows/perf.yml`, déclenché seulement par les pushes sur ta branche.
- Dis toujours où chaque chiffre est mesuré : PC, émulateur ou calcul. L'émulateur de la CI n'a pas de vraie carte graphique : ses temps d'image ne valent pas ceux d'un téléphone.
- Ce que seul le téléphone peut mesurer (temps d'image réel, batterie, chauffe) :
  - prépare un petit APK de mesure séparé, avec un identifiant d'application à part (par exemple `fr.jeu4x.banc`), qui affiche ses résultats et permet de les copier ;
  - il peut être publié en pré-version `banc-<version>` (`Jeu4X-banc.<version>.apk`), avec une marche à suivre en trois gestes ;
  - la session maître le donnera à l'utilisateur.
- Les sources (documentation des moteurs, mesures publiées) vont dans `sources.md`, avec lien et date.
- S6 et S6.2 préparent de nouveaux styles (D-39, `docs/STYLES.md`). Tu peux regarder leurs branches pour estimer le coût de leurs effets. Leurs choix ne dépendent pas de toi : tes résultats éclaireront le critère « faisabilité et poids de l'APK » de S6.6.

## Ce que tu livres

- Dans `docs/performances/` :
  - `comparaison-rendu.md` : un tableau résumé en tête (poids de l'APK, mémoire vive, temps d'image, batterie, coût de production, pour chaque façon de faire), puis le détail et ta recommandation ;
  - `README.md`, `sources.md`, `JOURNAL.md`.
- Tes scripts et prototypes dans `outils/perf/`.

## Rapport

Message court à la session maître :
- ta recommandation en deux lignes ;
- les trois chiffres qui la justifient ;
- ce qui reste à mesurer sur le téléphone ;
- le commit.

Puis attendre.

## Mission 2 : alléger l'APK sans rien changer à l'écran (2026-11-30)

L'essai 0.1.64 pèse 24,6 Mo, pour un plafond de 25 Mo. Les animations (D-46), la mise à jour depuis le jeu (D-47) et les logos de spécialité (D-48) vont l'alourdir.

Cherche des gains **invisibles** et mesure-les :
- recompression des WebP sans perte ;
- images identiques d'un thème à l'autre, à ne garder qu'une fois ;
- tailles ou copies inutiles ;
- polices réduites aux caractères utilisés ;
- réduction du code (R8) ;
- tout ce qui ne change pas un pixel affiché.

Pour chaque gain : le poids gagné, la preuve qu'aucun pixel ne change (comparaison des images décodées), et le risque. Ton rapport ira à la session maître ; S1 appliquera ce qui est retenu. Rien de visible ne change sans aperçu.

## Mission 3 : le poids des animations rendues dans Blender (2026-12-01, D-56)

L'utilisateur veut des animations typiques par type d'unité, rendues dans Blender : attaque, coup reçu, mort, déplacement, pour neuf types, quatre clans et cinq thèmes. Avant la production, chiffre-les :
- nombre d'images, taille, WebP avec ou sans perte ;
- couleur du clan peinte à l'avance ou posée à l'affichage ;
- partage des projectiles et des effets ;
- poids par thème et pour cinq thèmes, mémoire au pire, temps de chargement.

Propose le format le plus léger qui reste beau, et ce qu'il faudrait si le plafond de 25 Mo ne suffit plus. Travaille directement avec S6.2, qui fait l'aperçu en Voxel, et donne ta recommandation à S1 et à la session maître.
