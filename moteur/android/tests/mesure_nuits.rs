//! Mesure de la nuit (`docs/game-design/nuit.md`, § 10) avec l'IA de S3, comme l'application la
//! joue (niveaux en rotation). Lente : ignorée par défaut.
//! `cargo test --release -p jeu4x_android --test mesure_nuits -- --ignored --nocapture`
use ia::adversaire::{jouer_tour_numeros, Niveau};
use regles::partie::{Action, Partie, Reglages};

#[test]
#[ignore]
fn mesure_de_la_nuit_avec_l_ia_de_s3() {
    let n: u64 = std::env::var("PARTIES").ok().and_then(|s| s.parse().ok()).unwrap_or(200);
    println!("| joueurs | nuits | parties | tours (moy.) | nulles | pertes / nuit / joueur | antres comblés / partie | monstres abattus / partie |");
    println!("|---|---|---|---|---|---|---|---|");
    for nb in 2..=4u8 {
        for nuits in [false, true] {
            let (mut tours, mut nulles, mut nuits_joueurs, mut perdues, mut combles, mut abattus) = (0u32, 0u32, 0u32, 0u32, 0u32, 0u32);
            for g in 0..n {
                let mut r = Reglages::pour(nb);
                for k in 0..nb as usize {
                    r.clans[k] = ((g as usize + k) % 4) as u8;
                }
                r.nuits = nuits;
                let mut p = Partie::nouvelle(r, g * 7919);
                let mut derniere_nuit = 0;
                let mut tours_ia = 0;
                while !p.est_finie() {
                    let niveau = Niveau::depuis_u8(((g + p.joueur_courant() as u64) % 3) as u8);
                    for c in jouer_tour_numeros(&p, niveau) {
                        if p.nuit() && regles::donnees::numero_nuit(p.tour()) != derniere_nuit {
                            derniere_nuit = regles::donnees::numero_nuit(p.tour());
                            nuits_joueurs += p.joueurs().iter().filter(|j| !j.elimine).count() as u32;
                        }
                        let a = Action::depuis_numero(c, p.reglages().taille).expect("numéro connu");
                        let (unites, monstres) = (p.unites().len(), p.monstres().len());
                        let sur_monstre = matches!(a, Action::Attaquer { cible, .. } if p.monstres().iter().any(|m| m.case == cible));
                        let nuit_avant = p.nuit();
                        p.appliquer_numero(c).unwrap_or_else(|e| panic!("graine {g} : coup {c} refusé ({e:?})"));
                        match a {
                            Action::FinDuTour if nuit_avant => perdues += unites.saturating_sub(p.unites().len()) as u32,
                            Action::Attaquer { .. } if sur_monstre => {
                                perdues += unites.saturating_sub(p.unites().len()) as u32;
                                abattus += monstres.saturating_sub(p.monstres().len()) as u32;
                            }
                            Action::Combler { .. } => combles += 1,
                            _ => {}
                        }
                        if p.est_finie() {
                            break;
                        }
                    }
                    tours_ia += 1;
                    assert!(tours_ia < 80 * 4 + 8, "graine {g} : la partie ne finit pas");
                }
                tours += p.tour() as u32;
                nulles += p.est_nulle() as u32;
            }
            let par = |x: u32| x as f64 / n as f64;
            println!(
                "| {nb} | {} | {n} | {:.1} | {:.1} % | {:.2} | {:.2} | {:.2} |",
                if nuits { "oui" } else { "non" },
                par(tours),
                100.0 * par(nulles),
                perdues as f64 / nuits_joueurs.max(1) as f64,
                par(combles),
                par(abattus)
            );
        }
    }
}
