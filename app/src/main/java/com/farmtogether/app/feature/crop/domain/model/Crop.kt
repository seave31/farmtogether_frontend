package com.farmtogether.app.feature.crop.domain.model

enum class CropCategory { RICE, VEGETABLE, FRUIT, OTHER }

enum class PlantingStatus { GROWING, HARVESTED, FAILED }

enum class ActivityType { WATER, FERTILIZE, SPRAY, WEED, OTHER }

enum class HarvestUnit { KG, TON }

/** A kind of crop from the list that all farmers share. */
data class Crop(
    val id: String,
    val nameEn: String,
    val nameKm: String,
    val category: CropCategory,
    /** Days from planting to harvest; null for crops that keep producing for years. */
    val growDays: Int?,
)

/** One crop on one plot for one season. Dates are "YYYY-MM-DD". */
data class Planting(
    val id: String,
    val plotName: String,
    val crop: Crop,
    val plantedOn: String,
    val harvestDue: String?,
    val status: PlantingStatus,
)

/** What the user fills in for a planting. */
data class PlantingInput(
    val cropId: String,
    val plantedOn: String,
    val harvestDue: String?,
    val status: PlantingStatus,
)

data class CropActivity(val id: String, val type: ActivityType, val doneOn: String, val notes: String?)

data class ActivityInput(val type: ActivityType, val doneOn: String, val notes: String?)

data class Harvest(val id: String, val harvestedOn: String, val quantity: Double, val unit: HarvestUnit)

data class HarvestInput(val harvestedOn: String, val quantity: Double, val unit: HarvestUnit)

/** A planting with everything that was done and harvested, newest first. */
data class PlantingHistory(
    val planting: Planting,
    val activities: List<CropActivity>,
    val harvests: List<Harvest>,
)
{
    val harvestedKg: Double get() = harvests.sumOf { if(it.unit == HarvestUnit.TON) it.quantity * 1000 else it.quantity }
}
