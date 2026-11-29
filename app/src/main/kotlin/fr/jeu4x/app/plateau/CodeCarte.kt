package fr.jeu4x.app.plateau

/**
 * Code de carte à partager (D-30) : la graine et le nombre de joueurs, en huit signes faciles à
 * dicter (« K7QM-4XPA »), le dernier servant de contrôle. Sans réseau : le code suffit à rejouer la carte.
 */
object CodeCarte {
    private const val SIGNES = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"

    fun coder(graine: Long, nbJoueurs: Int): String {
        var v = (graine and 0x7FFF_FFFFL) * 4 + (nbJoueurs - 2).coerceIn(0, 2)
        val c = CharArray(7)
        for (k in 6 downTo 0) {
            c[k] = SIGNES[(v % 32).toInt()]
            v /= 32
        }
        val brut = String(c) + SIGNES[controle(String(c))]
        return brut.substring(0, 4) + "-" + brut.substring(4)
    }

    /** (graine, nombre de joueurs), ou `null` si le code est mal tapé. */
    fun lire(code: String): Pair<Long, Int>? {
        val s = code.uppercase().filter { it.isLetterOrDigit() }.replace('O', '0').replace('I', '1')
        if (s.length != 8 || s.any { it !in SIGNES }) return null
        if (SIGNES[controle(s.substring(0, 7))] != s[7]) return null
        var v = 0L
        for (ch in s.substring(0, 7)) v = v * 32 + SIGNES.indexOf(ch)
        val nb = (v % 4).toInt() + 2
        if (nb > 4) return null
        return (v / 4) to nb
    }

    private fun controle(s: String): Int = s.foldIndexed(7) { k, acc, ch -> (acc * 31 + (k + 1) * SIGNES.indexOf(ch)) % 32 }
}

/** Défi du jour (D-30) : la même carte pour tous ce jour-là, sans réseau ; on compare les tours pour gagner. */
object DefiDuJour {
    /** Graine tirée de la date « AAAA-MM-JJ ». */
    fun graine(date: String): Long {
        var h = 1469598103934665603L
        for (ch in "jeu4x-defi-$date") {
            h = h xor ch.code.toLong()
            h *= 1099511628211L
        }
        return (h ushr 33) and 0x7FFF_FFFFL
    }

    fun aujourdhui(): String = java.time.LocalDate.now().toString()
}
