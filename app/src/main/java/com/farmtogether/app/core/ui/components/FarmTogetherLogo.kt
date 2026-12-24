package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.core.ui.theme.EarthBrown
import com.farmtogether.app.core.ui.theme.GreenDark
import com.farmtogether.app.core.ui.theme.GreenPrimary
import com.farmtogether.app.core.ui.theme.GreenSecondary
import com.farmtogether.app.core.ui.theme.HarvestGold

@Composable
fun FarmTogetherLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 100.dp,
    showTagline: Boolean = true,
    titleColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo Badge Icon
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE8F5E9),
                            Color(0xFFC8E6C9)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(iconSize * 0.7f)) {
                val w = size.width
                val h = size.height

                // Draw Sun in top-right
                drawCircle(
                    color = HarvestGold,
                    radius = w * 0.18f,
                    center = Offset(w * 0.75f, h * 0.25f)
                )

                // Draw Soil Mound at bottom
                val soilPath = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w * 0.5f, h * 0.65f, w, h * 0.85f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = soilPath, color = EarthBrown)

                // Draw Main Sprout Stem
                val stemPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.75f)
                    cubicTo(w * 0.5f, h * 0.5f, w * 0.48f, h * 0.4f, w * 0.5f, h * 0.25f)
                }
                drawPath(
                    path = stemPath,
                    color = GreenDark,
                    style = Stroke(width = w * 0.08f)
                )

                // Left Leaf
                val leftLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.55f)
                    cubicTo(w * 0.25f, h * 0.45f, w * 0.15f, h * 0.35f, w * 0.25f, h * 0.25f)
                    cubicTo(w * 0.4f, h * 0.25f, w * 0.48f, h * 0.4f, w * 0.5f, h * 0.55f)
                    close()
                }
                drawPath(path = leftLeaf, color = GreenPrimary)

                // Right Leaf
                val rightLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.45f)
                    cubicTo(w * 0.75f, h * 0.35f, w * 0.85f, h * 0.25f, w * 0.75f, h * 0.18f)
                    cubicTo(w * 0.6f, h * 0.18f, w * 0.52f, h * 0.32f, w * 0.5f, h * 0.45f)
                    close()
                }
                drawPath(path = rightLeaf, color = GreenSecondary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // App Title
        Text(
            text = "Farm Together",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = 0.5.sp
            ),
            color = titleColor
        )

        if (showTagline) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Grow, Harvest & Share Together",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
