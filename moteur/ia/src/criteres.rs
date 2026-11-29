//! Critères mesurés par l'IA à utilité, du point de vue d'un joueur.
//!
//! L'IA ne lit que ce que son joueur sait (`Partie::vue`) : brouillard respecté. Les
//! règles changent par étapes (S1) : à chaque changement, on revoit les critères ici et
//! on monte `VERSION_CRITERES` ; les profils d'une autre version sont refusés par `profil`.
//!
//! Plusieurs versions de critères vivent ensemble, pour que la galerie garde ses IA :
//! - version 3 (règles 3) : issue, score D-28, meilleur score adverse, vivres, revenu,
//!   armée, armée adverse vue, villes, approche des buts, exploration, prêtes à rallier ;
//! - version 4 : la même liste, mais les vivres comptent jusqu'à `PLAFOND_VIVRES` seulement
//!   (au-delà, dépenser ne coûte rien : l'IA ne thésaurise plus), plus la pression sur les
//!   villes adverses connues et le nombre de ses unités (pour qu'acheter une unité vaille) ;
//! - version 5 (règles 5, la nuit) : la liste de la version 3, plus le danger de nuit (unités
//!   exposées aux monstres vus, ou près d'un antre quand la nuit est là ou arrive) et
//!   l'approche des antres de jour (pour aller les combler).

use regles::partie::{Partie, Visibilite};
use regles::plateau::Case;

/// Version des critères des nouveaux profils.
pub const VERSION_CRITERES: u32 = 5;

/// Au-delà de ce stock, les vivres ne comptent plus (critères 4).
pub const PLAFOND_VIVRES: i32 = 40;

const NOMS_3: [&str; 11] = [
    "issue",
    "mon score",
    "meilleur score adverse",
    "vivres",
    "revenu",
    "mon armée",
    "armée adverse vue",
    "mes villes",
    "approche",
    "exploration",
    "prêtes à rallier",
];
const NOMS_4: [&str; 13] = [
    "issue",
    "mon score",
    "meilleur score adverse",
    "vivres (plafonnées)",
    "revenu",
    "mon armée",
    "armée adverse vue",
    "mes villes",
    "approche",
    "exploration",
    "prêtes à rallier",
    "pression",
    "mes unités",
];

const NOMS_5: [&str; 13] = [
    "issue",
    "mon score",
    "meilleur score adverse",
    "vivres",
    "revenu",
    "mon armée",
    "armée adverse vue",
    "mes villes",
    "approche",
    "exploration",
    "prêtes à rallier",
    "danger de nuit",
    "approche des antres",
];

/// Distance à laquelle un monstre vu menace une unité.
const PORTEE_MONSTRE: u8 = 3;
/// Rayon de chasse des monstres autour de leur antre (`nuit.md`, § 4.3).
const RAYON_ANTRE: u8 = 5;

/// Noms des critères d'une version, dans l'ordre des poids ; `None` si la version est inconnue.
pub fn noms(version: u32) -> Option<&'static [&'static str]> {
    match version {
        3 => Some(&NOMS_3),
        4 => Some(&NOMS_4),
        5 => Some(&NOMS_5),
        _ => None,
    }
}

/// Poids d'essai pour les tests (critères en cours).
pub const POIDS_ESSAI: [i32; 13] = [100_000, 100, -60, 2, 15, 8, -8, 150, 6, 3, 120, -40, 5];

/// Poids absurdes pour les tests : l'IA fait tout à l'envers.
pub const POIDS_RECUL: [i32; 13] = [-100_000, -100, 60, -2, -15, -8, 8, -150, -6, -3, -120, 40, -5];

/// Mesure les critères de la version `version` pour `joueur`. Entiers seulement.
pub fn mesurer(partie: &Partie, joueur: u8, version: u32) -> Vec<i32> {
    let vue = partie.vue(joueur);
    let plateau = partie.plateau();
    let moi = joueur as usize;
    let issue = match vue.gagnant {
        Some(g) if g == joueur => 1,
        Some(_) => -1,
        None => 0,
    };
    let adverse = vue.scores.iter().enumerate().filter(|&(j, _)| j != moi).map(|(_, &s)| s).max().unwrap_or(0);
    let mut armee = 0;
    let mut armee_adverse = 0;
    for u in &vue.unites {
        if u.joueur == joueur {
            armee += u.pv;
        } else {
            armee_adverse += u.pv;
        }
    }
    let mes_villes = vue.villes.iter().filter(|v| v.joueur == Some(joueur)).count() as i32;
    let miennes: Vec<Case> = vue.unites.iter().filter(|u| u.joueur == joueur).map(|u| u.case).collect();
    // Buts : villes et villages qui ne sont pas à moi, ruines, unités adverses vues.
    let mut buts: Vec<Case> = vue.villes.iter().filter(|v| v.joueur != Some(joueur)).map(|v| v.case).collect();
    buts.extend(vue.ruines.iter().copied());
    buts.extend(vue.unites.iter().filter(|u| u.joueur != joueur).map(|u| u.case));
    let pretes = vue.villes.iter().filter(|v| v.joueur != Some(joueur) && miennes.contains(&v.case)).count() as i32;
    // Frontière du connu : cases inconnues voisines d'une case connue.
    let mut frontiere = Vec::new();
    let mut v = [0; 8];
    for c in 0..vue.cases.len() as Case {
        if vue.cases[c as usize] == Visibilite::Inconnue {
            let n = plateau.voisines(c, &mut v);
            if v[..n].iter().any(|&w| vue.cases[w as usize] != Visibilite::Inconnue) {
                frontiere.push(c);
            }
        }
    }
    let mut approche = 0;
    let mut exploration = 0;
    for &c in &miennes {
        if let Some(d) = buts.iter().map(|&b| plateau.distance(c, b)).min() {
            approche -= d as i32;
        }
        if let Some(d) = frontiere.iter().map(|&b| plateau.distance(c, b)).min() {
            exploration -= d as i32;
        }
    }
    let mut v3 = vec![issue, vue.scores[moi], adverse, vue.vivres, vue.revenu, armee, armee_adverse, mes_villes, approche, exploration, pretes];
    if version == 3 {
        return v3;
    }
    if version == 5 {
        // La nuit est là, ou tombe au prochain tour.
        let nuit_proche = vue.nuits && (vue.nuit || vue.tours_avant_changement <= 1);
        let mes_villes_cases: Vec<Case> = vue.villes.iter().filter(|v| v.joueur == Some(joueur)).map(|v| v.case).collect();
        let mut danger = 0;
        let mut antres = 0;
        for &c in &miennes {
            let a_l_abri = mes_villes_cases.contains(&c);
            danger += vue.monstres.iter().filter(|m| plateau.distance(c, m.case) <= PORTEE_MONSTRE).count() as i32;
            if nuit_proche && !a_l_abri && vue.antres.iter().any(|&a| plateau.distance(c, a) <= RAYON_ANTRE) {
                danger += 1;
            }
            if !vue.nuit {
                if vue.antres.contains(&c) {
                    antres += 10;
                } else if let Some(d) = vue.antres.iter().map(|&a| plateau.distance(c, a)).min() {
                    antres -= d as i32;
                }
            }
        }
        v3.push(danger);
        v3.push(antres);
        return v3;
    }
    v3[3] = vue.vivres.min(PLAFOND_VIVRES);
    let villes_adverses: Vec<Case> = vue.villes.iter().filter(|v| v.joueur.is_some_and(|j| j != joueur)).map(|v| v.case).collect();
    let mut pression = 0;
    for &c in &miennes {
        if let Some(d) = villes_adverses.iter().map(|&b| plateau.distance(c, b)).min() {
            pression -= d as i32;
        }
    }
    v3.push(pression);
    v3.push(miennes.len() as i32);
    v3
}

/// Note d'un état : somme pondérée des critères de la version `version`.
pub fn noter(partie: &Partie, joueur: u8, version: u32, poids: &[i32]) -> i64 {
    mesurer(partie, joueur, version).iter().zip(poids).map(|(&c, &p)| c as i64 * p as i64).sum()
}
