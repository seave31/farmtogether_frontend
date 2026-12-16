package com.example.farmtogether.ui.utils

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.farmtogether.ui.components.AppLanguage

object LanguageManager {
    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)

    fun getString(en: String, km: String): String {
        return if (currentLanguage == AppLanguage.KHMER) km else en
    }
}
