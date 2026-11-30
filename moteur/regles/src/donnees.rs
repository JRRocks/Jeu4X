//! Tables de données des règles V1 (`regles-v1.md`, § 12), réglées pour la durée des
//! parties par S2 (`reglage-duree.md`, 2026-11-27). Valeurs à régler par parties simulées. Identifiants en anglais dans le document, noms français ici (D-06 :
//! le code suit la convention du projet ; les noms affichés vivent dans l'application).

use crate::plateau::Terrain;

/// Classe d'unité pour le triangle (§ 6.3).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum Classe {
    Aucune,
    Lance,
    Arc,
    Cheval,
    Siege,
}

impl Classe {
    /// +2 si `self` a l'avantage sur `autre` : lance > cheval > arc > lance.
    pub fn bonus_contre(self, autre: Classe) -> i32 {
        match (self, autre) {
            (Classe::Lance, Classe::Cheval) | (Classe::Cheval, Classe::Arc) | (Classe::Arc, Classe::Lance) => 2,
            _ => 0,
        }
    }
}

#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash, PartialOrd, Ord)]
#[repr(u8)]
pub enum TypeUnite {
    Eclaireur = 0,
    Lancier = 1,
    Archer = 2,
    Cavalier = 3,
    Catapulte = 4,
    CoureurDeCrete = 5,
    PortePavois = 6,
    Astronome = 7,
    GuetteurPlaneur = 8,
}

pub const NB_TYPES_UNITE: usize = 9;

pub struct FicheUnite {
    pub cout: i32,
    pub pv: i32,
    pub attaque: i32,
    pub defense: i32,
    pub mouvement: u8,
    pub portee: u8,
    pub portee_min: u8,
    pub vision: u8,
    pub classe: Classe,
}

const fn fiche(cout: i32, pv: i32, attaque: i32, defense: i32, mouvement: u8, portee: u8, portee_min: u8, vision: u8, classe: Classe) -> FicheUnite {
    FicheUnite { cout, pv, attaque, defense, mouvement, portee, portee_min, vision, classe }
}

/// § 12.3, dans l'ordre de [`TypeUnite`].
const FICHES: [FicheUnite; NB_TYPES_UNITE] = [
    fiche(3, 6, 1, 1, 3, 1, 1, 3, Classe::Aucune),
    fiche(4, 10, 3, 3, 1, 1, 1, 2, Classe::Lance),
    fiche(5, 8, 3, 1, 1, 2, 1, 2, Classe::Arc),
    fiche(6, 10, 4, 2, 2, 1, 1, 2, Classe::Cheval),
    fiche(8, 6, 5, 0, 1, 3, 2, 1, Classe::Siege),
    fiche(4, 8, 3, 1, 2, 1, 1, 2, Classe::Aucune),
    fiche(4, 12, 1, 4, 1, 1, 1, 2, Classe::Aucune), // Porte-pavois : 4 (équilibre V1 de S2)
    fiche(4, 6, 0, 1, 2, 0, 0, 3, Classe::Aucune),
    fiche(4, 6, 2, 1, 3, 1, 1, 3, Classe::Aucune), // Guetteur-planeur : 4 (équilibre V1 de S2)
];

impl TypeUnite {
    pub const TOUS: [TypeUnite; NB_TYPES_UNITE] = [
        TypeUnite::Eclaireur,
        TypeUnite::Lancier,
        TypeUnite::Archer,
        TypeUnite::Cavalier,
        TypeUnite::Catapulte,
        TypeUnite::CoureurDeCrete,
        TypeUnite::PortePavois,
        TypeUnite::Astronome,
        TypeUnite::GuetteurPlaneur,
    ];
    pub fn depuis_u8(v: u8) -> Option<TypeUnite> {
        TypeUnite::TOUS.get(v as usize).copied()
    }
    pub fn fiche(self) -> &'static FicheUnite {
        &FICHES[self as usize]
    }
    pub fn mouvement(self) -> u8 {
        self.fiche().mouvement
    }
    pub fn vision(self) -> u8 {
        self.fiche().vision
    }
    /// Ne peut pas attaquer et ne riposte jamais (`no_attack`).
    pub fn sans_attaque(self) -> bool {
        self == TypeUnite::Astronome
    }
    /// Garde ses voisins : +1 en défense à chaque unité amie voisine (`guard`).
    pub fn garde(self) -> bool {
        self == TypeUnite::PortePavois
    }
    /// Peut encore se déplacer après avoir attaqué (`move_after_attack`).
    pub fn frappe_repli(self) -> bool {
        self == TypeUnite::CoureurDeCrete
    }
    /// Regarde à la lunette, jusqu'à cette distance (`spyglass`).
    pub fn lunette(self) -> Option<u8> {
        (self == TypeUnite::Astronome).then_some(PORTEE_LUNETTE)
    }
    /// Entre en montagne, pour ce coût (`mountain`).
    pub fn cout_montagne(self) -> Option<u8> {
        (self == TypeUnite::GuetteurPlaneur).then_some(COUT_MONTAGNE_PLANEUR)
    }

    /// Ce qui s'écarte de l'unité classique (D-48, D-51), dans l'ordre de `specialites.json` de S2.
    /// Les valeurs viennent des tables ci-dessus et des règles, jamais d'un texte à part.
    pub fn ecarts(self) -> Vec<(Ecart, i32)> {
        let f = self.fiche();
        let c = &UNITE_CLASSIQUE;
        let mut e = Vec::new();
        if self.sans_attaque() {
            e.push((Ecart::SansAttaque, 0));
        }
        if f.mouvement != c.mouvement {
            e.push((Ecart::Deplacement, f.mouvement as i32));
        }
        if !self.sans_attaque() && f.portee != c.portee {
            e.push((Ecart::Portee, f.portee as i32));
        }
        if !self.sans_attaque() && f.portee_min != c.portee_min {
            e.push((Ecart::PorteeMin, f.portee_min as i32));
        }
        if f.vision != c.vision {
            e.push((Ecart::Vision, f.vision as i32));
        }
        for (cible, ecart) in [(Classe::Cheval, Ecart::ContreCavalier), (Classe::Arc, Ecart::ContreArcher), (Classe::Lance, Ecart::ContreLancier)] {
            let b = f.classe.bonus_contre(cible);
            if b != 0 {
                e.push((ecart, b));
            }
        }
        if f.classe == Classe::Siege {
            e.push((Ecart::Siege, BONUS_SIEGE));
        }
        if self.frappe_repli() {
            e.push((Ecart::FrappeRepli, 0));
        }
        if self.garde() {
            e.push((Ecart::Garde, BONUS_GARDE));
        }
        if let Some(d) = self.lunette() {
            e.push((Ecart::Lunette, d as i32));
        }
        if let Some(k) = self.cout_montagne() {
            e.push((Ecart::Montagne, k as i32));
        }
        e
    }
}

/// L'unité classique de `specialites.json` (S2) : la référence des écarts.
pub struct Classique {
    pub mouvement: u8,
    pub portee: u8,
    pub portee_min: u8,
    pub vision: u8,
}

pub const UNITE_CLASSIQUE: Classique = Classique { mouvement: 1, portee: 1, portee_min: 1, vision: 2 };

/// Attaque en plus d'une unité de siège contre une ville (§ 6.3).
pub const BONUS_SIEGE: i32 = 4;
/// Défense en plus près d'un Porte-pavois ami (sans cumul).
pub const BONUS_GARDE: i32 = 1;
/// Distance de la lunette de l'Astronome (§ 7).
pub const PORTEE_LUNETTE: u8 = 4;
/// Coût d'une montagne pour le Guetteur-planeur.
pub const COUT_MONTAGNE_PLANEUR: u8 = 2;

/// Un écart de spécialité, dans l'ordre de l'icône (`icone_<nom>` des thèmes). Le numéro passe
/// par le pont JNI : ne pas le changer.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
#[repr(u8)]
pub enum Ecart {
    Deplacement = 0,
    Vision = 1,
    Portee = 2,
    PorteeMin = 3,
    ContreCavalier = 4,
    ContreArcher = 5,
    ContreLancier = 6,
    Siege = 7,
    FrappeRepli = 8,
    Garde = 9,
    SansAttaque = 10,
    Lunette = 11,
    Montagne = 12,
}

/// Défense donnée par le terrain à qui s'y trouve (§ 1.3).
pub fn defense_terrain(t: Terrain) -> i32 {
    match t {
        Terrain::Plaine | Terrain::Eau => 0,
        Terrain::Foret => 1,
        Terrain::Colline | Terrain::Montagne => 2,
    }
}

#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
#[repr(u8)]
pub enum Clan {
    CrocsRouges = 0,
    Murailliers = 1,
    VeilleursAstres = 2,
    VentsErrants = 3,
}

impl Clan {
    pub const TOUS: [Clan; 4] = [Clan::CrocsRouges, Clan::Murailliers, Clan::VeilleursAstres, Clan::VentsErrants];
    pub fn depuis_u8(v: u8) -> Clan {
        Clan::TOUS[v as usize % 4]
    }
    pub fn unite_propre(self) -> TypeUnite {
        match self {
            Clan::CrocsRouges => TypeUnite::CoureurDeCrete,
            Clan::Murailliers => TypeUnite::PortePavois,
            Clan::VeilleursAstres => TypeUnite::Astronome,
            Clan::VentsErrants => TypeUnite::GuetteurPlaneur,
        }
    }
    /// Unité d'éclaireur au départ (§ 7).
    pub fn eclaireur(self) -> TypeUnite {
        match self {
            Clan::CrocsRouges => TypeUnite::CoureurDeCrete,
            Clan::VentsErrants => TypeUnite::GuetteurPlaneur,
            _ => TypeUnite::Eclaireur,
        }
    }
}

/// Les 15 avancées de l'arbre, dans l'ordre de référence (§ 12.6).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash, PartialOrd, Ord)]
#[repr(u8)]
pub enum Avancee {
    Arcs = 0,
    Dressage = 1,
    Remparts = 2,
    Forge = 3,
    Arene = 4,
    Champs = 5,
    Carrieres = 6,
    Marches = 7,
    Greniers = 8,
    Verger = 9,
    Sentiers = 10,
    Mecanique = 11,
    Cartographes = 12,
    Ecoles = 13,
    TourBrumes = 14,
}

pub const NB_AVANCEES: usize = 15;

impl Avancee {
    pub fn depuis_u8(v: u8) -> Option<Avancee> {
        if (v as usize) < NB_AVANCEES {
            // SAFETY de forme : les valeurs 0..15 sont toutes des variantes (repr(u8) contigu).
            Some(AVANCEES[v as usize])
        } else {
            None
        }
    }
    pub fn bit(self) -> u16 {
        1 << self as u16
    }
    /// Branche (0 fer, 1 terre, 2 souffle) et rang (1 à 4).
    pub fn branche_rang(self) -> (u8, u8) {
        let i = self as u8;
        let b = i / 5;
        let r = match i % 5 {
            0 => 1,
            1 => 2,
            2 | 3 => 3,
            _ => 4,
        };
        (b, r)
    }
    pub fn prix_de_base(self) -> i32 {
        [5, 8, 11, 14][self.branche_rang().1 as usize - 1]
    }
    /// Avancées dont il faut au moins une (vide au rang 1).
    pub fn prerequis(self) -> &'static [Avancee] {
        use Avancee::*;
        match self {
            Arcs | Champs | Sentiers => &[],
            Dressage => &[Arcs],
            Remparts | Forge => &[Dressage],
            Arene => &[Remparts, Forge],
            Carrieres => &[Champs],
            Marches | Greniers => &[Carrieres],
            Verger => &[Marches, Greniers],
            Mecanique => &[Sentiers],
            Cartographes | Ecoles => &[Mecanique],
            TourBrumes => &[Cartographes, Ecoles],
        }
    }
    /// Choix exclusif du rang 3 (§ 8.1).
    pub fn exclue_par(self) -> Option<Avancee> {
        use Avancee::*;
        match self {
            Remparts => Some(Forge),
            Forge => Some(Remparts),
            Marches => Some(Greniers),
            Greniers => Some(Marches),
            Cartographes => Some(Ecoles),
            Ecoles => Some(Cartographes),
            _ => None,
        }
    }
}

pub const AVANCEES: [Avancee; NB_AVANCEES] = {
    use Avancee::*;
    [Arcs, Dressage, Remparts, Forge, Arene, Champs, Carrieres, Marches, Greniers, Verger, Sentiers, Mecanique, Cartographes, Ecoles, TourBrumes]
};

/// Exploitations (§ 5.3).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
#[repr(u8)]
pub enum Exploitation {
    Cueillette = 0,
    Champ = 1,
    Carriere = 2,
}

impl Exploitation {
    pub fn pour_terrain(t: Terrain) -> Option<Exploitation> {
        match t {
            Terrain::Foret => Some(Exploitation::Cueillette),
            Terrain::Plaine => Some(Exploitation::Champ),
            Terrain::Colline => Some(Exploitation::Carriere),
            _ => None,
        }
    }
    pub fn cout(self) -> i32 {
        [2, 3, 5][self as usize]
    }
    pub fn revenu(self) -> i32 {
        [1, 1, 2][self as usize]
    }
    pub fn requiert(self) -> Option<Avancee> {
        match self {
            Exploitation::Cueillette => None,
            Exploitation::Champ => Some(Avancee::Champs),
            Exploitation::Carriere => Some(Avancee::Carrieres),
        }
    }
}

/// Bâtiments et merveilles (§ 5.4).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
#[repr(u8)]
pub enum Batiment {
    Remparts = 0,
    Marche = 1,
    Arene = 2,
    Verger = 3,
    TourBrumes = 4,
}

pub const NB_BATIMENTS: usize = 5;

impl Batiment {
    pub const TOUS: [Batiment; NB_BATIMENTS] = [Batiment::Remparts, Batiment::Marche, Batiment::Arene, Batiment::Verger, Batiment::TourBrumes];
    pub fn bit(self) -> u8 {
        1 << self as u8
    }
    pub fn est_merveille(self) -> bool {
        (self as u8) >= 2
    }
    /// Indice de merveille 0..3 (arène, verger, tour).
    pub fn merveille(self) -> Option<usize> {
        self.est_merveille().then(|| self as usize - 2)
    }
    pub fn requiert(self) -> Avancee {
        match self {
            Batiment::Remparts => Avancee::Remparts,
            Batiment::Marche => Avancee::Marches,
            Batiment::Arene => Avancee::Arene,
            Batiment::Verger => Avancee::Verger,
            Batiment::TourBrumes => Avancee::TourBrumes,
        }
    }
}

/// Niveaux de ville (§ 12.4), indice = niveau - 1.
pub const COUT_NIVEAU: [i32; 5] = [0, 8, 14, 20, 26];
pub const REVENU_NIVEAU: [i32; 5] = [2, 2, 3, 3, 4];
pub const ENTRETIEN_NIVEAU: [i32; 5] = [2, 3, 4, 5, 6];
pub const POINTS_NIVEAU: [i32; 5] = [1, 2, 3, 4, 5];
pub const BONUS_REVENU_CAPITALE: i32 = 2;
pub const BONUS_ENTRETIEN_CAPITALE: i32 = 1;
pub const POINTS_MERVEILLE: i32 = 6;
/// Vivres de départ, et en plus par rang dans l'ordre de jeu (§ 12.1).
pub const VIVRES_DEPART: i32 = 5;
pub const VIVRES_PAR_RANG: i32 = 2;
/// Défense en plus pour une unité dans sa propre capitale, qui s'ajoute à celle de ville.
pub const BONUS_DEFENSE_CAPITALE: i32 = 2;

/// Trésors des ruines (§ 3.3), avec leur poids sur 100.
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
#[repr(u8)]
pub enum Tresor {
    Reserve = 0,
    Savoir = 1,
    Recrue = 2,
    Carte = 3,
}

impl Tresor {
    pub fn tirer(v: u32) -> Tresor {
        match v % 100 {
            0..=39 => Tresor::Reserve,
            40..=59 => Tresor::Savoir,
            60..=79 => Tresor::Recrue,
            _ => Tresor::Carte,
        }
    }
}

/// Réglages qui dépendent du nombre de joueurs (§ 12.1) : villages, ruines, seuil.
pub fn villages_ruines_seuil(nb_joueurs: u8) -> (usize, usize, i32) {
    match nb_joueurs {
        2 => (8, 4, 64), // équilibre avec la nuit (S2, 38ba020) : 64, 63, 65
        3 => (10, 5, 63),
        _ => (14, 7, 65),
    }
}

// ---------- La nuit et les monstres (`docs/game-design/nuit.md`, D-32, tables du § 8) ----------

/// Premier tour de nuit (`night_first_turn`).
pub const NUIT_PREMIER_TOUR: u16 = 7;
/// Tours de jour puis de nuit de chaque cycle (`night_day_turns`, `night_night_turns`).
pub const NUIT_TOURS_JOUR: u16 = 6;
pub const NUIT_TOURS_NUIT: u16 = 2;
/// Malus de vision des unités la nuit, vision minimale 1 (`night_unit_vision_malus`).
pub const NUIT_MALUS_VISION: u8 = 1;
/// Distances minimales d'un antre à une capitale et à un village (`lair_min_distance_*`).
pub const ANTRE_DISTANCE_CAPITALE: u8 = 4;
pub const ANTRE_DISTANCE_VILLAGE: u8 = 2;
/// Monstres en vie au plus par antre (`lair_max_monsters`).
pub const ANTRE_MONSTRES_MAX: usize = 2;
/// Laisse des monstres : cibles et déplacements à 5 au plus de l'antre (`monster_leash`).
pub const MONSTRE_LAISSE: u8 = 5;
/// Vivres pour qui abat un monstre, en plus du point acquis (`monster_food`).
pub const MONSTRE_VIVRES: i32 = 2;
/// Gain pour qui comble un antre (`lair_fill_food`, `lair_fill_points`).
pub const ANTRE_VIVRES: i32 = 8;
pub const ANTRE_POINTS: i32 = 2;

/// Nombre d'antres (`lair_count`) : 2, 3 ou 4 selon le nombre de joueurs.
pub fn nb_antres(nb_joueurs: u8) -> usize {
    nb_joueurs as usize
}

/// Le tour `tour` est-il un tour de nuit ? Nuits aux tours 7-8, 15-16, 23-24…
pub fn est_nuit(tour: u16) -> bool {
    tour >= NUIT_PREMIER_TOUR && (tour - NUIT_PREMIER_TOUR) % (NUIT_TOURS_JOUR + NUIT_TOURS_NUIT) < NUIT_TOURS_NUIT
}

/// Numéro de la nuit du tour (1 pour la première), 0 avant la première nuit.
pub fn numero_nuit(tour: u16) -> u16 {
    if tour < NUIT_PREMIER_TOUR {
        0
    } else {
        (tour - NUIT_PREMIER_TOUR) / (NUIT_TOURS_JOUR + NUIT_TOURS_NUIT) + 1
    }
}

/// Tours avant le prochain changement de phase : 1 au tour 6 (« Le soir tombe ») et au
/// tour 8 (l'aube vient au tour 9).
pub fn tours_avant_changement(tour: u16) -> u16 {
    if tour < NUIT_PREMIER_TOUR {
        return NUIT_PREMIER_TOUR - tour;
    }
    let r = (tour - NUIT_PREMIER_TOUR) % (NUIT_TOURS_JOUR + NUIT_TOURS_NUIT);
    if r < NUIT_TOURS_NUIT {
        NUIT_TOURS_NUIT - r
    } else {
        NUIT_TOURS_JOUR + NUIT_TOURS_NUIT - r
    }
}

/// Les trois monstres de nuit (§ 4.4). Le numéro est l'`id` du document.
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash, PartialOrd, Ord)]
#[repr(u8)]
pub enum TypeMonstre {
    /// `mist_prowler`
    RodeurDeBrume = 0,
    /// `tide_howler`
    HurleMaree = 1,
    /// `glow_eater`
    MangeLueur = 2,
}

pub const NB_TYPES_MONSTRE: usize = 3;

/// Fiche d'un monstre (§ 4.4). Les monstres n'ont pas de place dans le triangle.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct FicheMonstre {
    pub pv: i32,
    pub attaque: i32,
    pub defense: i32,
    pub mouvement: u8,
    pub portee: u8,
    pub vision: u8,
    /// Vivres volés au propriétaire d'une ville voisine à la fin de son tour (`steal_food`).
    pub vol_vivres: i32,
}

const FICHES_MONSTRES: [FicheMonstre; NB_TYPES_MONSTRE] = [
    FicheMonstre { pv: 6, attaque: 3, defense: 1, mouvement: 2, portee: 1, vision: 2, vol_vivres: 0 },
    FicheMonstre { pv: 12, attaque: 4, defense: 3, mouvement: 1, portee: 1, vision: 2, vol_vivres: 0 },
    FicheMonstre { pv: 8, attaque: 2, defense: 2, mouvement: 1, portee: 1, vision: 2, vol_vivres: 2 },
];

impl TypeMonstre {
    pub const TOUS: [TypeMonstre; NB_TYPES_MONSTRE] = [TypeMonstre::RodeurDeBrume, TypeMonstre::HurleMaree, TypeMonstre::MangeLueur];
    pub fn depuis_u8(v: u8) -> Option<TypeMonstre> {
        TypeMonstre::TOUS.get(v as usize).copied()
    }
    pub fn fiche(self) -> &'static FicheMonstre {
        &FICHES_MONSTRES[self as usize]
    }
}

#[cfg(test)]
mod tests_ecarts {
    use super::*;

    /// Les écarts de chaque type, recopiés de `specialites.json` de S2 (version 1, règles 6).
    #[test]
    fn ecarts_des_neuf_types_comme_s2() {
        use Ecart::*;
        let attendu: [(TypeUnite, &[(Ecart, i32)]); NB_TYPES_UNITE] = [
            (TypeUnite::Eclaireur, &[(Deplacement, 3), (Vision, 3)]),
            (TypeUnite::Lancier, &[(ContreCavalier, 2)]),
            (TypeUnite::Archer, &[(Portee, 2), (ContreLancier, 2)]),
            (TypeUnite::Cavalier, &[(Deplacement, 2), (ContreArcher, 2)]),
            (TypeUnite::Catapulte, &[(Portee, 3), (PorteeMin, 2), (Vision, 1), (Siege, 4)]),
            (TypeUnite::CoureurDeCrete, &[(Deplacement, 2), (FrappeRepli, 0)]),
            (TypeUnite::PortePavois, &[(Garde, 1)]),
            (TypeUnite::Astronome, &[(SansAttaque, 0), (Deplacement, 2), (Vision, 3), (Lunette, 4)]),
            (TypeUnite::GuetteurPlaneur, &[(Deplacement, 3), (Vision, 3), (Montagne, 2)]),
        ];
        for (t, e) in attendu {
            assert_eq!(t.ecarts(), e.to_vec(), "{t:?}");
        }
    }
}
