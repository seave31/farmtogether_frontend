package com.farmtogether.app.feature.reminder.presentation

import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.dueText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.livestock.presentation.components.displayName
import com.farmtogether.app.feature.reminder.domain.model.Reminder

/** "Vaccine · Batch A" or "Harvest · Rice (North field)". */
fun Reminder.displayName(): String = when (this) {
    is Reminder.Care -> type.displayName() + " · " + (tag ?: species.displayName())
    is Reminder.Harvest -> LanguageManager.getString("Harvest · $cropEn ($plotName)", "ប្រមូលផល · $cropKm ($plotName)")
}

data class ReminderText(
    val title: String,
    val text: String,
    /** One line for each reminder; empty when there is only one, which the title already names. */
    val lines: List<String>
)

/** What the notification says about [reminders], of which there is at least one. */
fun reminderText(reminders: List<Reminder>, now: String = today()): ReminderText {
    val single = reminders.singleOrNull()
    if (single != null) return ReminderText(single.displayName(), dueText(single.dueOn, now), emptyList())
    return ReminderText(
        title = LanguageManager.getString("${reminders.size} things to do", "មានកិច្ចការ ${reminders.size} ត្រូវធ្វើ"),
        text = reminders.joinToString(", ") { it.displayName() },
        lines = reminders.map { it.displayName() + " – " + dueText(it.dueOn, now) }
    )
}
