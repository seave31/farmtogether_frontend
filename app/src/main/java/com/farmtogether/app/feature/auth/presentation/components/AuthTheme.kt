package com.farmtogether.app.feature.auth.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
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

/** The app theme with the typeface of the account screens. */
@Composable
fun AuthTheme(content: @Composable () -> Unit) {
    val base = MaterialTheme.typography
    MaterialTheme(
        typography = Typography(
            headlineLarge = base.headlineLarge.kantumruy(),
            headlineMedium = base.headlineMedium.kantumruy(),
            headlineSmall = base.headlineSmall.kantumruy(),
            titleLarge = base.titleLarge.kantumruy(),
            titleMedium = base.titleMedium.kantumruy(),
            titleSmall = base.titleSmall.kantumruy(),
            bodyLarge = base.bodyLarge.kantumruy(),
            bodyMedium = base.bodyMedium.kantumruy(),
            bodySmall = base.bodySmall.kantumruy(),
            labelLarge = base.labelLarge.kantumruy(),
            labelMedium = base.labelMedium.kantumruy(),
            labelSmall = base.labelSmall.kantumruy()
        ),
        content = content
    )
}
