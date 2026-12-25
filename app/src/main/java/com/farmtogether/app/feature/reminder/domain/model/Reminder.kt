package com.farmtogether.app.feature.reminder.domain.model

import com.farmtogether.app.core.util.daysBetween
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.Species
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Overdue things are repeated daily for this many days, and then left alone. */
private const val REPEAT_DAYS = 7

/** Something to remind the user of on [dueOn], a "YYYY-MM-DD" date. Kept on the phone as JSON. */
@Serializable
sealed interface Reminder
{
    val dueOn: String

    /** A vaccine, treatment or checkup for an animal. */
    @Serializable
    @SerialName("care")
    data class Care(
        override val dueOn: String,
        // "type" is taken: the JSON uses it to tell the kinds of reminder apart
        @SerialName("careType") val type: HealthType,
        val species: Species,
        val tag: String?,
    ): Reminder

    @Serializable
    @SerialName("harvest")
    data class Harvest(
        override val dueOn: String,
        val cropEn: String,
        val cropKm: String,
        val plotName: String,
    ): Reminder
}

/** What to remind of on the day [now]: everything due then or in the week before, longest overdue first. */
fun List<Reminder>.dueOn(now: String): List<Reminder> =
    filter { daysBetween(it.dueOn, now) in 0..REPEAT_DAYS }.sortedBy { it.dueOn }
