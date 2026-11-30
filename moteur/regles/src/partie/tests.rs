use super::*;

/// Partie de test : tout en plaine, sans ruines, tout connu, unités posées à la main.
fn partie_plaine(unites: &[(u8, u8, u8, TypeUnite)]) -> Partie {
    let mut p = Partie::nouvelle(Reglages::default(), 1);
    for c in 0..p.plateau.nb_cases() as Case {
        p.plateau.poser(c, Terrain::Plaine);
        p.ruines[c as usize] = AUCUNE;
    }
    p.unites.clear();
    for &(joueur, x, y, t) in unites {
        let c = p.plateau.case(x, y);
        p.creer_unite(joueur, t, c, true);
    }
    for b in p.brouillards.iter_mut() {
        for e in b.cases.iter_mut() {
            *e = Visibilite::VueAutrefois;
        }
    }
    p.recalculer_toutes_les_visions();
    p
}

fn cacher(p: &mut Partie, j: u8) {
    for e in p.brouillards[j as usize].cases.iter_mut() {
        *e = Visibilite::Inconnue;
    }
    p.recalculer_vision(j);
}

#[test]
fn meme_graine_meme_carte() {
    for nb in 2..=4 {
        let a = Partie::nouvelle(Reglages::pour(nb), 42);
        let b = Partie::nouvelle(Reglages::pour(nb), 42);
        assert_eq!(a, b);
        assert_ne!(a.empreinte(), Partie::nouvelle(Reglages::pour(nb), 43).empreinte());
    }
}

#[test]
fn departs_conformes_sur_beaucoup_de_graines() {
    for nb in 2..=4u8 {
        let r = Reglages::pour(nb);
        let (nb_villages, nb_ruines, _) = villages_ruines_seuil(nb);
        for graine in 0..100 {
            let p = Partie::nouvelle(r, graine);
            assert_eq!(p.plateau().taille(), r.taille);
            assert_eq!(p.villes().len(), nb as usize + nb_villages);
            assert_eq!((0..p.plateau.nb_cases() as Case).filter(|&c| p.ruine(c)).count(), nb_ruines);
            let caps: Vec<Case> = (0..nb).map(|j| p.capitale(j)).collect();
            for (a, &ca) in caps.iter().enumerate() {
                assert_eq!(p.plateau.terrain(ca), Terrain::Plaine);
                assert!(p.plateau.distance_au_bord(ca) >= 2);
                for &cb in &caps[a + 1..] {
                    assert!(p.plateau.distance(ca, cb) >= r.distance_capitales);
                }
            }
            for u in p.unites() {
                assert_eq!(p.plateau.distance(u.case, caps[u.joueur as usize]), 1);
            }
            assert_eq!(p.unites().len(), 2 * nb as usize);
        }
    }
}

#[test]
fn huit_directions_et_terrains() {
    let p = partie_plaine(&[(0, 5, 5, TypeUnite::Lancier)]);
    assert_eq!(p.atteignables(p.plateau.case(5, 5)).len(), 8);
    let mut q = partie_plaine(&[(0, 5, 5, TypeUnite::Eclaireur)]);
    assert_eq!(q.atteignables(q.plateau.case(5, 5)).len(), 48);
    let pl = q.plateau.clone();
    q.plateau.poser(pl.case(6, 5), Terrain::Colline);
    q.plateau.poser(pl.case(4, 5), Terrain::Eau);
    q.plateau.poser(pl.case(5, 6), Terrain::Montagne);
    let a = q.atteignables(pl.case(5, 5));
    assert!(a.contains(&(pl.case(6, 5), 1)));
    assert!(!a.iter().any(|&(c, _)| c == pl.case(4, 5) || c == pl.case(5, 6)));
    // Premier pas toujours permis : un Lancier entre en forêt avec 1 point.
    let mut r = partie_plaine(&[(0, 5, 5, TypeUnite::Lancier)]);
    r.plateau.poser(pl.case(6, 5), Terrain::Foret);
    assert!(r.atteignables(pl.case(5, 5)).contains(&(pl.case(6, 5), 0)));
}

#[test]
fn chemin_suit_les_couts() {
    let mut p = partie_plaine(&[(0, 5, 5, TypeUnite::Eclaireur)]);
    let pl = p.plateau.clone();
    p.plateau.poser(pl.case(6, 5), Terrain::Foret);
    // Chaque case atteignable a un chemin qui y finit, fait de pas de coût 1 ou 2.
    for (c, _) in p.atteignables(pl.case(5, 5)) {
        let ch = p.chemin(pl.case(5, 5), c);
        assert_eq!(ch.last().map(|x| x.0), Some(c));
        assert!(ch.iter().all(|&(_, k)| k == 1 || k == 2));
    }
    assert_eq!(p.chemin(pl.case(5, 5), pl.case(6, 5)), vec![(pl.case(6, 5), 2)]);
    assert!(p.chemin(pl.case(5, 5), pl.case(5, 5)).is_empty());
}

#[test]
fn zone_de_controle_et_surprise() {
    let p = partie_plaine(&[(0, 2, 5, TypeUnite::Eclaireur), (1, 5, 5, TypeUnite::Lancier)]);
    let a = p.atteignables(p.plateau.case(2, 5));
    assert!(a.contains(&(p.plateau.case(4, 5), 0)));
    let mut q = partie_plaine(&[(0, 0, 5, TypeUnite::Eclaireur), (1, 5, 5, TypeUnite::Lancier)]);
    let pl = q.plateau.clone();
    q.appliquer(Action::Deplacer { depart: pl.case(0, 5), arrivee: pl.case(3, 5) }).unwrap();
    assert_eq!(q.unites[0].case, pl.case(2, 5), "arrêtée quand l'adverse apparaît");
    assert_eq!(q.unites[0].points_restants, 0);
}

#[test]
fn le_brouillard_se_souvient() {
    let mut p = partie_plaine(&[(0, 0, 0, TypeUnite::Eclaireur), (1, 10, 10, TypeUnite::Lancier)]);
    cacher(&mut p, 0);
    let pl = p.plateau.clone();
    assert_eq!(p.visibilite(0, pl.case(3, 0)), Visibilite::Visible);
    p.appliquer(Action::Deplacer { depart: 0, arrivee: pl.case(3, 3) }).unwrap();
    p.appliquer(Action::FinDuTour).unwrap();
    p.appliquer(Action::FinDuTour).unwrap();
    p.appliquer(Action::Deplacer { depart: pl.case(3, 3), arrivee: pl.case(6, 6) }).unwrap();
    // (0,0) n'est vue que si une ville du joueur 0 est assez près : on teste une case loin de tout.
    let vue = p.vue(0);
    assert!(vue.unites.iter().all(|u| u.joueur == 0 || p.visibilite(0, u.case) == Visibilite::Visible));
    assert!(vue.cases.iter().any(|&e| e == Visibilite::VueAutrefois));
}

#[test]
fn combats_des_exemples_du_paragraphe_6_3() {
    let p = partie_plaine(&[(0, 5, 5, TypeUnite::Lancier), (1, 6, 5, TypeUnite::Lancier)]);
    let an = p.annonce_combat(p.plateau.case(5, 5), p.plateau.case(6, 5)).unwrap();
    assert_eq!((an.degats, an.riposte), (4, 2));
    let q = partie_plaine(&[(0, 5, 5, TypeUnite::Cavalier), (1, 6, 5, TypeUnite::Archer)]);
    let an = q.annonce_combat(q.plateau.case(5, 5), q.plateau.case(6, 5)).unwrap();
    assert_eq!(an.degats, 9);
    assert!(an.cible_detruite);
    let r = partie_plaine(&[(0, 5, 5, TypeUnite::Archer), (1, 7, 5, TypeUnite::Lancier)]);
    let an = r.annonce_combat(r.plateau.case(5, 5), r.plateau.case(7, 5)).unwrap();
    assert_eq!((an.degats, an.riposte), (6, 0));
    // Lancier contre Lancier dans une capitale à remparts : 4 + 3 − (3 + 4 + 2) → 1, riposte 2.
    let mut s = partie_plaine(&[]);
    let cap = s.capitale(1);
    let (x, y) = (s.plateau.colonne(cap), s.plateau.rangee(cap));
    s.creer_unite(1, TypeUnite::Lancier, cap, true);
    let voisine = s.plateau.case(if x > 0 { x - 1 } else { x + 1 }, y);
    s.creer_unite(0, TypeUnite::Lancier, voisine, true);
    s.villes[1].batiments |= Batiment::Remparts.bit();
    s.recalculer_toutes_les_visions();
    let an = s.annonce_combat(voisine, cap).unwrap();
    assert_eq!((an.degats, an.riposte), (1, 2));
}

#[test]
fn attaquer_applique_l_annonce() {
    let mut p = partie_plaine(&[(0, 5, 5, TypeUnite::Lancier), (1, 6, 5, TypeUnite::Lancier)]);
    let (a, c) = (p.plateau.case(5, 5), p.plateau.case(6, 5));
    p.appliquer(Action::Attaquer { depart: a, cible: c }).unwrap();
    assert_eq!(p.unites[0].pv, 8);
    assert_eq!(p.unites[1].pv, 6);
    assert!(p.cibles(a).is_empty(), "une attaque par tour");
}

#[test]
fn prendre_la_capitale_a_deux_gagne() {
    let mut p = partie_plaine(&[]);
    let cap = p.capitale(1);
    p.creer_unite(0, TypeUnite::Lancier, cap, true);
    p.recalculer_toutes_les_visions();
    p.appliquer(Action::Rallier { case: cap }).unwrap();
    assert!(p.est_finie());
    assert_eq!(p.gagnant(), Some(0));
}

#[test]
fn rallier_un_village() {
    let mut p = Partie::nouvelle(Reglages::default(), 3);
    let village = p.villes().iter().find(|v| v.joueur.is_none()).unwrap().case;
    p.unites[0].case = village;
    p.recalculer_toutes_les_visions();
    let avant = p.score(0);
    p.appliquer(Action::Rallier { case: village }).unwrap();
    assert_eq!(p.villes().iter().find(|v| v.case == village).unwrap().joueur, Some(0));
    assert_eq!(p.score(0), avant + 1);
    assert!(p.entretien(0) > 3);
}

#[test]
fn victoire_au_seuil_au_debut_du_tour_suivant() {
    let mut p = Partie::nouvelle(Reglages::default(), 4);
    p.joueurs[0].points_acquis = 70;
    p.appliquer(Action::FinDuTour).unwrap();
    assert!(p.joueurs[0].annonce);
    assert!(!p.est_finie());
    p.appliquer(Action::FinDuTour).unwrap();
    assert_eq!(p.gagnant(), Some(0));
}

#[test]
fn partie_nulle_apres_le_dernier_tour() {
    let r = Reglages { limite_tours: 2, ..Reglages::pour(3) };
    let mut p = Partie::nouvelle(r, 3);
    for _ in 0..6 {
        p.appliquer(Action::FinDuTour).unwrap();
    }
    assert!(p.est_nulle());
    assert!(p.actions_permises().is_empty());
}

#[test]
fn economie_croissance_recherche() {
    let mut p = Partie::nouvelle(Reglages::default(), 6);
    p.joueurs[0].vivres = 100;
    let cap = p.capitale(0);
    let r0 = p.revenu(0);
    assert_eq!(r0, 4, "capitale niveau 1 : 2 + 2");
    p.appliquer(Action::Agrandir { ville: cap, recompense_b: false }).unwrap();
    assert_eq!(p.revenu(0), r0 + 1, "niveau 2 (+0) et cadeau a (+1)");
    p.appliquer(Action::Rechercher { avancee: Avancee::Champs }).unwrap();
    assert!(!p.actions_permises().contains(&Action::Rechercher { avancee: Avancee::Champs }));
    p.appliquer(Action::Rechercher { avancee: Avancee::Carrieres }).unwrap();
    p.appliquer(Action::Rechercher { avancee: Avancee::Marches }).unwrap();
    assert!(!p.avancee_ouverte(0, Avancee::Greniers), "choix exclusif");
    p.appliquer(Action::Batir { ville: cap, batiment: Batiment::Marche }).unwrap();
    assert_eq!(p.revenu(0), r0 + 3);
}

#[test]
fn numeros_d_action_aller_retour_en_cours_de_partie() {
    for nb in 2..=4 {
        let (_, actions) = crate::aleatoire::jouer_au_hasard(Reglages::pour(nb), 9, 9);
        let mut p = Partie::nouvelle(Reglages::pour(nb), 9);
        let taille = p.reglages().taille;
        for (k, &n) in actions.iter().enumerate() {
            if k % 7 == 0 {
                for a in p.actions_permises() {
                    let m = a.numero(taille);
                    assert!(m < NB_ACTIONS, "{a:?}");
                    assert_eq!(Action::depuis_numero(m, taille), Some(a));
                    assert_eq!(p.texte_vers_action(&p.action_vers_texte(a)), Some(a));
                }
            }
            p.appliquer_numero(n).unwrap();
        }
    }
}

#[test]
fn la_vue_ne_dit_rien_de_cache() {
    let p = Partie::nouvelle(Reglages::pour(4), 11);
    for j in 0..4 {
        let v = p.vue(j);
        for u in &v.unites {
            assert!(u.joueur == j || p.visibilite(j, u.case) == Visibilite::Visible);
        }
        for c in 0..p.plateau.nb_cases() {
            assert_eq!(v.terrains[c].is_some(), v.cases[c] != Visibilite::Inconnue);
        }
        assert!(v.villes.iter().any(|vi| vi.joueur == Some(j) && vi.capitale()));
        assert!(v.joueurs.iter().all(|jo| jo.vivres == 0));
    }
}

#[test]
fn codage_du_point_de_vue_de_chaque_joueur() {
    let p = Partie::nouvelle(Reglages::pour(4), 8);
    let tm = TAILLE_MAX as usize;
    for j in 0..4 {
        let (plans, v) = coder(&p, j);
        assert_eq!(plans.len(), NB_CANAUX * tm * tm);
        let ma_ville = NB_TERRAINS + 6;
        let i = (0..tm * tm).find(|&i| plans[ma_ville * tm * tm + i] == 255).unwrap();
        assert!(i % tm <= 6 && i / tm <= 6, "ma capitale en bas à gauche");
        assert_eq!(v[2], 4);
    }
}

// ---------- La nuit et les monstres (nuit.md, règles 5) ----------

/// Références calculées avec le moteur des règles 4, AVANT l'ajout de la nuit : (joueurs,
/// graine, empreinte finale IA simple, dernier tour, empreinte finale au hasard (graine
/// joueur = graine + 3), nombre d'actions au hasard). Clans (graine + k) mod 4.
// Références sans nuits, refaites pour les règles 6 (équilibre avec la nuit, S2 38ba020) : seuils et
// capitale des Vents-Errants changent ces parties. Elles figent le jeu sans nuits d'une version à l'autre.
const REFERENCES_REGLES_6: [(u8, u64, u64, u16, u64, usize); 15] = [
    (2, 0, 6500894072349994306, 16, 16272009031456536522, 696),
    (2, 1, 16788850152100046825, 24, 489447067846378119, 608),
    (2, 5, 5385186389575487064, 23, 3572950684797489518, 606),
    (2, 17, 6626036702283887447, 20, 4476298525832143607, 586),
    (2, 42, 6521849752550974436, 21, 16470840891878744709, 583),
    (3, 0, 12581053015271513789, 24, 15999313514289744277, 1035),
    (3, 1, 5808836670136218372, 21, 7145044573392220035, 929),
    (3, 5, 6285693430502740456, 22, 8221357569901969188, 886),
    (3, 17, 14519689631982983322, 25, 2998897304046077036, 904),
    (3, 42, 3023804935840868786, 15, 15225653015640703921, 911),
    (4, 0, 10939008712914101568, 19, 14375897773134949726, 1319),
    (4, 1, 10427992052608336951, 22, 11339571398081070754, 1240),
    (4, 5, 3651571512295986591, 23, 8375327944290170085, 1211),
    (4, 17, 16939427916019600182, 23, 9009869897556403709, 1238),
    (4, 42, 10154260544835746935, 19, 17447465427550816267, 1183),
];

fn reglages_essai(nb: u8, g: u64, nuits: bool) -> Reglages {
    let mut r = Reglages::pour(nb);
    for k in 0..nb as usize {
        r.clans[k] = ((g as usize + k) % 4) as u8;
    }
    r.nuits = nuits;
    r
}

fn jouer_ia_simple(r: Reglages, g: u64) -> Partie {
    let mut p = Partie::nouvelle(r, g);
    while !p.est_finie() {
        for a in crate::ia_simple::jouer_tour(&p) {
            p.appliquer(a).expect("l'IA simple ne joue que des actions permises");
        }
    }
    p
}

#[test]
#[ignore]
fn imprimer_references_sans_nuits() {
    for &(nb, g, ..) in &REFERENCES_REGLES_6 {
        let r = reglages_essai(nb, g, false);
        let p = jouer_ia_simple(r, g);
        let (q, actions) = crate::aleatoire::jouer_au_hasard(r, g, g + 3);
        println!("    ({nb}, {g}, {}, {}, {}, {}),", p.empreinte(), p.tour(), q.empreinte(), actions.len());
    }
}

#[test]
fn sans_nuits_la_partie_reste_celle_des_references() {
    for &(nb, g, e_ia, tour_ia, e_hasard, nb_hasard) in &REFERENCES_REGLES_6 {
        let r = reglages_essai(nb, g, false);
        let p = jouer_ia_simple(r, g);
        assert_eq!((p.empreinte(), p.tour()), (e_ia, tour_ia), "IA simple, {nb} joueurs, graine {g}");
        let (q, actions) = crate::aleatoire::jouer_au_hasard(r, g, g + 3);
        assert_eq!((q.empreinte(), actions.len()), (e_hasard, nb_hasard), "hasard, {nb} joueurs, graine {g}");
        assert!(p.antres().is_empty() && q.monstres().is_empty());
    }
}

#[test]
fn les_nuits_ne_changent_ni_la_carte_ni_les_departs() {
    for nb in 2..=4 {
        for g in 0..30 {
            let a = Partie::nouvelle(reglages_essai(nb, g, true), g);
            let b = Partie::nouvelle(reglages_essai(nb, g, false), g);
            assert_eq!(a.plateau, b.plateau);
            assert_eq!(a.villes, b.villes);
            assert_eq!(a.unites, b.unites);
            assert_eq!(a.ruines, b.ruines);
            assert_eq!(a.hasard, b.hasard);
            assert_ne!(a.empreinte(), b.empreinte());
        }
    }
}

#[test]
fn antres_conformes() {
    for nb in 2..=4u8 {
        let (mut equitables, mut stricts) = (0, 0);
        for g in 0..100 {
            let p = Partie::nouvelle(Reglages::pour(nb), g);
            assert_eq!(p.antres().len(), nb_antres(nb), "{nb} joueurs, graine {g}");
            let caps: Vec<Case> = (0..nb).map(|j| p.capitale(j)).collect();
            let mut strict = true;
            for a in p.antres() {
                assert!(p.plateau.terrain(a.case).cout().is_some());
                assert!(!p.ruine(a.case));
                assert!(p.villes().iter().all(|v| v.case != a.case));
                assert!(caps.iter().all(|&c| p.plateau.distance(c, a.case) >= 3));
                strict &= caps.iter().all(|&c| p.plateau.distance(c, a.case) >= ANTRE_DISTANCE_CAPITALE)
                    && p.villes().iter().all(|v| p.plateau.distance(v.case, a.case) >= ANTRE_DISTANCE_VILLAGE);
            }
            stricts += strict as i32;
            let d: Vec<i32> = caps.iter().map(|&c| p.antres().iter().map(|a| p.plateau.distance(c, a.case) as i32).min().unwrap()).collect();
            let (n, s) = (d.len() as i32, d.iter().sum::<i32>());
            if d.iter().all(|&x| (n * x - s).abs() <= 2 * n) {
                equitables += 1;
            }
        }
        assert!(equitables >= 98, "{nb} joueurs : {equitables} cartes équitables sur 100");
        // Distances du document tenues sur la plupart des cartes (paliers relâchés sinon).
        assert!(stricts >= if nb == 4 { 60 } else { 90 }, "{nb} joueurs : {stricts} cartes aux distances du document");
    }
}

#[test]
fn cycle_jour_nuit() {
    let nuits: Vec<u16> = (1..=40).filter(|&t| est_nuit(t)).collect();
    assert_eq!(nuits, [7, 8, 15, 16, 23, 24, 31, 32, 39, 40]);
    assert_eq!((1..=10).map(tours_avant_changement).collect::<Vec<_>>(), [6, 5, 4, 3, 2, 1, 2, 1, 6, 5]);
    assert_eq!(tours_avant_changement(14), 1);
    assert_eq!((numero_nuit(6), numero_nuit(7), numero_nuit(8), numero_nuit(15)), (0, 1, 1, 2));
    let mut p = Partie::nouvelle(Reglages::pour(3), 5);
    while p.tour() < 7 {
        assert!(!p.nuit());
        p.appliquer(Action::FinDuTour).unwrap();
    }
    assert!(p.nuit() && p.vue(0).nuit);
    assert_eq!(p.vue(1).tours_avant_changement, 2);
    let mut q = Partie::nouvelle(Reglages { nuits: false, ..Reglages::pour(3) }, 5);
    for _ in 0..3 * 7 {
        q.appliquer(Action::FinDuTour).unwrap();
    }
    assert_eq!(q.tour(), 8);
    assert!(!q.nuit() && !q.vue(0).nuit);
    assert_eq!(q.vue(0).tours_avant_changement, 0);
}

#[test]
fn apparition_au_tour_7_et_disparition_au_tour_9() {
    for nb in 2..=4u8 {
        for g in 0..10 {
            let mut p = Partie::nouvelle(Reglages::pour(nb), g);
            while p.tour() < 7 {
                assert!(p.monstres().is_empty());
                p.appliquer(Action::FinDuTour).unwrap();
            }
            // Au début du tour 7, avant le premier joueur : un monstre par antre, type (1 + i) mod 3.
            assert_eq!(p.joueur_courant(), 0);
            assert_eq!(p.monstres().len(), p.antres().len());
            for m in p.monstres() {
                assert_eq!(m.type_monstre as usize, (1 + m.antre as usize) % 3);
                assert_eq!(m.pv, m.pv_max());
                assert!(p.plateau.distance(m.case, p.antres()[m.antre as usize].case) <= 1);
            }
            for _ in 0..nb {
                p.appliquer(Action::FinDuTour).unwrap();
            }
            assert_eq!(p.tour(), 8);
            assert!(!p.monstres().is_empty());
            assert!(p.antres().iter().enumerate().all(|(i, _)| p.monstres().iter().filter(|m| m.antre as usize == i).count() <= ANTRE_MONSTRES_MAX));
            for _ in 0..nb {
                p.appliquer(Action::FinDuTour).unwrap();
            }
            assert_eq!(p.tour(), 9);
            assert!(p.monstres().is_empty(), "les monstres disparaissent à l'aube");
            while p.tour() < 15 {
                p.appliquer(Action::FinDuTour).unwrap();
            }
            // Deuxième nuit : type (2 + i) mod 3.
            for m in p.monstres() {
                assert_eq!(m.type_monstre as usize, (2 + m.antre as usize) % 3);
            }
        }
    }
}

/// Partie de plaine sans villages, capitales dans les coins, avec un seul antre sur `antre`, sans monstres.
fn partie_nuit(unites: &[(u8, u8, u8, TypeUnite)], antre: (u8, u8)) -> Partie {
    let mut p = partie_plaine(unites);
    let nb = p.reglages.nb_joueurs as usize;
    let t = p.plateau.taille() - 1;
    p.villes.truncate(nb);
    // Capitales dans les coins, pour laisser le milieu libre.
    for (j, (x, y)) in [(0, 0), (t, t), (t, 0), (0, t)].into_iter().take(nb).enumerate() {
        p.villes[j].case = p.plateau.case(x, y);
    }
    p.territoire = vec![AUCUNE; p.plateau.nb_cases()];
    for j in 0..nb {
        p.etendre_territoire(j);
    }
    let c = p.plateau.case(antre.0, antre.1);
    p.antres = vec![Antre { case: c, comble: false }];
    for b in p.brouillards.iter_mut() {
        b.villes.truncate(nb);
        b.antres = vec![false];
    }
    p.monstres.clear();
    p.recalculer_toutes_les_visions();
    p
}

/// Une zone de 7 × 7 sans ville, loin des capitales : centre (x, y).
fn zone_libre(p: &Partie) -> (u8, u8) {
    let t = p.plateau.taille();
    for y in 3..t - 3 {
        for x in 3..t - 3 {
            let c = p.plateau.case(x, y);
            if p.villes.iter().all(|v| p.plateau.distance(v.case, c) > 4) {
                return (x, y);
            }
        }
    }
    panic!("pas de zone libre");
}

fn monstre(p: &mut Partie, t: TypeMonstre, (x, y): (u8, u8)) {
    let case = p.plateau.case(x, y);
    p.monstres.push(Monstre { type_monstre: t, case, pv: t.fiche().pv, antre: 0, apparition: case });
}

#[test]
fn combler_un_antre() {
    let q = partie_nuit(&[], (0, 0));
    let (x, y) = zone_libre(&q);
    let mut p = partie_nuit(&[(0, x, y, TypeUnite::Lancier), (1, x + 2, y, TypeUnite::Lancier)], (x, y));
    let c = p.plateau.case(x, y);
    let (vivres, points) = (p.joueurs[0].vivres, p.joueurs[0].points_acquis);
    assert!(p.actions_permises().contains(&Action::Combler { case: c }));
    // De nuit, c'est interdit.
    p.tour = 7;
    assert!(!p.actions_permises().contains(&Action::Combler { case: c }));
    assert_eq!(p.appliquer(Action::Combler { case: c }), Err(ActionRefusee::NonPermise));
    p.tour = 6;
    p.appliquer(Action::Combler { case: c }).unwrap();
    assert!(p.antres()[0].comble);
    assert_eq!(p.joueurs[0].vivres, vivres + ANTRE_VIVRES);
    assert_eq!(p.joueurs[0].points_acquis, points + ANTRE_POINTS);
    assert!(p.vue(0).antres.is_empty());
    assert!(!p.actions_permises().iter().any(|a| matches!(a, Action::Combler { .. })));
    // Plus de monstre de cet antre la nuit suivante.
    p.tour = 7;
    p.faire_apparaitre();
    assert!(p.monstres().is_empty());
    // Une unité qui a bougé ne comble pas.
    let mut r = partie_nuit(&[(0, x + 1, y, TypeUnite::Lancier)], (x, y));
    r.appliquer(Action::Deplacer { depart: r.plateau.case(x + 1, y), arrivee: c }).unwrap();
    assert!(!r.actions_permises().contains(&Action::Combler { case: c }));
    // Numéro dans le nouveau bloc, après tous les autres.
    let t = p.reglages.taille;
    let n = Action::Combler { case: c }.numero(t);
    assert!((B_COMBLER..NB_ACTIONS).contains(&n));
    assert_eq!(B_COMBLER, B_RECHERCHER + NB_AVANCEES as u32);
    assert_eq!(Action::depuis_numero(n, t), Some(Action::Combler { case: c }));
    assert_eq!(p.texte_vers_action(&p.action_vers_texte(Action::Combler { case: c })), Some(Action::Combler { case: c }));
}

#[test]
fn un_monstre_attaque_une_unite_proche() {
    let q = partie_nuit(&[], (0, 0));
    let (x, y) = zone_libre(&q);
    // Hurle-marée contre Lancier voisin, en plaine : 4 + 4 − 3 = 5 dégâts, riposte (4 + 3 − 3) / 2 = 2.
    let mut p = partie_nuit(&[(1, x + 1, y, TypeUnite::Lancier)], (x, y));
    p.tour = 7;
    monstre(&mut p, TypeMonstre::HurleMaree, (x, y));
    p.tour_des_monstres();
    assert_eq!(p.unites[0].pv, 5);
    assert_eq!(p.monstres[0].pv, 10);
    assert_eq!(p.monstres[0].case, p.plateau.case(x, y), "à portée : il ne bouge pas");
    // Rôdeur à 3 cases : il avance de 2 et attaque (4 + 3 − 3 = 4), riposte (4 + 3 − 1) / 2 = 3.
    let mut p = partie_nuit(&[(1, x + 3, y, TypeUnite::Lancier)], (x, y));
    p.tour = 7;
    monstre(&mut p, TypeMonstre::RodeurDeBrume, (x, y));
    p.tour_des_monstres();
    let c = p.monstres[0].case;
    let a = p.plateau.case(x + 3, y);
    assert_eq!((p.plateau.distance(c, p.plateau.case(x, y)), p.plateau.distance(c, a)), (2, 1));
    assert_eq!((p.unites[0].pv, p.monstres[0].pv), (6, 3));
    // Le joueur l'achève : 1 point, +2 vivres.
    p.joueur_courant = 1;
    let (vivres, points) = (p.joueurs[1].vivres, p.joueurs[1].points_acquis);
    assert!(p.actions_permises().contains(&Action::Attaquer { depart: a, cible: c }));
    p.appliquer(Action::Attaquer { depart: a, cible: c }).unwrap();
    assert!(p.monstres().is_empty());
    assert_eq!(p.joueurs[1].points_acquis, points + 1);
    let razzia = if p.joueurs[1].clan == Clan::CrocsRouges { 2 } else { 0 };
    assert_eq!(p.joueurs[1].vivres, vivres + MONSTRE_VIVRES + razzia);
    // Hors laisse (à plus de 5 de l'antre), pas de cible : il reste sur place.
    let mut p = partie_nuit(&[(1, x + 3, y, TypeUnite::Lancier)], (x - 3, y));
    p.tour = 7;
    monstre(&mut p, TypeMonstre::RodeurDeBrume, (x, y));
    p.tour_des_monstres();
    assert_eq!((p.monstres[0].case, p.unites[0].pv), (p.plateau.case(x, y), 10));
    // Mange-lueur voisin d'une ville : son propriétaire perd 2 vivres.
    let mut p = partie_nuit(&[], (0, 0));
    let cap = p.capitale(0);
    p.antres[0].case = cap;
    p.tour = 7;
    let mut vs = [0; 8];
    let nv = p.plateau.voisines(cap, &mut vs);
    let voisine = vs[..nv].iter().copied().find(|&c| p.plateau.terrain(c).cout().is_some()).unwrap();
    p.monstres.push(Monstre { type_monstre: TypeMonstre::MangeLueur, case: voisine, pv: 8, antre: 0, apparition: voisine });
    p.joueurs[0].vivres = 5;
    p.tour_des_monstres();
    assert_eq!(p.joueurs[0].vivres, 3);
    assert!(p.ville_sur(p.monstres[0].case).is_none(), "jamais en ville");
}

#[test]
fn vision_reduite_la_nuit_sauf_vents_errants() {
    let q = partie_nuit(&[], (0, 0));
    let (x, y) = zone_libre(&q);
    let mut p = partie_nuit(&[(0, x, y, TypeUnite::Lancier)], (0, 0));
    p.joueurs[0].clan = Clan::CrocsRouges;
    cacher(&mut p, 0);
    let loin = p.plateau.case(x + 2, y);
    assert_eq!(p.visibilite(0, loin), Visibilite::Visible);
    p.tour = 7;
    p.recalculer_vision(0);
    assert_eq!(p.visibilite(0, loin), Visibilite::VueAutrefois);
    p.joueurs[0].clan = Clan::VentsErrants;
    p.recalculer_vision(0);
    assert_eq!(p.visibilite(0, p.plateau.case(x + 3, y)), Visibilite::Visible);
}

#[test]
fn monstres_et_antres_dans_la_vue() {
    let q = partie_nuit(&[], (0, 0));
    let (x, y) = zone_libre(&q);
    let mut p = partie_nuit(&[(0, x, y, TypeUnite::Lancier)], (x + 2, y));
    cacher(&mut p, 0);
    p.brouillards[0].antres = vec![false];
    p.tour = 7;
    monstre(&mut p, TypeMonstre::RodeurDeBrume, (x + 2, y));
    p.recalculer_vision(0);
    // Vision 1 la nuit : ni le monstre ni l'antre ne sont vus ; le spectateur voit tout.
    assert!(p.vue(0).monstres.is_empty());
    assert!(p.vue(0).antres.is_empty());
    assert_eq!(p.vue_spectateur(0).monstres.len(), 1);
    assert_eq!(p.vue_spectateur(0).antres, vec![p.plateau.case(x + 2, y)]);
    p.tour = 6;
    p.recalculer_vision(0);
    assert_eq!(p.vue(0).monstres.len(), 1);
    assert_eq!(p.vue(0).antres, vec![p.plateau.case(x + 2, y)]);
    // L'antre reste connu hors de vue.
    p.unites[0].case = p.plateau.case(x - 3, y);
    p.recalculer_vision(0);
    assert!(p.vue(0).monstres.is_empty());
    assert_eq!(p.vue(0).antres, vec![p.plateau.case(x + 2, y)]);
    let (plans, v) = coder(&p, 0);
    let tm = TAILLE_MAX as usize;
    assert_eq!(plans[(NB_TERRAINS + 14) * tm * tm..(NB_TERRAINS + 15) * tm * tm].iter().filter(|&&o| o == 255).count(), 1);
    assert_eq!((v[9], v[10]), (0, 1));
}

#[test]
fn avec_nuits_meme_graine_memes_coups_meme_partie() {
    for nb in 2..=4 {
        for g in [3u64, 11] {
            let r = reglages_essai(nb, g, true);
            let a = jouer_ia_simple(r, g);
            let b = jouer_ia_simple(r, g);
            assert_eq!(a.empreinte(), b.empreinte());
            let (c, actions) = crate::aleatoire::jouer_au_hasard(r, g, 7);
            let mut d = Partie::nouvelle(r, g);
            for &n in &actions {
                d.appliquer_numero(n).unwrap();
            }
            assert_eq!(c.empreinte(), d.empreinte());
        }
    }
}

/// Défaut de la CI (« ville tenue ») : après une élimination, la vue d'un joueur peut garder une
/// ville sous son ancien propriétaire alors qu'elle est redevenue neutre. Les fonctions que le
/// pont JNI appelle pour chaque ville de la vue ne doivent jamais paniquer.
#[test]
fn apres_une_elimination_les_villes_de_la_vue_ne_font_pas_paniquer() {
    let (mut eliminations, mut perimees) = (0, 0);
    for nb in 3..=4u8 {
        for g in 0..40u64 {
            let mut p = Partie::nouvelle(reglages_essai(nb, g, g % 2 == 0), g);
            let mut vue_perimee = false;
            while !p.est_finie() {
                for a in crate::ia_simple::jouer_tour(&p) {
                    p.appliquer(a).unwrap();
                    if p.joueurs.iter().any(|jo| jo.elimine) {
                        for j in 0..nb {
                            for vi in &p.vue(j).villes {
                                let i = p.villes().iter().position(|w| w.case == vi.case).unwrap();
                                let _ = (p.prix_croissance(i), p.revenu_ville(i));
                                vue_perimee |= vi.joueur.is_some() && p.villes()[i].joueur.is_none();
                            }
                        }
                    }
                    if p.est_finie() {
                        break;
                    }
                }
            }
            eliminations += p.joueurs.iter().any(|jo| jo.elimine) as i32;
            perimees += vue_perimee as i32;
        }
    }
    assert!(eliminations > 0 && perimees > 0, "cas non exercé : {eliminations} éliminations, {perimees} vues périmées");
    // Cas direct : un village neutre.
    let p = Partie::nouvelle(Reglages::pour(3), 1);
    let i = p.villes().iter().position(|v| v.joueur.is_none()).unwrap();
    assert_eq!((p.prix_croissance(i), p.revenu_ville(i)), (0, 0));
}
