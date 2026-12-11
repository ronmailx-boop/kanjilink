package app.vplusstudio.kanjilink

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import app.vplusstudio.kanjilink.data.KanjiRepository
import app.vplusstudio.kanjilink.data.Study
import app.vplusstudio.kanjilink.ui.Home
import app.vplusstudio.kanjilink.ui.KanjilinkTheme
import app.vplusstudio.kanjilink.ui.Settings
import app.vplusstudio.kanjilink.ui.SettingsState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Home and Settings in every app language, dark mode, for a visual check (build/screenshots/lang-*). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocalizedScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val out = File("build/screenshots").apply { mkdirs() }

    private fun capture(name: String) {
        compose.waitForIdle()
        val v = compose.activity.findViewById<View>(android.R.id.content)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun home(lang: String) {
        val k = KanjiRepository.all(ApplicationProvider.getApplicationContext()).first { it.char == "国" }
        compose.setContent {
            KanjilinkTheme {
                Home(k, Study.Stats(5, 3, 79, 0, 3, 0), lockOn = false, revealed = true, isNew = true,
                    preview = "10 min" to "1 day", {}, {}, {}, {}, {})
            }
        }
        capture("lang-$lang-home")
    }

    /** Large system font (as on Ron's phone): stat labels and answer buttons must not be cut or break mid-word. */
    private fun homeLarge(lang: String) {
        val k = KanjiRepository.all(ApplicationProvider.getApplicationContext()).first { it.char == "国" }
        compose.setContent {
            KanjilinkTheme {
                Home(k, Study.Stats(5, 3, 79, 0, 3, 0), lockOn = false, revealed = true, isNew = true,
                    preview = "10 min" to "1 " + mapOf("en" to "day", "es" to "día", "fr" to "jour", "pt" to "dia").getValue(lang), {}, {}, {}, {}, {})
            }
        }
        capture("lang-$lang-home-large-font")
    }

    private fun settings(lang: String, selected: String, suffix: String = "") {
        compose.setContent {
            KanjilinkTheme {
                Settings(SettingsState(true, 3, 22, 8, false, 0, 5, 5), {}, {}, {}, language = selected)
            }
        }
        capture("lang-$lang-settings$suffix")
    }

    @Test @Config(qualifiers = "en-w411dp-h891dp-night-xxhdpi") fun homeEn() = home("en")
    @Test @Config(qualifiers = "es-w411dp-h891dp-night-xxhdpi") fun homeEs() = home("es")
    @Test @Config(qualifiers = "fr-w411dp-h891dp-night-xxhdpi") fun homeFr() = home("fr")
    @Test @Config(qualifiers = "pt-rBR-w411dp-h891dp-night-xxhdpi") fun homePt() = home("pt")

    @Test @Config(qualifiers = "en-w392dp-h1800dp-night-xxhdpi", fontScale = 1.5f) fun homeLargeEn() = homeLarge("en")
    @Test @Config(qualifiers = "es-w392dp-h1800dp-night-xxhdpi", fontScale = 1.5f) fun homeLargeEs() = homeLarge("es")
    @Test @Config(qualifiers = "fr-w392dp-h1800dp-night-xxhdpi", fontScale = 1.5f) fun homeLargeFr() = homeLarge("fr")
    @Test @Config(qualifiers = "pt-rBR-w392dp-h1800dp-night-xxhdpi", fontScale = 1.5f) fun homeLargePt() = homeLarge("pt")

    @Test @Config(qualifiers = "en-w411dp-h2400dp-night-xxhdpi") fun settingsEn() = settings("en", "")
    @Test @Config(qualifiers = "es-w411dp-h2400dp-night-xxhdpi") fun settingsEs() = settings("es", "es")
    @Test @Config(qualifiers = "fr-w411dp-h2400dp-night-xxhdpi") fun settingsFr() = settings("fr", "fr")
    @Test @Config(qualifiers = "pt-rBR-w411dp-h2400dp-night-xxhdpi") fun settingsPt() = settings("pt", "pt")

    @Test @Config(qualifiers = "en-w392dp-h3200dp-night-xxhdpi", fontScale = 1.5f) fun settingsLargeEn() = settings("en", "", "-large-font")
    @Test @Config(qualifiers = "es-w392dp-h3200dp-night-xxhdpi", fontScale = 1.5f) fun settingsLargeEs() = settings("es", "es", "-large-font")
    @Test @Config(qualifiers = "fr-w392dp-h3200dp-night-xxhdpi", fontScale = 1.5f) fun settingsLargeFr() = settings("fr", "fr", "-large-font")
    @Test @Config(qualifiers = "pt-rBR-w392dp-h3200dp-night-xxhdpi", fontScale = 1.5f) fun settingsLargePt() = settings("pt", "pt", "-large-font")
}
