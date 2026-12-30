package com.farmtogether.app.core.navigation

import kotlinx.serialization.Serializable

// Signed out
@Serializable data object AuthGraph
@Serializable data object WelcomeRoute
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

// Signed in
@Serializable data object MainGraph
/** The first farm, right after registering. */
@Serializable data object FarmSetupRoute
@Serializable data object HomeRoute
@Serializable data object LivestockRoute
@Serializable data object MoneyRoute
@Serializable data object CommunityRoute
@Serializable data object ProfileRoute
@Serializable data object FarmListRoute
@Serializable data class FarmDetailRoute(val farmId: String)

/** Creates a farm, or edits [farmId]. */
@Serializable data class FarmFormRoute(val farmId: String? = null)

/** Creates a plot on [farmId], or edits [plotId]. */
@Serializable data class PlotFormRoute(val farmId: String, val plotId: String? = null)

/** Adds a transaction, to [farmId] unless the user picks another farm, or edits [transactionId]. */
@Serializable data class TransactionFormRoute(val farmId: String? = null, val transactionId: String? = null)

@Serializable data class AnimalDetailRoute(val animalId: String)

/** Adds animals to [farmId], or edits [animalId]. */
@Serializable data class AnimalFormRoute(val farmId: String? = null, val animalId: String? = null)

/**
 * Adds a health record to [animalId], or to an animal the user picks when it is null.
 * With [recordId] it edits that record, or, when [isDone], records that the care it was a reminder for is done.
 */
@Serializable data class HealthFormRoute(
    val animalId: String? = null,
    val recordId: String? = null,
    val isDone: Boolean = false,
)

/** Adds a production log to [animalId], or edits [logId]. */
@Serializable data class ProductionFormRoute(val animalId: String, val logId: String? = null)

/** A plot and the crops planted on it. */
@Serializable data class CropListRoute(val farmId: String, val plotId: String)

@Serializable data class PlantingDetailRoute(val plantingId: String)

/** Plants a crop on [plotId], or edits [plantingId]. */
@Serializable data class PlantingFormRoute(val plotId: String? = null, val plantingId: String? = null)

/** Adds an activity to [plantingId], or edits [activityId]. */
@Serializable data class ActivityFormRoute(val plantingId: String, val activityId: String? = null)

/** Adds a harvest to [plantingId], or edits [harvestId]. */
@Serializable data class HarvestFormRoute(val plantingId: String, val harvestId: String? = null)

@Serializable data class QuestionRoute(val questionId: String)

/** Asks a question, or edits [questionId]. */
@Serializable data class QuestionFormRoute(val questionId: String? = null)

/**
 * Writes an answer to [questionId], or edits [answerId].
 * With [isComment] it is about a comment on [answerId] instead: a new one, or [commentId].
 */
@Serializable data class ReplyFormRoute(
    val questionId: String,
    val answerId: String? = null,
    val commentId: String? = null,
    val isComment: Boolean = false,
)
