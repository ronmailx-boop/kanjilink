package app.vplusstudio.kanjilink

import android.content.Context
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
import app.vplusstudio.kanjilink.work.KanjiRenderer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Raw app screens for the localized promo videos (video/promo-916-<lang>), same sizes as StoreAssetsTest
 * (1080x1920, 360x640 dp at xxhdpi), in the app's own language: build/screenshots/video-<lang>-*.png.
 * tools/make_video_screens.py turns them into the videos' screen1/2/4.png.
 * es and pt use a 10% larger screen (same 9:16 ratio, scaled back to 840x1495): their two-line kanji meaning
 * would otherwise push the answer buttons off the bottom of the home screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VideoScreensTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val out = File("build/screenshots").apply { mkdirs() }

    private fun save(b: Bitmap, name: String) = File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    private fun k(c: String) = KanjiRepository.all(ctx).first { it.char == c }

    private fun shoot(lang: String) {
        // Lock screen wallpaper (the clock and date are added by the script)
        save(KanjiRenderer.wallpaper(k("学"), 1080, 1920, 0, KanjiRenderer.kanjiTypeface(ctx, 0)), "video-$lang-lock")

        // Home screen, same state as the English store screenshot, button captions in the phone's language
        val preview = ctx.getString(R.string.time_10_min) to Study.formatDays(ctx, 3.0)
        compose.setContent {
            KanjilinkTheme {
                Home(k("学"), Study.Stats(5, 12, 79, 3, 2, 4), lockOn = true, revealed = true, isNew = false,
                    preview = preview, {}, {}, {}, {}, {})
            }
        }
        compose.waitForIdle()
        val v = compose.activity.findViewById<View>(android.R.id.content)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        save(b, "video-$lang-home")

        // Widgets
        Study.answer(ctx, "水", true)
        for ((name, wide) in listOf("widget-small" to false, "widget-wide" to true)) {
            val rv = app.vplusstudio.kanjilink.widget.KanjiWidgetProvider.build(ctx, k("水"), wide)
            val w0 = rv.apply(ctx, android.widget.FrameLayout(ctx))
            val d = ctx.resources.displayMetrics.density
            val w = ((if (wide) 330 else 160) * d).toInt(); val h = (160 * d).toInt()
            w0.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            w0.layout(0, 0, w, h)
            val wb = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            w0.draw(Canvas(wb))
            save(wb, "video-$lang-$name")
        }
    }

    @Test @Config(qualifiers = "en-w360dp-h640dp-xxhdpi") fun en() = shoot("en")
    @Test @Config(qualifiers = "es-w396dp-h704dp-xxhdpi") fun es() = shoot("es")
    @Test @Config(qualifiers = "pt-rBR-w396dp-h704dp-xxhdpi") fun pt() = shoot("pt")
    @Test @Config(qualifiers = "fr-w360dp-h640dp-xxhdpi") fun fr() = shoot("fr")
}
