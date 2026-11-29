# Jeu4X : audit et critique de l'interface (D-43, étape 1)

Méthode : revue de conception seule (le détecteur d'Impeccable ne s'applique pas : plateforme native Android). Mode **Operate** pour les menus et panneaux, mode **Read** pour « Comment jouer ».
Sources lues : code Compose de `app/src/main/kotlin/fr/jeu4x/app/` (état du dépôt au 2026-11-29), `strings.xml`, `strings_aide.xml`, `theme.json` (Voxel), captures `app/build/captures/*.png` (Robolectric, 1080×2400, thème Voxel sauf `reglages-theme` en Art déco), planche des 55 icônes `art/icones/128/`.
Rien n'a été vu sur un vrai téléphone. Les captures Robolectric n'ont **ni barre d'état ni barre de navigation** : tout ce qui touche aux insets est déduit du code, pas vu.

Gravité : **P0** bloque la tâche · **P1** gêne fort ou enfreint une règle Material/PRODUCT.md · **P2** agaçant, contournable · **P3** finition.
Scores de critique : heuristiques de Nielsen H1 à H10, de 0 à 4 (H1 état du système, H2 langage du joueur, H3 contrôle et liberté, H4 cohérence, H5 prévention des erreurs, H6 reconnaître plutôt que se souvenir, H7 souplesse et efficacité, H8 sobriété, H9 réparer une erreur, H10 aide). `n/a` quand l'heuristique ne s'applique pas à l'écran.

---

## 0. Synthèse

### Note d'ensemble (critique, heuristiques)

| # | Heuristique | Note | Constat principal |
|---|---|---|---|
| 1 | État du système | 3 | Barre du haut claire (tour, vivres, points) ; mais le tour s'affiche deux fois (barre + bandeau) et l'entretien des unités n'apparaît nulle part. |
| 2 | Langage du joueur | 2 | « Pas », « fermée » / « ferme Forge », « revenu », « Renvoyer » : mots de règle, pas de joueur. L'aide parle de « chiffre entre parenthèses » qui n'existe pas à l'écran. |
| 3 | Contrôle et liberté | 2 | Annuler un coup et recommencer son tour : très bien. Mais le Back système ne ferme pas l'arbre, ne sort pas de la fin de partie, et la revue ne ramène jamais à la fin. |
| 4 | Cohérence | 1 | « Annuler » = deux actions différentes avec la même icône ; quatre façons de revenir (« Accueil », « Fermer », « Carnet », Back) ; actions destructives en vert ; trois noms pour « rejouer la même carte ». |
| 5 | Prévention des erreurs | 3 | Annonce exacte du combat, confirmation de fin de tour et d'abandon. Mais « Oui » d'abandon est un bouton vert principal. |
| 6 | Reconnaître | 2 | Icônes dessinées mais à peine utilisées (10 sur 55) ; beaucoup de phrases là où une icône suffit (PRODUCT.md, principe 1). |
| 7 | Souplesse | 2 | Aucun raccourci en partie vers Réglages ou Aide ; le joueur doit quitter la partie (5 touchers aller, 2 retour). |
| 8 | Sobriété | 2 | Panneau du bas bien tenu ; accueil à 7 boutons empilés ; arbre en 3 colonnes de pavés de texte. |
| 9 | Réparer une erreur | 3 | Annulation à chaud. Erreurs d'import/export muettes (`runCatching` sans message, `MainActivity.kt:144-153`). |
| 10 | Aide | 3 | « Comment jouer » + partie guidée en 19 bulles : solide. Mais inaccessible depuis une partie, et pas proposée au premier lancement. |
| **Total** | | **23/40** | **Acceptable** : bonne base de jeu, interface à unifier. |

### Note d'ensemble (audit natif)

| # | Dimension | Note | Constat principal |
|---|---|---|---|
| 1 | Accessibilité (TalkBack) | 1 | `Icone()` a toujours `contentDescription = null` (`Sprites.kt:136`) ; bouton menu sans nom ; plateau en `Canvas` sans aucune sémantique ; aucun appui long (exigé par PRODUCT.md). |
| 2 | Performance | 3 | Décodage d'images mémorisé, `LazyColumn` au carnet. Non mesuré sur téléphone. |
| 3 | Thème et couleurs | 2 | Rôles Material remappés depuis l'habillage (`Theme.kt:57-64`), mais l'écran de partie lit ses propres teintes (`teintesInterface()`) et plusieurs hex en dur (`EcranPartie.kt:544-547`, `:859`, `:906`, `:981`). |
| 4 | Conformité Android | 2 | Back système mal géré en partie ; pas de barre d'application ni de flèche retour ; Toast au lieu de Snackbar ; insets système ignorés. |
| 5 | Adaptation | 1 | Pas de verrouillage d'orientation (`AndroidManifest.xml`) et aucune mise en page paysage ou tablette ; tailles de police fixes qui risquent de casser à 130 %. |
| **Total** | | **9/20** | **Faible** |

### Les problèmes les plus graves

1. **[P1] Insets système ignorés.** Aucun `enableEdgeToEdge`, aucun `windowInsetsPadding` / `safeDrawingPadding` dans tout le code Compose (seul `CrashActivity.kt:83` les gère). Avec `targetSdk = 35`, Android 15 impose l'affichage bord à bord : la barre du haut (12 dp du bord, `EcranPartie.kt:419`) passe sous la barre d'état, et « Fin du tour » (14 dp du bas, `:650`) sous la barre de gestes. À vérifier sur le téléphone, mais le code ne laisse pas de doute.
2. **[P1] Back système incohérent en partie** (`MainActivity.kt:174`). Il n'ouvre ou ne ferme que le menu. Il ne ferme ni l'arbre d'évolution, ni l'annonce de combat, ni la confirmation de fin de tour. Sur l'écran de fin, il ouvre un menu caché derrière la fenêtre de fin : il ne se passe rien de visible.
3. **[P1] TalkBack muet sur les icônes et le plateau.** Bouton menu (`EcranPartie.kt:453`) sans nom ; valeurs « 7 +4 » et « 1/63 » lues sans dire « vivres » ni « points » ; plateau impossible à jouer à la voix. PRODUCT.md exige que chaque icône seule se dise et s'affiche par appui long.
4. **[P1] Contraste du texte vert sur bleu nuit.** Les `OutlinedButton` et `TextButton` (Accueil, Fermer, Exporter, Importer, Revoir, Rejouer, Passer le guide, Abandonner, menu en jeu) écrivent en `primary` #2F8A24 sur `panneau` #2E3550 : **2,7:1** de jour et 3,1:1 de nuit (calculé), sous le seuil de 4,5:1 fixé par PRODUCT.md. Le test `ContrastesTest` ne couvre manifestement pas ce couple.
5. **[P1] « Annuler » a deux sens.** Dans le panneau du bas, il défait le dernier coup ; dans l'annonce de combat, il renonce à l'attaque. Même mot, même icône (`icone_annuler`, `EcranPartie.kt:606` et `:716`). L'icône, une flèche de retour, se lit mal à 26 dp (voir `plateau-choix.png` : une tache grise).
6. **[P1] Navigation sans fond** : Réglages et Aide inaccessibles en partie ; la revue lancée depuis la fin de partie ne revient pas à la fin mais au carnet (`PartieViewModel.kt:206-210`).

---

## 1. Accueil (`EcranMenuPrincipal.kt`, capture `menu-principal.png`)

Ce qui marche : le décor flottant de l'île donne une vraie identité ; le bouton principal (vert, plein) est le seul à l'être ; « Continuer » prend la première place quand une partie est sauvée.

Problèmes :
- **[P1] Sept choix d'un coup** (Continuer + 6 entrées, `MainActivity.kt:130-137`). La règle de charge cognitive veut 4 au plus. « Comment jouer » tombe sous la ligne de flottaison (coupé sur la capture) et la version encore plus bas.
- **[P2] Hiérarchie plate des entrées secondaires.** Défi du jour (un mode de jeu) a le même poids que Réglages (un outil). Les modes de jeu ne sont pas regroupés.
- **[P2] Premier lancement sans proposition de partie guidée.** Le nouveau joueur doit penser à « Comment jouer », puis descendre à « Jouer la partie guidée » (2 touchers + défilement).
- **[P2] Bouton principal à coins carrés** sur la capture alors que `forme(28.dp)` est demandé : l'habillage Voxel force des angles droits, les autres écrans (Nouvelle partie, Aide) gardent des pilules. Formes incohérentes d'un écran à l'autre.
- **[P3] Libellé en majuscules** pour le seul bouton principal (`libelle()`), en casse normale pour les autres.
- **[P2] Rien sur la partie en cours** : « Continuer la partie » ne dit ni le clan, ni le tour, ni le score.

Audit natif : cibles 52-56 dp (OK) ; décor `contentDescription = null` (OK, décoratif) ; Back = quitter l'appli (OK) ; insets non gérés : le titre est à 40 dp du haut, il passe probablement sous la barre d'état mais sans dommage ; tailles en dur (`40.sp`, `14.sp`, `18.sp`, `16.sp`, `12.sp`) au lieu de `displaySmall`, `bodyMedium`, `labelLarge`… ; couleurs tirées de l'habillage (`c.accent`, `c.panneau`), pas des rôles Material.

Scores : H1 2 · H2 3 · H3 3 · H4 2 · H5 n/a · H6 2 · H7 2 · H8 2 · H9 n/a · H10 2.

## 2. Nouvelle partie (`EcranNouvellePartie.kt`, capture `reglage.png`)

Ce qui marche : « Commencer » reste collé en bas, au pouce, toujours visible (`:103`) ; le choix courant est marqué par la couleur pleine et non par la seule bordure.

Problèmes :
- **[P1] Sept décisions sur un seul écran** (joueurs, joueurs humains, niveau, clan, nuits, code, texte d'explication). Le code de carte et les nuits sont des options avancées : elles devraient se replier.
- **[P1] Pas de retour visible.** Seul le Back système ramène à l'accueil. Aucune barre d'application, aucune flèche.
- **[P2] Libellés ambigus** : « Nombre de joueurs » vs « Joueurs sur ce téléphone » : le joueur doit comprendre que le second est inclus dans le premier.
- **[P2] Le clan choisi par défaut n'est pas celui affiché en tête** sur la capture (Murailliers cochés en 2e position) : normal, mais la carte choisie peut sortir de l'écran ; aucun rappel près de « Commencer ».
- **[P2] Les résumés de clan sont des phrases de règle** (« Attaque : +2 vivres par unité détruite… ») : candidates idéales pour « nombre + icône » (voir l'inventaire).
- **[P3] Texte gris à 75 % d'opacité** sur les cartes de clan (`:178`) : contraste à vérifier.

Audit natif : `Pastille` et cartes de clan sont des `clickable` sans rôle ni état sélectionné (`:170`, `:215`) : TalkBack dit « 2 », pas « 2 joueurs, sélectionné, bouton radio » ; utiliser `selectable(role = Role.RadioButton)` dans un `selectableGroup`. Hauteur des pastilles ≈ 44-48 dp (limite). L'interrupteur des nuits n'est pas relié à son texte (`toggleable` sur la ligne) : la cible est le seul `Switch`. Champ de code sans `KeyboardOptions` (majuscules, pas de correction) ni gestion de l'IME : le clavier peut cacher le champ (pas d'`imePadding`). Tailles en dur.

Scores : H1 3 · H2 2 · H3 2 · H4 2 · H5 3 · H6 3 · H7 2 · H8 2 · H9 3 · H10 2.

## 3. Réglages (`EcranReglages.kt`, captures `reglages.png`, `reglages-theme.png`)

Ce qui marche : vignettes de thème grandes et parlantes ; `selectable(role = Role.RadioButton)` sur les vignettes (`:98`), seul endroit du jeu où la sémantique est juste ; les réglages s'appliquent tout de suite.

Problèmes :
- **[P1] Inaccessible pendant une partie.** Couper la musique en partie demande : menu → Accueil → Réglages → interrupteur → Accueil → Continuer (6 touchers).
- **[P2] Interrupteurs illisibles en Art déco** : rond foncé sur piste dorée, impossible de dire « allumé » ou « éteint » (capture `reglages-theme.png`). Le `Switch` Material n'est pas teinté par rôles (`checkedTrackColor`, `checkedThumbColor`).
- **[P2] « Accueil » en haut à droite** comme retour : loin du pouce, et le mot ne correspond pas à l'action standard (retour).
- **[P2] « ✓ » en dur** (`:107`) : un glyphe de police, pas une icône du thème (contraire à D-43).
- **[P3] Licences en 12 sp à 80 %** : contraste à vérifier, mais texte de service.
- **[P3] « Vitesse de l'ordinateur »** en puces Posée / Normale / Rapide alors que le niveau, sur l'autre écran, est en pastilles : deux composants pour le même type de choix.

Audit natif : `Interrupteur` (`:117`) : la ligne entière n'est pas `toggleable`, seul le `Switch` réagit et TalkBack ne lie pas le libellé ; cibles des `FilterChip` : 32 dp de haut visuellement (Material garantit 48 dp de zone, OK). Pas de barre d'application.

Scores : H1 3 · H2 3 · H3 2 · H4 2 · H5 n/a · H6 3 · H7 1 · H8 3 · H9 n/a · H10 n/a.

## 4. Carnet (`EcranCarnet.kt`, capture `carnet.png`) et revue (`EcranPartie.kt:274-320`, capture `revue.png`)

Ce qui marche : la fiche dit l'essentiel (résultat, tours, clans, date, code) ; la revue coup par coup avec curseur est une vraie fonction de joueur.

Problèmes :
- **[P1] Retour à la ligne cassé** : « Veilleur / s / d'Astres » (capture). La rangée des clans est une `Row` sans retour (`EcranCarnet.kt:70`) : passer en `FlowRow`, ou en emblèmes seuls.
- **[P1] Contraste** des boutons « Accueil », « Exporter le carnet », « Importer » (vert sur bleu nuit, ≈ 2,7:1).
- **[P2] Export et import muets en cas d'échec** (`MainActivity.kt:144-153` : `runCatching` sans message) ; succès annoncé par `Toast`, pas par `Snackbar`.
- **[P2] Export et import avant la liste** : action rare placée au-dessus du contenu ; à mettre dans un menu de débordement.
- **[P2] Résultat en texte seul** (« Défaite ») : une icône de victoire / défaite se lirait d'un coup d'œil en liste.
- **[P2] Revue : boutons ⏮ ◀ ▶ ⏭ en glyphes Unicode** (`EcranPartie.kt:310-313`) et libellés « Tour / Coup / Coup / Tour » : deux paires de mots identiques, on distingue précédent et suivant au seul glyphe. Contraire à D-43 (aucun pictogramme hors icônes dessinées).
- **[P2] Revue : la chaîne `revue_exporter` existe mais le bouton n'est plus là**, alors que le commentaire (`:270`) promet l'export.
- **[P2] Revue : seul retour = « Carnet »**, même si on venait de la fin de partie (voir carte de navigation).
- **[P3] Score des joueurs tronqué à droite** (« Ve… ») dans la revue comme en partie.

Audit natif : la fiche est `clickable` sans rôle bouton ni libellé de résumé ; `LazyColumn` (OK) ; liste vide : texte seul, sans action (« Jouer une partie »).

Scores : H1 3 · H2 3 · H3 2 · H4 2 · H5 n/a · H6 2 · H7 3 · H8 3 · H9 1 · H10 n/a.

## 5. Défi du jour (`PartieViewModel.kt:269`, fin `EcranPartie.kt:926-935`)

Ce qui marche : un toucher lance la partie ; le record du jour s'affiche sur le bouton d'accueil.

Problèmes :
- **[P1] Aucune présentation du défi** : ni clan imposé, ni règle (le moins de tours ?), ni record avant de commencer. On découvre l'enjeu seulement à la fin (« Nouveau record du jour : %d tours »).
- **[P2] À la fin d'un défi, pas de « Nouvelle partie »** (`:971`) ; « Rejouer » relance le même défi, ce qui est voulu, mais rien ne le dit.
- **[P2] `defi_rate` « Le défi se gagne : retentez votre chance aujourd'hui »** : la phrase n'explique pas pourquoi on a raté.
- **[P3] Le carnet note le défi par du texte** (« Défi du jour · ») ; une icône suffirait.

Scores : H1 2 · H2 2 · H3 3 · H4 3 · H5 n/a · H6 2 · H7 3 · H8 3 · H9 n/a · H10 1.

## 6. Spectateur (`PartieViewModel.kt:280`, `EcranPartie.kt:660-697`, `:936-970`)

Ce qui marche : mode utile pour voir l'IA progresser ; compteur de victoires par clan.

Problèmes :
- **[P2] Réglages cachés** : nombre de joueurs et niveau viennent de la dernière « Nouvelle partie » (`reglage.nbJoueurs`, `reglage.niveau`) sans que l'écran le dise.
- **[P2] Pas de commande de vitesse ni de pause** sur place ; il faut sortir pour changer la vitesse de l'ordinateur.
- **[P2] Compteur en une ligne de texte serrée** (« 3 parties : Crocs-Rouges 1 · Murailliers 2 · … ») : à mettre en emblèmes + nombres.
- **[P3] Deux sorties** (« Accueil » plein vert en bas, et menu → Accueil) : doublon, sans gravité.

Scores : H1 2 · H2 3 · H3 3 · H4 3 · H5 n/a · H6 2 · H7 2 · H8 3 · H9 n/a · H10 1.

## 7. Comment jouer et partie guidée (`EcranAide.kt`, `Guide.kt`, `BulleGuide` `EcranPartie.kt:324`, captures `aide.png`, `guide.png`)

Ce qui marche : une page à la fois, numérotée ; textes courts et justes ; la partie guidée apprend en jouant (19 étapes déclenchées par l'état), se passe d'un toucher, ne parle jamais pendant le tour de l'ordinateur.

Problèmes :
- **[P1] Le texte contredit l'écran** : `aide_vivres_texte` et `guide_08_vivres` parlent du « chiffre entre parenthèses » ; la barre affiche « 7 +4 », sans parenthèses. `guide_12_grandir` dit « puis Grandir » : aucun bouton ne porte ce mot (tuile « +2 revenu » avec une maison). `guide_09_exploiter` dit « puis Cueillette » : le bouton dit « Cueillette (2) : +1 revenu ».
- **[P1] Inaccessible en partie** : aucune entrée « Comment jouer » dans le menu en jeu.
- **[P2] Pages de texte sans aucune image** : douze pages, zéro icône, alors que chaque notion (vivres, ville, combat, soin…) a son icône dessinée.
- **[P2] Deux boutons verts pleins l'un sous l'autre** (« Suivant » et « Jouer la partie guidée ») : deux actions principales concurrentes.
- **[P2] « Précédent » désactivé presque invisible** sur la page 1 (capture) ; « Fermer » en haut à droite, en vert sur bleu nuit (contraste ≈ 2,7:1).
- **[P2] Pas de geste de glissement** entre pages (un `HorizontalPager` serait l'usage attendu).
- **[P2] Bulle de guide posée sur le plateau** (capture `guide.png`) : elle cache la capitale qu'elle présente ; « Passer le guide » en vert sur bleu nuit.
- **[P3] Seuil de points en dur** dans l'aide (`SEUIL_DEUX = 64`, `EcranAide.kt:50`) alors que la barre montre parfois /63 (3 joueurs) : juste à deux joueurs seulement.

Audit natif : mode Read : la colonne de texte fait 16 sp / 23 sp d'interligne, mesure correcte ; Back = accueil (OK) ; pas de `heading()` sur les titres de page pour TalkBack.

Scores : H1 3 · H2 2 · H3 3 · H4 2 · H5 n/a · H6 2 · H7 2 · H8 3 · H9 n/a · H10 3.

## 8. Fin de partie (`Fin`, `EcranPartie.kt:895-975`, capture `fin.png`)

Ce qui marche : classement lisible avec emblèmes, villes, avancées, points ; musique de fin qui marque le moment.

Problèmes :
- **[P1] Quatre sorties concurrentes** : Revoir, Rejouer, Nouvelle partie, Accueil. « Rejouer » (même carte) et « Nouvelle partie » ne se distinguent que par le mot ; « Recommencer la partie » dans le menu fait la même chose que « Rejouer ».
- **[P1] Back sans effet visible** (il ouvre le menu caché derrière la fenêtre).
- **[P2] « Revoir » mène à la revue, qui ne ramène qu'au carnet** : on perd l'écran de fin et son classement.
- **[P2] L'annonce de seuil reste visible et tronquée derrière le voile** (« Crocs-Rouges a atteint le seuil : il gagne au début… ») et la puce « 64/63 ! » : bruit au moment de conclure.
- **[P2] Fenêtre au centre** : les quatre boutons tombent entre 55 % et 75 % de la hauteur, hors de la zone du pouce ; le bas de l'écran reste occupé par le panneau grisé.
- **[P3] Victoire et défaite ont le même habillage** : seul le mot change ; pas d'icône ni de couleur de victoire.

Audit natif : voile en hex en dur (`Color(0x99000000)`, `:906`) ; pas de `Dialog`/`paneTitle` : TalkBack ne sait pas qu'une fenêtre s'est ouverte ; `clickable(enabled = false) {}` pour bloquer les touchers : le plateau reste lisible par TalkBack derrière.

Scores : H1 3 · H2 3 · H3 1 · H4 2 · H5 3 · H6 3 · H7 2 · H8 2 · H9 n/a · H10 n/a.

## 9. Barre du haut (`BarreHaut`, `EcranPartie.kt:409-457`, et `Scores` `:471-496`, `BandeauTour` `:381`)

Ce qui marche : emblème du clan qui joue, tour, vivres + gain, points / seuil : l'essentiel en une ligne, en icônes. Passage en « Nuit 2/2 » avec icône.

Problèmes :
- **[P1] Sous la barre d'état** sur Android 15 (voir § 0, insets).
- **[P1] Bouton menu sans nom** (`:453`) et icône `icone_menu` = une pile de dalles grises (planche) : ne se lit pas comme « menu ».
- **[P1] Valeurs muettes pour TalkBack** : `contentDescription = resume` sur la rangée (`:421`) écrase tout le contenu par « Tour 2 · Votre tour » : vivres et points ne sont jamais dits.
- **[P2] Le tour s'affiche deux fois** : dans la barre (« TOUR 1 ») et dans le bandeau qui apparaît 1,1 s (« Tour 1 · Votre tour »), l'un sous l'autre (capture `plateau-choix.png`).
- **[P2] Puces de score tronquées** (3e joueur coupé à droite, `horizontalScroll` sans indice de défilement) ; nom complet du clan + « (vous) » + « 3/63 » : trop long pour 360 dp.
- **[P2] Seuil répété** dans chaque puce (« /63 ») alors qu'il est déjà dans la barre.
- **[P2] Pas d'entretien des unités** : la chaîne `partie_unites` « Unités %d / %d » existe mais n'est utilisée nulle part. Le joueur ne voit pas qu'il est au plafond avant d'essayer de produire.
- **[P3] L'emblème du joueur est un carré jaune plein** sur la capture alors que le code demande un rond (`rond()`) : l'habillage Voxel force les angles.
- **[P3] « 1/63 » se lit comme une fraction** : sans légende, « 63 » n'est pas compris comme « points pour gagner ».

Scores : H1 3 · H2 2 · H3 n/a · H4 3 · H5 n/a · H6 3 · H7 n/a · H8 2 · H9 n/a · H10 1.

## 10. Panneau du bas (`PanneauBas`, `EcranPartie.kt:638-734`, captures `plateau.png`, `ville.png`)

Ce qui marche : disposition « Pouce » respectée : trois boutons carrés et « Fin du tour » plein large en bas. Le premier bouton change selon le contexte (Capitale, Ville, Rallier, Prendre, Combler, Renvoyer).

Problèmes :
- **[P1] « Fin du tour » sous la barre de gestes** sur Android 15 (14 dp de marge, `:650`).
- **[P1] « Annuler » à double sens** (voir § 0) et icône illisible à 26 dp.
- **[P1] Bouton contextuel instable** : la même place sert à « Capitale » (aller voir), « Rallier » (prendre un village) et « Renvoyer » (supprimer l'unité, icône X rouge). Une action destructive arrive sous le pouce là où, une seconde avant, il y avait une action anodine. Pas de confirmation pour « Renvoyer ».
- **[P2] « Évolution » toujours au même rang que l'action de l'unité** : bien ; mais quand rien n'est choisi, la ligne d'aide (« Touchez une de vos unités… ») flotte au-dessus d'un vide de 64 dp min.
- **[P2] Exploiter une case = un `Button` Material simple** (`:683`) au milieu d'un panneau de boutons carrés : rupture de style.
- **[P2] Coûts recopiés dans l'interface** (`listOf(2, 3, 5)`, `listOf(1, 1, 2)`, `:684` ; prix des bâtiments `:819-823` ; `FICHES` `:745`) au lieu d'être lus dans le moteur : contraire à PRODUCT.md, principe 3 (« l'écran montre ce que le moteur permet »). Un changement de règle fera mentir l'écran.
- **[P3] Poignée de tiroir** (`:653`) qui ne tire rien : fausse promesse de geste.

Audit natif : `BoutonCarre` 56 dp de haut (OK), `clickable` sans `Role.Button` ; icône sans nom, mais le mot est lu (OK tant que le mot reste) ; « ÉVOLUTION » en majuscules forcées par l'habillage.

Scores : H1 3 · H2 2 · H3 3 · H4 1 · H5 2 · H6 3 · H7 3 · H8 3 · H9 3 · H10 2.

## 11. Panneau d'unité (`CarteUnite`, `:555-575`, capture `plateau-choix.png`)

Ce qui marche : portrait 3D, nom, barre de vie verte ; la consigne change selon l'état (peut agir, vient d'arriver, a fini).

Problèmes :
- **[P1] Caractéristiques en phrase** : « PV 10/10 · Attaque 3 · Défense 3 · Pas 1 » : cinq nombres collés en 13 sp gris. Les icônes `icone_attaquer`, `icone_defense`, `icone_deplacer` existent déjà ; il manque une icône de vie.
- **[P2] Portée et vision absentes** : archer et catapulte frappent de loin, l'astronome voit loin, mais la fiche ne le dit pas.
- **[P2] « Pas »** : mot de règle ; le joueur dit « déplacement ».
- **[P2] Consigne « Points blancs : aller. Points rouges : attaquer. »** répétée à chaque sélection ; une légende à pastilles + icônes suffirait.
- **[P3] Barre de vie de 130 dp fixe** et couleurs en dur (`0xFF2E8B57`, `0xFFF2B8B0`) hors thème.

Scores : H1 3 · H2 2 · H3 n/a · H4 3 · H5 n/a · H6 2 · H7 n/a · H8 2 · H9 n/a · H10 2.

## 12. Panneau de ville (`PanneauVille`, `:778-831`, captures `ville.png`, `ville-tard.png`)

Ce qui marche : tuiles avec image, nom et prix (icône vivres + nombre) : bon modèle « nombre + icône » à généraliser.

Problèmes :
- **[P1] Les deux cadeaux de croissance ont la même image** (`icone_agrandir`, `:815`) ; seul le texte (« +2 revenu », « +2 unités entretenues ») les distingue.
- **[P2] En-tête en phrase** : « Capitale niveau 3 · revenu 12 ».
- **[P2] « Rien à faire ici pour l'instant. »** : n'explique pas pourquoi (pas assez de vivres ? plafond d'unités ?).
- **[P2] Village neutre : consigne de 2 lignes** (`ville_village`) dans un panneau prévu pour une ligne.
- **[P2] Pas d'information de production en cours** ni d'entretien (unités / plafond) dans la ville.
- **[P3] Tuiles de 92 dp en défilement horizontal sans indice** quand il y en a plus de trois.

Audit natif : tuiles `clickable` sans rôle et sans `contentDescription` combinant nom + prix (TalkBack lit « Lancier 4 », acceptable) ; cibles 92×112 dp (OK).

Scores : H1 2 · H2 2 · H3 3 · H4 3 · H5 3 · H6 3 · H7 n/a · H8 3 · H9 n/a · H10 2.

## 13. Arbre d'évolution (`Arbre`, `:835-892`, capture `arbre.png`)

Ce qui marche : trois branches nommées (Fer, Terre, Souffle) ; ce qui est achetable ressort en vert plein ; chaque avancée a son icône.

Problèmes :
- **[P1] Mots coupés** : « Cartograph / es » (capture), colonnes de 1/3 d'écran à 12 sp.
- **[P1] « fermée » et « ferme Forge » se contredisent à l'œil** : « fermée » veut dire « pas encore ouverte » (prérequis) ou « exclue par un choix » ? « (ferme Forge) » veut dire « exclut Forge ». Trois sens autour d'un même mot.
- **[P1] Back ne ferme pas l'arbre** (voir § 0) ; « Fermer » est en haut à droite.
- **[P2] Mur de texte** : 15 cartes de 3 à 5 lignes, effets en 11 sp à 85 % d'opacité. Les effets se disent mieux en « nombre + icône ».
- **[P2] Couleur seule pour l'état** : acquise = vert foncé (`VERT_ACQUISE`), achetable = vert d'accent, fermée = gris. Le vert acquis et le vert achetable sont très proches (capture : les trois premières sont achetables, aucune acquise ; on ne peut pas savoir sans lire). Ajouter une coche / un verrou.
- **[P2] Pas de lien visuel entre étages** (prérequis) ni d'exclusion (au 3e étage) : le joueur doit lire « ferme X ».
- **[P2] Plein écran opaque** : le joueur perd de vue ses vivres de l'écran de partie (seul le titre les rappelle) et le contexte.

Audit natif : cartes `clickable(enabled = permise)` sans rôle ni état ; titre de 19 sp en dur ; `clickable(enabled = false) {}` pour bloquer le plateau : TalkBack lit encore le plateau dessous.

Scores : H1 2 · H2 1 · H3 1 · H4 2 · H5 2 · H6 2 · H7 2 · H8 1 · H9 n/a · H10 2.

## 14. Annonce de combat (`PanneauCombat`, `:579-614`, capture `combat.png`)

Ce qui marche : le meilleur écran du jeu : face-à-face, « PV 7 ➜ 6 » de chaque côté, barres avec la perte en rose, Attaquer en rouge plein large au pouce. Aucune part de hasard cachée.

Problèmes :
- **[P1] « Annuler » à double sens** (voir § 0).
- **[P2] La riposte n'est pas nommée** : les chaînes `combat_riposte`, `combat_sans_riposte`, `combat_perdu` existent mais ne servent plus ; « détruit » arrive en 13 sp gris à la fin d'une ligne.
- **[P2] Titre « Attaquer Lancier ? »** sans article et sans dire « ennemi » : l'adversaire n'est identifié que par sa couleur.
- **[P2] L'icône d'épées entre les deux combattants** (28 dp) est petite et grise sur la capture.
- **[P3] « Votre Lancier » vs « Lancier »** : le possessif fait le travail d'une pastille de clan.

Audit natif : Attaquer 58 dp (OK) ; couleur `attaque` du thème (OK) ; aucune annonce TalkBack (`liveRegion`) quand le panneau s'ouvre.

Scores : H1 4 · H2 3 · H3 3 · H4 2 · H5 4 · H6 4 · H7 3 · H8 3 · H9 3 · H10 3.

## 15. Menu en jeu (`MenuEnJeu`, `:994-1026`, capture `menu-en-jeu.png`)

Ce qui marche : « Reprendre » en tête et seul plein ; confirmation pour recommencer et abandonner ; code de la carte à portée.

Problèmes :
- **[P1] Actions destructives en vert** : « Abandonner la partie » (TextButton vert) et le « Oui » de confirmation (bouton plein vert, `:1022`) : la couleur dit « continuer », l'action détruit. Utiliser le rôle `error`.
- **[P1] Contraste** : textes verts des `OutlinedButton` sur fond bleu nuit (≈ 2,7:1) ; boutons désactivés quasi invisibles.
- **[P1] Ni Réglages, ni son, ni Aide** dans le menu.
- **[P2] Doublons** : « Annuler le dernier coup » (déjà au panneau du bas), « Recommencer la partie » (= « Rejouer » de la fin), « Accueil » et « Abandonner » (deux façons de quitter, l'une garde la partie, l'autre non, sans que le libellé « Accueil » le dise).
- **[P2] Fenêtre au milieu de l'écran** : le menu s'ouvre depuis le haut, ses boutons sont au centre ; un tiroir du bas (bottom sheet) serait au pouce.
- **[P2] « (une fois par partie) »** en clair dans le libellé : une pastille « 1 » suffirait.
- **[P3] Code de carte au milieu des actions**, sans bouton copier.

Audit natif : pas de `Dialog` / `ModalBottomSheet` Material : pas de `paneTitle`, pas de piège de focus pour TalkBack ; Back ferme le menu (OK).

Scores : H1 3 · H2 3 · H3 3 · H4 1 · H5 2 · H6 3 · H7 1 · H8 2 · H9 3 · H10 1.

## 16. Passation à deux joueurs (`Passation`, `:1030`, capture `passation.png`)

Ce qui marche : écran opaque qui cache le plateau ; nom du clan qui joue.

Problèmes : **[P2]** bouton au centre, petit, alors que le téléphone change de main : un grand bouton plein en bas serait plus sûr ; **[P2]** pas d'emblème du clan (juste un carré de couleur) ; **[P2]** Back ouvre le menu caché derrière (rien de visible, puis le menu apparaît après « À moi de jouer »).

Scores : H1 3 · H2 3 · H3 2 · H4 3 · H5 n/a · H6 3 · H7 n/a · H8 4 · H9 n/a · H10 n/a.

---

## 17. Constats transversaux (audit natif)

| Gravité | Constat | Où | Recommandation (commande Impeccable) |
|---|---|---|---|
| P1 | Insets système ignorés (bord à bord imposé par `targetSdk 35`) | tout Compose ; seul `CrashActivity.kt:83` les gère | `enableEdgeToEdge()` + `safeDrawingPadding()` sur barres du haut et du bas (`/impeccable adapt`) |
| P1 | Back système : un seul `BackHandler` pour toute la partie | `MainActivity.kt:174` | un `BackHandler` par calque : arbre, combat, confirmation, fin, passation (`/impeccable harden`) |
| P1 | `Icone()` sans nom, aucun appui long | `Sprites.kt:129-139` | paramètre `nom` obligatoire → `contentDescription` + `TooltipBox` (`/impeccable harden`) |
| P1 | Contraste vert d'accent sur panneau ≈ 2,7:1 | `OutlinedButton`, `TextButton` de 8 écrans | texte en `onSurface`, accent en bordure seulement ; étendre `ContrastesTest` (`/impeccable colorize`) |
| P1 | Plateau `Canvas` sans sémantique | `EcranPartie.kt:1042` | au minimum : annonce de la case touchée et de la sélection (`liveRegion`) (`/impeccable harden`) |
| P1 | Règles recopiées dans l'interface (coûts, fiches) | `EcranPartie.kt:684`, `:745`, `:819-823` | lire les valeurs dans le moteur (pas visible, mais condition du principe 3) |
| P2 | Échelle de texte Material ignorée : 11 à 40 sp en dur partout | tous les écrans | rôles `titleLarge`, `bodyMedium`, `labelLarge`… avec les tailles de `theme.json` (`/impeccable typeset`) |
| P2 | Deux sources de couleur : `MaterialTheme.colorScheme` (écrans hors partie) et `teintesInterface()` (partie), plus des hex en dur | `Theme.kt`, `EcranPartie.kt:172`, `:544-547`, `:859`, `:906`, `:981` | un seul jeu de rôles par thème (`/impeccable colorize`) |
| P2 | Fenêtres maison au lieu de `Dialog` / `ModalBottomSheet` | `Fenetre` `:979`, `Fin`, `Passation` | composants Material : TalkBack, Back et focus gratuits |
| P2 | `Toast` au lieu de `Snackbar` | `MainActivity.kt:146`, `:152` | `SnackbarHost` |
| P2 | Pas de barre d'application ni de flèche retour sur les écrans secondaires | Carnet, Réglages, Aide, Nouvelle partie | `TopAppBar` avec retour à gauche, ou retour en bas au pouce |
| P2 | Orientation libre, aucune mise en page paysage | `AndroidManifest.xml` | verrouiller en portrait ou prévoir le paysage (`/impeccable adapt`) |
| P2 | Glyphes Unicode à la place d'icônes : ✓ ⏮ ◀ ▶ ⏭ ▲ ✦ ➜ | `EcranReglages.kt:107`, `EcranPartie.kt:310-313`, `:1309`, `strings.xml:187` | icônes dessinées (D-43) |
| P2 | Icônes en double ou trop proches | planche : `icone_defense` = `icone_fortifier`, `icone_produire` = `avancee_forge`, `icone_rechercher` = `avancee_schools`, `icone_rallier` ≈ `icone_prendre` ≈ `icone_points` (trois drapeaux) | redessiner pour que chaque sens ait sa forme |
| P2 | 22 chaînes mortes dans `strings.xml` | `partie_vivres`, `partie_unites`, `combat_riposte`, `ville_grandir`, `revue_exporter`… | trier : certaines portent une information qui manque à l'écran (unités, riposte) |
| P3 | Formes : l'habillage Voxel rend carrés des éléments que le code veut ronds | accueil, emblème de la barre | décider : formes du thème partout, ou nulle part |

Ce qui marche et qu'il faut garder : la disposition « Pouce » ; l'annonce de combat ; l'annulation à chaud et « recommencer mon tour » ; les tuiles de ville « image + nom + prix » ; les vignettes de thème avec `Role.RadioButton` ; les icônes déjà dessinées dans cinq matières, avec les mêmes noms.

---

## 18. Carte de la navigation actuelle

Notation : `A → B (n)` = de A, on arrive à B en n touchers. Back = bouton ou geste retour du téléphone.

```
ACCUEIL ─┬─ Continuer la partie ──────────────▶ PARTIE (1)            [si partie sauvée]
         ├─ Nouvelle partie ─▶ NOUVELLE PARTIE ─ Commencer ─▶ PARTIE (2)
         ├─ Défi du jour ─────────────────────▶ PARTIE « défi » (1)
         ├─ Spectateur ───────────────────────▶ PARTIE « spectateur » (1)
         ├─ Carnet des parties ─▶ CARNET (1) ─ fiche ─▶ REVUE (2)
         ├─ Réglages ─▶ RÉGLAGES (1)
         └─ Comment jouer ─▶ AIDE (1) ─ Jouer la partie guidée ─▶ PARTIE « guidée » (2)

PARTIE ─┬─ icône menu (haut droite) ─▶ MENU (1)
        │      ├─ Reprendre ─▶ PARTIE
        │      ├─ Annuler le dernier coup          (doublon du panneau du bas)
        │      ├─ Recommencer mon tour
        │      ├─ Recommencer la partie ─ Oui ─▶ PARTIE même carte (2)   (doublon de « Rejouer »)
        │      ├─ Accueil ─▶ ACCUEIL (2)          (partie gardée)
        │      └─ Abandonner ─ Oui ─▶ ACCUEIL (3) (partie perdue)
        ├─ Évolution ─▶ ARBRE (1) ─ Fermer (haut droite) ─▶ PARTIE
        ├─ unité ─ case rouge ─▶ ANNONCE DE COMBAT (2) ─ Attaquer / Annuler
        ├─ Fin du tour ─▶ [CONFIRMATION si unités actives] ─▶ tour de l'ordinateur
        │                └─ (à plusieurs) ─▶ PASSATION ─ À moi de jouer ─▶ PARTIE
        └─ partie finie ─▶ FIN ─┬─ Revoir ─▶ REVUE ─ Carnet ─▶ CARNET ─ Accueil ─▶ ACCUEIL
                                ├─ Rejouer ─▶ PARTIE même carte (1)
                                ├─ Nouvelle partie ─▶ NOUVELLE PARTIE (1)   [absent en défi]
                                └─ Accueil ─▶ ACCUEIL (1)
```

Back système, écran par écran :

| Écran | Effet du Back | Verdict |
|---|---|---|
| Accueil | quitte l'appli | OK |
| Nouvelle partie, Réglages, Aide, Carnet | Accueil | OK |
| Revue | Carnet, même si on venait de la fin de partie | impasse |
| Partie (plateau seul) | ouvre le menu | acceptable |
| Menu en jeu | ferme le menu | OK |
| Arbre d'évolution | ouvre le menu **par-dessus l'arbre** ; un 2e Back ferme le menu, l'arbre reste | défaut |
| Annonce de combat, confirmation de fin de tour | ouvre le menu (l'annonce reste derrière) | défaut |
| Fin de partie | ouvre un menu caché derrière la fenêtre : rien de visible | impasse |
| Passation | idem, le menu apparaît après « À moi de jouer » | défaut |

Trajets longs (aller et retour) :

| Besoin | Trajet actuel | Touchers |
|---|---|---|
| Couper la musique en partie | menu → Accueil → Réglages → interrupteur → Accueil → Continuer | 6 |
| Relire une règle en partie | menu → Accueil → Comment jouer → (pages) → Fermer → Continuer | 5 + pages |
| Revoir la partie qu'on vient de finir, puis rejouer | Revoir → (revue) → Carnet → Accueil → Nouvelle partie → Commencer | 5, et la même carte est perdue (il faut retaper le code) |
| Lancer la partie guidée au premier lancement | Comment jouer → Jouer la partie guidée (après défilement) | 2 + défilement |
| Changer la vitesse en mode spectateur | menu → Accueil → Réglages → vitesse → Accueil → Spectateur (nouvelle partie) | 6, et le compteur repart |

Doublons :
- **Rejouer la même carte** : « Rejouer » (fin) = « Recommencer la partie » (menu) ; et « Reprendre » (menu) ≠ « Reprendre la même carte » (texte de confirmation).
- **Annuler le dernier coup** : bouton du panneau du bas + entrée du menu.
- **Quitter vers l'accueil** : « Accueil » (menu), « Accueil » (fin), « Accueil » (bouton spectateur), « Abandonner ».
- **Retour** : « Accueil » (Carnet, Réglages), « Fermer » (Aide, Arbre), « Carnet » (Revue), « Retour » (confirmation de fin de tour), Back.
- **Voir sa capitale** : bouton « Capitale » + toucher la ville sur le plateau (doublon utile, à garder).

Impasses : Revue lancée depuis la fin ; Back sur la fin de partie ; Réglages et Aide hors de portée en partie ; liste vide du carnet sans action.

---

## 19. Propositions de structure de navigation

### N1. Accueil resserré + menu en jeu en tiroir du bas (changement minimal)
Accueil : « Continuer » (avec tour et score), « Jouer » (ouvre Nouvelle partie), « Défi du jour », puis une rangée d'icônes : Carnet, Aide, Réglages. Menu en jeu en `ModalBottomSheet` : Reprendre, son et musique (bascules), Comment jouer, Réglages, Recommencer, Quitter.
- Avantages : 4 choix principaux à l'accueil ; tout au pouce en partie ; peu de code ; aucune nouvelle notion pour le joueur.
- Inconvénients : Spectateur et partie guidée descendent d'un niveau ; la rangée d'icônes repose sur trois icônes à dessiner.

### N2. Barre de navigation Material en bas de l'accueil (4 destinations)
Onglets : **Jouer** (Continuer, Nouvelle partie, Défi, Spectateur), **Carnet**, **Apprendre** (Comment jouer, partie guidée), **Réglages**. La partie s'ouvre en plein écran, sans barre.
- Avantages : modèle que tout utilisateur Android connaît ; plus d'écran « Accueil » à rejoindre ; Back suit l'onglet ; chaque destination a sa place.
- Inconvénients : fait « application » plus que « jeu » ; une barre permanente prend 80 dp au décor ; 4 icônes de navigation à dessiner dans 5 thèmes.

### N3. Accueil à un seul bouton « Jouer » + choix du mode en tiroir
Accueil = décor, « Continuer » ou « Jouer », et deux petites icônes en coin (Réglages, Carnet). « Jouer » ouvre un tiroir du bas : Partie libre, Défi du jour, Partie guidée, Spectateur, chacun avec icône et une ligne.
- Avantages : accueil très sobre, centré sur l'envie de lancer une partie ; les modes sont regroupés et expliqués (règle du défi visible avant de commencer).
- Inconvénients : un toucher de plus pour une partie libre (Jouer → Partie libre → Commencer : 3) ; Aide moins visible (dans le tiroir ou derrière une icône).

### N4. Fin de partie en écran plein + revue intégrée
La fin devient un écran (et non une fenêtre) : classement en haut ; en bas, au pouce, « Rejouer » (plein) et « Nouvelle carte » ; en dessous, icônes Revoir et Accueil. « Revoir » ouvre la revue en calque, et son retour ramène à la fin. À combiner avec N1, N2 ou N3.
- Avantages : supprime l'impasse revue → carnet ; Back a un sens (retour à l'accueil) ; 2 actions principales au lieu de 4.
- Inconvénients : la revue doit savoir d'où elle vient (deux points d'entrée) ; l'écran de fin perd l'effet « plateau sous le voile ».

### N5. Calques de partie gérés comme une pile, avec Back et un seul « Fermer »
Tout ce qui s'ouvre sur le plateau (combat, ville détaillée, arbre, menu, confirmation) suit la même règle : s'ouvre depuis le bas, se ferme par Back, par glissement vers le bas ou par un bouton « Fermer » au même endroit. L'arbre devient un tiroir du bas en grande hauteur.
- Avantages : un seul geste appris pour tout fermer ; règle le défaut du Back ; garde le plateau visible au-dessus.
- Inconvénients : refonte de l'arbre (3 colonnes dans un tiroir : il faudra peut-être des onglets Fer / Terre / Souffle) ; plus de travail que N1.

### N6. Barre du haut « vivante » comme point d'entrée
Toucher une valeur de la barre ouvre son détail : vivres → revenus par ville ; points → détail du score et seuil ; tour → nuit à venir ; emblème → menu. Le bouton menu séparé disparaît.
- Avantages : la barre devient l'aide contextuelle ; moins de texte ailleurs ; « reconnaître plutôt que se souvenir ».
- Inconvénients : en haut de l'écran, donc hors de la zone du pouce ; gestes cachés à faire découvrir (la partie guidée devra l'apprendre).

Recommandation : **N1 + N4 + N5**. C'est le plus petit changement qui supprime les impasses et les doublons, et il garde la disposition « Pouce » (D-27). N2 et N3 se discutent plus tard, quand les icônes de navigation seront dessinées.
