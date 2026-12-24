package com.farmtogether.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.farmtogether.app.R

@OptIn(ExperimentalTextApi::class)
private fun kantumruy(weight: FontWeight, axisWeight: Int = weight.weight) = Font(
    resId = R.font.kantumruy_pro,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axisWeight))
)

/** Designed for Khmer and Latin together, so both languages look equally at home. */
private val KantumruyPro = FontFamily(
    // Slightly heavier than regular: thin Khmer strokes are hard to read outdoors
    kantumruy(FontWeight.Normal, axisWeight = 460),
    kantumruy(FontWeight.Medium),
    kantumruy(FontWeight.SemiBold),
    kantumruy(FontWeight.Bold)
)

private fun TextStyle.kantumruy() = copy(fontFamily = KantumruyPro, letterSpacing = 0.sp)

/** The Material type scale in Kantumruy Pro. */
val Typography = Typography().run {
    Typography(
        displayLarge = displayLarge.kantumruy(),
        displayMedium = displayMedium.kantumruy(),
        displaySmall = displaySmall.kantumruy(),
        headlineLarge = headlineLarge.kantumruy(),
        headlineMedium = headlineMedium.kantumruy(),
        headlineSmall = headlineSmall.kantumruy(),
        titleLarge = titleLarge.kantumruy(),
        titleMedium = titleMedium.kantumruy(),
        titleSmall = titleSmall.kantumruy(),
        bodyLarge = bodyLarge.kantumruy(),
        bodyMedium = bodyMedium.kantumruy(),
        bodySmall = bodySmall.kantumruy(),
        labelLarge = labelLarge.kantumruy(),
        labelMedium = labelMedium.kantumruy(),
        labelSmall = labelSmall.kantumruy()
    )
}
