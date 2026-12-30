package com.farmtogether.app.core.util

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

/** Milliseconds of a time from the backend, such as "2026-12-25T03:00:00.000Z", which is always in UTC. */
fun isoToMillis(time: String): Long
{
    val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    return checkNotNull(format.parse(time.take(19))).time
}

/** "Just now", "5 min ago", "2 hours ago", "3 days ago", and the date after a month. */
fun timeAgo(time: String, now: Long = System.currentTimeMillis()): UiText
{
    // The phone's clock may be a little behind the server's
    val age = (now - isoToMillis(time)).coerceAtLeast(0)
    return when
    {
        age < MINUTE   -> UiText("Just now", "អម្បាញ់មិញ")
        age < HOUR     -> (age / MINUTE).let { UiText("$it min ago", "$it នាទីមុន") }
        age < DAY      -> (age / HOUR).let { UiText(if(it == 1L) "1 hour ago" else "$it hours ago", "$it ម៉ោងមុន") }
        age < 30 * DAY -> (age / DAY).let { UiText(if(it == 1L) "1 day ago" else "$it days ago", "$it ថ្ងៃមុន") }
        else           -> formatDate(time.take(10))
    }
}
