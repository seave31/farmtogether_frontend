package com.farmtogether.app.core.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmtogether.app.core.ui.components.AppLanguage

object LanguageManager {
    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)

    fun getString(en: String, km: String): String {
        return if (currentLanguage == AppLanguage.KHMER) km else en
    }
}
