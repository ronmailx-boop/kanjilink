package app.vplusstudio.kanjilink.data

import android.content.Context
import app.vplusstudio.kanjilink.R
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/** Spaced-repetition state for one kanji (a light SM-2 variant). */
data class Card(
    val due: Long,
    val intervalDays: Double,
    val ease: Double,
    val reps: Int,
    val introducedDay: Long,
)

/**
 * All study logic. Progress lives only on the device (filesDir/cards.json + prefs).
 * Calls are synchronized because the worker, the notification actions and the UI share it.
 */
object Study {
    private const val MINUTE = 60_000L
    private const val DAY = 24 * 60 * MINUTE

    private fun file(context: Context) = File(context.filesDir, "cards.json")

    private fun today(): Long = LocalDate.now().toEpochDay()

    @Synchronized
    fun cards(context: Context): MutableMap<String, Card> {
        val f = file(context)
        if (!f.exists()) return mutableMapOf()
        return try {
            val o = JSONObject(f.readText())
            val map = mutableMapOf<String, Card>()
            o.keys().forEach { k ->
                val a = o.getJSONArray(k)
                map[k] = Card(a.getLong(0), a.getDouble(1), a.getDouble(2), a.getInt(3), a.getLong(4))
            }
            map
        } catch (e: Exception) {
            mutableMapOf() // corrupt file: start fresh rather than crash
        }
    }

    @Synchronized
    private fun save(context: Context, cards: Map<String, Card>) {
        val o = JSONObject()
        cards.forEach { (k, c) ->
            o.put(k, JSONArray().put(c.due).put(c.intervalDays).put(c.ease).put(c.reps).put(c.introducedDay))
        }
        val tmp = File(context.filesDir, "cards.json.tmp")
        tmp.writeText(o.toString())
        tmp.renameTo(file(context))
    }

    /** learned/total are for the level being studied now (for example N5: 12/79). */
    data class Stats(val level: Int, val learned: Int, val total: Int, val due: Int, val newToday: Int, val streak: Int)

    /** Free: all of JLPT N5 (79 kanji) plus the first [FREE_TASTE] kanji of N4, N3, N2 and N1, so learners
     *  past N5 can try their own level. Pro: every kanji from the chosen start level to N1. */
    const val FREE_LEVEL = 5
    const val FREE_TASTE = 10

    fun studyPath(context: Context, prefs: Prefs = Prefs(context)): List<Kanji> {
        val path = KanjiRepository.path(context, prefs.startLevel)
        if (prefs.isPro) return path
        val taste = KanjiRepository.all(context).groupBy { it.level }.values
            .flatMap { level -> level.take(FREE_TASTE) }.map { it.char }.toSet()
        return path.filter { it.level == FREE_LEVEL || it.char in taste }
    }

    /** True when a free user has met every free kanji on their path: time to offer Pro. */
    @Synchronized
    fun freeLevelComplete(context: Context): Boolean {
        val prefs = Prefs(context)
        if (prefs.isPro) return false
        val cards = cards(context)
        return studyPath(context, prefs).all { cards.containsKey(it.char) }
    }

    @Synchronized
    fun stats(context: Context): Stats {
        val prefs = Prefs(context)
        val path = studyPath(context, prefs)
        val cards = cards(context)
        val now = System.currentTimeMillis()
        val level = path.firstOrNull { !cards.containsKey(it.char) }?.level ?: path.last().level
        val inLevel = path.filter { it.level == level }
        val learned = inLevel.count { cards.containsKey(it.char) }
        val due = path.count { cards[it.char]?.let { c -> c.due <= now } == true }
        val newToday = cards.values.count { it.introducedDay == today() }
        val streak = if (prefs.lastActiveDay >= today() - 1) prefs.streak else 0
        return Stats(level, learned, inLevel.size, due, newToday, streak)
    }

    /** Kanji currently on the lock screen / widget / notification. */
    @Synchronized
    fun current(context: Context): Kanji {
        val prefs = Prefs(context)
        prefs.currentKanji?.let { c -> KanjiRepository.byChar(context, c)?.let { return it } }
        return advance(context)
    }

    /**
     * Picks the next kanji to show: an overdue card first, then a new kanji if today's
     * allowance is not used up, then a random already-introduced kanji as a light refresher.
     */
    @Synchronized
    fun advance(context: Context): Kanji {
        val prefs = Prefs(context)
        val path = studyPath(context, prefs)
        val cards = cards(context)
        val now = System.currentTimeMillis()
        val previous = prefs.currentKanji

        val dueCard = path
            .filter { it.char != previous }
            .mapNotNull { k -> cards[k.char]?.takeIf { it.due <= now }?.let { k to it } }
            .minByOrNull { it.second.due }?.first

        val pick = dueCard ?: run {
            val newToday = cards.values.count { it.introducedDay == today() }
            val next = path.firstOrNull { !cards.containsKey(it.char) }
            if (newToday < prefs.newPerDay && next != null) {
                cards[next.char] = Card(now + 4 * 60 * MINUTE, 0.0, 2.5, 0, today())
                save(context, cards)
                next
            } else {
                path.filter { cards.containsKey(it.char) && it.char != previous }.randomOrNull()
                    ?: next ?: path.first()
            }
        }
        prefs.currentKanji = pick.char
        prefs.currentSince = now
        return pick
    }

    /**
     * Moves to the next kanji when the current one has been shown for the chosen interval.
     * Rotation is based on the time the kanji was picked, not only on the background worker, so it
     * catches up whenever the app is opened or the widget updates, also on phones that stop
     * background work (realme / OPPO / Xiaomi battery savers) or after a restore from backup.
     * [slackMs] lets the worker rotate a little early, since periodic work drifts.
     * Returns the new kanji, or null when it is not time yet.
     */
    @Synchronized
    fun rotateIfDue(context: Context, now: Long = System.currentTimeMillis(), slackMs: Long = 0L): Kanji? {
        val prefs = Prefs(context)
        if (!prefs.onboarded) return null
        val since = prefs.currentSince
        val intervalMs = prefs.intervalHours.coerceAtLeast(1) * 60 * MINUTE
        val due = prefs.currentKanji == null || since <= 0L || since > now || now - since >= intervalMs - slackMs
        return if (due) advance(context) else null
    }

    /** Milliseconds until [rotateIfDue] will rotate (0 when due now). */
    fun msUntilRotation(context: Context, now: Long = System.currentTimeMillis()): Long {
        val prefs = Prefs(context)
        val since = prefs.currentSince
        if (since <= 0L || since > now) return 0L
        return (since + prefs.intervalHours.coerceAtLeast(1) * 60 * MINUTE - now).coerceAtLeast(0L)
    }

    /** Days until the next review if the answer is "I know it". */
    private fun nextInterval(old: Card): Double = if (old.intervalDays < 1.0) 1.0 else old.intervalDays * old.ease

    /** True when the kanji has never been answered: show it fully instead of testing. */
    @Synchronized
    fun isNew(context: Context, char: String): Boolean = (cards(context)[char]?.reps ?: 0) == 0

    /** Button captions: when the kanji comes back after "Again" / "I know it". */
    @Synchronized
    fun preview(context: Context, char: String): Pair<String, String> {
        val old = cards(context)[char] ?: Card(0, 0.0, 2.5, 0, today())
        return context.getString(R.string.time_10_min) to formatDays(context, nextInterval(old))
    }

    /** "1 day", "3 days", "2 weeks", "4 months" or "over a year", in the phone's language. */
    fun formatDays(context: Context, days: Double): String {
        val d = days.roundToLong().coerceAtLeast(1)
        val res = context.resources
        fun q(id: Int, n: Long) = n.toInt().let { res.getQuantityString(id, it, it) }
        return when {
            d < 14 -> q(R.plurals.days, d)
            d < 60 -> q(R.plurals.weeks, (d + 3) / 7)
            d < 365 -> q(R.plurals.months, (d + 15) / 30)
            else -> context.getString(R.string.over_a_year)
        }
    }

    /** Records an answer. known=false means "show it again soon". Returns when it comes back. */
    @Synchronized
    fun answer(context: Context, char: String, known: Boolean): String {
        val cards = cards(context)
        val now = System.currentTimeMillis()
        val old = cards[char] ?: Card(now, 0.0, 2.5, 0, today())
        val updated = if (known) {
            val interval = nextInterval(old)
            old.copy(
                due = now + (interval * DAY).roundToLong(),
                intervalDays = interval,
                ease = min(3.0, old.ease + 0.05),
                reps = old.reps + 1,
            )
        } else {
            old.copy(due = now + 10 * MINUTE, intervalDays = 0.0, ease = max(1.3, old.ease - 0.2), reps = old.reps + 1)
        }
        cards[char] = updated
        if (known) app.vplusstudio.kanjilink.RatingPrompt.bump(context, "known")
        save(context, cards)
        touchStreak(context)
        return if (known) formatDays(context, updated.intervalDays) else context.getString(R.string.time_10_min)
    }

    /** Due kanji for an in-app review session, oldest first. */
    @Synchronized
    fun dueList(context: Context): List<Kanji> {
        val prefs = Prefs(context)
        val cards = cards(context)
        val now = System.currentTimeMillis()
        return studyPath(context, prefs)
            .mapNotNull { k -> cards[k.char]?.takeIf { it.due <= now }?.let { k to it.due } }
            .sortedBy { it.second }
            .map { it.first }
    }

    private fun touchStreak(context: Context) {
        val prefs = Prefs(context)
        val t = today()
        when (prefs.lastActiveDay) {
            t -> return
            t - 1 -> prefs.streak = prefs.streak + 1
            else -> prefs.streak = 1
        }
        prefs.lastActiveDay = t
    }
}
