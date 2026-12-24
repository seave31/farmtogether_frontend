package com.farmtogether.app.core.ui.scene

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.farmtogether.app.core.ui.theme.FieldGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Colors of the scene: a morning in light theme, a moonlit night in dark theme. */
private class ScenePalette(
    /** Top of the sky at sunrise, in the early morning, and with the sun high up. */
    val skyTop: List<Color>,
    val skyBottom: Color,
    val sun: Color,
    val glow: Color,
    val farHills: Color,
    val treeLine: Color,
    val silhouette: Color,
    val window: Color,
    val paddies: List<Color>,
    val water: Color
)

private val Morning = ScenePalette(
    skyTop = listOf(Color(0xFFFF9E7A), Color(0xFFFFCB8E), Color(0xFF86D0D6)),
    skyBottom = Color(0xFFFFF0C9),
    sun = Color(0xFFFFF6DC),
    glow = Color(0xFFFFD166),
    farHills = Color(0xFF9CC9A4),
    treeLine = Color(0xFF5FA777),
    silhouette = Color(0xFF1F5B3A),
    window = Color(0xFFFFD166),
    paddies = listOf(Color(0xFF79BE5A), Color(0xFF47A052), Color(0xFF237A45)),
    water = Color(0xFFFFF3CF)
)

private val Night = ScenePalette(
    skyTop = listOf(Color(0xFF0B1B2B), Color(0xFF0F2637), Color(0xFF123142)),
    skyBottom = Color(0xFF2C6460),
    sun = Color(0xFFF3F1DC),
    glow = Color(0xFFBFE3D0),
    farHills = Color(0xFF235048),
    treeLine = Color(0xFF1B4239),
    silhouette = Color(0xFF0B2119),
    window = Color(0xFFFFD166),
    paddies = listOf(Color(0xFF245C40), Color(0xFF1B4A33), Color(0xFF133A28)),
    water = Color(0xFFBFE3D0)
)

/**
 * Rice paddies, sugar palms and a stilt house.
 * [sunHeight] runs from 0 (sunrise) to 1 (high in the sky); the sun climbs to it when the scene appears or it changes,
 * unless [animated] is off, for small pictures in a list.
 * [headroom] is extra empty sky at the top, for text.
 */
@Composable
fun FarmScene(sunHeight: Float, modifier: Modifier = Modifier, animated: Boolean = true, headroom: Dp = 0.dp) {
    val palette = if (isSystemInDarkTheme()) Night else Morning
    val sun = remember { Animatable(if (animated) (sunHeight - 0.3f).coerceAtLeast(0f) else sunHeight) }

    LaunchedEffect(sunHeight) {
        sun.animateTo(sunHeight, tween(durationMillis = 1400, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier.clipToBounds()) {
        drawSky(palette, sun.value)
        inset(left = 0f, top = headroom.toPx(), right = 0f, bottom = 0f) {
            drawSun(palette, sun.value)
            drawHills(palette)
            drawVillage(palette)
            drawPaddies(palette)
        }
    }
}

private fun DrawScope.drawSky(palette: ScenePalette, sun: Float) {
    val (sunrise, morning, day) = palette.skyTop
    val top = if (sun < 0.6f) lerp(sunrise, morning, sun / 0.6f) else lerp(morning, day, (sun - 0.6f) / 0.4f)
    drawRect(Brush.verticalGradient(listOf(top, palette.skyBottom), endY = size.height * 0.7f))
}

private fun DrawScope.drawSun(palette: ScenePalette, sun: Float) {
    val radius = min(size.width, size.height) * 0.11f
    val center = Offset(size.width * 0.57f, lerp(size.height * 0.58f, size.height * 0.27f, sun))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(palette.glow.copy(alpha = 0.75f), palette.glow.copy(alpha = 0f)),
            center = center,
            radius = radius * 4f
        ),
        radius = radius * 4f,
        center = center
    )
    drawCircle(color = palette.sun, radius = radius, center = center)
}

private fun DrawScope.drawHills(palette: ScenePalette) {
    ground(palette.farHills, 0.60f, 0.42f, 0.66f, 0.50f, 0.58f)
    ground(palette.treeLine, 0.64f, 0.60f, 0.58f, 0.66f, 0.62f)
}

private fun DrawScope.drawVillage(palette: ScenePalette) {
    palm(Offset(size.width * 0.20f, size.height * 0.68f), size.height * 0.34f, palette.silhouette)
    palm(Offset(size.width * 0.09f, size.height * 0.68f), size.height * 0.22f, palette.silhouette)
    palm(Offset(size.width * 0.90f, size.height * 0.68f), size.height * 0.25f, palette.silhouette)
    stiltHouse(Offset(size.width * 0.36f, size.height * 0.68f), size.height * 0.12f, palette)
}

private fun DrawScope.drawPaddies(palette: ScenePalette) {
    ground(palette.paddies[0], 0.67f, 0.64f, 0.70f, 0.66f, 0.68f)
    // Water between the rows catches the light
    ridge(palette.water.copy(alpha = 0.55f), 0.725f, 0.70f, 0.755f, 0.72f, 0.73f)
    ground(palette.paddies[1], 0.76f, 0.72f, 0.80f, 0.75f, 0.77f)
    ridge(palette.water.copy(alpha = 0.40f), 0.83f, 0.79f, 0.865f, 0.82f, 0.835f)
    ground(palette.paddies[2], 0.87f, 0.83f, 0.91f, 0.85f, 0.88f)
    riceRow(palette.paddies[0].copy(alpha = 0.8f))
    ground(FieldGreen, 0.97f, 0.94f, 1.0f, 0.955f, 0.975f)
}

/**
 * A smooth wavy line from edge to edge. The heights are fractions of the canvas height:
 * the line starts at [start], bends towards [c1], passes [middle], bends towards [c2] and ends at [end].
 */
private fun DrawScope.wave(start: Float, c1: Float, middle: Float, c2: Float, end: Float) = Path().apply {
    val w = size.width
    val h = size.height
    moveTo(0f, h * start)
    // Level on both sides of the middle, so the two halves join without a corner
    cubicTo(w * 0.18f, h * c1, w * 0.32f, h * middle, w * 0.5f, h * middle)
    cubicTo(w * 0.68f, h * middle, w * 0.82f, h * c2, w, h * end)
}

private fun DrawScope.ground(color: Color, start: Float, c1: Float, middle: Float, c2: Float, end: Float) {
    val path = wave(start, c1, middle, c2, end).apply {
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.ridge(color: Color, start: Float, c1: Float, middle: Float, c2: Float, end: Float) =
    drawPath(wave(start, c1, middle, c2, end), color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

/** Sugar palm: a bare trunk with a round crown of fan leaves. */
private fun DrawScope.palm(base: Offset, height: Float, color: Color) {
    val crown = Offset(base.x + height * 0.04f, base.y - height)
    val trunk = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(base.x - height * 0.03f, base.y - height * 0.5f, crown.x, crown.y)
    }
    drawPath(trunk, color, style = Stroke(width = height * 0.045f, cap = StrokeCap.Round))

    val leaves = 13
    val length = height * 0.24f
    repeat(leaves) { i ->
        val angle = 2 * PI * i / leaves - PI / 2
        val spread = PI / leaves * 0.8
        val leaf = Path().apply {
            moveTo(crown.x, crown.y)
            lineTo(crown.x + (length * cos(angle - spread)).toFloat(), crown.y + (length * sin(angle - spread)).toFloat())
            lineTo(crown.x + (length * 0.8f * cos(angle)).toFloat(), crown.y + (length * 0.8f * sin(angle)).toFloat())
            lineTo(crown.x + (length * cos(angle + spread)).toFloat(), crown.y + (length * sin(angle + spread)).toFloat())
            close()
        }
        drawPath(leaf, color)
    }
    drawCircle(color, radius = length * 0.42f, center = crown)
}

private fun DrawScope.stiltHouse(base: Offset, height: Float, palette: ScenePalette) {
    val width = height * 1.5f
    val floor = base.y - height * 0.35f
    val eaves = base.y - height * 0.68f

    // Stilts
    listOf(0.08f, 0.36f, 0.64f, 0.92f).forEach { x ->
        val stilt = base.x + width * x
        drawLine(
            palette.silhouette, Offset(stilt, floor), Offset(stilt, base.y + height * 0.08f), strokeWidth = height * 0.06f
        )
    }
    drawRect(palette.silhouette, Offset(base.x, eaves), Size(width, floor - eaves))
    val roof = Path().apply {
        moveTo(base.x - width * 0.12f, eaves)
        lineTo(base.x + width * 0.22f, base.y - height * 1.1f)
        lineTo(base.x + width * 0.78f, base.y - height * 1.1f)
        lineTo(base.x + width * 1.12f, eaves)
        close()
    }
    drawPath(roof, palette.silhouette)
    drawRect(
        palette.window,
        Offset(base.x + width * 0.42f, eaves + height * 0.09f),
        Size(width * 0.16f, height * 0.16f)
    )
}

/** Rice stalks along the front paddy. */
private fun DrawScope.riceRow(color: Color) {
    val spacing = 22.dp.toPx()
    val stalk = 13.dp.toPx()
    val stroke = 2.dp.toPx()
    var x = spacing / 2
    while (x < size.width) {
        // Follows the wave of the front paddy closely enough to stay rooted in it
        val t = x / size.width
        val y = size.height * (0.93f + 0.018f * sin(t * 2 * PI + PI).toFloat())
        listOf(-0.45f, 0f, 0.45f).forEach { lean ->
            drawLine(color, Offset(x, y), Offset(x + stalk * lean, y - stalk), stroke, StrokeCap.Round)
        }
        x += spacing
    }
}
