package com.farmtogether.app.feature.farm.presentation.home

import com.farmtogether.app.core.util.UiText
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.sin

/** Where the sun stands at [hour] (0..23), for the scene: low in the morning and evening, highest at noon. */
fun sunHeightAt(hour: Int): Float =
    (HIGHEST_SUN * sin(PI * (hour - 6) / 12)).toFloat().coerceAtLeast(0f)

fun greetingAt(hour: Int): UiText = when (hour) {
    in 4..11 -> UiText("Good morning", "អរុណសួស្តី")
    in 12..16 -> UiText("Good afternoon", "ទិវាសួស្តី")
    else -> UiText("Good evening", "សាយណ្ហសួស្តី")
}

/** Keeps the sun below the greeting. */
private const val HIGHEST_SUN = 0.55
