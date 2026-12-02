package fr.jeu4x.app.plateau

import android.graphics.Bitmap
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lecture des bandes d'attaque Blender (D-56, format de S7 et S6.2), avec des bandes fabriquées pour le test. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = android.app.Application::class)
class BandesTest {
    private fun bande(dossier: File, chemin: String, images: Int) {
        val f = File(dossier, chemin).apply { parentFile!!.mkdirs() }
        val b = Bitmap.createBitmap(Bandes.LARGEUR * images, Bandes.HAUTEUR, Bitmap.Config.ARGB_8888)
        f.outputStream().use { b.compress(Bitmap.CompressFormat.WEBP_LOSSY, 90, it) }
    }

    @Test
    fun `une bande se decode, compte ses images, et le cache garde les dernieres`() = runBlocking {
        val d = kotlin.io.path.createTempDirectory("bandes").toFile()
        val b = Bandes("voxel", { File(d, it).takeIf { f -> f.exists() }?.inputStream() }, capacite = 2)
        bande(d, b.chemin("mur", "lancier"), 8)
        bande(d, b.chemin("mur", "archer"), 12)
        bande(d, b.chemin("mur", "pavois"), 4)
        assertNull("pas encore décodée", b.bande("mur", "lancier"))
        b.precharger("mur", "lancier")
        assertEquals(8, b.bande("mur", "lancier")!!.nbImages())
        b.precharger("mur", "archer")
        assertEquals(12, b.bande("mur", "archer")!!.nbImages())
        b.precharger("mur", "pavois")
        // Douze au plus en vrai ; ici deux : la plus ancienne s'en va.
        assertEquals(2, b.taille())
        assertNull(b.bande("mur", "lancier"))
        assertNotNull(b.bande("mur", "pavois"))
        // Une bande non livrée : rien, et le geste du code reste.
        b.precharger("crocs", "cavalier")
        assertNull(b.bande("crocs", "cavalier"))
    }
}
