package com.farmtogether.app.feature.reminder.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.feature.reminder.domain.model.Reminder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Keeps reminders in the same store as the tokens, so that they are gone as soon as the session ends. */
@Singleton
class ReminderStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
)
{
    suspend fun save(reminders: List<Reminder>)
    {
        dataStore.edit {
            // The user may have signed out while the reminders were loading
            if(it[TokenStore.KEY_ACCESS_TOKEN] != null) it[KEY_REMINDERS] = json.encodeToString(reminders)
        }
    }

    suspend fun get(): List<Reminder>
    {
        val saved = dataStore.data.first()[KEY_REMINDERS] ?: return emptyList()
        return try
        {
            json.decodeFromString(saved)
        }
        catch(_: SerializationException)
        {
            // Saved by another version of the app; the next refresh replaces it
            emptyList()
        }
    }

    private companion object
    {
        val KEY_REMINDERS = stringPreferencesKey("reminders")
    }
}
