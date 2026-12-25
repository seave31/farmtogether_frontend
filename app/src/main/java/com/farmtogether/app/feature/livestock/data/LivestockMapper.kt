package com.farmtogether.app.feature.livestock.data

import com.farmtogether.app.feature.livestock.data.dto.AnimalDto
import com.farmtogether.app.feature.livestock.data.dto.AnimalSexDto
import com.farmtogether.app.feature.livestock.data.dto.AnimalStatusDto
import com.farmtogether.app.feature.livestock.data.dto.HealthRecordDto
import com.farmtogether.app.feature.livestock.data.dto.HealthTypeDto
import com.farmtogether.app.feature.livestock.data.dto.ProductionLogDto
import com.farmtogether.app.feature.livestock.data.dto.ProductionTypeDto
import com.farmtogether.app.feature.livestock.data.dto.SaveAnimalRequest
import com.farmtogether.app.feature.livestock.data.dto.SaveHealthRecordRequest
import com.farmtogether.app.feature.livestock.data.dto.SaveProductionLogRequest
import com.farmtogether.app.feature.livestock.data.dto.SpeciesDto
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalSex
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.domain.model.Species

fun AnimalDto.toDomain(): Animal = Animal(
    id = id,
    farmId = farmId,
    species = Species.valueOf(species.name),
    breed = breed,
    tag = tag,
    quantity = quantity,
    sex = sex?.let { AnimalSex.valueOf(it.name) },
    bornOn = bornOn,
    status = AnimalStatus.valueOf(status.name),
)

fun AnimalInput.toRequest(): SaveAnimalRequest = SaveAnimalRequest(
    species = SpeciesDto.valueOf(species.name),
    breed = breed,
    tag = tag,
    quantity = quantity,
    sex = sex?.let { AnimalSexDto.valueOf(it.name) },
    bornOn = bornOn,
    status = AnimalStatusDto.valueOf(status.name),
)

fun HealthRecordDto.toDomain(): HealthRecord = HealthRecord(
    id = id,
    type = HealthType.valueOf(type.name),
    doneOn = doneOn,
    nextDue = nextDue,
    notes = notes,
)

/** Null when the record has no next date or no animal, which the health-due list never sends. */
fun HealthRecordDto.toDueCare(): DueCare?
{
    return DueCare(
        recordId = id,
        animalId = animalId,
        species = Species.valueOf((animal ?: return null).species.name),
        tag = animal.tag,
        type = HealthType.valueOf(type.name),
        dueOn = nextDue ?: return null,
    )
}

fun HealthInput.toRequest(): SaveHealthRecordRequest =
    SaveHealthRecordRequest(HealthTypeDto.valueOf(type.name), doneOn, nextDue, notes)

fun ProductionLogDto.toDomain(): ProductionLog =
    ProductionLog(id, ProductionType.valueOf(type.name), quantity, unit, loggedOn)

fun ProductionInput.toRequest(): SaveProductionLogRequest =
    SaveProductionLogRequest(ProductionTypeDto.valueOf(type.name), quantity, unit, loggedOn)
