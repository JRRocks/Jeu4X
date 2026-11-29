package fr.jeu4x.app.plateau

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CodeCarteTest {
    @Test
    fun `un code se relit, meme tape en minuscules`() {
        for (g in listOf(0L, 7L, 123456789L, 0x7FFF_FFFFL)) for (nb in 2..4) {
            val c = CodeCarte.coder(g, nb)
            assertEquals(9, c.length)
            assertEquals(g to nb, CodeCarte.lire(c))
            assertEquals(g to nb, CodeCarte.lire(c.lowercase().replace("-", " ")))
        }
    }

    @Test
    fun `une faute de frappe est vue`() {
        val c = CodeCarte.coder(4242L, 3)
        val faux = c.substring(0, 2) + (if (c[2] == 'A') 'B' else 'A') + c.substring(3)
        assertNull(CodeCarte.lire(faux))
        assertNull(CodeCarte.lire("ABC"))
    }

    @Test
    fun `le defi change chaque jour et reste le meme pour une date`() {
        assertEquals(DefiDuJour.graine("2026-11-29"), DefiDuJour.graine("2026-11-29"))
        assertNotEquals(DefiDuJour.graine("2026-11-29"), DefiDuJour.graine("2026-11-30"))
    }
}
