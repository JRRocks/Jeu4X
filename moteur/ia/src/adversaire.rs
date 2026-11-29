//! L'adversaire tenu par l'ordinateur, tel que l'application l'appelle (D-34).
//!
//! Une seule fonction à brancher : [`jouer_tour`]. Elle reçoit l'état de la partie au
//! début (ou au milieu) du tour de l'IA et rend la suite des actions de son tour, la fin du
//! tour comprise. Elle ne modifie pas l'état reçu : l'application applique ensuite les
//! actions une à une, ce qui lui permet de les montrer.
//!
//! Garanties :
//! - chaque action rendue est permise au moment où elle sera appliquée, dans l'ordre ;
//! - la dernière est `Action::FinDuTour` (sauf si la partie se termine avant) ;
//! - même état, même niveau : mêmes actions (aucune horloge, aucun hasard extérieur) ;
//! - le nombre d'actions d'un tour est borné ([`ACTIONS_PAR_TOUR_MAX`]).

use crate::caractere;
use crate::joueur::{Joueur, JoueurDistrait, JoueurPlanifie, JoueurUtilite};
use crate::profil::{lire_liste, Profil, Sorte};
use regles::partie::{Action, Partie};

/// Garde-fou : au-delà, l'IA finit son tour.
pub const ACTIONS_PAR_TOUR_MAX: usize = 200;

/// Niveau facile : une décision sur `DISTRACTION_FACILE` est prise au hasard.
pub const DISTRACTION_FACILE: u32 = 3;
/// Niveau difficile : nombre de débuts de tour joués en pensée à chaque décision.
pub const LARGEUR_DIFFICILE: usize = 6;
/// Niveau difficile : états notés au plus par tour (borne le temps de réflexion).
pub const BUDGET_DIFFICILE: u64 = 2_500;

/// Niveau de l'adversaire. Aucun niveau ne triche : tous ne lisent que la vue du joueur.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Niveau {
    /// L'IA en service, distraite une décision sur trois.
    Facile,
    /// L'IA admise juste avant l'IA en service (voir [`ia_du_niveau`]), avec son caractère.
    Normal,
    /// L'IA en service, qui prépare son tour en entier (IA-005).
    Difficile,
}

impl Niveau {
    /// Niveau depuis un entier (0 facile, 1 normal, 2 et plus difficile), pour le pont JNI.
    pub fn depuis_u8(n: u8) -> Niveau {
        match n {
            0 => Niveau::Facile,
            1 => Niveau::Normal,
            _ => Niveau::Difficile,
        }
    }
}

/// L'IA en service : la dernière de la galerie faite pour les règles en cours.
/// La galerie est incluse dans la bibliothèque à la compilation.
/// L'IA qu'utilise un niveau. Facile et difficile partent de l'IA en service ; le normal part
/// de l'IA admise juste avant elle (la galerie garantit qu'elle est nettement plus faible),
/// pour que les trois niveaux restent bien espacés. S'il n'y en a pas encore pour ces
/// règles, le normal prend l'IA en service.
pub fn ia_du_niveau(niveau: Niveau) -> Profil {
    if niveau != Niveau::Normal {
        return ia_en_service();
    }
    let galerie = lire_liste(include_str!("../galerie.txt")).unwrap_or_default();
    let a_jour: Vec<&Profil> = galerie.iter().filter(|p| p.a_jour() && matches!(p.sorte, Sorte::Utilite { .. })).collect();
    match a_jour.len() {
        0 | 1 => ia_en_service(),
        n => a_jour[n - 2].clone(),
    }
}

pub fn ia_en_service() -> Profil {
    let galerie = lire_liste(include_str!("../galerie.txt")).unwrap_or_default();
    if let Some(p) = galerie.iter().rev().find(|p| p.a_jour() && matches!(p.sorte, Sorte::Utilite { .. })) {
        return p.clone();
    }
    // Secours quand les règles viennent de changer et qu'aucune IA n'est encore requalifiée :
    // la dernière IA à utilité, faite pour d'autres règles, vaut mieux que le hasard.
    galerie
        .iter()
        .rev()
        .filter_map(|p| match &p.sorte {
            Sorte::Perimee { ligne } => {
                let mut mots: Vec<&str> = ligne.split_whitespace().collect();
                let regles = regles::VERSION_REGLES.to_string();
                if mots.len() > 2 && mots[2].starts_with("utilite/") {
                    mots[1] = &regles;
                    Profil::depuis_ligne(&mots.join(" ")).ok()
                } else {
                    None
                }
            }
            _ => None,
        })
        .next()
        .unwrap_or_else(|| Profil::hasard("hasard-secours"))
}

/// Le joueur IA d'un niveau, pour le joueur courant de `partie` : poids de `base` teintés du
/// caractère de son clan (si `avec_caractere`), puis la façon de décider du niveau.
pub fn fabriquer(base: &Profil, niveau: Niveau, partie: &Partie, avec_caractere: bool, graine: u64) -> Box<dyn Joueur> {
    let Sorte::Utilite { version, poids } = &base.sorte else { return base.fabriquer(graine) };
    let j = partie.joueur_courant() as usize;
    let clan = partie.reglages().clans[j];
    let poids = if avec_caractere { caractere::appliquer(*version, poids, clan) } else { poids.clone() };
    let utilite = JoueurUtilite::new(*version, poids);
    match niveau {
        Niveau::Facile => Box::new(JoueurDistrait::new(utilite, DISTRACTION_FACILE, graine)),
        Niveau::Normal => Box::new(utilite),
        Niveau::Difficile => Box::new(JoueurPlanifie::new(utilite, LARGEUR_DIFFICILE, BUDGET_DIFFICILE)),
    }
}

/// Les actions du tour du joueur courant, fin du tour comprise.
pub fn jouer_tour(partie: &Partie, niveau: Niveau) -> Vec<Action> {
    // Graine du joueur tirée de l'état : reproductible, et différente à chaque tour.
    let graine = partie.empreinte();
    let mut ia = fabriquer(&ia_du_niveau(niveau), niveau, partie, true, graine);
    let mut copie = partie.clone();
    let joueur = copie.joueur_courant();
    let mut actions = Vec::new();
    while !copie.est_finie() && copie.joueur_courant() == joueur {
        let mut a = ia.choisir(&copie);
        if actions.len() + 1 >= ACTIONS_PAR_TOUR_MAX {
            a = Action::FinDuTour;
        }
        if copie.appliquer(a).is_err() {
            // Ne devrait jamais arriver ; on finit le tour plutôt que de bloquer la partie.
            a = Action::FinDuTour;
            if copie.appliquer(a).is_err() {
                break;
            }
        }
        actions.push(a);
        if a == Action::FinDuTour {
            break;
        }
    }
    actions
}

/// Même chose en numéros d'actions (forme la plus simple à passer par le pont JNI).
pub fn jouer_tour_numeros(partie: &Partie, niveau: Niveau) -> Vec<u32> {
    let taille = partie.reglages().taille;
    jouer_tour(partie, niveau).into_iter().map(|a| a.numero(taille)).collect()
}

#[cfg(test)]
mod tests {
    use super::*;
    use regles::partie::Reglages;

    /// Joue des parties entières IA contre IA par `jouer_tour`, sans erreur.
    fn partie_complete(graine: u64, niveaux: [Niveau; 2]) -> Partie {
        let mut p = Partie::nouvelle(Reglages::default(), graine);
        let mut tours = 0;
        while !p.est_finie() {
            let qui = p.joueur_courant();
            let actions = jouer_tour(&p, niveaux[qui as usize]);
            assert!(!actions.is_empty());
            for a in actions {
                p.appliquer(a).expect("action rendue par l'IA refusée");
            }
            assert!(p.est_finie() || p.joueur_courant() != qui, "le tour n'a pas été rendu");
            tours += 1;
            assert!(tours < 10_000);
        }
        p
    }

    #[test]
    fn des_parties_ia_contre_ia_vont_au_bout() {
        for g in 0..20 {
            partie_complete(g, [Niveau::Normal, Niveau::Normal]);
            partie_complete(g, [Niveau::Facile, Niveau::Normal]);
            partie_complete(g, [Niveau::Normal, Niveau::Facile]);
        }
        for g in 0..3 {
            partie_complete(g, [Niveau::Difficile, Niveau::Normal]);
        }
    }

    #[test]
    fn les_trois_niveaux_se_lisent_depuis_un_entier() {
        assert_eq!(Niveau::depuis_u8(0), Niveau::Facile);
        assert_eq!(Niveau::depuis_u8(1), Niveau::Normal);
        assert_eq!(Niveau::depuis_u8(2), Niveau::Difficile);
    }

    #[test]
    fn meme_etat_memes_actions_et_l_etat_recu_reste_intact() {
        let p = Partie::nouvelle(Reglages::default(), 5);
        let avant = p.empreinte();
        assert_eq!(jouer_tour(&p, Niveau::Normal), jouer_tour(&p, Niveau::Normal));
        assert_eq!(jouer_tour(&p, Niveau::Facile), jouer_tour(&p, Niveau::Facile));
        assert_eq!(p.empreinte(), avant);
    }

    #[test]
    fn le_niveau_normal_bat_le_niveau_facile() {
        // Points en demi-points : victoire 2, égalité 1 (beaucoup d'égalités avec le score
        // provisoire des règles 2, voir tournoi.rs).
        let mut points = 0;
        for g in 0..40 {
            // Le niveau normal joue tantôt en premier, tantôt en second.
            let (niveaux, place) = if g % 2 == 0 {
                ([Niveau::Normal, Niveau::Facile], 0)
            } else {
                ([Niveau::Facile, Niveau::Normal], 1)
            };
            let fin = partie_complete(g, niveaux);
            points += match fin.gagnant() {
                Some(j) if j == place => 2,
                None => 1,
                Some(_) => 0,
            };
        }
        assert!(points >= 2 * 40 * 7 / 10, "{points} demi-points sur 80");
    }

    #[test]
    fn l_ia_en_service_vient_de_la_galerie() {
        assert_ne!(ia_en_service().nom, "hasard-secours");
    }
}
