package app.vplusstudio.kanjilink

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Asks for a Google Play rating with Google's own in-app review sheet, once, after a good moment.
 * Google decides whether the sheet really shows (it has its own quota), so this never blocks anything
 * and never says "rate us" in our own UI. Counters live in their own SharedPreferences file.
 */
object RatingPrompt {
    private const val FILE = "rating_prompt"
    private const val ASKED = "asked"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Adds one to a counter (for example "known") and returns the new value. */
    fun bump(context: Context, key: String): Int {
        val p = prefs(context)
        val n = p.getInt(key, 0) + 1
        p.edit().putInt(key, n).apply()
        return n
    }

    fun count(context: Context, key: String): Int = prefs(context).getInt(key, 0)

    /** Counts distinct days the app was opened; returns how many so far. */
    fun bumpDay(context: Context): Int {
        val p = prefs(context)
        val today = System.currentTimeMillis() / 86_400_000L
        if (p.getLong("lastDay", -1L) == today) return p.getInt("days", 0)
        val n = p.getInt("days", 0) + 1
        p.edit().putLong("lastDay", today).putInt("days", n).apply()
        return n
    }

    /** Shows Google's review sheet if [ready] and we have not asked before. Safe to call often. */
    fun maybeAsk(activity: Activity, ready: Boolean) {
        val p = prefs(activity)
        if (!ready || p.getBoolean(ASKED, false)) return
        p.edit().putBoolean(ASKED, true).apply()
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful && !activity.isFinishing && !activity.isDestroyed) {
                manager.launchReviewFlow(activity, task.result)
            }
        }
    }
}
