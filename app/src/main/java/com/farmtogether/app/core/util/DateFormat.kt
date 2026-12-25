package com.farmtogether.app.core.util

import com.farmtogether.app.feature.money.presentation.components.format
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/*
 * Dates without a time are "YYYY-MM-DD" text, as in the backend. Text in this form also sorts by date.
 * java.time needs Android 8, and the app supports Android 7.
 */

private val MONTHS = listOf(
    UiText("January", "មករា"), UiText("February", "កុម្ភៈ"), UiText("March", "មីនា"),
    UiText("April", "មេសា"), UiText("May", "ឧសភា"), UiText("June", "មិថុនា"),
    UiText("July", "កក្កដា"), UiText("August", "សីហា"), UiText("September", "កញ្ញា"),
    UiText("October", "តុលា"), UiText("November", "វិច្ឆិកា"), UiText("December", "ធ្នូ"),
)

/** A calendar month; [month] is 1..12. */
data class Month(val year: Int, val month: Int): Comparable<Month>
{
    val firstDay: String get() = isoDate(year, month, 1)

    val lastDay: String get() = isoDate(year, month, daysInMonth())

    /** "December 2026" */
    val label: UiText get() = MONTHS[month - 1].let { UiText("${it.en} $year", "${it.km} $year") }

    /** The month [count] months later, or earlier when negative. */
    fun plus(count: Int): Month
    {
        val index = year * 12 + (month - 1) + count
        return Month(index / 12, index % 12 + 1)
    }

    override fun compareTo(other: Month): Int = compareValuesBy(this, other, Month::year, Month::month)

    private fun daysInMonth(): Int = utcCalendar().apply { set(year, month - 1, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)

    companion object
    {
        fun current(): Month = Calendar.getInstance().let { Month(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1) }
    }
}

/** Today in the user's time zone. */
fun today(): String = Calendar.getInstance().toIsoDate()

/** "25 December 2026" */
fun formatDate(date: String): UiText
{
    val (year, month, day) = date.split("-").map { it.toInt() }
    val name = MONTHS[month - 1]
    return UiText("$day ${name.en} $year", "$day ${name.km} $year")
}

/** Date pickers work with midnight UTC. */
fun dateToUtcMillis(date: String): Long
{
    val (year, month, day) = date.split("-").map { it.toInt() }
    return utcCalendar().apply { set(year, month - 1, day) }.timeInMillis
}

fun utcMillisToDate(millis: Long): String = utcCalendar().apply { timeInMillis = millis }.toIsoDate()

/** Whole days from [from] to [to]; negative when [to] is earlier. */
fun daysBetween(from: String, to: String): Int = ((dateToUtcMillis(to) - dateToUtcMillis(from)) / 86_400_000L).toInt()

fun daysAfter(date: String, days: Int): String = utcMillisToDate(dateToUtcMillis(date) + days * 86_400_000L)

fun dayAfter(date: String): String = daysAfter(date, 1)

private fun utcCalendar(): Calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear() }

private fun Calendar.toIsoDate(): String =
    isoDate(get(Calendar.YEAR), get(Calendar.MONTH) + 1, get(Calendar.DAY_OF_MONTH))

private fun isoDate(year: Int, month: Int, day: Int): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
