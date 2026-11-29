# Jeu4X : inventaire des textes qui peuvent devenir une icône (D-43, étape 1)

Sources : `app/src/main/res/values/strings.xml`, `strings_aide.xml`, et les textes écrits en dur dans `app/src/main/kotlin/fr/jeu4x/app/plateau/*.kt` (état du 2026-11-29).
Icônes disponibles : les 55 noms de `art/icones/` (64, 96 et 128 px, `art/icones/64/icones.json`), présents à l'identique dans les cinq thèmes (`app/src/main/assets/themes/<id>/icones/*.webp`, 55 fichiers chacun). Le code n'en utilise aujourd'hui que 10 familles (`icone_vivres`, `icone_points`, `icone_menu`, `icone_fin_tour`, `icone_attaquer`, `icone_agrandir`, `icone_ville`, `icone_soir`, `avancee_*`, `clan_*`) plus celles des `BoutonCarre`.

Notation de la colonne « Proposition » : `[nom]` = l'icône ; `7 [icone_vivres]` = le nombre suivi de l'icône. « Garder le texte » veut dire qu'une icône seule serait ambiguë ; la raison est donnée.
Règle commune (PRODUCT.md) : toute icône seule porte son nom pour TalkBack et l'affiche par appui long. Dans le tableau, « dispo » = l'icône existe déjà ; « À DESSINER » = elle manque ; « À REDESSINER » = elle existe mais son dessin prête à confusion.

Écrans : ACC accueil · NP nouvelle partie · RG Réglages · CAR carnet · REV revue · AIDE comment jouer · GUI partie guidée · BH barre du haut · PB panneau du bas · UN panneau d'unité · VIL panneau de ville · ARB arbre · CBT combat · MENU menu en jeu · FIN fin de partie · PAS passation · SPEC spectateur · PLA plateau.

## 1. Tour, nuit, score (barre du haut, bandeau, fin)

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 1 | `pouce_tour` | Tour (au-dessus du numéro) | `[icone_tour] 16` | icone_tour | À DESSINER | BH |
| 2 | `partie_tour` | Tour %1$d | `[icone_tour] 7` | icone_tour | À DESSINER | BH (bandeau), REV |
| 3 | `revue_titre` | Tour %1$d | `[icone_tour] 14` | icone_tour | À DESSINER | REV |
| 4 | `EcranPartie.kt:439`, `partie_tour_limite` (inutilisée) | 70/80 ; Tour %1$d sur %2$d | `[icone_tour] 70/80` | icone_tour | À DESSINER | BH |
| 5 | `carnet_tours` | %1$d tours | `23 [icone_tour]` | icone_tour | À DESSINER | CAR |
| 6 | `nuit_barre` | Nuit %1$d/2 | `[icone_soir] 1/2` (le mot « Nuit » disparaît ; l'icône est déjà affichée à côté, `EcranPartie.kt:431`) | icone_soir | dispo | BH |
| 7 | `nuit_soir_titre` | Le soir tombe | `[icone_soir]` en grand (déjà là, 96 dp) + garder le titre : annonce d'une règle, le texte explique la conséquence | icone_soir | dispo | PLA (annonce) |
| 8 | `nuit_aube_titre` | L'aube se lève | idem avec `[icone_aube]` | icone_aube | dispo | PLA (annonce) |
| 9 | `nuit_soir_texte`, `nuit_aube_texte` | Au prochain tour, la brume monte… / Les monstres se dissipent… | Garder le texte (consigne en phrase) ; ajouter en tête `[icone_lunette] −1` (vision réduite) et `[icone_monstre]` | icone_lunette, icone_monstre | dispo / À DESSINER | PLA |
| 10 | `EcranPartie.kt:448` (Valeur vivres) | 7 +4 | déjà `7 [icone_vivres] +4` : garder ; corriger l'aide qui parle de parenthèses | icone_vivres | dispo | BH |
| 11 | `EcranPartie.kt:450` (Valeur points) | 1/63 | `1 [icone_points] / 63 [icone_victoire]` en petit, ou appui long « 63 points pour gagner » | icone_points, icone_victoire | dispo / À DESSINER | BH |
| 12 | `EcranPartie.kt:482` (Scores) | Crocs-Rouges 3/63 | `[clan_crocs] 3 [icone_points]` (le nom et le seuil sortent de la puce) | clan_crocs… , icone_points | dispo | BH, REV |
| 13 | `EcranPartie.kt:482` | « ! » après le score | `[icone_alerte]` | icone_alerte | À DESSINER | BH |
| 14 | `partie_annonce` | %1$s a atteint le seuil : il gagne au début de son prochain tour s'il le garde. | `[clan] [icone_alerte] 64 [icone_points] ≥ 63` ; la phrase en appui long. Garder une ligne courte la première fois | icone_alerte | À DESSINER | BH |
| 15 | `partie_score` (inutilisée) | Score %1$d / %2$d | `1 [icone_points] / 63` | icone_points | dispo | BH |
| 16 | `partie_vivres` (inutilisée) | Vivres %1$d (+%2$d) | `7 [icone_vivres] +4` | icone_vivres | dispo | BH |
| 17 | `partie_votre_tour` | Votre tour | Garder le texte : c'est l'annonce du changement de main ; l'emblème du clan l'accompagne déjà | — | — | BH (bandeau) |
| 18 | `pouce_tour_de` | %1$s joue… | `[clan_x] [icone_fin_tour]` (sablier animé) | clan_*, icone_fin_tour | dispo | BH |
| 19 | `partie_tour_de` (inutilisée) | Tour de %1$s… | idem | clan_*, icone_fin_tour | dispo | BH |
| 20 | `partie_ia_joue` | L'ordinateur joue… | `[clan_x] [icone_fin_tour]` | clan_*, icone_fin_tour | dispo | PB |
| 21 | `partie_vous` | vous | Garder le texte : un symbole « vous » n'a pas d'usage établi | — | — | BH, FIN, CAR |
| 22 | `partie_joueur`, `joueur_bleu/rouge/violet/jaune` (inutilisées) | Joueur %1$s ; Bleu, Rouge… | supprimer : remplacées par `clan_*` | clan_* | dispo | — |
| 23 | `partie_unites` (inutilisée) | Unités %1$d / %2$d | `3/5 [icone_unites]` dans la barre ou le panneau de ville (l'information manque aujourd'hui) | icone_unites | dispo | BH, VIL |
| 24 | `partie_finie` (inutilisée) | Partie terminée. | supprimer | — | — | — |

## 2. Unités, caractéristiques, combat

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 25 | `pouce_fiche` (PV) | PV %1$d/%2$d | `[icone_vie] 10/10` | icone_vie | À DESSINER | UN |
| 26 | `pouce_fiche` (Attaque) | Attaque %3$d | `[icone_force] 3` (l'épée croisée `icone_attaquer` sert à l'action ; une caractéristique veut un signe à part) | icone_force | À DESSINER | UN |
| 27 | `pouce_fiche` (Défense) | Défense %4$d | `[icone_defense] 3` | icone_defense | dispo (même dessin qu'`icone_fortifier` : À REDESSINER si l'on garde les deux) | UN |
| 28 | `pouce_fiche` (Pas) | Pas %5$d | `[icone_deplacer] 1` | icone_deplacer | dispo | UN |
| 29 | (absent de l'écran) | portée d'attaque (archer 2, catapulte 3) | `[icone_portee] 2` | icone_portee | À DESSINER | UN, CBT |
| 30 | (absent de l'écran) ; `effets_avancees[12]`, `clans_resumes[3]` | vision ; « +1 vision » | `[icone_lunette] 2` ; `+1 [icone_lunette]` | icone_lunette | dispo | UN, ARB, NP |
| 31 | `unite_resume` (inutilisée) | %1$s · %2$d / %3$d PV · %4$d pts | supprimer ou `nom · [icone_vie] 7/10 · [icone_points] 4` | icone_vie | À DESSINER | — |
| 32 | `noms_unites` (9) | Éclaireur, Lancier, Archer, Cavalier, Catapulte, Coureur de crête, Porte-pavois, Astronome, Guetteur-planeur | Portrait déjà là (`unite_<clan>_<type>`) ; garder le nom dans la fiche et sous les tuiles de production : noms propres inventés, l'apprentissage passe par le mot | sprites `unite_*` | dispo | UN, VIL, CBT |
| 33 | `pouce_ton` | Votre %1$s | `[pastille clan] Lancier` (le possessif devient la couleur du clan) | — | — | CBT |
| 34 | `partie_choisir_case` | Points blancs : aller. Points rouges : attaquer. | Légende `● [icone_deplacer]   ● [icone_attaquer]` (pastilles blanche et rouge) | icone_deplacer, icone_attaquer | dispo | UN, AIDE |
| 35 | `partie_unite_epuisee` | Cette unité a fini pour ce tour. | `[icone_repos]` + texte court « Fini » : l'icône seule serait ambiguë (repos ? soin ?) | icone_repos | À DESSINER | UN |
| 36 | `partie_unite_attend` | Cette unité vient d'arriver : elle agira au prochain tour. | Garder le texte : règle à expliquer ; ajouter `[icone_fin_tour]` | icone_fin_tour | dispo | UN |
| 37 | `partie_choisir_unite` | Touchez une de vos unités ou une de vos villes. | Garder le texte : consigne | — | — | PB |
| 38 | `combat_titre` | Attaquer %1$s ? | `[icone_attaquer] Lancier ?` ; garder le nom de la cible | icone_attaquer | dispo | CBT |
| 39 | `pouce_pv` | PV %1$d ➜ %2$d | `[icone_vie] 7 → 6` (flèche dessinée au lieu du glyphe ➜) | icone_vie, icone_fleche | À DESSINER | CBT |
| 40 | `pouce_detruit` | · détruit | `[icone_detruit]` à côté des PV | icone_detruit | À DESSINER | CBT |
| 41 | `combat_degats` (inutilisée) | Vous infligez %1$d (il lui reste %2$d PV) | `−3 [icone_vie]` côté cible | icone_vie | À DESSINER | CBT |
| 42 | `combat_detruit` (inutilisée) | Vous infligez %1$d : détruit | `−9 [icone_detruit]` | icone_detruit | À DESSINER | CBT |
| 43 | `combat_riposte` (inutilisée) | Riposte : vous perdez %1$d (il vous reste %2$d PV) | `[icone_riposte] −1` côté attaquant | icone_riposte | À DESSINER | CBT |
| 44 | `combat_sans_riposte` (inutilisée) | Pas de riposte | `[icone_riposte]` barrée, ou `[icone_riposte] 0` | icone_riposte | À DESSINER | CBT |
| 45 | `combat_perdu` (inutilisée) | Riposte : %1$d, votre unité serait détruite | `[icone_riposte] −7 [icone_detruit]` | icone_riposte, icone_detruit | À DESSINER | CBT |
| 46 | `combat_attaquer` | Attaquer | `[icone_attaquer]` + garder le mot : action irréversible, le mot rassure | icone_attaquer | dispo | CBT |
| 47 | `combat_annuler` | Annuler (renoncer à l'attaque) | `[icone_fermer]` (croix) : distinct de l'annulation de coup | icone_fermer | À DESSINER | CBT |
| 48 | `EcranPartie.kt:1289`, `:1296` | −N (dégâts flottants) | Garder le nombre rouge : déjà compact | — | — | PLA |
| 49 | `noms_monstres` (3) | Rôdeur de brume, Hurle-marée, Mange-lueur | Sprite déjà là (`monstre_*`) ; garder le nom (nom propre) ; ajouter une icône générique de monstre pour la légende et l'aide | icone_monstre | À DESSINER | CBT, AIDE |
| 50 | `aide_soin_*`, `guide_17_soin` | Se soigner… | `[icone_soigner]` sur le plateau au-dessus de l'unité qui récupère, et en titre d'aide | icone_soigner | dispo (inutilisée) | PLA, AIDE |
| 51 | (aucune chaîne) | fortifier | `[icone_fortifier]` : dessinée mais aucune action ne l'utilise ; à garder pour l'état « défend » si le moteur l'a, sinon à retirer | icone_fortifier | dispo (inutilisée) | — |

## 3. Actions du panneau du bas

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 52 | `unite_rallier` | Rallier le village | `[icone_rallier]` + mot court « Rallier » | icone_rallier | dispo (trop proche d'`icone_prendre` et d'`icone_points` : trois drapeaux) | PB |
| 53 | `unite_prendre` | Prendre la ville | `[icone_prendre]` + « Prendre » | icone_prendre | À REDESSINER (drapeau ≈ rallier) | PB |
| 54 | `unite_renvoyer` | Renvoyer | `[icone_renvoyer]` + mot ; la croix rouge actuelle se lit « fermer » ou « annuler » | icone_renvoyer | À REDESSINER (unité qui s'en va, pas une croix) | PB |
| 55 | `unite_combler` | Combler | `[icone_combler]` + mot | icone_combler | dispo | PB |
| 56 | `pouce_ville` | Ville | `[icone_ville]` seule | icone_ville | dispo | PB, CBT |
| 57 | `pouce_capitale` | Capitale | `[icone_capitale]` seule | icone_capitale | À DESSINER (ville + couronne ; sert aussi à l'en-tête de ville) | PB, VIL |
| 58 | `partie_evolution` | Évolution | `[icone_evolution]` seule | icone_evolution | dispo | PB |
| 59 | `pouce_annuler`, `menu_annuler` | Annuler ; Annuler le dernier coup | `[icone_annuler]` seule (flèche de retour) | icone_annuler | À REDESSINER : illisible à 26 dp | PB, MENU |
| 60 | `partie_fin_du_tour` | Fin du tour | Garder le mot + `[icone_fin_tour]` (déjà) : action principale, la plus fréquente | icone_fin_tour | dispo | PB |
| 61 | `case_exploiter` | %1$s (%2$d) : +%3$d revenu | `[exploitation_gathering] 2 [icone_vivres] → +1 [icone_revenu]` | exploitation_*, icone_vivres, icone_revenu | dispo / À DESSINER | PB |
| 62 | (aucune chaîne) | se déplacer, attaquer : touchers sur le plateau | `[icone_deplacer]`, `[icone_attaquer]` dans la légende (ligne 34) | icone_deplacer, icone_attaquer | dispo | PLA |
| 63 | `fin_unites_actives` | %1$d unités peuvent encore agir. Finir le tour quand même ? | `2 [icone_unites]` en tête ; garder la question | icone_unites | dispo | PB |
| 64 | `fin_tour_finir` | Finir le tour | `[icone_fin_tour]` + mot | icone_fin_tour | dispo | PB |
| 65 | `fin_tour_retour` | Retour | `[icone_retour]` + mot | icone_retour | À DESSINER | PB |

## 4. Villes, croissance, bâtiments, exploitations

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 66 | `ville_capitale` | Capitale niveau %1$d · revenu %2$d | `[icone_capitale] [icone_niveau] 3 · +12 [icone_vivres]` | icone_capitale, icone_niveau | À DESSINER | VIL |
| 67 | `ville_resume` | Ville niveau %1$d · revenu %2$d | `[icone_ville] [icone_niveau] 2 · +6 [icone_vivres]` | icone_niveau | À DESSINER | VIL |
| 68 | `ville_adverse` | Ville de %1$s, niveau %2$d | `[clan_x] [icone_ville] [icone_niveau] 2` | icone_niveau | À DESSINER | VIL |
| 69 | `ville_village` | Village neutre : amenez une unité dessus, puis ralliez-le au tour suivant. | `[icone_village]` + garder la consigne (règle en deux temps) | icone_village | À DESSINER | VIL |
| 70 | `ville_rien` | Rien à faire ici pour l'instant. | Garder le texte et dire pourquoi (ex. `3/3 [icone_unites]`) | icone_unites | dispo | VIL |
| 71 | `ville_produire` (inutilisée) | %1$s (%2$d) | portrait + `4 [icone_vivres]` (déjà fait par les tuiles) | icone_vivres | dispo | VIL |
| 72 | `ville_grandir` (inutilisée) | Grandir (%1$d) : %2$s | `[icone_agrandir] 20 [icone_vivres]` | icone_agrandir | dispo | VIL |
| 73 | `ville_batir` (inutilisée) | %1$s (%2$d) | `[batiment_x] 6 [icone_vivres]` | batiment_* | dispo | VIL |
| 74 | `EcranPartie.kt:771` (prix des tuiles) | « 4 » + icône vivres | déjà `4 [icone_vivres]` : modèle à étendre | icone_vivres | dispo | VIL |
| 75 | `cadeaux_a[0]`, `cadeaux_a[2]` | +1 revenu ; +2 revenu | `+1 [icone_revenu]` ; `+2 [icone_revenu]` | icone_revenu | À DESSINER | VIL |
| 76 | `cadeaux_a[1]` | territoire agrandi | `[icone_territoire]` | icone_territoire | À DESSINER | VIL |
| 77 | `cadeaux_a[3]` | +2 points | `+2 [icone_points]` | icone_points | dispo | VIL |
| 78 | `cadeaux_b[0]` | un Lancier offert | `+1 [portrait lancier]` | sprite `unite_*_lancier` | dispo | VIL |
| 79 | `cadeaux_b[1]` | remparts offerts | `+ [batiment_walls]` | batiment_walls | dispo | VIL |
| 80 | `cadeaux_b[2]` | +2 unités entretenues | `+2 [icone_unites]` | icone_unites | dispo | VIL |
| 81 | `cadeaux_b[3]` | un Cavalier offert | `+1 [portrait cavalier]` | sprite `unite_*_cavalier` | dispo | VIL |
| 82 | `EcranPartie.kt:815` (image des deux cadeaux) | `icone_agrandir` pour les deux tuiles | Image = l'icône du cadeau (lignes 75 à 81), pas la maison | — | — | VIL |
| 83 | `noms_batiments[0]`, `[1]` | Remparts, Marché | `[batiment_walls]`, `[batiment_market]` seules ; nom en appui long | batiment_walls, batiment_market | dispo | VIL |
| 84 | `noms_batiments[2..4]` | L'Arène des Crêtes, Le Grand Verger, La Tour des Brumes | `[avancee_arena]`… + garder le nom : merveilles uniques, noms propres | avancee_arena, avancee_great_orchard, avancee_mist_tower | dispo | VIL |
| 85 | `noms_exploitations` | Cueillette, Champ, Carrière | `[exploitation_gathering]`, `[exploitation_field]`, `[exploitation_quarry]` seules | exploitation_* | dispo | PB |
| 86 | `EcranPartie.kt:1309` (effet sur le plateau) | ▲ (croissance) | `[icone_agrandir]` | icone_agrandir | dispo | PLA |
| 87 | `EcranPartie.kt:1309` | ✦ (construction) | `[icone_batir]` | icone_batir | dispo (inutilisée) | PLA |
| 88 | `EcranPartie.kt:1318` (badge de niveau) | chiffre du niveau | Garder le chiffre dans la pastille : déjà compact | — | — | PLA |

## 5. Terrains

Aucune chaîne de terrain n'existe ; les terrains ne sont nommés que dans les effets d'avancées et l'aide. Les sprites isométriques `terrain_*` du plateau sont trop grands et trop détaillés pour une icône de 18 à 24 dp.

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 89 | `effets_avancees[5]` ; `case_exploiter` (champ) | plaines | `[icone_plaine]` | icone_plaine | À DESSINER | ARB, PB, AIDE |
| 90 | `effets_avancees[10]` ; `aide_villes_texte` | forêt | `[icone_foret]` | icone_foret | À DESSINER | ARB, AIDE |
| 91 | `effets_avancees[6]` | collines | `[icone_colline]` | icone_colline | À DESSINER | ARB, AIDE |
| 92 | `clans_resumes[3]` | montagnes | `[icone_montagne]` | icone_montagne | À DESSINER | NP, AIDE |
| 93 | (aucune) | eau | `[icone_eau]` (fiche de case, si elle s'affiche un jour) | icone_eau | À DESSINER | PB |
| 94 | `aide_brume_*` | la brume | `[icone_brume]` (titre d'aide, case inconnue) | icone_brume | À DESSINER | AIDE |
| 95 | `aide_brume_texte`, `guide_14_ruine` | ruines | `[icone_ruine]` | icone_ruine | À DESSINER (sprite `ruine` de plateau existe) | AIDE, GUI |

## 6. Arbre d'évolution et savoir

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 96 | `arbre_titre` | Évolution · vivres %1$d | `[icone_evolution]  7 [icone_vivres]` | icone_evolution, icone_vivres | dispo | ARB |
| 97 | `arbre_fermer` | Fermer | `[icone_fermer]` seule (et Back) | icone_fermer | À DESSINER | ARB |
| 98 | `arbre_acquise` | acquise | `[icone_coche]` | icone_coche | À DESSINER | ARB |
| 99 | `arbre_fermee` | fermée | `[icone_verrou]` | icone_verrou | À DESSINER | ARB |
| 100 | `arbre_prix` | %1$d vivres | `5 [icone_vivres]` | icone_vivres | dispo | ARB |
| 101 | `branches` | Fer, Terre, Souffle | `[icone_fer]`, `[icone_terre]`, `[icone_souffle]` + garder le mot (noms propres du jeu) | icone_fer, icone_terre, icone_souffle | À DESSINER | ARB, AIDE |
| 102 | `noms_avancees` (15) | Arcs… La Tour des Brumes | `[avancee_*]` déjà là ; garder le nom (noms propres) | avancee_* | dispo | ARB |
| 103 | `effets_avancees[0]` | Archer | `+ [portrait archer]` | sprite `unite_*_archer` | dispo | ARB |
| 104 | `effets_avancees[1]` | Cavalier | `+ [portrait cavalier]` | sprite | dispo | ARB |
| 105 | `effets_avancees[11]` | Catapulte | `+ [portrait catapulte]` | sprite | dispo | ARB |
| 106 | `effets_avancees[2]` | Bâtir des remparts (ferme Forge) | `[icone_batir] [batiment_walls]   [icone_exclut] [avancee_forge]` | icone_exclut | À DESSINER | ARB |
| 107 | `effets_avancees[3]` | +1 attaque au contact (ferme Remparts) | `+1 [icone_force] [icone_contact]   [icone_exclut] [avancee_walls_tech]` ; « au contact » ambigu sans icône dédiée | icone_force, icone_contact, icone_exclut | À DESSINER | ARB |
| 108 | `effets_avancees[4]` | Merveille : +2 PV à vos unités | `[icone_merveille] +2 [icone_vie] [icone_unites]` | icone_merveille, icone_vie | À DESSINER | ARB |
| 109 | `effets_avancees[5]`, `[6]` | Exploiter les plaines ; Exploiter les collines | `[icone_exploiter] [icone_plaine]` ; `[icone_exploiter] [icone_colline]` | icone_exploiter + terrains | dispo / À DESSINER | ARB |
| 110 | `effets_avancees[7]` | Bâtir des marchés (ferme Greniers) | `[icone_batir] [batiment_market]   [icone_exclut] [avancee_granaries]` | icone_exclut | À DESSINER | ARB |
| 111 | `effets_avancees[8]` | Grandir coûte 2 de moins (ferme Marchés) | `[icone_agrandir] −2 [icone_vivres]   [icone_exclut] [avancee_markets]` | icone_exclut | À DESSINER | ARB |
| 112 | `effets_avancees[9]` | Merveille : +4 revenu | `[icone_merveille] +4 [icone_revenu]` | icone_merveille, icone_revenu | À DESSINER | ARB |
| 113 | `effets_avancees[10]` | La forêt ne coûte que 1 | `[icone_foret] [icone_deplacer] 1` ; garder le texte en appui long (« coûte » = coût de déplacement, pas de vivres) | icone_foret | À DESSINER | ARB |
| 114 | `effets_avancees[12]` | +1 vision (ferme Écoles) | `+1 [icone_lunette]   [icone_exclut] [avancee_schools]` | icone_lunette, icone_exclut | dispo / À DESSINER | ARB |
| 115 | `effets_avancees[13]` | Avancées 2 de moins (ferme Cartographes) | `[icone_savoir] −2 [icone_vivres]   [icone_exclut] [avancee_cartographers]` | icone_savoir | dispo | ARB |
| 116 | `effets_avancees[14]` | Merveille : toute la carte découverte | `[icone_merveille] [icone_carte]` ; garder le texte en appui long | icone_carte | À DESSINER | ARB |
| 117 | `fin_ligne` (avancées) | %2$d avancées | `12 [icone_savoir]` | icone_savoir | dispo (inutilisée) | FIN |
| 118 | (aucune) | rechercher une avancée | `[icone_rechercher]` sur la carte achetable | icone_rechercher | dispo (même dessin qu'`avancee_schools` : À REDESSINER) | ARB |

## 7. Clans

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 119 | `noms_clans` | Crocs-Rouges, Murailliers, Veilleurs d'Astres, Vents-Errants | `[clan_*]` + garder le nom (noms propres) ; en liste serrée (carnet, puces de score), l'emblème seul | clan_crocs, clan_mur, clan_veil, clan_vents | dispo | NP, BH, FIN, CAR |
| 120 | `clans_resumes[0]` | Attaque : +2 vivres par unité détruite. Coureur de crête : bouge encore après avoir attaqué. | `[icone_force]` · `+2 [icone_vivres] / [icone_detruit]` · `[portrait coureur] [icone_attaquer] → [icone_deplacer]` | icone_force, icone_detruit | À DESSINER | NP, AIDE |
| 121 | `clans_resumes[1]` | Défense : capitale à remparts, remparts à 3 vivres. Porte-pavois : +1 défense à ses voisins. | `[icone_defense]` · `[icone_capitale] [batiment_walls]` · `[batiment_walls] 3 [icone_vivres]` · `[portrait pavois] +1 [icone_defense] [icone_voisins]` | icone_capitale, icone_voisins | À DESSINER | NP, AIDE |
| 122 | `clans_resumes[2]` | Savoir : avancées moins chères. Astronome : regarde au loin. | `[icone_savoir]` · `[icone_savoir] −[icone_vivres]` · `[portrait astronome] +[icone_lunette]` | icone_savoir, icone_lunette | dispo | NP, AIDE |
| 123 | `clans_resumes[3]` | Exploration : +1 vision, ruines plus riches. Guetteur-planeur : passe les montagnes. | `[icone_lunette]` · `+1 [icone_lunette]` · `[icone_ruine] +` · `[portrait planeur] [icone_montagne]` | icone_ruine, icone_montagne | À DESSINER | NP, AIDE |
| 124 | `EcranNouvellePartie.kt:174`, `EcranCarnet.kt:72` | pastille de couleur du clan | `[clan_*]` à la place du rond de couleur | clan_* | dispo | NP, CAR |

## 8. Fin de partie, victoire, défi, carnet, revue

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 125 | `fin_victoire` | Victoire ! | `[icone_victoire]` en grand + garder le mot (moment fort) | icone_victoire | À DESSINER | FIN, CAR |
| 126 | `fin_defaite` | Défaite | `[icone_defaite]` en grand + garder le mot | icone_defaite | À DESSINER | FIN, CAR |
| 127 | `fin_nulle` | Partie nulle | `[icone_nulle]` + garder le mot | icone_nulle | À DESSINER | FIN, CAR |
| 128 | `fin_gagnant` | %1$s gagne au tour %2$d. | `[clan_x] [icone_victoire]  [icone_tour] 23` | icone_victoire, icone_tour | À DESSINER | FIN |
| 129 | `fin_clan_gagne` | %1$s gagne | `[clan_x] [icone_victoire]` | icone_victoire | À DESSINER | FIN, CAR |
| 130 | `fin_nulle_detail` | Personne n'a gagné avant la fin du tour %1$d. | `[icone_nulle] [icone_tour] 80` ; garder la phrase en appui long | icone_nulle, icone_tour | À DESSINER | FIN |
| 131 | `fin_ligne` (villes) | %1$d villes | `3 [icone_ville]` | icone_ville | dispo | FIN |
| 132 | `EcranPartie.kt:959` | score final « 64 » + icône | déjà `64 [icone_points]` | icone_points | dispo | FIN |
| 133 | `fin_code`, `EcranCarnet.kt:77` | Code de la carte : %1$s | Garder le texte : un code se lit et se dicte ; ajouter `[icone_copier]` pour le copier | icone_copier | À DESSINER | FIN, MENU, CAR |
| 134 | `fin_revoir` | Revoir | `[icone_revoir]` + mot | icone_revoir | À DESSINER | FIN |
| 135 | `fin_rejouer` | Rejouer | `[icone_recommencer]` + mot | icone_recommencer | dispo (inutilisée) | FIN |
| 136 | `partie_nouvelle`, `accueil_nouvelle` | Nouvelle partie | Garder le mot (action principale) + `[icone_nouvelle_partie]` | icone_nouvelle_partie | À DESSINER | FIN, ACC |
| 137 | `defi_record` | Nouveau record du jour : %1$d tours | `[icone_record] 14 [icone_tour]` + « Nouveau ! » | icone_record, icone_tour | À DESSINER | FIN |
| 138 | `defi_meilleur` | Votre record du jour : %1$d tours | `[icone_record] 14 [icone_tour]` | icone_record | À DESSINER | FIN |
| 139 | `defi_rate` | Le défi se gagne : retentez votre chance aujourd'hui. | Garder le texte (consigne) | — | — | FIN |
| 140 | `accueil_defi` ; `EcranCarnet.kt:77` | Défi du jour | `[icone_defi]` + mot à l'accueil ; icône seule dans le carnet | icone_defi | À DESSINER | ACC, CAR |
| 141 | `accueil_defi_record` | Défi du jour · record %1$d tours | `[icone_defi] Défi du jour   [icone_record] 14` | icone_defi, icone_record | À DESSINER | ACC |
| 142 | `carnet_abandon` | Abandon | `[icone_abandon]` | icone_abandon | À DESSINER | CAR |
| 143 | `carnet_titre`, `accueil_carnet`, `revue_retour` | Carnet ; Carnet des parties ; Carnet | `[icone_carnet]` (+ mot à l'accueil) | icone_carnet | À DESSINER | CAR, ACC, REV |
| 144 | `carnet_exporter`, `revue_exporter` | Exporter le carnet ; Exporter | `[icone_exporter]` | icone_exporter | À DESSINER | CAR, REV |
| 145 | `carnet_importer` | Importer | `[icone_importer]` | icone_importer | À DESSINER | CAR |
| 146 | `carnet_vide` | Aucune partie finie pour l'instant… | Garder le texte | — | — | CAR |
| 147 | `revue_coup` | Coup %1$d sur %2$d | Garder « 249/498 » : un coup n'a pas d'icône évidente | — | — | REV |
| 148 | `revue_tour_prec` + `EcranPartie.kt:310` | ⏮ Tour | `[icone_tour_precedent]` seule | icone_tour_suivant (en miroir) | À DESSINER | REV |
| 149 | `revue_coup_prec` + `:311` | ◀ Coup | `[icone_coup_precedent]` seule | icone_coup_suivant (en miroir) | À DESSINER | REV |
| 150 | `revue_coup_suiv` + `:312` | ▶ Coup | `[icone_coup_suivant]` seule | icone_coup_suivant | À DESSINER | REV |
| 151 | `revue_tour_suiv` + `:313` | ⏭ Tour | `[icone_tour_suivant]` seule | icone_tour_suivant | À DESSINER | REV |
| 152 | `carnet_importees`, `carnet_exporte`, `revue_exportee` | N parties ajoutées ; Carnet exporté ; Partie exportée. | Garder le texte (message de confirmation) | — | — | CAR, REV |

## 9. Menus, accueil, nouvelle partie, réglages, aide

| # | Chaîne ou fichier:ligne | Texte actuel | Proposition | Icône | État | Écrans |
|---|---|---|---|---|---|---|
| 153 | `menu_titre` + icône `icone_menu` | Menu | `[icone_menu]` seule dans la barre ; garder « Menu » en titre du tiroir | icone_menu | À REDESSINER (pile de dalles : ne se lit pas « menu ») | BH, MENU |
| 154 | `menu_reprendre`, `accueil_continuer` | Reprendre ; Continuer la partie | `[icone_jouer]` + mot | icone_jouer | À DESSINER | MENU, ACC |
| 155 | `menu_recommencer_tour` | Recommencer mon tour (une fois par partie) | `[icone_recommencer] [icone_tour]` + pastille « 1 » ; garder « Recommencer mon tour » | icone_recommencer, icone_tour | dispo / À DESSINER | MENU |
| 156 | `menu_recommencer_partie` | Recommencer la partie | `[icone_recommencer]` + mot ; même libellé que « Rejouer » (fin) | icone_recommencer | dispo | MENU |
| 157 | `menu_accueil` | Accueil | `[icone_accueil]` (+ mot dans le menu) | icone_accueil | À DESSINER | MENU, FIN, RG, CAR, SPEC |
| 158 | `menu_abandonner`, `carnet_abandon` | Abandonner la partie | `[icone_abandon]` + garder le mot (action destructive) | icone_abandon | À DESSINER | MENU |
| 159 | `menu_confirmer_*`, `menu_oui`, `menu_non` | phrases de confirmation, Oui, Non | Garder le texte : une confirmation doit être lue | — | — | MENU |
| 160 | `menu_finir_essai`, `menu_nuit_essai` | (version d'essai) | Garder le texte : outil de debug | — | — | MENU |
| 161 | `accueil_spectateur` ; `spectateur_titre` | Spectateur ; Spectateur : l'ordinateur joue contre lui-même. | `[icone_spectateur]` + mot à l'accueil ; titre court en partie | icone_spectateur | À DESSINER | ACC, SPEC |
| 162 | `spectateur_compteur` | %1$d parties : Crocs-Rouges 1 · … · nulles %3$d | `5 parties` + `[clan_crocs] 1  [clan_mur] 2 … [icone_nulle] 0` | clan_*, icone_nulle | dispo / À DESSINER | SPEC, FIN |
| 163 | `spectateur_suivante` | Partie suivante | `[icone_coup_suivant]` + mot | icone_coup_suivant | À DESSINER | FIN (SPEC) |
| 164 | `accueil_reglages`, `reglages_titre` | Réglages | `[icone_reglages]` | icone_reglages | À DESSINER | ACC, RG, MENU |
| 165 | `accueil_aide`, `aide_titre` | Comment jouer | `[icone_aide]` + mot | icone_aide | À DESSINER | ACC, AIDE, MENU |
| 166 | `accueil_sous_titre`, `accueil_version`, `reglages_apropos`, `reglages_licences` | phrases de présentation et de service | Garder le texte | — | — | ACC, RG |
| 167 | `reglage_joueurs` | Nombre de joueurs | `[icone_joueurs]` + chiffres 2 3 4 ; garder un mot court « Joueurs » | icone_joueurs | À DESSINER | NP |
| 168 | `reglage_humains` | Joueurs sur ce téléphone | `[icone_telephone]` + chiffres ; garder le texte : la nuance est fine | icone_telephone | À DESSINER | NP |
| 169 | `reglage_niveau`, `niveaux` | Niveau de l'ordinateur ; Facile, Normal, Difficile | `[icone_difficulte]` × 1, 2, 3 + garder les mots (sinon ambigu avec le niveau de ville) | icone_difficulte | À DESSINER | NP |
| 170 | `reglage_clan` | Votre clan | Garder le texte | — | — | NP |
| 171 | `reglage_nuits` | Nuits et monstres de nuit | `[icone_soir] [icone_monstre]` + mot court « Nuits » | icone_soir, icone_monstre | dispo / À DESSINER | NP |
| 172 | `reglage_code`, `reglage_code_faux`, `reglage_code_bon` | Code de carte (facultatif) ; Code inconnu… ; Carte retrouvée : %1$d joueurs. | Garder le texte ; `reglage_code_bon` → `[icone_coche] 3 [icone_joueurs]` | icone_coche, icone_joueurs | À DESSINER | NP |
| 173 | `EcranNouvellePartie.kt:91` | K7QM-4XPA (exemple de code) | Garder | — | — | NP |
| 174 | `reglage_commencer` | Commencer | `[icone_jouer]` + mot | icone_jouer | À DESSINER | NP |
| 175 | `reglage_adversaires`, `reglage_titre` | Les autres joueurs sont tenus par l'ordinateur… ; Nouvelle partie | Garder le texte | — | — | NP |
| 176 | `reglage_carte` (inutilisée) | Carte n° %1$d | supprimer | — | — | — |
| 177 | `reglages_bruitages` | Bruitages | `[icone_bruitages]` + mot | icone_bruitages | À DESSINER | RG, MENU |
| 178 | `reglages_musique` | Musique | `[icone_musique]` + mot | icone_musique | À DESSINER | RG, MENU |
| 179 | `reglages_animations` | Animations du plateau | `[icone_animations]` + garder le mot (notion abstraite) | icone_animations | À DESSINER | RG |
| 180 | `reglages_vitesse`, `vitesses` | Vitesse de l'ordinateur ; Posée, Normale, Rapide | `[icone_vitesse]` ; puces `[icone_vitesse]` × 1, 2, 3 + mots | icone_vitesse | À DESSINER | RG, SPEC |
| 181 | `reglages_theme`, `reglages_theme_note` | Thème ; Le thème change l'allure… | `[icone_theme]` + mot ; garder la note | icone_theme | À DESSINER | RG |
| 182 | `EcranReglages.kt:107` | ✓ (thème choisi) | `[icone_coche]` | icone_coche | À DESSINER | RG |
| 183 | `aide_precedent`, `aide_suivant` | Précédent, Suivant | `[icone_coup_suivant]` (et son miroir) + garder les mots | icone_coup_suivant | À DESSINER | AIDE |
| 184 | `aide_fermer` | Fermer | `[icone_fermer]` | icone_fermer | À DESSINER | AIDE |
| 185 | `aide_lancer_guidee` | Jouer la partie guidée | `[icone_jouer]` + garder le mot | icone_jouer | À DESSINER | AIDE |
| 186 | `EcranAide.kt:68` | 1 / 12 | Garder ; ou points de pagination | — | — | AIDE |
| 187 | titres d'aide `aide_*_titre` (12) | Le but, Votre tour, Les vivres, Les villes, Rallier des villages, La brume, Combattre, Se soigner, L'évolution, Les clans, Gagner, Astuces | Icône en tête de chaque page + garder le titre : `[icone_points]`, `[icone_tour]`, `[icone_vivres]`, `[icone_ville]`, `[icone_rallier]`, `[icone_brume]`, `[icone_attaquer]`, `[icone_soigner]`, `[icone_evolution]`, `[clan_*]`, `[icone_victoire]`, `[icone_astuce]` | dont icone_brume, icone_victoire, icone_astuce, icone_tour | dispo / À DESSINER | AIDE |
| 188 | textes d'aide `aide_*_texte` (12) et bulles `guide_01` à `guide_19` | phrases | Garder le texte ; remplacer dans la phrase les noms de boutons par l'icône du bouton (« touchez [icone_evolution] ») et corriger « entre parenthèses », « Grandir », « Cueillette » | — | — | AIDE, GUI |
| 189 | `guide_passer`, `guide_compris`, `guide_fin_bouton` | Passer le guide ; Compris ; À vous de jouer | Garder le texte ; `[icone_coche]` possible sur « Compris » | icone_coche | À DESSINER | GUI |
| 190 | `passation_texte`, `passation_pret` | À vous de jouer. Les autres ne regardent pas ? ; À moi de jouer | `[clan_x]` en grand + garder les mots | clan_* | dispo | PAS |
| 191 | `crash_*` | écran de plantage | Garder le texte (hors jeu, doit rester explicite) | — | — | — |

### Décompte

191 lignes. Une ligne peut regrouper plusieurs textes d'un même tableau (9 noms d'unités, 15 avancées, 12 titres d'aide, 19 bulles du guide…).
Parmi elles, 58 lignes gardent le texte en tout ou partie (consigne, confirmation, code, nom propre, ou mot gardé à côté de l'icône) et 4 proposent de supprimer des chaînes mortes. Les autres passent à l'icône seule ou au « nombre + icône ».
`icone_tour_precedent` et `icone_coup_precedent` (lignes 148-149) sont le miroir des icônes « suivant » : elles ne comptent pas à part.

---

## Icônes À DESSINER (liste compacte)

Tailles : **24 dp** = se lit en petit, à côté d'un nombre ou dans une liste (barre du haut, fiche, arbre, carnet) : dessin simple, silhouette nette, 2 couleurs au plus. **48 dp** = bouton carré ou entrée de menu. **96 dp et plus** = titre ou annonce, peut porter du détail. Une icône marquée « 24 et 48 » doit marcher aux deux tailles.

| Nom | Sens | Où elle sert | Taille d'affichage | Se lit en petit ? |
|---|---|---|---|---|
| icone_tour | numéro de tour | barre du haut, bandeau, revue, carnet, fin, défi | 22-24 dp | oui |
| icone_vie | points de vie | fiche d'unité, combat, merveille | 18-24 dp | oui |
| icone_force | attaque (caractéristique) | fiche d'unité, arbre, clans | 18-24 dp | oui |
| icone_portee | portée d'attaque | fiche d'unité, combat | 18-24 dp | oui |
| icone_revenu | vivres gagnées par tour | cadeaux de ville, exploitations, merveille | 18-24 dp | oui |
| icone_niveau | niveau d'une ville | panneau de ville | 18-24 dp | oui |
| icone_capitale | capitale (ville + couronne) | bouton « Capitale », en-tête de ville, clans | 24 et 48 dp | oui |
| icone_village | village neutre | panneau de ville | 24-28 dp | oui |
| icone_territoire | territoire agrandi | cadeau de croissance | 40-46 dp (tuile) | non |
| icone_riposte | riposte du défenseur | combat | 18-24 dp | oui |
| icone_detruit | unité détruite | combat, clans | 18-24 dp | oui |
| icone_fermer | fermer / renoncer (croix) | combat, arbre, aide, tiroirs | 24 et 48 dp | oui |
| icone_retour | revenir en arrière (sans fermer) | confirmation de fin de tour, écrans secondaires | 24 et 48 dp | oui |
| icone_repos | unité qui a fini son tour | fiche d'unité, plateau | 18-24 dp | oui |
| icone_monstre | monstre de nuit (générique) | annonce de nuit, réglage des nuits, aide | 24 dp | oui |
| icone_alerte | seuil atteint, danger | puces de score, annonce | 16-24 dp | oui |
| icone_coche | acquis, choisi, compris | arbre, vignettes de thème, guide | 16-24 dp | oui |
| icone_verrou | pas encore ouvert | arbre | 16-18 dp | oui |
| icone_exclut | « prendre ceci ferme cela » | arbre (3e étage) | 16-18 dp | oui |
| icone_merveille | merveille unique | arbre, panneau de ville | 18-24 dp | oui |
| icone_contact | combat au contact (corps à corps) | arbre (Forge) | 16-18 dp | oui |
| icone_voisins | effet sur les cases voisines | clans (Porte-pavois) | 18-24 dp | oui |
| icone_carte | toute la carte découverte | arbre (Tour des Brumes) | 18-24 dp | oui |
| icone_fer | branche Fer | en-tête de colonne de l'arbre, aide | 24 dp | oui |
| icone_terre | branche Terre | idem | 24 dp | oui |
| icone_souffle | branche Souffle | idem | 24 dp | oui |
| icone_plaine | terrain plaine | arbre, exploitation, aide | 16-24 dp | oui |
| icone_foret | terrain forêt | arbre, aide | 16-24 dp | oui |
| icone_colline | terrain colline | arbre, aide | 16-24 dp | oui |
| icone_montagne | terrain montagne | clans, aide | 16-24 dp | oui |
| icone_eau | terrain eau | fiche de case (future), aide | 16-24 dp | oui |
| icone_brume | brume / case inconnue | aide, annonce de nuit | 24-48 dp | oui |
| icone_ruine | ruine à fouiller | aide, guide, clans | 24 dp | oui |
| icone_victoire | victoire, seuil à atteindre | fin, carnet, barre du haut (seuil), aide | 20-24 dp et 96 dp | oui (deux niveaux de détail) |
| icone_defaite | défaite | fin, carnet | 20-24 dp et 96 dp | oui |
| icone_nulle | partie nulle | fin, carnet, spectateur | 20-24 dp et 96 dp | oui |
| icone_record | record du défi | accueil, fin | 20-24 dp | oui |
| icone_defi | défi du jour | accueil, carnet | 24 et 48 dp | oui |
| icone_abandon | abandonner (drapeau blanc, à distinguer des drapeaux existants) | menu, carnet | 24 et 48 dp | oui |
| icone_revoir | revoir une partie | fin | 24-48 dp | non (avec mot) |
| icone_nouvelle_partie | nouvelle partie | accueil, fin | 24-48 dp | non (avec mot) |
| icone_jouer | reprendre, continuer, commencer | menu, accueil, nouvelle partie, aide | 24-48 dp | oui |
| icone_accueil | revenir à l'accueil | menu, fin, spectateur, écrans secondaires | 24 et 48 dp | oui |
| icone_carnet | carnet des parties | accueil, carnet, revue | 24 et 48 dp | oui |
| icone_exporter | exporter un fichier | carnet, revue | 24 dp | oui |
| icone_importer | importer un fichier | carnet | 24 dp | oui |
| icone_copier | copier le code de la carte | fin, menu, carnet | 20-24 dp | oui |
| icone_coup_suivant | coup suivant / page suivante (en miroir : précédent) | revue, aide, spectateur | 24-26 dp | oui |
| icone_tour_suivant | tour suivant (en miroir : précédent) | revue | 24-26 dp | oui |
| icone_spectateur | mode spectateur | accueil, spectateur | 24 et 48 dp | oui |
| icone_reglages | réglages | accueil, menu en jeu, réglages | 24 et 48 dp | oui |
| icone_aide | comment jouer | accueil, menu en jeu, aide | 24 et 48 dp | oui |
| icone_astuce | astuces | aide | 48 dp | non |
| icone_joueurs | nombre de joueurs | nouvelle partie | 24 dp | oui |
| icone_telephone | joueurs sur ce téléphone | nouvelle partie | 24 dp | oui |
| icone_difficulte | niveau de l'ordinateur (répété 1 à 3 fois) | nouvelle partie | 16-20 dp | oui |
| icone_bruitages | bruitages | réglages, menu en jeu | 24 dp | oui |
| icone_musique | musique | réglages, menu en jeu | 24 dp | oui |
| icone_animations | animations du plateau | réglages | 24 dp | oui |
| icone_vitesse | vitesse de l'ordinateur (répétée 1 à 3 fois) | réglages, spectateur | 16-24 dp | oui |
| icone_theme | thème | réglages | 24 dp | oui |
| icone_fleche | « avant → après » (remplace le glyphe ➜) | combat, effets d'avancées | 12-16 dp | oui |

**62 icônes à dessiner**, dans chacun des cinq thèmes.

### À REDESSINER (existent, mais se confondent ou se lisent mal)

| Nom | Défaut | Taille d'affichage |
|---|---|---|
| icone_annuler | flèche de retour illisible à 26 dp (tache grise sur `plateau-choix.png`) | 24-26 dp |
| icone_menu | pile de dalles : ne se lit pas « menu » | 30 dp |
| icone_renvoyer | croix rouge : se lit « fermer » ou « annuler » | 26 dp |
| icone_prendre | drapeau, trop proche d'`icone_rallier` et d'`icone_points` | 26 dp |
| icone_defense | même dessin qu'`icone_fortifier` | 18-24 dp |
| icone_rechercher | même dessin qu'`avancee_schools` | 24 dp |
| icone_produire | même dessin qu'`avancee_forge` | 24 dp |

### Icônes disponibles mais encore inutilisées par le code

`icone_deplacer`, `icone_defense`, `icone_fortifier`, `icone_soigner`, `icone_unites`, `icone_savoir`, `icone_lunette`, `icone_batir`, `icone_produire`, `icone_exploiter`, `icone_rechercher`, `icone_recommencer`, `icone_aube` (sauf l'annonce), `batiment_*` en dehors des tuiles, `exploitation_*`, et quatre avancées sans avancée correspondante dans `noms_avancees` : `avancee_raid`, `avancee_sky_reading`, `avancee_standing_stones`, `avancee_wind_trails`.
