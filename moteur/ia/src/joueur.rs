//! Joueurs IA.

use crate::criteres::noter;
use regles::hasard::Hasard;
use regles::partie::{Action, Partie};

/// Un joueur IA : reçoit l'état, rend une action permise.
pub trait Joueur: Send {
    fn choisir(&mut self, partie: &Partie) -> Action;
}

/// Joueur au hasard (référence la plus basse). Même politique que `regles::aleatoire` :
/// la fin du tour est tirée une fois sur quatre, pour que les unités bougent.
pub struct JoueurHasard {
    hasard: Hasard,
}

impl JoueurHasard {
    pub fn new(graine: u64) -> Self {
        JoueurHasard { hasard: Hasard::new(graine) }
    }
}

impl Joueur for JoueurHasard {
    fn choisir(&mut self, partie: &Partie) -> Action {
        let permises = partie.actions_permises();
        if permises.len() > 1 && self.hasard.sous(4) != 0 {
            permises[1 + self.hasard.sous(permises.len() as u32 - 1) as usize]
        } else {
            permises[0]
        }
    }
}

/// IA à utilité (IA-002) : essaie chaque action permise sur une copie de l'état, note
/// l'état obtenu avec ses poids, joue la meilleure ; finit son tour quand plus rien
/// n'améliore la note. Égalités : la première dans l'ordre fixe des actions permises,
/// donc entièrement reproductible.
pub struct JoueurUtilite {
    version: u32,
    poids: Vec<i32>,
    /// Nombre d'états notés depuis la création (mesure du calcul, pour les budgets).
    pub evaluations: u64,
}

impl JoueurUtilite {
    pub fn new(version: u32, poids: Vec<i32>) -> Self {
        JoueurUtilite { version, poids, evaluations: 0 }
    }
}

impl Joueur for JoueurUtilite {
    fn choisir(&mut self, partie: &Partie) -> Action {
        let moi = partie.joueur_courant();
        let mut meilleure = Action::FinDuTour;
        self.evaluations += 1;
        let mut note_max = noter(partie, moi, self.version, &self.poids);
        for a in partie.actions_permises() {
            if a == Action::FinDuTour {
                continue;
            }
            let mut essai = partie.clone();
            if essai.appliquer(a).is_err() {
                continue;
            }
            self.evaluations += 1;
            let note = noter(&essai, moi, self.version, &self.poids);
            if note > note_max {
                note_max = note;
                meilleure = a;
            }
        }
        meilleure
    }
}

/// L'adversaire provisoire des règles (`regles::ia_simple`, S1), comme référence à battre.
/// Il calcule tout son tour d'un coup ; on le rend action par action.
pub struct JoueurSimple {
    file: std::collections::VecDeque<Action>,
}

impl JoueurSimple {
    pub fn new() -> Self {
        JoueurSimple { file: Default::default() }
    }
}

impl Default for JoueurSimple {
    fn default() -> Self {
        Self::new()
    }
}

impl Joueur for JoueurSimple {
    fn choisir(&mut self, partie: &Partie) -> Action {
        if self.file.is_empty() {
            self.file = regles::ia_simple::jouer_tour(partie).into();
        }
        self.file.pop_front().unwrap_or(Action::FinDuTour)
    }
}

/// Niveau facile : l'IA à utilité, distraite une fois sur `distraction` (elle joue alors une
/// action permise au hasard, mais jamais la fin du tour). Même information que le joueur.
pub struct JoueurDistrait {
    base: JoueurUtilite,
    hasard: Hasard,
    distraction: u32,
}

impl JoueurDistrait {
    pub fn new(base: JoueurUtilite, distraction: u32, graine: u64) -> Self {
        JoueurDistrait { base, hasard: Hasard::new(graine), distraction: distraction.max(1) }
    }
}

impl Joueur for JoueurDistrait {
    fn choisir(&mut self, partie: &Partie) -> Action {
        let permises = partie.actions_permises();
        if permises.len() > 1 && self.hasard.sous(self.distraction) == 0 {
            return permises[1 + self.hasard.sous(permises.len() as u32 - 1) as usize];
        }
        self.base.choisir(partie)
    }
}

/// Tour préparé en entier (IA-005), niveau difficile. Pour chacune des `largeur` meilleures
/// actions selon la note immédiate, l'IA joue en pensée la suite de son tour (avec son IA à
/// utilité) et note l'état à la fin du tour ; elle garde la première action de la meilleure
/// suite. Elle ne lit que la vue de son joueur, comme les autres niveaux.
pub struct JoueurPlanifie {
    base: JoueurUtilite,
    largeur: usize,
    /// Nombre d'états notés au plus pendant la vie du joueur (un tour, dans l'application) :
    /// au-delà, il joue comme l'IA de base. Le temps de réflexion reste ainsi borné, sans
    /// horloge, donc reproductible.
    budget: u64,
}

/// Actions au plus dans un tour joué en pensée.
const SUITE_MAX: usize = 80;

impl JoueurPlanifie {
    pub fn new(base: JoueurUtilite, largeur: usize, budget: u64) -> Self {
        JoueurPlanifie { base, largeur: largeur.max(1), budget }
    }

    fn epuise(&self) -> bool {
        self.base.evaluations >= self.budget
    }

    /// Note de l'état à la fin du tour de `moi`, en finissant le tour avec l'IA de base.
    fn fin_de_tour(&mut self, mut p: Partie, moi: u8) -> i64 {
        for _ in 0..SUITE_MAX {
            if p.est_finie() || p.joueur_courant() != moi || self.epuise() {
                break;
            }
            let a = self.base.choisir(&p);
            if a == Action::FinDuTour || p.appliquer(a).is_err() {
                break;
            }
        }
        noter(&p, moi, self.base.version, &self.base.poids)
    }
}

impl Joueur for JoueurPlanifie {
    fn choisir(&mut self, partie: &Partie) -> Action {
        if self.epuise() {
            return self.base.choisir(partie);
        }
        let moi = partie.joueur_courant();
        let mut candidates: Vec<(i64, Action, Partie)> = Vec::new();
        for a in partie.actions_permises() {
            if a == Action::FinDuTour {
                continue;
            }
            let mut essai = partie.clone();
            if essai.appliquer(a).is_err() {
                continue;
            }
            self.base.evaluations += 1;
            let note = noter(&essai, moi, self.base.version, &self.base.poids);
            candidates.push((note, a, essai));
        }
        // Les meilleures d'abord ; à note égale, l'ordre fixe des actions permises.
        candidates.sort_by(|x, y| y.0.cmp(&x.0));
        candidates.truncate(self.largeur);
        // Finir le tour maintenant vaut la note de l'état actuel ; une action n'est jouée que
        // si la suite du tour qu'elle ouvre finit mieux que cela.
        let mut meilleure = Action::FinDuTour;
        let mut note_max = noter(partie, moi, self.base.version, &self.base.poids);
        for (_, a, essai) in candidates {
            let note = self.fin_de_tour(essai, moi);
            if note > note_max {
                note_max = note;
                meilleure = a;
            }
        }
        meilleure
    }
}
