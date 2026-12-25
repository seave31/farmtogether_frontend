package com.farmtogether.app.feature.livestock.domain.model

enum class Species { CATTLE, BUFFALO, PIG, CHICKEN, DUCK, GOAT, FISH, OTHER }

enum class AnimalSex { FEMALE, MALE }

enum class AnimalStatus { ACTIVE, SOLD, DEAD }

enum class HealthType { VACCINE, TREATMENT, CHECKUP }

enum class ProductionType { EGGS, MILK, WEIGHT }

/** One animal, or a flock or herd that is kept together. Dates are "YYYY-MM-DD". */
data class Animal(
    val id: String,
    val farmId: String,
    val species: Species,
    val breed: String?,
    /** Ear tag, name or batch. */
    val tag: String?,
    val quantity: Int,
    val sex: AnimalSex?,
    val bornOn: String?,
    val status: AnimalStatus,
)

/** What the user fills in for an animal. */
data class AnimalInput(
    val species: Species,
    val breed: String?,
    val tag: String?,
    val quantity: Int,
    val sex: AnimalSex?,
    val bornOn: String?,
    val status: AnimalStatus,
)

data class HealthRecord(
    val id: String,
    val type: HealthType,
    val doneOn: String,
    /** When it has to be done again. It stays due until this is cleared. */
    val nextDue: String?,
    val notes: String?,
)

data class HealthInput(val type: HealthType, val doneOn: String, val nextDue: String?, val notes: String?)

/** Care that is coming up or overdue: the [HealthRecord] whose next date it is, and the animal it is for. */
data class DueCare(
    val recordId: String,
    val animalId: String,
    val species: Species,
    val tag: String?,
    val type: HealthType,
    val dueOn: String,
)

data class ProductionLog(
    val id: String,
    val type: ProductionType,
    val quantity: Double,
    val unit: String,
    val loggedOn: String,
)

data class ProductionInput(val type: ProductionType, val quantity: Double, val unit: String, val loggedOn: String)
