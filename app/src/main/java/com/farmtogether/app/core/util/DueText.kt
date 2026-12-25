package com.farmtogether.app.core.util

/** "Overdue by 3 days", "Today", "Tomorrow" or "In 5 days". */
fun dueText(dueOn: String, now: String = today()): String {
    val days = daysBetween(now, dueOn)
    return when {
        days < -1 -> LanguageManager.getString("Overdue by ${-days} days", "ហួសកំណត់ ${-days} ថ្ងៃ")
        days == -1 -> LanguageManager.getString("Overdue by 1 day", "ហួសកំណត់ 1 ថ្ងៃ")
        days == 0 -> LanguageManager.getString("Today", "ថ្ងៃនេះ")
        days == 1 -> LanguageManager.getString("Tomorrow", "ថ្ងៃស្អែក")
        else -> LanguageManager.getString("In $days days", "ក្នុង $days ថ្ងៃទៀត")
    }
}
