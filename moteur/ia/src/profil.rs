//! Profil d'une IA : une ligne de texte, lisible et versionnée.
//!
//! `nom version_regles type poids…`, par exemple `utilite-r2-v1 2 utilite/2 100 -50 5 3`.
//! Une ligne d'autres règles est gardée telle quelle (`Sorte::Perimee`), jamais jouée.
//! Lignes vides et lignes commençant par `#` ignorées.

use crate::criteres::{noms, VERSION_CRITERES};
use crate::joueur::{Joueur, JoueurHasard, JoueurSimple, JoueurUtilite};
use regles::VERSION_REGLES;

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum Sorte {
    Hasard,
    /// L'adversaire provisoire écrit avec les règles (`regles::ia_simple`).
    Simple,
    Utilite { version: u32, poids: Vec<i32> },
    /// L'adversaire de l'application à ce niveau (0, 1, 2), avec ou sans caractère de clan.
    Niveau { niveau: u8, caractere: bool },
    /// Profil fait pour d'autres règles : gardé tel quel dans la galerie, jamais joué.
    Perimee { ligne: String },
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Profil {
    pub nom: String,
    pub version_regles: u32,
    pub sorte: Sorte,
}

impl Profil {
    pub fn hasard(nom: &str) -> Profil {
        Profil { nom: nom.to_string(), version_regles: VERSION_REGLES, sorte: Sorte::Hasard }
    }

    /// IA à utilité sur les critères en cours (`VERSION_CRITERES`).
    pub fn utilite(nom: &str, poids: &[i32]) -> Profil {
        Profil { nom: nom.to_string(), version_regles: VERSION_REGLES, sorte: Sorte::Utilite { version: VERSION_CRITERES, poids: poids.to_vec() } }
    }

    /// Lit une ligne. Refuse un type inconnu ou des critères d'une autre version.
    pub fn depuis_ligne(ligne: &str) -> Result<Profil, String> {
        let mots: Vec<&str> = ligne.split_whitespace().collect();
        if mots.len() < 3 {
            return Err(format!("ligne incomplète : « {ligne} »"));
        }
        let nom = mots[0].to_string();
        let version_regles: u32 = mots[1].parse().map_err(|_| format!("{nom} : version des règles illisible"))?;
        if version_regles != VERSION_REGLES {
            return Ok(Profil { nom, version_regles, sorte: Sorte::Perimee { ligne: mots.join(" ") } });
        }
        let sorte = match mots[2] {
            "hasard" => Sorte::Hasard,
            "simple" => Sorte::Simple,
            t if t.starts_with("niveau/") => {
                let reste = &t[7..];
                let (n, caractere) = match reste.strip_suffix("/neutre") {
                    Some(n) => (n, false),
                    None => (reste, true),
                };
                Sorte::Niveau { niveau: n.parse().map_err(|_| format!("{nom} : niveau illisible"))?, caractere }
            }
            t if t.starts_with("utilite/") => {
                let v: u32 = t[8..].parse().map_err(|_| format!("{nom} : version des critères illisible"))?;
                let n = noms(v).ok_or(format!("{nom} : critères version {v} inconnue"))?.len();
                if mots.len() != 3 + n {
                    return Err(format!("{nom} : {n} poids attendus pour les critères {v}"));
                }
                let poids = mots[3..]
                    .iter()
                    .map(|m| m.parse().map_err(|_| format!("{nom} : poids illisible « {m} »")))
                    .collect::<Result<Vec<i32>, String>>()?;
                Sorte::Utilite { version: v, poids }
            }
            t => return Err(format!("{nom} : type inconnu « {t} »")),
        };
        Ok(Profil { nom, version_regles, sorte })
    }

    pub fn vers_ligne(&self) -> String {
        match &self.sorte {
            Sorte::Hasard => format!("{} {} hasard", self.nom, self.version_regles),
            Sorte::Simple => format!("{} {} simple", self.nom, self.version_regles),
            Sorte::Niveau { niveau, caractere } => {
                format!("{} {} niveau/{niveau}{}", self.nom, self.version_regles, if *caractere { "" } else { "/neutre" })
            }
            Sorte::Perimee { ligne } => ligne.clone(),
            Sorte::Utilite { version, poids } => {
                let p: Vec<String> = poids.iter().map(|x| x.to_string()).collect();
                format!("{} {} utilite/{} {}", self.nom, self.version_regles, version, p.join(" "))
            }
        }
    }

    /// Le profil est-il fait pour les règles en cours ?
    pub fn a_jour(&self) -> bool {
        self.version_regles == VERSION_REGLES
    }

    /// Fabrique le joueur ; `graine` ne sert qu'aux IA qui tirent au sort.
    pub fn fabriquer(&self, graine: u64) -> Box<dyn Joueur> {
        match &self.sorte {
            Sorte::Hasard | Sorte::Perimee { .. } => Box::new(JoueurHasard::new(graine)),
            Sorte::Simple => Box::new(JoueurSimple::new()),
            Sorte::Niveau { niveau, caractere } => Box::new(JoueurNiveau { niveau: *niveau, caractere: *caractere, graine, courant: None }),
            Sorte::Utilite { version, poids } => Box::new(JoueurUtilite::new(*version, poids.clone())),
        }
    }
}

/// Lit un fichier de profils (galerie ou candidates).
pub fn lire_liste(texte: &str) -> Result<Vec<Profil>, String> {
    texte
        .lines()
        .map(str::trim)
        .filter(|l| !l.is_empty() && !l.starts_with('#'))
        .map(Profil::depuis_ligne)
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn aller_retour_texte() {
        let p = Profil::utilite("essai", &[1, -2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13]);
        assert_eq!(Profil::depuis_ligne(&p.vers_ligne()).unwrap(), p);
        let h = Profil::hasard("h");
        assert_eq!(Profil::depuis_ligne(&h.vers_ligne()).unwrap(), h);
    }

    #[test]
    fn criteres_d_une_autre_version_refuses() {
        let r = VERSION_REGLES;
        assert!(Profil::depuis_ligne(&format!("x {r} utilite/999 1 2 3 4")).is_err());
        assert!(Profil::depuis_ligne(&format!("x {r} utilite/{VERSION_CRITERES} 1 2")).is_err());
        // Une ancienne version de critères reste lisible et jouable.
        assert!(Profil::depuis_ligne(&format!("x {r} utilite/3 1 2 3 4 5 6 7 8 9 10 11")).is_ok());
        assert!(Profil::depuis_ligne(&format!("x {r} inconnu")).is_err());
        // Une ligne d'autres règles est gardée, mais pas jouable.
        let vieille = Profil::depuis_ligne("v 0 utilite/1 1 2 3 4").unwrap();
        assert!(!vieille.a_jour());
        assert_eq!(vieille.vers_ligne(), "v 0 utilite/1 1 2 3 4");
    }

    #[test]
    fn fichiers_du_depot_lisibles() {
        let g = lire_liste(include_str!("../galerie.txt")).unwrap();
        assert!(!g.is_empty());
        lire_liste(include_str!("../candidats.txt")).unwrap();
    }
}

/// L'adversaire de l'application (niveau, caractère), comme joueur de tournoi. Il se refait à
/// chaque décision, pour prendre le clan du joueur courant.
pub struct JoueurNiveau {
    niveau: u8,
    caractere: bool,
    graine: u64,
    /// Le joueur du tour en cours (tour, joueur) : refait à chaque tour, comme dans l'application.
    courant: Option<(u16, u8, Box<dyn Joueur>)>,
}

impl Joueur for JoueurNiveau {
    fn choisir(&mut self, partie: &regles::partie::Partie) -> regles::partie::Action {
        use crate::adversaire::{fabriquer, ia_du_niveau, Niveau};
        let cle = (partie.tour(), partie.joueur_courant());
        if !matches!(&self.courant, Some((t, j, _)) if (*t, *j) == cle) {
            self.graine = crate::melanger(self.graine);
            let n = Niveau::depuis_u8(self.niveau);
            let ia = fabriquer(&ia_du_niveau(n), n, partie, self.caractere, self.graine);
            self.courant = Some((cle.0, cle.1, ia));
        }
        self.courant.as_mut().expect("joueur du tour").2.choisir(partie)
    }
}
