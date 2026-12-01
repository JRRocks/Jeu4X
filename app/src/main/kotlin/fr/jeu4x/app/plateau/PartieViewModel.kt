package fr.jeu4x.app.plateau

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.jeu4x.app.moteur.ActionPermise
import fr.jeu4x.app.moteur.Annonce
import fr.jeu4x.app.moteur.Clan
import fr.jeu4x.app.moteur.Etat
import fr.jeu4x.app.moteur.Moteur
import fr.jeu4x.app.moteur.Partie
import fr.jeu4x.app.moteur.Visibilite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

/** Écrans de l'application. */
enum class Ecran { ACCUEIL, REGLAGE, PARTIE, CARNET, REVUE, AIDE, REGLAGES }

/**
 * Choix d'une nouvelle partie : nombre de joueurs, clan du joueur humain et niveau de l'ordinateur
 * (0 facile, 1 normal, 2 difficile).
 */
data class Reglage(
    val nbJoueurs: Int = 2,
    val clan: Clan = Clan.CROCS_ROUGES,
    val niveau: Int = 1,
    /** Joueurs humains sur ce téléphone (1 à nbJoueurs), les autres places à l'ordinateur. */
    val humains: Int = 1,
    /** Code de carte à rejouer (vide : carte nouvelle). */
    val code: String = "",
    /** Nuits du jeu et monstres de nuit (D-32), activées par défaut. */
    val nuits: Boolean = true,
)

/** Parties regardées en spectateur pendant cette session : victoires par clan, et nulles. */
data class Compteur(val parties: Int = 0, val victoires: Map<Clan, Int> = emptyMap(), val nulles: Int = 0)

/**
 * État affiché : ce que voit le joueur humain, ce qu'il peut faire, et ce qu'il a choisi
 * (une unité, une ville ou une case de son territoire, une attaque en attente).
 */
data class Affichage(
    val etat: Etat,
    val choisie: Int? = null,
    val portee: Set<Int> = emptySet(),
    val numeroPartie: Int = 0,
    val humain: Int = 0,
    val permises: List<ActionPermise> = emptyList(),
    val cibles: Set<Int> = emptySet(),
    val villeChoisie: Int? = null,
    val caseChoisie: Int? = null,
    val attaque: Pair<Int, Annonce>? = null,
    val arbreOuvert: Boolean = false,
    val iaJoue: Boolean = false,
    val graine: Long = 0,
    val menuOuvert: Boolean = false,
    /** La fiche d'un type d'unité (D-51), ouverte par un appui long : le type et le clan du portrait. */
    val fiche: Pair<fr.jeu4x.app.moteur.TypeUnite, Clan>? = null,
    /** On peut annuler le dernier coup : il est de ce tour et n'a rien révélé de caché. */
    val peutAnnuler: Boolean = false,
    /** On peut recommencer son tour : une fois par partie et par joueur humain. */
    val peutRecommencer: Boolean = false,
    /** Plusieurs joueurs sur le même téléphone : le téléphone passe à ce joueur. */
    val passation: Int? = null,
    /** Fin du tour demandée alors que des unités peuvent encore agir : nombre de ces unités. */
    val confirmerFin: Int? = null,
    /** D-53 : « Montrer les unités » est en cours (la pastille « Suivante » est là). */
    val montrer: Boolean = false,
    /** D-53 : la vue va sur cette case ; le second nombre change à chaque demande. */
    val centrerSur: Pair<Int, Int>? = null,
    /** Dernier déplacement (D-49) : la case d'arrivée et le chemin suivi, (case, coût d'entrée) pour chaque pas. */
    val chemin: Pair<Int, List<Pair<Int, Int>>>? = null,
) {
    val tourHumain get() = !etat.finie && etat.joueurCourant == humain && !iaJoue && passation == null
    fun permise(genre: Int, a: Int = -1, b: Int = -1) =
        permises.firstOrNull { it.genre == genre && (a < 0 || it.a == a) && (b < 0 || it.b == b) }
}

/**
 * Logique d'écran d'une partie. Les règles restent dans le moteur Rust : ici, seulement les
 * choix des joueurs, l'envoi des actions, le tour de l'ordinateur, la sauvegarde automatique,
 * l'annulation d'un coup et le recommencement d'un tour.
 * `immediat` : l'ordinateur joue sans pause (tests). `stockage` : fichier de la partie en cours.
 */
class PartieViewModel(
    private val nouvelleGraine: () -> Long = { System.nanoTime() and 0x7FFF_FFFF },
    private val immediat: Boolean = false,
    private val stockage: Stockage = Stockage(null),
    private val versionRegles: () -> Int = { Moteur.versionRegles() },
    private val records: Records = Records(null),
    private val dateDuJour: () -> String = { DefiDuJour.aujourdhui() },
    private val carnet: Carnet = Carnet(null),
    private val horloge: () -> Long = { System.currentTimeMillis() },
    private val fichierPreferences: FichierPreferences = FichierPreferences(null),
) : ViewModel() {
    var preferences by mutableStateOf(fichierPreferences.lire())
        private set

    fun changerPreferences(p: Preferences) {
        preferences = p
        fichierPreferences.ecrire(p)
    }

    private var partie: Partie? = null
    private var numero = 0
    /** Qui tient chaque place : -1 un joueur humain, sinon le niveau de l'ordinateur. */
    private var niveaux: List<Int> = emptyList()
    private var recommencements = mutableSetOf<Int>()
    private var defi: String? = null
    private var nuits = true
    /** Index du journal au début du tour du joueur humain qui joue. */
    private var debutTour = 0
    /** On n'annule pas en deçà : début du tour, ou dernier coup qui a révélé quelque chose. */
    private var limiteAnnuler = 0

    var ecran by mutableStateOf(Ecran.ACCUEIL)
        private set
    val enPartie get() = ecran == Ecran.PARTIE
    var reglage by mutableStateOf(Reglage())
        private set
    /** Une partie sauvegardée peut être reprise depuis l'accueil. */
    var reprisePossible by mutableStateOf(false)
        private set
    /** Mode spectateur : l'ordinateur contre lui-même, partie après partie. */
    var spectateur by mutableStateOf(false)
        private set
    var compteur by mutableStateOf(Compteur())
        private set
    /** Défi du jour en cours (date), et record du jour. */
    val defiEnCours get() = defi
    var recordDuJour by mutableStateOf<Int?>(null)
        private set
    /** Vrai quand la partie qui vient de finir bat le record du défi du jour. */
    var nouveauRecord by mutableStateOf(false)
        private set
    private var etatAffichage by mutableStateOf(Affichage(Etat(11, 1, 0, false, 80, List(121) { null }, emptyList())))
    var affichage: Affichage
        get() = etatAffichage
        private set(v) {
            etatAffichage = v
            guide?.let { g -> g.observer(v); guideEtape = g.etape }
        }

    // --- Partie guidée (S2) ---
    private var guide: Guide? = null
    /** L'étape du guide affichée, ou `null`. */
    var guideEtape by mutableStateOf<Int?>(null)
        private set
    fun guideTexte(n: Int) = guide?.texte(n) ?: 0
    fun guideParAccuse(n: Int) = guide?.parAccuse(n) == true

    /** Première partie guidée : Murailliers contre les Crocs-Rouges au niveau facile, carte fixe. */
    fun partieGuidee() {
        spectateur = false
        // Sans nuits, pour garder l'apprentissage simple (nuit.md § 9.7).
        demarrer(Guide.GRAINE, listOf(Clan.MURAILLIERS, Clan.CROCS_ROUGES), listOf(-1, 0), emptyList(), emptySet(), null, emptySet(), avecNuits = false)
    }

    fun guideCompris() {
        guide?.let { it.compris(); it.observer(affichage); guideEtape = it.etape }
        sauver()
    }

    fun guidePasser() {
        guide?.let { it.passer(); guideEtape = null }
        sauver()
    }

    init {
        reprisePossible = lireSauvegarde() != null
        recordDuJour = records.lire()[dateDuJour()]
    }

    /** Le code de la carte en cours, à partager. */
    val codeCarte get() = partie?.let { CodeCarte.coder(it.graine, it.nbJoueurs) } ?: ""

    private fun lireSauvegarde(): Sauvegarde? = stockage.lire()?.takeIf { runCatching { it.regles == versionRegles() }.getOrDefault(false) }

    // --- Carnet des parties ---
    var fiches by mutableStateOf<List<FichePartie>>(emptyList())
        private set
    private var revue: Revue? = null
    var revueEtat by mutableStateOf<Etat?>(null)
        private set
    var revueIndex by mutableStateOf(0)
        private set
    val revueFiche get() = revue?.fiche

    fun ouvrirCarnet() {
        fiches = carnet.fiches()
        ecran = Ecran.CARNET
    }

    fun revoir(f: FichePartie) {
        revue = Revue(f)
        majRevue()
        ecran = Ecran.REVUE
    }

    private fun majRevue() {
        revueEtat = revue?.etat
        revueIndex = revue?.index ?: 0
    }

    fun revueCoup(sens: Int) { revue?.let { if (sens > 0) it.coupSuivant() else it.coupPrecedent() }; majRevue() }
    fun revueTour(sens: Int) { revue?.let { if (sens > 0) it.tourSuivant() else it.tourPrecedent() }; majRevue() }
    fun revueAller(k: Int) { revue?.aller(k); majRevue() }
    fun revueNbCoups() = revue?.nbCoups ?: 0

    /** Vrai si la revue a été ouverte depuis la fin de partie : elle y revient (D-44). */
    private var revueDepuisFin = false

    fun fermerRevue() {
        revue = null
        revueEtat = null
        if (revueDepuisFin && partie != null) { revueDepuisFin = false; ecran = Ecran.PARTIE } else ouvrirCarnet()
    }

    fun exporterCarnet(sortie: java.io.OutputStream) = carnet.exporter(sortie)

    /** Relit un export de carnet ; rend le nombre de parties ajoutées. */
    fun importerCarnet(entree: java.io.InputStream): Int = carnet.importer(entree).also { fiches = carnet.fiches() }

    fun effacerFiche(f: FichePartie) {
        carnet.effacer(f.id)
        fiches = carnet.fiches()
    }

    /** Fin de partie : toute la carte, pour le classement (villes de chacun). */
    fun etatFinal(): Etat? = partie?.takeIf { affichage.etat.finie }?.etat(-1)

    /** Fin de partie : revoir celle qui vient de finir (la plus récente du carnet). */
    fun revoirDerniere() {
        val f = carnet.fiches().firstOrNull() ?: return
        revoir(f)
        revueDepuisFin = true
    }

    /** Écran d'où l'on a ouvert l'aide ou les réglages : la partie, ou l'accueil (D-44). */
    private var retourVers = Ecran.ACCUEIL

    fun ouvrirEcran(e: Ecran) {
        retourVers = if (ecran == Ecran.PARTIE) Ecran.PARTIE else Ecran.ACCUEIL
        if (ecran == Ecran.PARTIE) { sauver(); affichage = affichage.copy(menuOuvert = false) }
        ecran = e
    }

    /** Retour d'un écran secondaire (aide, réglages, nouvelle partie, carnet) : vers la partie si on en vient. */
    fun retour() {
        if (retourVers == Ecran.PARTIE && partie != null && ecran in setOf(Ecran.AIDE, Ecran.REGLAGES)) {
            retourVers = Ecran.ACCUEIL
            ecran = Ecran.PARTIE
        } else retourAccueil()
    }

    /**
     * Bouton Retour du téléphone en partie (D-44) : il ferme d'abord le dernier calque ouvert
     * (confirmation, combat, arbre, menu), quitte la fin de partie vers l'accueil, sinon ouvre le menu.
     */
    fun retourEnPartie() {
        val a = affichage
        when {
            a.etat.finie -> retourAccueil()
            a.confirmerFin != null -> annulerFinDuTour()
            a.montrer -> fermerMontrer()
            a.fiche != null -> ouvrirFiche(null)
            a.attaque != null -> annulerAttaque()
            a.arbreOuvert -> ouvrirArbre(false)
            a.menuOuvert -> ouvrirMenu(false)
            a.passation != null -> Unit
            else -> ouvrirMenu(true)
        }
    }

    fun choisirReglage(r: Reglage) {
        reglage = r
    }

    fun ouvrirReglage() {
        ecran = Ecran.REGLAGE
    }

    fun retourAccueil() {
        if (ecran == Ecran.PARTIE) sauver()
        if (spectateur) { numero++; spectateur = false }
        recordDuJour = records.lire()[dateDuJour()]
        reprisePossible = lireSauvegarde() != null
        affichage = affichage.copy(menuOuvert = false)
        ecran = Ecran.ACCUEIL
    }

    /** Lance une partie avec le réglage choisi. La place du joueur humain est tirée de la graine. */
    fun commencer() {
        val lu = CodeCarte.lire(reglage.code)
        val g = lu?.first ?: nouvelleGraine()
        val nb = lu?.second ?: reglage.nbJoueurs
        val premier = (g % nb).toInt().let { if (it < 0) it + nb else it }
        val humains = reglage.humains.coerceIn(1, nb)
        // Les joueurs humains prennent des places qui se suivent, à partir de celle tirée de la graine.
        val places = List(humains) { (premier + it) % nb }.toSet()
        val autres = Clan.entries.filter { it != reglage.clan }
        var k = 0
        val clans = List(nb) { j -> if (j == premier) reglage.clan else autres[k++ % autres.size] }
        spectateur = false
        demarrer(g, clans, List(nb) { j -> if (j in places) -1 else reglage.niveau }, emptyList(), emptySet(), null, null, reglage.nuits)
    }

    /** Défi du jour : carte, clans et place tirés de la date ; deux joueurs, ordinateur au niveau normal. */
    fun defiDuJour() {
        val date = dateDuJour()
        val g = DefiDuJour.graine(date)
        val humain = (g % 2).toInt()
        val c1 = Clan.entries[((g ushr 3) % 4).toInt()]
        val c2 = Clan.entries.filter { it != c1 }[((g ushr 7) % 3).toInt()]
        spectateur = false
        demarrer(g, listOf(c1, c2), List(2) { if (it == humain) -1 else 1 }, emptyList(), emptySet(), date)
    }

    /** Spectateur : l'ordinateur contre lui-même, avec le nombre de joueurs du réglage. */
    fun regarder() {
        val g = nouvelleGraine()
        val nb = reglage.nbJoueurs
        val clans = Clan.entries.shuffled(java.util.Random(g)).take(nb)
        spectateur = true
        demarrer(g, clans, List(nb) { reglage.niveau }, emptyList(), emptySet(), null)
    }

    /** Spectateur : la partie suivante, en comptant le résultat de celle qui vient de finir. */
    fun partieSuivante() {
        if (!spectateur) return
        regarder()
    }

    private fun compter(e: Etat) {
        val c = compteur
        compteur = if (e.gagnant < 0) c.copy(parties = c.parties + 1, nulles = c.nulles + 1)
        else {
            val clan = e.joueurs[e.gagnant].clan
            c.copy(parties = c.parties + 1, victoires = c.victoires + (clan to (c.victoires[clan] ?: 0) + 1))
        }
    }

    /** Reprend la partie sauvegardée. */
    fun continuer() {
        val s = lireSauvegarde() ?: run { reprisePossible = false; return }
        demarrer(s.graine, s.clans, s.niveaux, s.coups, s.recommencements, s.defi, s.guide, s.nuits)
    }

    /** Menu en jeu : la même carte, depuis le début. */
    fun recommencerPartie() {
        val p = partie ?: return
        nouveauRecord = false
        demarrer(p.graine, p.clans, niveaux, emptyList(), emptySet(), defi, guide?.let { emptySet() }, nuits)
    }

    /** Menu en jeu : on quitte la partie, qui ne pourra pas être reprise. */
    fun abandonner() {
        if (!spectateur && !affichage.etat.finie) auCarnet(affichage.etat, abandon = true)
        numero++
        partie?.fermer()
        partie = null
        stockage.effacer()
        reprisePossible = false
        affichage = affichage.copy(menuOuvert = false)
        ecran = Ecran.ACCUEIL
    }

    /** Retour à l'écran de réglage (après une partie finie). */
    fun nouvellePartie() {
        ecran = Ecran.REGLAGE
    }

    private fun demarrer(graine: Long, clans: List<Clan>, niv: List<Int>, coups: List<Int>, rec: Set<Int>, d: String?, guideFait: Set<Int>? = null, avecNuits: Boolean = true) {
        nuits = avecNuits
        guide = guideFait?.let { Guide(it) }
        guideEtape = null
        partie?.fermer()
        val p = Partie(graine, clans.size, clans, avecNuits)
        if (coups.isNotEmpty()) p.appliquerSuite(coups)
        partie = p
        niveaux = niv
        recommencements = rec.toMutableSet()
        defi = d
        numero++
        nouveauRecord = false
        finAutomatique = false
        jusquALaNuit = false
        if (coups.isEmpty()) debutPartie = horloge()
        val courant = p.etat(0).joueurCourant
        val premierHumain = niv.indexOfFirst { it < 0 }
        // Sans joueur humain (spectateur) : la vue sans brouillard (-1).
        val vue = when {
            premierHumain < 0 -> -1
            niv.getOrElse(courant) { 0 } < 0 -> courant
            else -> premierHumain
        }
        affichage = Affichage(p.etat(vue), numeroPartie = numero, humain = vue, graine = graine)
        ecran = Ecran.PARTIE
        debutTourHumain()
        rafraichir(garder = false)
        sauver()
        jouerIa()
    }

    /** Essai à l'émulateur : l'ordinateur finit la partie à la place du joueur humain. */
    private var finAutomatique = false

    private fun humain(j: Int) = !finAutomatique && niveaux.getOrElse(j) { 0 } < 0

    /** Essai à l'émulateur : l'ordinateur joue jusqu'au premier tour de nuit, puis rend la main. */
    private var jusquALaNuit = false

    /** Version d'essai seulement (menu en jeu) : l'ordinateur joue à ma place jusqu'à la nuit. */
    fun avancerJusquALaNuit() {
        if (affichage.etat.finie || affichage.etat.nuit) return
        finAutomatique = true
        jusquALaNuit = true
        affichage = affichage.copy(menuOuvert = false)
        jouerIa()
    }

    /** Version d'essai seulement (menu en jeu) : l'ordinateur joue toutes les places jusqu'à la fin. */
    fun finirAMaPlace() {
        if (affichage.etat.finie) return
        finAutomatique = true
        affichage = affichage.copy(menuOuvert = false)
        jouerIa()
    }
    private fun nbHumains() = niveaux.count { it < 0 }

    /** Plusieurs joueurs humains sur ce téléphone : la fin dit qui gagne, pas « victoire » ou « défaite ». */
    val plusieursHumains get() = nbHumains() > 1

    private fun sauver() {
        val p = partie ?: return
        val e = affichage.etat
        if (niveaux.none { it < 0 }) return
        if (e.finie) {
            stockage.effacer()
            reprisePossible = false
            terminer(e)
            return
        }
        val v = runCatching { versionRegles() }.getOrDefault(0)
        stockage.ecrire(Sauvegarde(p.graine, p.clans, niveaux, p.coups.toList(), v, recommencements.toSet(), defi, guide?.etapesFaites?.toSet(), nuits))
        reprisePossible = true
    }

    private var terminee = -1
    private var debutPartie = 0L

    /** Range la partie au carnet (module `:donnees` de S4) : finie, ou abandonnée. */
    private fun auCarnet(e: Etat, abandon: Boolean) {
        val p = partie ?: return
        if (niveaux.none { it < 0 } || p.coups.isEmpty()) return
        val t = horloge()
        // L'identifiant porte « _sn » pour une partie sans nuits : la revue la rejoue avec le même réglage.
        val id = (if (defi != null) "defi_" else "p_") + String.format(java.util.Locale.ROOT, "%013d", t) + if (nuits) "" else "_sn"
        val date = java.time.Instant.ofEpochMilli(t).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
        val sv = Sauvegarde(p.graine, p.clans, niveaux, p.coups.toList(), runCatching { versionRegles() }.getOrDefault(0), recommencements.toSet(), defi, null, nuits)
        val fin = when {
            abandon -> fr.jeu4x.donnees.Fin.ABANDON
            e.gagnant < 0 -> fr.jeu4x.donnees.Fin.NULLE
            (e.joueurs.getOrNull(e.gagnant)?.score ?: 0) >= e.seuil -> fr.jeu4x.donnees.Fin.VICTOIRE_POINTS
            e.nbJoueurs > 2 -> fr.jeu4x.donnees.Fin.DERNIER_DEBOUT
            else -> fr.jeu4x.donnees.Fin.VICTOIRE_CAPITALE
        }
        carnet.ajouter(
            FichePartie(id, date, sv, if (abandon) -2 else e.gagnant, e.tour, if (defi != null) "defi" else "partie"),
            e.joueurs.map { it.score }, fin, ((t - debutPartie) / 1000).toInt().coerceAtLeast(0), e.taille, e.limiteTours,
        )
    }

    /** Une fois par partie finie : au carnet, et record du défi du jour. */
    private fun terminer(e: Etat) {
        if (terminee == numero) return
        terminee = numero
        auCarnet(e, abandon = false)
        val d = defi
        if (d != null && e.gagnant >= 0 && humain(e.gagnant)) {
            nouveauRecord = records.noter(d, e.tour)
            if (d == dateDuJour()) recordDuJour = records.lire()[d]
        }
    }

    private fun debutTourHumain() {
        val n = partie?.coups?.size ?: 0
        debutTour = n
        limiteAnnuler = n
    }

    private fun rafraichir(garder: Boolean = true) {
        val p = partie ?: return
        val a = affichage
        val etat = p.etat(a.humain)
        val sonTour = !etat.finie && etat.joueurCourant == a.humain && a.passation == null
        val permises = if (sonTour) p.permises() else emptyList()
        var nouveau = a.copy(
            etat = etat, permises = permises, attaque = null,
            peutAnnuler = sonTour && !a.iaJoue && p.coups.size > maxOf(debutTour, limiteAnnuler),
            peutRecommencer = sonTour && !a.iaJoue && a.humain !in recommencements && p.coups.size > debutTour,
        )
        if (!garder) nouveau = nouveau.copy(choisie = null, villeChoisie = null, caseChoisie = null, portee = emptySet(), cibles = emptySet())
        affichage = nouveau.choisie?.let { c -> if (etat.uniteSur(c)?.joueur == a.humain) choisirUnite(nouveau, c) else nouveau.copy(choisie = null, portee = emptySet(), cibles = emptySet()) } ?: nouveau
    }

    private fun choisirUnite(a: Affichage, case: Int) = a.copy(
        choisie = case,
        villeChoisie = null,
        caseChoisie = null,
        portee = a.permises.filter { it.genre == ActionPermise.DEPLACER && it.a == case }.map { it.b }.toSet(),
        cibles = a.permises.filter { it.genre == ActionPermise.ATTAQUER && it.a == case }.map { it.b }.toSet(),
    )

    /** Une action révèle quelque chose de caché : une case découverte, une ruine fouillée. */
    private fun revele(avant: Etat, apres: Etat): Boolean =
        avant.ruines != apres.ruines ||
            avant.visibilite.indices.any { avant.visibilite[it] != Visibilite.VISIBLE && apres.visibilite.getOrNull(it) == Visibilite.VISIBLE }

    /** Chemin d'une action de déplacement, avant qu'elle soit jouée ; `null` pour une autre action. */
    private fun cheminDe(p: Partie, action: ActionPermise): Pair<Int, List<Pair<Int, Int>>>? =
        if (action.genre == ActionPermise.DEPLACER) p.chemin(action.a, action.b).takeIf { it.isNotEmpty() }?.let { action.b to it } else null

    private fun faire(action: ActionPermise?): Boolean {
        val p = partie ?: return false
        if (action == null || !affichage.tourHumain) return false
        val avant = affichage.etat
        val chemin = cheminDe(p, action)
        val ok = p.appliquer(action.numero)
        if (ok && revele(avant, p.etat(affichage.humain))) limiteAnnuler = p.coups.size
        rafraichir()
        if (ok && chemin != null) affichage = affichage.copy(chemin = chemin)
        if (ok) sauver()
        return ok
    }

    /** Annule le dernier coup du tour, s'il n'a rien révélé. */
    fun annuler() {
        if (!affichage.peutAnnuler) return
        val p = partie ?: return
        reconstruire(p.coups.size - 1)
    }

    /** Recommence le tour du joueur humain depuis son début ; une fois par partie. */
    fun recommencerTour() {
        if (!affichage.peutRecommencer) return
        recommencements += affichage.humain
        reconstruire(debutTour)
    }

    private fun reconstruire(longueur: Int) {
        val p = partie ?: return
        val coups = p.coups.subList(0, longueur).toList()
        p.fermer()
        val q = Partie(p.graine, p.nbJoueurs, p.clans, p.nuits)
        q.appliquerSuite(coups)
        partie = q
        limiteAnnuler = minOf(limiteAnnuler, longueur)
        affichage = affichage.copy(menuOuvert = false, attaque = null)
        rafraichir(garder = false)
        sauver()
    }

    fun ouvrirMenu(ouvert: Boolean) {
        affichage = affichage.copy(menuOuvert = ouvert)
    }

    /** Ouvre (ou ferme, avec `null`) la fiche d'un type d'unité (D-51). */
    fun ouvrirFiche(fiche: Pair<fr.jeu4x.app.moteur.TypeUnite, Clan>?) {
        affichage = affichage.copy(fiche = fiche)
    }

    /** Plusieurs joueurs sur un téléphone : le joueur suivant a pris le téléphone. */
    fun pret() {
        val j = affichage.passation ?: return
        affichage = affichage.copy(humain = j, passation = null)
        debutTourHumain()
        rafraichir(garder = false)
    }

    fun toucherCase(case: Int) {
        val a = affichage
        if (!a.tourHumain) return
        val e = a.etat
        val choisie = a.choisie
        if (a.attaque != null) {
            affichage = a.copy(attaque = null)
            return
        }
        if (choisie != null) {
            if (case in a.cibles) {
                partie?.annonce(choisie, case)?.let { affichage = a.copy(attaque = case to it) }
                return
            }
            if (case in a.portee) {
                faire(a.permise(ActionPermise.DEPLACER, choisie, case))
                // L'unité peut s'être arrêtée en chemin (surprise, ruine) : on garde le choix si elle est là.
                val apres = affichage
                affichage = if (apres.etat.uniteSur(case)?.joueur == apres.humain) choisirUnite(apres, case)
                else apres.copy(choisie = null, portee = emptySet(), cibles = emptySet())
                return
            }
            if (case == choisie) {
                // Deuxième toucher sur l'unité : la ville sous elle, s'il y en a une à soi.
                affichage = if (e.villeSur(case)?.joueur == a.humain) a.copy(choisie = null, portee = emptySet(), cibles = emptySet(), villeChoisie = case)
                else a.copy(choisie = null, portee = emptySet(), cibles = emptySet())
                return
            }
        }
        val u = e.uniteSur(case)
        val v = e.villeSur(case)
        affichage = when {
            u != null && u.joueur == a.humain -> choisirUnite(a, case)
            v != null -> a.copy(choisie = null, portee = emptySet(), cibles = emptySet(), villeChoisie = case, caseChoisie = null)
            a.permise(ActionPermise.EXPLOITER, case) != null -> a.copy(choisie = null, portee = emptySet(), cibles = emptySet(), villeChoisie = null, caseChoisie = case)
            else -> a.copy(choisie = null, portee = emptySet(), cibles = emptySet(), villeChoisie = null, caseChoisie = null)
        }
    }

    fun annulerAttaque() {
        affichage = affichage.copy(attaque = null)
    }

    fun confirmerAttaque() {
        val a = affichage
        val (cible, _) = a.attaque ?: return
        val depart = a.choisie ?: return
        faire(a.permise(ActionPermise.ATTAQUER, depart, cible))
    }

    fun rallier() {
        val c = affichage.choisie ?: return
        if (faire(affichage.permise(ActionPermise.RALLIER, c))) affichage = affichage.copy(villeChoisie = c)
        jouerIa()
    }

    fun renvoyer() {
        val c = affichage.choisie ?: return
        faire(affichage.permise(ActionPermise.RENVOYER, c))
        affichage = affichage.copy(choisie = null, portee = emptySet(), cibles = emptySet())
    }

    fun produire(type: Int) {
        val v = affichage.villeChoisie ?: return
        faire(affichage.permise(ActionPermise.PRODUIRE, v, type))
    }

    fun agrandir(cadeauB: Boolean) {
        val v = affichage.villeChoisie ?: return
        faire(affichage.permise(ActionPermise.AGRANDIR, v, if (cadeauB) 1 else 0))
    }

    fun batir(batiment: Int) {
        val v = affichage.villeChoisie ?: return
        faire(affichage.permise(ActionPermise.BATIR, v, batiment))
    }

    /** Combler l'antre sous l'unité choisie (D-32, nuit.md § 4.1). */
    fun combler() {
        val c = affichage.choisie ?: return
        faire(affichage.permise(ActionPermise.COMBLER, c))
    }

    fun exploiter() {
        val c = affichage.caseChoisie ?: return
        faire(affichage.permise(ActionPermise.EXPLOITER, c))
        affichage = affichage.copy(caseChoisie = null)
    }

    fun rechercher(avancee: Int) {
        faire(affichage.permise(ActionPermise.RECHERCHER, avancee))
    }

    fun ouvrirArbre(ouvert: Boolean) {
        affichage = affichage.copy(arbreOuvert = ouvert)
    }

    /** Bouton « Fin du tour » : prévient s'il reste des unités qui peuvent agir (aide de S2). */
    fun demanderFinDuTour() {
        val a = affichage
        if (!a.tourHumain) return
        val actives = casesActives(a).size
        if (actives > 0) affichage = a.copy(confirmerFin = actives) else finDuTour()
    }

    /** Les cases des unités du joueur qui peuvent encore bouger ou attaquer (D-53), dans l'ordre du plateau. */
    fun casesActives(a: Affichage = affichage): List<Int> = a.casesActives()

    /** « Montrer les unités » (D-53) : la fenêtre se ferme, la vue va sur la première et la choisit. */
    fun montrerUnites() {
        val c = casesActives()
        if (c.isEmpty()) { affichage = affichage.copy(confirmerFin = null); return }
        allerA(c.first())
    }

    /** « Suivante » (D-53) : l'unité suivante qui peut encore agir, en boucle. */
    fun uniteSuivante() {
        val c = casesActives()
        if (c.isEmpty()) { fermerMontrer(); return }
        val i = c.indexOf(affichage.choisie)
        allerA(c[if (i < 0) 0 else (i + 1) % c.size])
    }

    fun fermerMontrer() {
        affichage = affichage.copy(montrer = false)
    }

    /** Toucher un portrait de la fenêtre de fin du tour (D-53) : la vue va sur cette unité et la choisit. */
    fun montrerUnite(case: Int) {
        if (case in casesActives()) allerA(case)
    }

    private fun allerA(case: Int) {
        val a = affichage.copy(confirmerFin = null, attaque = null, menuOuvert = false, arbreOuvert = false)
        affichage = choisirUnite(a, case).copy(montrer = true, centrerSur = case to (a.centrerSur?.second ?: 0) + 1)
    }

    fun annulerFinDuTour() {
        affichage = affichage.copy(confirmerFin = null)
    }

    fun finDuTour() {
        affichage = affichage.copy(confirmerFin = null, montrer = false)
        if (!affichage.tourHumain) return
        faire(affichage.permise(ActionPermise.FIN))
        apresTour()
    }

    /** Débogage et captures : l'ordinateur joue le tour du joueur humain à sa place. */
    internal fun jouerAMaPlace() {
        val p = partie ?: return
        if (!affichage.tourHumain) return
        p.tourIa(1).forEach { p.appliquer(it) }
        apresTour()
    }

    /** Après la fin d'un tour humain : l'ordinateur, ou le joueur humain suivant. */
    private fun apresTour() {
        rafraichir(garder = false)
        sauver()
        if (!passerAuSuivant()) jouerIa()
    }

    /** Si c'est à un autre joueur humain : passation du téléphone (ou reprise directe s'il est seul). */
    private fun passerAuSuivant(): Boolean {
        val e = affichage.etat
        if (e.finie || !humain(e.joueurCourant)) return false
        if (e.joueurCourant != affichage.humain && nbHumains() > 1) {
            affichage = affichage.copy(passation = e.joueurCourant, choisie = null, villeChoisie = null, caseChoisie = null, portee = emptySet(), cibles = emptySet(), arbreOuvert = false)
            rafraichir(garder = false)
        } else {
            affichage = affichage.copy(humain = e.joueurCourant)
            debutTourHumain()
            rafraichir(garder = false)
        }
        return true
    }

    /** Fait jouer l'ordinateur tant que ce n'est pas à un joueur humain, action par action. */
    private fun jouerIa() {
        val p = partie ?: return
        fun courantIa(): Boolean {
            val e = p.etat(affichage.humain)
            // Essai « jusqu'à la nuit » : on rend la main au joueur humain au premier tour de nuit.
            if (jusquALaNuit && e.nuit && niveaux.getOrElse(e.joueurCourant) { 0 } < 0) {
                jusquALaNuit = false
                finAutomatique = false
            }
            return !e.finie && !humain(e.joueurCourant)
        }
        if (!courantIa()) return
        if (immediat) {
            while (courantIa()) {
                val nums = p.tourIa(niveaux[p.etat(affichage.humain).joueurCourant])
                if (nums.isEmpty()) break
                p.appliquerSuite(nums.toList())
                rafraichir(garder = false)
            }
            sauver()
            if (spectateur && affichage.etat.finie && terminee != numero) { terminee = numero; compter(affichage.etat) }
            passerAuSuivant()
            return
        }
        val numeroLance = numero
        affichage = affichage.copy(iaJoue = true)
        viewModelScope.launch {
            while (numeroLance == numero && courantIa()) {
                // Le niveau difficile prépare son tour en entier (S3 : 200 ms au pire sur téléphone) :
                // le calcul se fait hors du fil d'affichage. Rien ne modifie la partie pendant ce temps.
                val niveau = if (finAutomatique) niveaux[affichage.etat.joueurCourant].coerceAtLeast(1) else niveaux[affichage.etat.joueurCourant]
                val debutCalcul = System.nanoTime()
                val nums = withContext(Dispatchers.Default) { p.tourIa(niveau) }
                // Fluidité (mesurée par l'essai à l'émulateur) : durée du calcul du tour de l'ordinateur.
                if (fr.jeu4x.app.BuildConfig.PLANTAGE_DE_TEST) android.util.Log.i("Jeu4X", "tourIa niveau=$niveau ms=${(System.nanoTime() - debutCalcul) / 1_000_000}")
                if (nums.isEmpty()) break
                for (n in nums) {
                    if (numeroLance != numero) return@launch
                    val avant = affichage.etat
                    // Le chemin d'un déplacement de l'ordinateur, demandé au moteur avant le coup (D-49).
                    val chemin = if (preferences.animations && !finAutomatique) p.permises().firstOrNull { it.numero == n }?.let { cheminDe(p, it) } else null
                    p.appliquer(n)
                    rafraichir(garder = false)
                    affichage = affichage.copy(iaJoue = true, chemin = chemin)
                    // Une pause seulement quand quelque chose se voit (unité ou ville adverse en vue).
                    if (!finAutomatique && (affichage.etat.unites != avant.unites || affichage.etat.villes != avant.villes)) {
                        // La pause laisse finir l'animation du coup (D-49) : combat, mort, pas du trajet.
                        val anim = if (preferences.animations && !spectateur) dureeAnimation(evenements(avant, affichage.etat), chemin?.second?.size ?: 0, preferences.vitesse) else 0L
                        delay(maxOf(anim, if (spectateur) minOf(120L, preferences.pause) else preferences.pause))
                    }
                }
                sauver()
            }
            if (numeroLance == numero) {
                affichage = affichage.copy(iaJoue = false)
                rafraichir(garder = false)
                if (spectateur && affichage.etat.finie && terminee != numero) {
                    terminee = numero
                    compter(affichage.etat)
                    // La partie suivante démarre seule après quelques secondes.
                    delay(4000)
                    if (numeroLance == numero && ecran == Ecran.PARTIE) partieSuivante()
                }
                passerAuSuivant()
            }
        }
    }

    override fun onCleared() {
        partie?.fermer()
    }
}

/** Les cases des unités du joueur qui peuvent encore bouger ou attaquer (D-53), dans l'ordre du plateau. */
fun Affichage.casesActives(): List<Int> = etat.unites.filter { u ->
    u.joueur == humain && u.peutAgir && permises.any { (it.genre == ActionPermise.DEPLACER || it.genre == ActionPermise.ATTAQUER) && it.a == u.case }
}.map { it.case }.sorted()

/** D-53 : les unités se signalent sur le plateau tant que la fenêtre de fin du tour ou la pastille sont là. */
val Affichage.signalees: List<Int> get() = if (tourHumain && (confirmerFin != null || montrer)) casesActives() else emptyList()
