package com.farmtogether.app.core.util

/** A bilingual message. Read [text] in a composable so it follows the selected language. */
data class UiText(val en: String, val km: String)
{
    val text: String get() = LanguageManager.getString(en, km)
}
