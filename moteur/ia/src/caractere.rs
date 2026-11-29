//! Caractère par clan (IA-008) : la même IA, des préférences propres à chaque clan.
//!
//! Chaque clan multiplie quelques poids (en pour cent), retrouvés par le nom du critère :
//! cela marche pour toutes les versions de critères qui ont ces noms.
//! - Crocs-Rouges (attaque) : cherchent le combat et les villes adverses ; la nuit, ils
//!   craignent peu les monstres et vont les chasser (`nuit.md`, § 6).
//! - Murailliers (défense) : gardent leur armée et leurs villes ; la nuit, ils rentrent.
//! - Veilleurs d'Astres (savoir) : visent les points et le revenu.
//! - Vents-Errants (exploration) : explorent et rallient plus.

use crate::criteres::noms;

/// Multiplicateurs (critère, pour cent) d'un clan (indices de `regles::donnees::Clan`).
pub fn traits(clan: u8) -> &'static [(&'static str, i32)] {
    match clan {
        0 => &[("armée adverse vue", 130), ("pression", 120), ("danger de nuit", 50)],
        1 => &[("mon armée", 110), ("mes villes", 130), ("danger de nuit", 150)],
        2 => &[("mon score", 110), ("revenu", 120)],
        3 => &[("exploration", 150), ("approche", 130), ("prêtes à rallier", 150)],
        _ => &[],
    }
}

/// Poids d'une IA à utilité, teintés par le caractère du clan.
pub fn appliquer(version: u32, poids: &[i32], clan: u8) -> Vec<i32> {
    let Some(n) = noms(version) else { return poids.to_vec() };
    let mut p = poids.to_vec();
    for &(nom, pc) in traits(clan) {
        if let Some(i) = n.iter().position(|&x| x == nom) {
            if let Some(w) = p.get_mut(i) {
                *w = (*w as i64 * pc as i64 / 100) as i32;
            }
        }
    }
    p
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn chaque_trait_designe_un_critere_existant() {
        // Chaque trait existe dans au moins une version de critères (pression : v4 ; nuit : v5).
        for clan in 0..4 {
            for (nom, _) in traits(clan) {
                assert!([3, 4, 5].iter().any(|&v| noms(v).unwrap().contains(nom)), "critère inconnu : {nom}");
            }
        }
    }
}
