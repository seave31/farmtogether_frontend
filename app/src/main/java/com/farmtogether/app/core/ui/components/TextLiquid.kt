package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import com.farmtogether.app.core.ui.components.button.InteractiveHighlight
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

@Composable
fun TextLiquid(backdrop: Backdrop,
               modifier: Modifier = Modifier,
               onClick: () -> Unit = {},
               isInteractive: Boolean = true,
               tint: Color = Color.Unspecified,
               shadow: (() -> Shadow?)? = { Shadow.Default },
               shape: () -> Shape = { Capsule() },
               borderWidth: Dp = 1.dp,
               borderColor: Color = Color.Transparent,
               borderShape: Shape = RoundedCornerShape(size = 26.dp),
               surfaceColor: Color = Color.Unspecified,
               content: @Composable RowScope.() -> Unit = {}
)
{
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope = animationScope) }

    Row(
            modifier = modifier
                .drawBackdrop(backdrop = backdrop, shape = shape, shadow = shadow, effects = {
                    vibrancy()
                    blur(2f.dp.toPx())
                    lens(12f.dp.toPx(), 24f.dp.toPx())
                }, layerBlock = if(isInteractive)
                {
                    {
                        val width = size.width
                        val height = size.height

                        val progress = interactiveHighlight.pressProgress
                        val scale = lerp(1f, 1f + 4f.dp.toPx() / size.height, progress)

                        val maxOffset = size.minDimension
                        val initialDerivative = 0.05f
                        val offset = interactiveHighlight.offset

                        translationX = maxOffset * tanh(initialDerivative * offset.x / maxOffset)
                        translationY = maxOffset * tanh(initialDerivative * offset.y / maxOffset)

                        val maxDragScale = 4f.dp.toPx() / size.height
                        val offsetAngle = atan2(offset.y, offset.x)

                        scaleX = scale + maxDragScale * abs(cos(offsetAngle) * offset.x / size.maxDimension) * (width / height).fastCoerceAtMost(1f)
                        scaleY = scale + maxDragScale * abs(sin(offsetAngle) * offset.y / size.maxDimension) * (height / width).fastCoerceAtMost(1f)
                    }
                } else null, onDrawSurface = {
                    if(tint.isSpecified)
                    {
                        drawRect(tint, blendMode = BlendMode.Hue)
                        drawRect(tint.copy(alpha = 0.75f))
                    }
                    if(surfaceColor.isSpecified)
                    {
                        drawRect(surfaceColor)
                    }
                })
                .clickable(
                        interactionSource = null,
                        indication = if(isInteractive) null else LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick
                )
                .then(
                        if(isInteractive) Modifier.then(interactiveHighlight.modifier).then(interactiveHighlight.gestureModifier)
                        else Modifier
                )
                .wrapContentHeight()
                .border(width = borderWidth, color = borderColor, shape = borderShape)
                .padding(horizontal = 8f.dp, vertical = 8.dp),

            horizontalArrangement = Arrangement.spacedBy(8f.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content
    )
}