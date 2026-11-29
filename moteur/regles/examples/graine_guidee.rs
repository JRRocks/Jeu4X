//! Graine de la partie guidée (S2, `docs/game-design/aide/partie-guidee.md` § 3) : la plus petite
//! qui remplit tous les critères. `cargo run --release --example graine_guidee -p regles`
use regles::partie::{Partie, Reglages, Visibilite};
use regles::plateau::Terrain;

fn main() {
    let mut r = Reglages::pour(2);
    r.clans[0] = 1; // Murailliers, le joueur, en premier
    r.clans[1] = 0; // Crocs-Rouges, l'ordinateur
    let mut n = [0u32; 5];
    for g in 0..200_000u64 {
        let p = Partie::nouvelle(r, g);
        if p.vue(0).joueur_courant != 0 {
            continue;
        }
        n[0] += 1;
        let pl = p.plateau();
        let cap = p.capitale(0);
        let adv = p.capitale(1);
        // Critère 4 de S2 : 7 ou plus ; à deux joueurs le moteur place les capitales à 6 au moins (§ 1.2),
        // et presque toujours à 6 : on prend 6 (écart signalé à S2).
        if pl.distance(cap, adv) < 6 {
            continue;
        }
        n[1] += 1;
        // 1. Un village neutre à 2 ou 3 de la capitale, déjà connu au départ.
        let village = p.villes().iter().any(|v| {
            v.joueur.is_none() && (2..=3).contains(&pl.distance(cap, v.case)) && p.visibilite(0, v.case) != Visibilite::Inconnue
        });
        // 2. Une forêt dans le territoire de la capitale.
        let foret = (0..pl.nb_cases() as u16).any(|c| pl.terrain(c) == Terrain::Foret && p.territoire(c).map_or(false, |v| v.case == cap));
        // 3. Une ruine à 4 à 6 de la capitale, plus proche du joueur que de l'adversaire.
        let ruine = p.vue_spectateur(0).ruines.iter().any(|&c| (4..=6).contains(&pl.distance(cap, c)) && pl.distance(cap, c) < pl.distance(adv, c));
        n[2] += village as u32;
        n[3] += foret as u32;
        n[4] += ruine as u32;
        if village && foret && ruine {
            println!("graine {g}");
            return;
        }
    }
    println!("aucune graine {n:?}");
}
