package fr.jeu4x.app.maj

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * La fenêtre de mise à jour (D-50) sur un petit écran : même avec un long texte de « ce qui
 * change », les boutons restent visibles (l'essai à l'émulateur ne les trouvait plus).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi", application = android.app.Application::class)
class FenetreMajTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `les boutons restent a l'ecran avec un long texte`() {
        val maj = MajViewModel(compose.activity.application)
        val notes = (1..30).joinToString("\n") { "- Ligne $it de ce qui change dans cette version, assez longue pour passer à la ligne." }
        maj.etat = EtatMaj.Proposee(MiseAJour.Publication(74, "0.1.74", "Jeu4X-essai.0.1.74.apk", "http://exemple/a.apk", 19_400_000, notes, "ab"))
        maj.fenetre = true
        // Faïence : libellés en majuscules, les plus larges (« PLUS TARD » était coupé à l'émulateur).
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(fr.jeu4x.app.plateau.LocalHabillage provides fr.jeu4x.app.plateau.Habillage.lire(compose.activity.assets, "faience")) { FenetreMaj(maj) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("maj-oui").assertIsDisplayed()
        compose.onNodeWithTag("maj-plus-tard").assertIsDisplayed()
        compose.onNodeWithText("PLUS TARD", ignoreCase = true).assertIsDisplayed()
        compose.onNodeWithText("METTRE À JOUR", ignoreCase = true).assertIsDisplayed()
        val vue = compose.activity.window.decorView
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        File("build/captures").apply { mkdirs() }.let { File(it, "maj-long-texte.png") }.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
