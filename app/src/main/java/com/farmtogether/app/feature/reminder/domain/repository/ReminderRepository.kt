package com.farmtogether.app.feature.reminder.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.reminder.domain.model.Reminder

/** Dates of care and harvests, kept on the phone so that reminders work without a connection. */
interface ReminderRepository
{
    /** Gets the current dates from the server. The saved ones stay when that fails. */
    suspend fun refresh(): ApiResult<Unit>

    /** The saved reminders; empty when nobody is signed in. */
    suspend fun getSaved(): List<Reminder>
}
