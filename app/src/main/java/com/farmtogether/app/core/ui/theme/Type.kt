package com.farmtogether.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.farmtogether.app.R

/**
 * Designed for Khmer and Latin together, so both languages look equally at home.
 * One file per weight: some phones ignore the weight of a variable font and would show everything thin.
 */
private val KantumruyPro = FontFamily(
    // Slightly heavier than regular (460): thin Khmer strokes are hard to read outdoors
    Font(R.font.kantumruy_pro_regular, FontWeight.Normal),
    Font(R.font.kantumruy_pro_medium, FontWeight.Medium),
    Font(R.font.kantumruy_pro_semibold, FontWeight.SemiBold),
    Font(R.font.kantumruy_pro_bold, FontWeight.Bold)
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
