//! Critère « solide » de la version complète (D-38) : 200 parties automatiques passent sans erreur,
//! entre IA de S3 aux trois niveaux, de 2 à 4 joueurs, avec les actions que l'application envoie.
use ia::adversaire::{jouer_tour_numeros, Niveau};
use regles::partie::{Partie, Reglages};

#[test]
fn deux_cents_parties_sans_erreur() {
    let mut nulles = 0;
    let mut tours = 0u64;
    for g in 0..200u64 {
        let nb = 2 + (g % 3) as u8;
        let mut r = Reglages::pour(nb);
        for k in 0..nb as usize {
            r.clans[k] = ((g as usize + k) % 4) as u8;
        }
        let mut p = Partie::nouvelle(r, g * 7919);
        let mut tours_ia = 0;
        while !p.est_finie() {
            let niveau = Niveau::depuis_u8(((g + p.vue(0).joueur_courant as u64) % 3) as u8);
            let coups = jouer_tour_numeros(&p, niveau);
            assert!(!coups.is_empty(), "graine {g} : l'IA ne rend aucun coup");
            for c in coups {
                p.appliquer_numero(c).unwrap_or_else(|e| panic!("graine {g} : coup {c} refusé ({e:?})"));
                if p.est_finie() {
                    break;
                }
            }
            tours_ia += 1;
            assert!(tours_ia < 80 * 4 + 8, "graine {g} : la partie ne finit pas");
        }
        if p.vue(0).gagnant.is_none() {
            nulles += 1;
        }
        tours += p.tour() as u64;
    }
    println!("200 parties : {nulles} nulles, {:.1} tours en moyenne", tours as f64 / 200.0);
}
