package com.farmtogether.app.feature.crop.data

import com.farmtogether.app.feature.crop.data.dto.ActivityTypeDto
import com.farmtogether.app.feature.crop.data.dto.CropActivityDto
import com.farmtogether.app.feature.crop.data.dto.CropDto
import com.farmtogether.app.feature.crop.data.dto.HarvestDto
import com.farmtogether.app.feature.crop.data.dto.HarvestUnitDto
import com.farmtogether.app.feature.crop.data.dto.PlantingDto
import com.farmtogether.app.feature.crop.data.dto.PlantingStatusDto
import com.farmtogether.app.feature.crop.data.dto.SaveActivityRequest
import com.farmtogether.app.feature.crop.data.dto.SaveHarvestRequest
import com.farmtogether.app.feature.crop.data.dto.SavePlantingRequest
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.CropCategory
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus

fun CropDto.toDomain(): Crop = Crop(id, nameEn, nameKm, CropCategory.valueOf(category.name), growDays)

fun PlantingDto.toDomain(): Planting = Planting(
    id = id,
    plotName = plot.name,
    crop = crop.toDomain(),
    plantedOn = plantedOn,
    harvestDue = harvestDue,
    status = PlantingStatus.valueOf(status.name),
)

fun PlantingDto.toHistory(): PlantingHistory =
    PlantingHistory(toDomain(), activities.map { it.toDomain() }, harvests.map { it.toDomain() })

fun PlantingInput.toRequest(): SavePlantingRequest =
    SavePlantingRequest(cropId, plantedOn, harvestDue, PlantingStatusDto.valueOf(status.name))

fun CropActivityDto.toDomain(): CropActivity = CropActivity(id, ActivityType.valueOf(type.name), doneOn, notes)

fun ActivityInput.toRequest(): SaveActivityRequest =
    SaveActivityRequest(ActivityTypeDto.valueOf(type.name), doneOn, notes)

fun HarvestDto.toDomain(): Harvest = Harvest(id, harvestedOn, quantity, HarvestUnit.valueOf(unit.name))

fun HarvestInput.toRequest(): SaveHarvestRequest =
    SaveHarvestRequest(harvestedOn, quantity, HarvestUnitDto.valueOf(unit.name))
