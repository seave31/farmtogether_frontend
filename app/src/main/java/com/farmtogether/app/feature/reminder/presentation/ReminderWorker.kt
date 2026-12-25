package com.farmtogether.app.feature.reminder.presentation

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.reminder.domain.model.dueOn
import com.farmtogether.app.feature.reminder.domain.repository.ReminderRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.withTimeoutOrNull

/** Longer than this isn't worth waiting for: the saved dates are nearly always right. */
private const val REFRESH_TIMEOUT_MS = 30_000L

/** Shows what is due today. Also works offline, with the dates saved when the app was last used. */
class ReminderWorker(context: Context, parameters: WorkerParameters): CoroutineWorker(context, parameters)
{
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies
    {
        fun reminderRepository(): ReminderRepository
        fun reminderNotifier(): ReminderNotifier
        fun reminderScheduler(): ReminderScheduler
    }

    override suspend fun doWork(): Result
    {
        val dependencies = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)
        val repository = dependencies.reminderRepository()

        // Something may have been marked as done on another phone
        withTimeoutOrNull(REFRESH_TIMEOUT_MS) { repository.refresh() }
        dependencies.reminderNotifier().show(repository.getSaved().dueOn(today()))
        dependencies.reminderScheduler().scheduleNext()
        return Result.success()
    }
}
