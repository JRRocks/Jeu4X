package fr.jeu4x.app.plateau

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Thèmes visuels (D-41) : lus dans l'APK, sprites WebP sans perte, repli sur le thème de secours. */
@RunWith(AndroidJUnit4::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class ThemesTest {
    private val assets = ApplicationProvider.getApplicationContext<Context>().assets

    @Test
    fun `le theme de secours est dans l'APK et ses sprites se decodent`() {
        val ids = Themes.disponibles(assets).map { it.id }
        assertTrue(ids.toString(), Themes.SECOURS in ids)
        for (palette in listOf("jour", "nuit")) {
            val s = Sprites(assets, palette, Themes.SECOURS)
            val img = s["terrain_P"]
            assertNotNull(img)
            assertEquals(192, img!!.width)
            assertEquals(240, img.height)
        }
    }

    @Test
    fun `un theme absent ou incomplet reprend les sprites du theme de secours`() {
        val s = Sprites(assets, "jour", "theme-qui-n-existe-pas")
        assertNotNull(s["unite_crocs_lancier"])
    }

    @Test
    fun `les cinq themes sont complets dans l'ordre des reglages`() {
        val ids = Themes.disponibles(assets).map { it.id }
        assertEquals(Themes.ORDRE, ids)
        val reference = assets.list("themes/voxel/jour").orEmpty().map { it.substringAfterLast('/') }.toSet()
        val icones = assets.list("icones").orEmpty().map { it.substringAfterLast('/').substringBefore('.') }.toSet()
        for (id in ids) {
            for (m in listOf("jour", "nuit")) assertEquals("$id/$m", reference, assets.list("themes/$id/$m").orEmpty().map { it.substringAfterLast('/') }.toSet())
            assertEquals("$id/icones", icones, assets.list("themes/$id/icones").orEmpty().map { it.substringAfterLast('/').substringBefore('.') }.toSet())
            assets.open("themes/$id/vignette.webp").close()
            val h = Habillage.lire(assets, id)
            assertEquals(id, h.id)
            assertNotNull("$id : police", h.police)
        }
    }

    @Test
    fun `le reglage du theme se garde`() {
        val p = Preferences(theme = "voxel")
        assertEquals("voxel", Preferences.depuisTexte(p.versTexte()).theme)
    }
}
