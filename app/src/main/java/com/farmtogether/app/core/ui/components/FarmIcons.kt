package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.theme.GreenPrimary

@Composable
fun EmailIcon(
    modifier: Modifier = Modifier,
    tint: Color = GreenPrimary,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.08f

        // Envelope Outer Rectangle
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.08f, h * 0.2f),
            size = Size(w * 0.84f, h * 0.6f),
            cornerRadius = CornerRadius(w * 0.08f),
            style = Stroke(width = strokeWidth)
        )

        // Envelope Flap Lines
        val flapPath = Path().apply {
            moveTo(w * 0.1f, h * 0.25f)
            lineTo(w * 0.5f, h * 0.55f)
            lineTo(w * 0.9f, h * 0.25f)
        }
        drawPath(
            path = flapPath,
            color = tint,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun LockIcon(
    modifier: Modifier = Modifier,
    tint: Color = GreenPrimary,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.08f

        // Shackle arc
        val shacklePath = Path().apply {
            moveTo(w * 0.3f, h * 0.5f)
            lineTo(w * 0.3f, h * 0.3f)
            cubicTo(w * 0.3f, h * 0.12f, w * 0.7f, h * 0.12f, w * 0.7f, h * 0.3f)
            lineTo(w * 0.7f, h * 0.5f)
        }
        drawPath(
            path = shacklePath,
            color = tint,
            style = Stroke(width = strokeWidth)
        )

        // Lock Body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.45f),
            size = Size(w * 0.64f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.08f)
        )

        // Keyhole
        drawCircle(
            color = Color.White,
            radius = w * 0.07f,
            center = Offset(w * 0.5f, h * 0.62f)
        )
    }
}

@Composable
fun PersonIcon(
    modifier: Modifier = Modifier,
    tint: Color = GreenPrimary,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Head
        drawCircle(
            color = tint,
            radius = w * 0.22f,
            center = Offset(w * 0.5f, h * 0.3f)
        )

        // Body arc
        val bodyPath = Path().apply {
            moveTo(w * 0.15f, h * 0.85f)
            cubicTo(w * 0.2f, h * 0.55f, w * 0.8f, h * 0.55f, w * 0.85f, h * 0.85f)
            close()
        }
        drawPath(path = bodyPath, color = tint)
    }
}

@Composable
fun FarmIcon(
    modifier: Modifier = Modifier,
    tint: Color = GreenPrimary,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Barn / House roof
        val roofPath = Path().apply {
            moveTo(w * 0.1f, h * 0.45f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.9f, h * 0.45f)
        }
        drawPath(
            path = roofPath,
            color = tint,
            style = Stroke(width = w * 0.08f)
        )

        // Barn Body
        val bodyPath = Path().apply {
            moveTo(w * 0.2f, h * 0.45f)
            lineTo(w * 0.2f, h * 0.85f)
            lineTo(w * 0.8f, h * 0.85f)
            lineTo(w * 0.8f, h * 0.45f)
            close()
        }
        drawPath(path = bodyPath, color = tint)
    }
}
