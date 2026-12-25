package com.farmtogether.app.feature.livestock.presentation.components

import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.daysBetween
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalSex
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.domain.model.Species

fun Species.displayName(): String = when (this) {
    Species.CATTLE -> LanguageManager.getString("Cattle", "គោ")
    Species.BUFFALO -> LanguageManager.getString("Buffalo", "ក្របី")
    Species.PIG -> LanguageManager.getString("Pig", "ជ្រូក")
    Species.CHICKEN -> LanguageManager.getString("Chicken", "មាន់")
    Species.DUCK -> LanguageManager.getString("Duck", "ទា")
    Species.GOAT -> LanguageManager.getString("Goat", "ពពែ")
    Species.FISH -> LanguageManager.getString("Fish", "ត្រី")
    Species.OTHER -> LanguageManager.getString("Other", "ផ្សេងៗ")
}

fun AnimalStatus.displayName(): String = when (this) {
    AnimalStatus.ACTIVE -> LanguageManager.getString("Active", "កំពុងចិញ្ចឹម")
    AnimalStatus.SOLD -> LanguageManager.getString("Sold", "បានលក់")
    AnimalStatus.DEAD -> LanguageManager.getString("Dead", "ងាប់")
}

fun AnimalSex.displayName(): String = when (this) {
    AnimalSex.FEMALE -> LanguageManager.getString("Female", "ញី")
    AnimalSex.MALE -> LanguageManager.getString("Male", "ឈ្មោល")
}

fun HealthType.displayName(): String = when (this) {
    HealthType.VACCINE -> LanguageManager.getString("Vaccine", "វ៉ាក់សាំង")
    HealthType.TREATMENT -> LanguageManager.getString("Treatment", "ព្យាបាល")
    HealthType.CHECKUP -> LanguageManager.getString("Checkup", "ពិនិត្យសុខភាព")
}

fun ProductionType.displayName(): String = when (this) {
    ProductionType.EGGS -> LanguageManager.getString("Eggs", "ស៊ុត")
    ProductionType.MILK -> LanguageManager.getString("Milk", "ទឹកដោះ")
    ProductionType.WEIGHT -> LanguageManager.getString("Weight", "ទម្ងន់")
}

/** The units the app saves are translated; any other is shown as it is. */
fun unitName(unit: String): String = when (unit) {
    "eggs" -> LanguageManager.getString("eggs", "គ្រាប់")
    "L" -> LanguageManager.getString("L", "លីត្រ")
    "kg" -> LanguageManager.getString("kg", "គីឡូក្រាម")
    else -> unit
}

/** "Batch A", or "Chicken" when the animal has no tag. */
fun Animal.displayName(): String = tag ?: species.displayName()

/** "Chicken · Local breed · 120 head"; the species is left out when it is already the name. */
fun Animal.summary(): String = listOfNotNull(
    species.displayName().takeIf { tag != null },
    breed,
    LanguageManager.getString("$quantity head", "$quantity ក្បាល")
).joinToString(" · ")

/** "3 months", or null when the birth date isn't known. */
fun Animal.age(now: String = today()): String? {
    val days = daysBetween(bornOn ?: return null, now).coerceAtLeast(0)
    return when {
        days < 60 -> LanguageManager.getString(if (days == 1) "1 day" else "$days days", "$days ថ្ងៃ")
        days < 730 -> LanguageManager.getString("${days / 30} months", "${days / 30} ខែ")
        else -> LanguageManager.getString("${days / 365} years", "${days / 365} ឆ្នាំ")
    }
}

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
