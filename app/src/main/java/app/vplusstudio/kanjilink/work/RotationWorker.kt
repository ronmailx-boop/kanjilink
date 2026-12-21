package app.vplusstudio.kanjilink.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.vplusstudio.kanjilink.data.Prefs
import app.vplusstudio.kanjilink.data.Study
import java.util.concurrent.TimeUnit

/** Every N hours: move to the next kanji and refresh notification, lock screen and widget. */
class RotationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Skips when the app or the widget already rotated recently (they catch up on their own).
        val next = Study.rotateIfDue(applicationContext, slackMs = SLACK_MS) ?: return Result.success()
        Outputs.refreshAll(applicationContext, next, notify = true)
        return Result.success()
    }

    companion object {
        private const val NAME = "kanji-rotation"
        private const val SLACK_MS = 20 * 60_000L

        /**
         * Call after onboarding, at every app start (KEEP: a no-op when already scheduled, but restores
         * the work after a backup restore or when the phone dropped it) and when the interval changes.
         */
        fun schedule(context: Context, replace: Boolean = false) {
            val hours = Prefs(context).intervalHours.toLong().coerceAtLeast(1)
            val firstRunMs = Study.msUntilRotation(context).coerceAtLeast(15 * 60_000L)
            val req = PeriodicWorkRequestBuilder<RotationWorker>(hours, TimeUnit.HOURS)
                .setInitialDelay(firstRunMs, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                NAME,
                if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                req,
            )
        }
    }
}
