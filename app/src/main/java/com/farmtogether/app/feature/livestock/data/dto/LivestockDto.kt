package com.farmtogether.app.feature.livestock.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The constants have the same names as those of the domain enums; only the JSON is lowercase.

@Serializable
enum class SpeciesDto
{
    @SerialName("cattle") CATTLE,
    @SerialName("buffalo") BUFFALO,
    @SerialName("pig") PIG,
    @SerialName("chicken") CHICKEN,
    @SerialName("duck") DUCK,
    @SerialName("goat") GOAT,
    @SerialName("fish") FISH,
    @SerialName("other") OTHER,
}

@Serializable
enum class AnimalSexDto
{
    @SerialName("female") FEMALE,
    @SerialName("male") MALE,
}

@Serializable
enum class AnimalStatusDto
{
    @SerialName("active") ACTIVE,
    @SerialName("sold") SOLD,
    @SerialName("dead") DEAD,
}

@Serializable
enum class HealthTypeDto
{
    @SerialName("vaccine") VACCINE,
    @SerialName("treatment") TREATMENT,
    @SerialName("checkup") CHECKUP,
}

@Serializable
enum class ProductionTypeDto
{
    @SerialName("eggs") EGGS,
    @SerialName("milk") MILK,
    @SerialName("weight") WEIGHT,
}

@Serializable
data class AnimalDto(
    val id: String,
    val farmId: String,
    val species: SpeciesDto,
    val breed: String? = null,
    val tag: String? = null,
    val quantity: Int,
    val sex: AnimalSexDto? = null,
    val bornOn: String? = null,
    val status: AnimalStatusDto,
)

/** [animal] is only sent by `GET farms/:farmId/health-due`. */
@Serializable
data class HealthRecordDto(
    val id: String,
    val animalId: String,
    val type: HealthTypeDto,
    val doneOn: String,
    val nextDue: String? = null,
    val notes: String? = null,
    val animal: AnimalRefDto? = null,
)

@Serializable
data class AnimalRefDto(val id: String, val species: SpeciesDto, val tag: String? = null)

@Serializable
data class ProductionLogDto(
    val id: String,
    val type: ProductionTypeDto,
    val quantity: Double,
    val unit: String,
    val loggedOn: String,
)
