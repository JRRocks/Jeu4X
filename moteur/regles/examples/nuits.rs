//! Mesure de la nuit (`docs/game-design/nuit.md`, § 10) entre adversaires simples (D-34) :
//! durée moyenne, parties nulles, unités perdues par nuit et par joueur, antres comblés.
//! Même mesure avec l'IA de S3 : `cargo test --release -p jeu4x_android --test mesure_nuits -- --ignored --nocapture`.
//! `cargo run --release --example nuits -p regles [-- parties]`
use regles::ia_simple::jouer_tour;
use regles::partie::{Action, Partie, Reglages};

#[derive(Default)]
struct Bilan {
    parties: u32,
    tours: u32,
    nulles: u32,
    /// Nuits jouées × joueurs en vie au début de la nuit.
    nuits_joueurs: u32,
    /// Unités de joueur abattues par un monstre (tour des monstres, ou riposte d'un monstre).
    perdues: u32,
    antres_combles: u32,
    monstres_abattus: u32,
}

fn jouer(r: Reglages, graine: u64, b: &mut Bilan) {
    let mut p = Partie::nouvelle(r, graine);
    let mut derniere_nuit = 0;
    while !p.est_finie() {
        for a in jouer_tour(&p) {
            if p.nuit() && regles::donnees::numero_nuit(p.tour()) != derniere_nuit {
                derniere_nuit = regles::donnees::numero_nuit(p.tour());
                b.nuits_joueurs += p.joueurs().iter().filter(|j| !j.elimine).count() as u32;
            }
            let (unites, monstres) = (p.unites().len(), p.monstres().len());
            let sur_monstre = matches!(a, Action::Attaquer { cible, .. } if p.monstres().iter().any(|m| m.case == cible));
            let nuit_avant = p.nuit();
            p.appliquer(a).unwrap();
            match a {
                // Le tour des monstres a lieu dans la fin du tour du dernier joueur.
                Action::FinDuTour if nuit_avant => b.perdues += unites.saturating_sub(p.unites().len()) as u32,
                Action::Attaquer { .. } if sur_monstre => {
                    b.perdues += unites.saturating_sub(p.unites().len()) as u32;
                    b.monstres_abattus += monstres.saturating_sub(p.monstres().len()) as u32;
                }
                Action::Combler { .. } => b.antres_combles += 1,
                _ => {}
            }
            if p.est_finie() {
                break;
            }
        }
    }
    b.parties += 1;
    b.tours += p.tour() as u32;
    b.nulles += p.est_nulle() as u32;
}

fn main() {
    let n: u64 = std::env::args().nth(1).and_then(|s| s.parse().ok()).unwrap_or(200);
    println!("{n} parties par ligne, IA simple à toutes les places, clans en rotation.");
    println!("| joueurs | nuits | tours (moy.) | nulles | pertes / nuit / joueur | antres comblés / partie | monstres abattus / partie |");
    println!("|---|---|---|---|---|---|---|");
    for nb in 2..=4u8 {
        for nuits in [false, true] {
            let mut b = Bilan::default();
            for g in 0..n {
                let mut r = Reglages::pour(nb);
                for k in 0..nb as usize {
                    r.clans[k] = ((g as usize + k) % 4) as u8;
                }
                r.nuits = nuits;
                jouer(r, g * 7919, &mut b);
            }
            let par = |x: u32| x as f64 / b.parties as f64;
            println!(
                "| {nb} | {} | {:.1} | {:.1} % | {:.2} | {:.2} | {:.2} |",
                if nuits { "oui" } else { "non" },
                par(b.tours),
                100.0 * par(b.nulles),
                b.perdues as f64 / b.nuits_joueurs.max(1) as f64,
                par(b.antres_combles),
                par(b.monstres_abattus),
            );
        }
    }
}
