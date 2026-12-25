package com.farmtogether.app.feature.reminder.presentation

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** The hour of the day at which reminders are shown. Android may run them somewhat later to save battery. */
private const val REMINDER_HOUR = 7

/** The next time it is [REMINDER_HOUR] o'clock after [now]. */
fun nextReminderTime(now: Calendar = Calendar.getInstance()): Long
{
    val next = now.clone() as Calendar
    next.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
    next.set(Calendar.MINUTE, 0)
    next.set(Calendar.SECOND, 0)
    next.set(Calendar.MILLISECOND, 0)
    if(next <= now) next.add(Calendar.DAY_OF_MONTH, 1)
    return next.timeInMillis
}

/** Runs [ReminderWorker] every morning, also after the phone restarts. */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
)
{
    /** Does nothing when it is already scheduled. */
    fun start() = enqueue(ExistingPeriodicWorkPolicy.KEEP)

    /** Called after each run, because "every 24 hours" alone would slowly drift away from the morning. */
    fun scheduleNext() = enqueue(ExistingPeriodicWorkPolicy.UPDATE)

    fun stop()
    {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private fun enqueue(policy: ExistingPeriodicWorkPolicy)
    {
        val request = PeriodicWorkRequest.Builder(ReminderWorker::class.java, 24, TimeUnit.HOURS)
            .setNextScheduleTimeOverride(nextReminderTime())
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
    }

    private companion object
    {
        const val WORK_NAME = "daily_reminders"
    }
}
