package fr.jeu4x.donnees

/**
 * Format texte du carnet (DO-003), documenté dans `docs/donnees/format-carnet.md`.
 *
 * Une information par ligne, « clé valeurs… », lisible à l'œil et par un programme
 * d'entraînement. Les clés inconnues sont ignorées à la lecture, pour qu'une version plus
 * ancienne du jeu relise un fichier plus récent.
 */
object FormatCarnet {
    const val ENTETE = "jeu4x-carnet"
    const val VERSION = 1
    private const val DEBUT = "partie"
    private const val FIN = "fin-partie"

    class ErreurFormat(message: String) : Exception(message)

    /** Écrit une partie : de `partie 1` à `fin-partie`. */
    fun ecrire(p: PartieJouee): String = buildString {
        append("$DEBUT $VERSION\n")
        append("id ${p.id}\n")
        append("numero ${p.numero}\n")
        append("jour ${p.jour}\n")
        append("regles ${p.versionRegles}\n")
        append("codage ${p.versionCodage}\n")
        append("graine ${p.graine}\n")
        append("taille ${p.taille}\n")
        append("limite ${p.limiteTours}\n")
        for (j in p.joueurs) {
            append("joueur ${j.place} ${if (j.humain) "humain" else "ia"} ${j.clan} ${j.ia ?: "-"}\n")
        }
        append("actions")
        for (a in p.actions) append(' ').append(a)
        append('\n')
        append("gagnant ${p.gagnant ?: "-"}\n")
        append("scores")
        for (s in p.scores) append(' ').append(s)
        append('\n')
        append("tours ${p.tours}\n")
        append("fin ${p.fin.name}\n")
        append("duree ${p.dureeSecondes}\n")
        val replay = p.replay
        if (replay != null) {
            val lignes = replay.trimEnd('\n').split('\n')
            append("replay ${lignes.size}\n")
            for (l in lignes) append(l).append('\n')
        }
        append("$FIN\n")
    }

    /** Fichier d'export complet : en-tête, nombre de parties, puis chaque partie. */
    fun ecrireExport(parties: List<PartieJouee>): String = buildString {
        append("$ENTETE $VERSION\n")
        append("parties ${parties.size}\n")
        for (p in parties) append(ecrire(p))
    }

    /** Lit toutes les parties d'un texte (export ou fichier d'une seule partie). */
    fun lire(texte: String): List<PartieJouee> {
        val lignes = texte.replace("\r\n", "\n").split('\n')
        val parties = mutableListOf<PartieJouee>()
        var i = 0
        while (i < lignes.size) {
            val l = lignes[i]
            when {
                l.startsWith("$DEBUT ") || l == DEBUT -> {
                    val (p, suite) = lirePartie(lignes, i)
                    parties += p
                    i = suite
                }
                l.startsWith("$ENTETE ") -> {
                    val v = l.removePrefix("$ENTETE ").trim().toIntOrNull()
                        ?: throw ErreurFormat("ligne ${i + 1} : version du carnet illisible")
                    if (v > VERSION) throw ErreurFormat("carnet version $v, ce jeu lit jusqu'à la version $VERSION")
                    i++
                }
                else -> i++ // lignes vides, « parties N », clés futures hors partie
            }
        }
        return parties
    }

    private fun lirePartie(lignes: List<String>, debut: Int): Pair<PartieJouee, Int> {
        val v = lignes[debut].removePrefix(DEBUT).trim().toIntOrNull() ?: 1
        if (v > VERSION) throw ErreurFormat("ligne ${debut + 1} : partie version $v, ce jeu lit jusqu'à la version $VERSION")
        val champs = HashMap<String, String>()
        val joueurs = mutableListOf<Joueur>()
        var replay: String? = null
        var i = debut + 1
        while (true) {
            if (i >= lignes.size) throw ErreurFormat("partie commencée ligne ${debut + 1} sans « $FIN »")
            val l = lignes[i]
            if (l == FIN) break
            val cle = l.substringBefore(' ')
            val valeur = if (l.contains(' ')) l.substringAfter(' ') else ""
            when (cle) {
                "joueur" -> joueurs += lireJoueur(valeur, i)
                "replay" -> {
                    val n = valeur.trim().toIntOrNull() ?: throw ErreurFormat("ligne ${i + 1} : nombre de lignes du replay illisible")
                    if (i + n >= lignes.size) throw ErreurFormat("ligne ${i + 1} : replay tronqué")
                    replay = lignes.subList(i + 1, i + 1 + n).joinToString("\n", postfix = "\n")
                    i += n
                }
                "" -> {}
                else -> champs[cle] = valeur
            }
            i++
        }
        fun texte(c: String) = champs[c] ?: throw ErreurFormat("partie ligne ${debut + 1} : champ « $c » manquant")
        fun entier(c: String) = texte(c).trim().toIntOrNull() ?: throw ErreurFormat("champ « $c » : entier attendu")
        fun liste(c: String): List<Int> = texte(c).split(' ').filter { it.isNotEmpty() }.map {
            it.toIntOrNull() ?: throw ErreurFormat("champ « $c » : entier attendu, reçu « $it »")
        }
        val fin = try { Fin.valueOf(texte("fin").trim()) } catch (e: IllegalArgumentException) {
            throw ErreurFormat("champ « fin » inconnu : ${champs["fin"]}")
        }
        val gagnant = texte("gagnant").trim().let { if (it == "-") null else it.toIntOrNull() ?: throw ErreurFormat("champ « gagnant » illisible") }
        val partie = try {
            PartieJouee(
                id = texte("id").trim(),
                jour = texte("jour").trim(),
                versionRegles = entier("regles"),
                versionCodage = entier("codage"),
                graine = texte("graine").trim().toLongOrNull() ?: throw ErreurFormat("champ « graine » illisible"),
                taille = entier("taille"),
                limiteTours = entier("limite"),
                joueurs = joueurs,
                actions = liste("actions").toIntArray(),
                gagnant = gagnant,
                scores = liste("scores"),
                tours = entier("tours"),
                fin = fin,
                dureeSecondes = entier("duree"),
                replay = replay,
                numero = champs["numero"]?.trim()?.toLongOrNull() ?: 0,
            )
        } catch (e: IllegalArgumentException) {
            throw ErreurFormat("partie ligne ${debut + 1} : ${e.message}")
        }
        return partie to i + 1
    }

    private fun lireJoueur(valeur: String, i: Int): Joueur {
        val m = valeur.split(' ').filter { it.isNotEmpty() }
        if (m.size < 4) throw ErreurFormat("ligne ${i + 1} : joueur incomplet")
        val place = m[0].toIntOrNull() ?: throw ErreurFormat("ligne ${i + 1} : place illisible")
        val humain = when (m[1]) {
            "humain" -> true
            "ia" -> false
            else -> throw ErreurFormat("ligne ${i + 1} : « humain » ou « ia » attendu")
        }
        val clan = m[2].toIntOrNull() ?: throw ErreurFormat("ligne ${i + 1} : clan illisible")
        return Joueur(place, humain, clan, if (m[3] == "-") null else m[3])
    }
}
