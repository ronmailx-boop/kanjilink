package app.vplusstudio.kanjilink

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.vplusstudio.kanjilink.data.KanjiRepository
import app.vplusstudio.kanjilink.data.Prefs
import app.vplusstudio.kanjilink.data.Study
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class StudyTest {
    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        Prefs(ctx).apply { startLevel = 5; newPerDay = 3; currentKanji = null }
    }

    @Test
    fun dataLoadsAllLevels() {
        val all = KanjiRepository.all(ctx)
        assertEquals(2211, all.size)
        assertEquals(79, all.count { it.level == 5 })
        assertTrue(KanjiRepository.dataVersion.isNotEmpty())
        assertEquals(2211, KanjiRepository.path(ctx, 5).size) // N5 start = whole path N5..N1
        assertEquals(2211 - 79, KanjiRepository.path(ctx, 4).size)
        assertEquals("まな(ぶ)", KanjiRepository.byChar(ctx, "学")!!.kun.first())
    }

    @Test
    fun newKanjiRespectDailyLimitThenRefresherIsShown() {
        val seen = (1..3).map { Study.advance(ctx).char }
        assertEquals(3, seen.toSet().size) // three different new kanji, N5 order
        assertEquals("日", seen[0])
        assertEquals(3, Study.stats(ctx).newToday)
        val fourth = Study.advance(ctx)
        assertTrue(fourth.char in seen) // allowance used: shows an introduced kanji
        val st = Study.stats(ctx)
        assertEquals(5, st.level)
        assertEquals(3, st.learned)
        assertEquals(79, st.total)
    }

    @Test
    fun answersScheduleReviewsAndStreak() {
        val k = Study.advance(ctx)
        Study.answer(ctx, k.char, known = true)
        val card = Study.cards(ctx)[k.char]!!
        assertTrue(card.due > System.currentTimeMillis() + 23 * 3_600_000L)
        assertEquals(1, Study.stats(ctx).streak)

        Study.answer(ctx, k.char, known = false)
        val again = Study.cards(ctx)[k.char]!!
        assertTrue(again.due < System.currentTimeMillis() + 11 * 60_000L)
        assertTrue(again.ease < card.ease)
        assertEquals(1, Study.stats(ctx).streak) // same day: no double count
    }

    /**
     * Review 15.12.2026 (realme C21-Y, Android 11): 日 stayed for 3 days. The kanji changed only when the
     * background worker ran, which the phone's battery saver stopped. Now it rotates by elapsed time,
     * whenever the app is opened or the widget updates.
     */
    @Test
    fun rotatesByElapsedTimeWithoutTheWorker() {
        val p = Prefs(ctx).apply { onboarded = true; intervalHours = 3; currentSince = 0L }
        val hour = 3_600_000L
        val first = Study.current(ctx)
        assertEquals("日", first.char)
        val t0 = p.currentSince
        assertTrue(t0 > 0L)
        assertEquals(null, Study.rotateIfDue(ctx, now = t0 + 2 * hour)) // not yet
        val second = Study.rotateIfDue(ctx, now = t0 + 3 * hour)
        assertTrue(second != null && second.char != "日")
        assertEquals(second!!.char, Study.current(ctx).char)
        // Three days without the worker: the first check after that still moves on.
        assertTrue(Study.rotateIfDue(ctx, now = System.currentTimeMillis() + 72 * hour) != null)
        // The worker may run a little early (periodic work drifts).
        val t1 = p.currentSince
        assertEquals(null, Study.rotateIfDue(ctx, now = t1 + 2 * hour, slackMs = 20 * 60_000L))
        assertTrue(Study.rotateIfDue(ctx, now = t1 + 3 * hour - 10 * 60_000L, slackMs = 20 * 60_000L) != null)
        // A shorter interval in Settings applies at once.
        val t2 = p.currentSince
        p.intervalHours = 1
        assertTrue(Study.rotateIfDue(ctx, now = t2 + hour) != null)
        assertEquals(hour, Study.msUntilRotation(ctx, now = p.currentSince))
        // Upgrading from 0.3.1 or earlier (no timestamp saved): rotates at the first check.
        p.currentSince = 0L
        assertTrue(Study.rotateIfDue(ctx) != null)
        // Before onboarding nothing rotates.
        p.onboarded = false
        p.currentSince = 0L
        assertEquals(null, Study.rotateIfDue(ctx))
        p.intervalHours = 3
    }

    @Test
    fun dueCardComesFirstAndNotTheSameTwiceInARow() {
        val a = Study.advance(ctx)
        Study.answer(ctx, a.char, known = false) // due in 10 min, not yet
        val b = Study.advance(ctx)
        assertNotEquals(a.char, b.char)
    }

    @Test
    fun previewMatchesAnswerAndGrows() {
        val k = Study.advance(ctx)
        assertTrue(Study.isNew(ctx, k.char))
        assertEquals("10 min" to "1 day", Study.preview(ctx, k.char))
        assertEquals("1 day", Study.answer(ctx, k.char, known = true))
        assertTrue(!Study.isNew(ctx, k.char))
        val next = Study.preview(ctx, k.char).second
        assertEquals(next, Study.answer(ctx, k.char, known = true)) // 1 day * 2.55 -> "3 days"
        assertEquals("3 days", next)
        assertEquals("10 min", Study.answer(ctx, k.char, known = false))
    }

    /** Spanish phone: durations come from values-es, and the bundled data has Spanish, French and Portuguese meanings. */
    @Test
    @Config(qualifiers = "es")
    fun spanishDurationsAndTranslatedMeanings() {
        assertEquals("1 día", Study.formatDays(ctx, 1.0))
        assertEquals("3 días", Study.formatDays(ctx, 3.0))
        assertEquals("2 semanas", Study.formatDays(ctx, 14.0))
        val all = KanjiRepository.all(ctx)
        for (lang in KanjiRepository.MEANING_LANGS) {
            assertTrue("no $lang meanings", all.any { it.translatedMeanings[lang]?.isNotEmpty() == true })
        }
        assertTrue(KanjiRepository.byChar(ctx, "日")!!.translatedMeanings["es"]!!.isNotEmpty())
    }

    @Test
    fun radicalBookkeepingMeaningsRemoved() {
        val one = KanjiRepository.byChar(ctx, "一")!!
        assertEquals(listOf("one"), one.meanings)
    }

    @Test
    fun freeUsersGetN5PlusATasteOfEveryLevelProGetsEverything() {
        val p = Prefs(ctx)
        p.isPro = false
        p.startLevel = 5
        val free = Study.studyPath(ctx)
        assertEquals(79 + 4 * Study.FREE_TASTE, free.size)
        assertEquals(79, free.count { it.level == 5 })
        for (level in 1..4) assertEquals(Study.FREE_TASTE, free.count { it.level == level })
        // The taste is the first (most frequent) kanji of each level, in study order.
        val n4 = KanjiRepository.all(ctx).filter { it.level == 4 }
        assertEquals(n4.take(Study.FREE_TASTE), free.filter { it.level == 4 })
        // A free user may start at a higher level: the taste of that level and the harder ones.
        p.startLevel = 3
        assertEquals(3 * Study.FREE_TASTE, Study.studyPath(ctx).size)
        assertTrue(Study.studyPath(ctx).all { it.level <= 3 })
        p.isPro = true
        p.startLevel = 5
        assertEquals(2211, Study.studyPath(ctx).size)
        p.startLevel = 3
        assertEquals(367 + 367 + 1232, Study.studyPath(ctx).size)
        p.isPro = false
        p.startLevel = 5
    }

    @Test
    fun freeLevelCompleteAfterAllFreeKanji() {
        val p = Prefs(ctx).apply { isPro = false; newPerDay = 200 }
        assertTrue(!Study.freeLevelComplete(ctx))
        repeat(79) { Study.advance(ctx) }
        assertTrue(!Study.freeLevelComplete(ctx)) // the N4-N1 taste is still ahead
        repeat(4 * Study.FREE_TASTE) { Study.advance(ctx) }
        assertTrue(Study.freeLevelComplete(ctx))
        p.isPro = true
        assertTrue(!Study.freeLevelComplete(ctx))
        p.isPro = false
    }

    @Test
    fun exampleWordsAreCommonAndUseTheKanji() {
        val all = KanjiRepository.all(ctx)
        val gaku = KanjiRepository.byChar(ctx, "学")!!
        assertTrue(gaku.examples.any { it.word == "学校" && it.reading == "がっこう" && it.meaning == "school" })
        // Every N5 kanji has examples, each containing the kanji, at most three, no repeated reading.
        for (k in all.filter { it.level == 5 }) assertTrue(k.char, k.examples.isNotEmpty())
        for (k in all) {
            assertTrue(k.examples.size <= 3)
            assertEquals(k.examples.size, k.examples.map { it.reading }.toSet().size)
            for (e in k.examples) {
                assertTrue(e.word, k.char in e.word)
                assertTrue(e.word, e.reading.isNotEmpty() && e.romaji.isNotEmpty() && e.meaning.isNotEmpty())
            }
        }
        assertTrue(all.count { it.examples.isNotEmpty() } > 1900)
    }

    @Test
    fun spokenReadingDropsMarkers() {
        assertEquals("まなぶ", app.vplusstudio.kanjilink.ui.Speaker.spoken("まな(ぶ)"))
        assertEquals("じん", app.vplusstudio.kanjilink.ui.Speaker.spoken("-じん"))
    }

    @Test
    fun listenReadsEachReadingSeparatelyOnce() {
        val parts = app.vplusstudio.kanjilink.ui.Speaker.listenParts(
            listOf("ガク", "-ガク", "コウ"), listOf("まな(ぶ)", "まな.ぶ"),
        )
        assertEquals(listOf("ガク", "まなぶ"), parts)
    }

    @Test
    fun readingLineSkipsRepeatedForms() {
        assertEquals("スイ sui · みず mizu", KanjiRepository.byChar(ctx, "水")!!.readingLine)
    }

    @Test
    fun reviewUnlockGivesProWithoutPurchase() {
        val p = Prefs(ctx)
        p.playPro = false
        p.reviewUnlock = true
        assertTrue(p.isPro)
        assertEquals(2211, Study.studyPath(ctx).size)
        p.reviewUnlock = false
        assertTrue(!p.isPro)
    }

    @Test
    fun kanjiStyleDefaultsToSans() {
        assertEquals(0, Prefs(ctx).kanjiStyle)
    }

    @Test
    fun quietHoursWrapMidnight() {
        val p = Prefs(ctx).apply { quietStart = 22; quietEnd = 8 }
        assertTrue(p.isQuietHour(23))
        assertTrue(p.isQuietHour(3))
        assertTrue(!p.isQuietHour(12))
    }
}
