package com.farmtogether.app.feature.crop.presentation.components

import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.dueText
import com.farmtogether.app.core.util.formatMoney
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus

fun Crop.displayName(): String = LanguageManager.getString(nameEn, nameKm)

fun PlantingStatus.displayName(): String = when (this) {
    PlantingStatus.GROWING -> LanguageManager.getString("Growing", "កំពុងលូតលាស់")
    PlantingStatus.HARVESTED -> LanguageManager.getString("Harvested", "ប្រមូលផលរួច")
    PlantingStatus.FAILED -> LanguageManager.getString("Failed", "ខូចខាត")
}

fun ActivityType.displayName(): String = when (this) {
    ActivityType.WATER -> LanguageManager.getString("Watering", "ស្រោចទឹក")
    ActivityType.FERTILIZE -> LanguageManager.getString("Fertilizing", "ដាក់ជី")
    ActivityType.SPRAY -> LanguageManager.getString("Spraying", "បាញ់ថ្នាំ")
    ActivityType.WEED -> LanguageManager.getString("Weeding", "ដកស្មៅ")
    ActivityType.OTHER -> LanguageManager.getString("Other", "ផ្សេងៗ")
}

fun HarvestUnit.displayName(): String = when (this) {
    HarvestUnit.KG -> LanguageManager.getString("kg", "គីឡូក្រាម")
    HarvestUnit.TON -> LanguageManager.getString("ton", "តោន")
}

fun Harvest.amountText(): String = formatMoney(quantity, "") + " " + unit.displayName()

/** "Harvest in 5 days" and the like while it grows; afterwards how the season ended. */
fun Planting.summary(now: String = today()): String = when {
    status != PlantingStatus.GROWING -> status.displayName()
    harvestDue == null -> LanguageManager.getString("Growing", "កំពុងលូតលាស់")
    else -> LanguageManager.getString("Harvest: ", "ប្រមូលផល៖ ") + dueText(harvestDue, now).lowercase()
}
