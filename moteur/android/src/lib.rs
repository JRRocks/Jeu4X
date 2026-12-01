//! Pont JNI : seules fonctions appelées par Kotlin (`fr.jeu4x.app.moteur.Moteur`).
//! Règle : une interface étroite, des données en blocs, jamais un appel par case.
//!
//! Une partie vit côté Rust ; Kotlin n'en tient qu'une poignée (`jlong`, pointeur vers
//! une `Box<Partie>`), qu'il libère par `liberer`.

use jni::objects::{JClass, JIntArray};
use jni::sys::{jboolean, jint, jintArray, jlong};
use jni::JNIEnv;
use regles::partie::{Action, Partie, Reglages};

#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_versionRegles(_env: JNIEnv, _c: JClass) -> jint {
    regles::VERSION_REGLES as jint
}

#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_autoControle(
    _env: JNIEnv,
    _c: JClass,
    graine: jlong,
    n: jint,
) -> jlong {
    regles::auto_controle(graine as u64, n.max(0) as u32) as jlong
}

fn partie<'a>(h: jlong) -> &'a mut Partie {
    // SAFETY : `h` vient de `nouvellePartie` et n'a pas été libérée (garanti côté Kotlin).
    unsafe { &mut *(h as *mut Partie) }
}

fn tableau(env: &mut JNIEnv, v: &[i32]) -> jintArray {
    match env.new_int_array(v.len() as i32) {
        Ok(a) => {
            let _ = env.set_int_array_region(&a, 0, v);
            a.into_raw()
        }
        Err(_) => std::ptr::null_mut(),
    }
}

/// Nouvelle partie de `nb_joueurs` joueurs (2 à 4), réglages de la V1, clans donnés
/// dans l'ordre des joueurs (indices de `Clan`). Nuits activées (réglage par défaut).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_nouvellePartie(
    env: JNIEnv,
    _c: JClass,
    graine: jlong,
    nb_joueurs: jint,
    clans: JIntArray,
) -> jlong {
    creer_partie(env, graine, nb_joueurs, clans, true)
}

/// Comme `nouvellePartie`, avec le réglage des nuits (`nuit.md` ; faux pour la partie guidée).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_nouvellePartieNuits(
    env: JNIEnv,
    _c: JClass,
    graine: jlong,
    nb_joueurs: jint,
    clans: JIntArray,
    nuits: jboolean,
) -> jlong {
    creer_partie(env, graine, nb_joueurs, clans, nuits != 0)
}

fn creer_partie(env: JNIEnv, graine: jlong, nb_joueurs: jint, clans: JIntArray, nuits: bool) -> jlong {
    let mut r = Reglages::pour(nb_joueurs.clamp(2, regles::partie::JOUEURS_MAX as i32) as u8);
    r.nuits = nuits;
    let mut c = [0i32; 4];
    if let Ok(n) = env.get_array_length(&clans) {
        let n = (n as usize).min(4);
        let _ = env.get_int_array_region(&clans, 0, &mut c[..n]);
    }
    for (k, v) in c.iter().enumerate() {
        r.clans[k] = (*v).rem_euclid(4) as u8;
    }
    Box::into_raw(Box::new(Partie::nouvelle(r, graine as u64))) as jlong
}

#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_liberer(_env: JNIEnv, _c: JClass, h: jlong) {
    if h != 0 {
        // SAFETY : même pointeur que celui rendu par `nouvellePartie`, libéré une seule fois.
        drop(unsafe { Box::from_raw(h as *mut Partie) });
    }
}

/// Vue de `joueur` en un seul bloc (rien de ce qu'il ne sait pas ; `joueur` < 0 : spectateur). Ordre :
/// en-tête [taille, tour, joueur courant, finie, gagnant (-1), limite, seuil, joueurs,
/// joueur qui regarde, vivres, revenu, entretien, nombre de ses unités] ;
/// par joueur [clan, score, avancées (bits), annoncé, éliminé] ;
/// par case : terrain (-1 inconnue), visibilité, joueur du territoire (-1), exploitation (-1), ruine (0/1) ;
/// nombre d'unités, puis [joueur, case, type, pv, pv max, points, a bougé, a attaqué, peut agir] ;
///   les monstres visibles suivent les unités dans cette liste (comptés dans le nombre), avec
///   joueur = -2 (camp de la nuit), type = 100 + id du monstre (0 rôdeur de brume, 1 hurle-marée,
///   2 mange-lueur), points = son mouvement, a bougé = a attaqué = peut agir = 0 ;
/// nombre de villes, puis [case, joueur (-1), capitale, niveau, revenu, prix de croissance, bâtiments, rayon] ;
/// par avancée [prix, ouverte] ; par merveille [prise] ;
/// règles 5, à la fin : [phase (0 jour, 1 nuit), tours avant le prochain changement (0 sans nuits),
/// nombre d'antres connus], puis la case de chaque antre connu (non comblé).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_etat(mut env: JNIEnv, _c: JClass, h: jlong, joueur: jint) -> jintArray {
    let p = partie(h);
    // joueur < 0 : spectateur, toute la carte sans brouillard, chiffres du joueur courant.
    let spectateur = joueur < 0;
    let j = if spectateur { p.vue(0).joueur_courant } else { joueur.clamp(0, p.reglages().nb_joueurs as i32 - 1) as u8 };
    let vue = if spectateur { p.vue_spectateur(j) } else { p.vue(j) };
    let n = p.plateau().nb_cases();
    let mut v = vec![
        vue.taille as i32,
        vue.tour as i32,
        vue.joueur_courant as i32,
        vue.finie as i32,
        vue.gagnant.map_or(-1, |g| g as i32),
        vue.limite_tours as i32,
        vue.seuil,
        vue.nb_joueurs as i32,
        j as i32,
        vue.vivres,
        vue.revenu,
        p.entretien(j),
        p.nb_unites(j),
    ];
    for (k, jo) in vue.joueurs.iter().enumerate() {
        v.extend([jo.clan as i32, vue.scores[k], jo.avancees as i32, jo.annonce as i32, jo.elimine as i32]);
    }
    v.extend(vue.terrains.iter().map(|t| t.map_or(-1, |t| t as i32)));
    v.extend(vue.cases.iter().map(|&e| e as i32));
    for c in 0..n {
        let connue = vue.terrains[c].is_some();
        v.push(match p.territoire(c as u16) {
            Some(vi) if connue => vi.joueur.map_or(-1, |x| x as i32),
            _ => -1,
        });
    }
    let mut expl = vec![-1; n];
    for &(c, e) in &vue.exploitations {
        expl[c as usize] = e as i32;
    }
    v.extend(expl);
    let mut ruines = vec![0; n];
    for &c in &vue.ruines {
        ruines[c as usize] = 1;
    }
    v.extend(ruines);
    v.push((vue.unites.len() + vue.monstres.len()) as i32);
    for u in &vue.unites {
        v.extend([
            u.joueur as i32,
            u.case as i32,
            u.type_unite as i32,
            u.pv,
            p.pv_max(u),
            u.points_restants as i32,
            u.a_bouge as i32,
            u.a_attaque as i32,
            u.peut_agir as i32,
        ]);
    }
    for m in &vue.monstres {
        v.extend([-2, m.case as i32, 100 + m.type_monstre as i32, m.pv, m.pv_max(), m.type_monstre.fiche().mouvement as i32, 0, 0, 0]);
    }
    v.push(vue.villes.len() as i32);
    for vi in &vue.villes {
        let i = p.villes().iter().position(|w| w.case == vi.case).unwrap_or(0);
        // Propriétaire réel, pas celui de la mémoire du joueur (vue.villes) : une ville vue
        // autrefois peut être redevenue un village neutre (élimination à 3 ou 4 joueurs).
        let mienne = p.villes().get(i).is_some_and(|w| w.joueur == Some(j));
        v.extend([
            vi.case as i32,
            vi.joueur.map_or(-1, |x| x as i32),
            vi.capitale() as i32,
            vi.niveau as i32,
            if mienne { p.revenu_ville(i) } else { 0 },
            if mienne && vi.niveau < 5 { p.prix_croissance(i) } else { 0 },
            vi.batiments as i32,
            vi.rayon as i32,
        ]);
    }
    for a in regles::donnees::AVANCEES {
        v.extend([p.prix_avancee(j, a), p.avancee_ouverte(j, a) as i32]);
    }
    for k in 0..3 {
        v.push(p.merveille_prise(k) as i32);
    }
    v.extend([vue.nuit as i32, vue.tours_avant_changement as i32, vue.antres.len() as i32]);
    v.extend(vue.antres.iter().map(|&c| c as i32));
    tableau(&mut env, &v)
}

/// Actions permises au joueur courant : par action [numéro, genre, a, b] (voir `decrire`).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_permises(mut env: JNIEnv, _c: JClass, h: jlong) -> jintArray {
    let p = partie(h);
    let t = p.reglages().taille;
    let mut v = Vec::new();
    for a in p.actions_permises() {
        v.push(a.numero(t) as i32);
        v.extend(decrire(a));
    }
    tableau(&mut env, &v)
}

/// Genre et paramètres d'une action : 0 fin du tour, 1 déplacer (départ, arrivée),
/// 2 attaquer (départ, cible), 3 lunette (départ, cible), 4 rallier (case), 5 renvoyer (case),
/// 6 produire (ville, type), 7 agrandir (ville, 0 a / 1 b), 8 exploiter (case),
/// 9 bâtir (ville, bâtiment), 10 rechercher (avancée), 11 combler un antre (case).
fn decrire(a: Action) -> [i32; 3] {
    match a {
        Action::FinDuTour => [0, 0, 0],
        Action::Deplacer { depart, arrivee } => [1, depart as i32, arrivee as i32],
        Action::Attaquer { depart, cible } => [2, depart as i32, cible as i32],
        Action::Lunette { depart, cible } => [3, depart as i32, cible as i32],
        Action::Rallier { case } => [4, case as i32, 0],
        Action::Renvoyer { case } => [5, case as i32, 0],
        Action::Produire { ville, type_unite } => [6, ville as i32, type_unite as i32],
        Action::Agrandir { ville, recompense_b } => [7, ville as i32, recompense_b as i32],
        Action::Exploiter { case } => [8, case as i32, 0],
        Action::Batir { ville, batiment } => [9, ville as i32, batiment as i32],
        Action::Rechercher { avancee } => [10, avancee as i32, 0],
        Action::Combler { case } => [11, case as i32, 0],
    }
}

/// 0 si l'action de numéro `n` est faite, sinon le code du refus (rien n'a changé).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_appliquer(_env: JNIEnv, _c: JClass, h: jlong, n: jint) -> jint {
    if n < 0 {
        return code(Err(regles::partie::ActionRefusee::NumeroInconnu));
    }
    code(partie(h).appliquer_numero(n as u32))
}

/// Annonce du combat [dégâts, riposte, cible détruite, attaquant détruit], vide si l'attaque n'est pas permise.
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_annonce(mut env: JNIEnv, _c: JClass, h: jlong, depart: jint, cible: jint) -> jintArray {
    let v = match partie(h).annonce_combat(depart.max(0) as u16, cible.max(0) as u16) {
        Some(a) => vec![a.degats, a.riposte, a.cible_detruite as i32, a.attaquant_detruit as i32],
        None => Vec::new(),
    };
    tableau(&mut env, &v)
}

/// Chemin de l'unité de `depart` vers `arrivee` (D-49) : [case, coût, case, coût…], vide si
/// l'arrivée n'est pas atteignable. Ne change rien.
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_chemin(mut env: JNIEnv, _c: JClass, h: jlong, depart: jint, arrivee: jint) -> jintArray {
    let v: Vec<i32> = partie(h)
        .chemin(depart.max(0) as u16, arrivee.max(0) as u16)
        .into_iter()
        .flat_map(|(c, k)| [c as i32, k as i32])
        .collect();
    tableau(&mut env, &v)
}

/// Types que la ville sur `case` produirait avec assez de vivres (D-55, cartes grisées).
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_tropChers(mut env: JNIEnv, _c: JClass, h: jlong, case: jint) -> jintArray {
    let v: Vec<i32> = partie(h).trop_chers(case.max(0) as u16).into_iter().map(|t| t as i32).collect();
    tableau(&mut env, &v)
}

/// Fiche d'un type d'unité (D-51) : coût, vie, attaque, défense, puis le nombre d'écarts et
/// chaque écart (numéro de `Ecart`, valeur), lus dans les tables du moteur. Vide si le type n'existe pas.
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_fiche(mut env: JNIEnv, _c: JClass, type_unite: jint) -> jintArray {
    let v: Vec<i32> = match regles::donnees::TypeUnite::depuis_u8(type_unite.clamp(0, 255) as u8) {
        Some(t) => {
            let f = t.fiche();
            let e = t.ecarts();
            let mut v = vec![f.cout, f.pv, f.attaque, f.defense, e.len() as i32];
            v.extend(e.iter().flat_map(|&(k, x)| [k as i32, x]));
            v
        }
        None => Vec::new(),
    };
    tableau(&mut env, &v)
}

/// Tour entier de l'adversaire tenu par l'ordinateur pour le joueur courant (numéros
/// d'actions, fin du tour comprise) : l'IA de la session 3 (`ia::adversaire`), au niveau
/// donné (0 facile, 1 normal, 2 difficile). Ne change rien : l'application les applique une à une.
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_tourIa(mut env: JNIEnv, _c: JClass, h: jlong, niveau: jint) -> jintArray {
    let p = partie(h);
    let n = niveau.clamp(0, 255) as u8;
    let v: Vec<i32> = ia::adversaire::jouer_tour_numeros(p, ia::adversaire::Niveau::depuis_u8(n)).into_iter().map(|n| n as i32).collect();
    tableau(&mut env, &v)
}

/// Applique une suite d'actions d'un coup (reprise d'une partie sauvegardée, annulation) :
/// rend le nombre d'actions appliquées, et s'arrête à la première refusée.
#[no_mangle]
pub extern "system" fn Java_fr_jeu4x_app_moteur_Moteur_appliquerSuite(env: JNIEnv, _c: JClass, h: jlong, coups: JIntArray) -> jint {
    let n = env.get_array_length(&coups).unwrap_or(0).max(0) as usize;
    let mut v = vec![0i32; n];
    if n > 0 && env.get_int_array_region(&coups, 0, &mut v).is_err() {
        return 0;
    }
    let p = partie(h);
    for (k, c) in v.iter().enumerate() {
        if *c < 0 || p.appliquer_numero(*c as u32).is_err() {
            return k as jint;
        }
    }
    n as jint
}

fn code(r: Result<(), regles::partie::ActionRefusee>) -> jint {
    match r {
        Ok(()) => 0,
        Err(e) => 1 + e as jint,
    }
}
