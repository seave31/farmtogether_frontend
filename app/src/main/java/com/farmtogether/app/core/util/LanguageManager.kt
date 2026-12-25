package com.farmtogether.app.core.util

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.farmtogether.app.core.ui.components.AppLanguage

object LanguageManager {
    private const val KEY_LANGUAGE = "language"

    private var preferences: SharedPreferences? = null
    private var language by mutableStateOf(AppLanguage.ENGLISH)

    /** Remembered on the phone, so it is still known after a restart and for reminders in the background. */
    var currentLanguage: AppLanguage
        get() = language
        set(value) {
            language = value
            preferences?.edit { putString(KEY_LANGUAGE, value.name) }
        }

    /** Restores the language chosen earlier. Called once, when the app starts. */
    fun init(context: Context) {
        val saved = context.getSharedPreferences("settings", Context.MODE_PRIVATE).also { preferences = it }
        language = AppLanguage.entries.find { it.name == saved.getString(KEY_LANGUAGE, null) } ?: AppLanguage.ENGLISH
    }

    fun getString(en: String, km: String): String {
        return if (currentLanguage == AppLanguage.KHMER) km else en
    }
}
