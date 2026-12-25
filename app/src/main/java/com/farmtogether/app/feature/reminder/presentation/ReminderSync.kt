package com.farmtogether.app.feature.reminder.presentation

import com.farmtogether.app.core.di.ApplicationScope
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.core.session.SessionState
import com.farmtogether.app.feature.reminder.domain.repository.ReminderRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Turns reminders on and off with the session, and keeps their dates up to date while the app is used. */
@Singleton
class ReminderSync @Inject constructor(
    private val sessionManager: SessionManager,
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
    private val notifier: ReminderNotifier,
    @ApplicationScope private val scope: CoroutineScope,
)
{
    private var job: Job? = null

    init
    {
        scope.launch {
            sessionManager.state.collect {
                when(it)
                {
                    SessionState.Unknown   -> Unit
                    SessionState.LoggedIn  ->
                    {
                        scheduler.start()
                        sync()
                    }
                    SessionState.LoggedOut ->
                    {
                        scheduler.stop()
                        notifier.cancel()
                    }
                }
            }
        }
    }

    /** Saves the current dates in the background. Without a connection the known ones stay. */
    @Synchronized
    fun sync()
    {
        if(sessionManager.state.value != SessionState.LoggedIn) return
        job?.cancel()
        job = scope.launch { repository.refresh() }
    }
}
