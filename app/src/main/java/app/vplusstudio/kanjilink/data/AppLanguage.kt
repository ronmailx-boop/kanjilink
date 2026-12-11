package app.vplusstudio.kanjilink.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * The app's own language, chosen in Settings. "" = follow the phone.
 * Android 13+: the system's per-app language (same setting as Settings > Apps > Kanjilink > Language).
 * Older Android: stored in prefs and applied by [wrap] (activity, application and notifications).
 */
object AppLanguage {
    /** Choices in the Settings screen; "" is the phone's language. */
    val TAGS = listOf("", "en", "es", "fr", "pt")

    /** Language names in their own language, so anyone can find theirs. */
    val NATIVE_NAMES = mapOf("en" to "English", "es" to "Español", "fr" to "Français", "pt" to "Português")

    private const val PREFS = "kanjilink"
    private const val KEY = "appLanguage"

    fun get(context: Context): String =
        if (Build.VERSION.SDK_INT >= 33) {
            val list = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (list.isEmpty) "" else list[0].language.takeIf { it in TAGS }.orEmpty()
        } else {
            stored(context)
        }

    /** Applies the choice. On Android 13+ the system restarts the activity itself. */
    fun set(activity: Activity, tag: String) {
        if (Build.VERSION.SDK_INT >= 33) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (tag.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        } else {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).apply()
            Locale.setDefault(if (tag.isEmpty()) phoneLocale() else Locale.forLanguageTag(tag))
            activity.recreate()
        }
    }

    /** A context in the chosen language (older Android only; Android 13+ does this itself). */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return base
        val tag = stored(base)
        if (tag.isEmpty()) return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    private fun stored(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()

    private fun phoneLocale(): Locale = Resources.getSystem().configuration.locales[0]
}
