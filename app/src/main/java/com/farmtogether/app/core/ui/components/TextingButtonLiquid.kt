package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

@Composable
fun TextingButtonLiquid(
        modifier: Modifier = Modifier,
        backdrop: Backdrop,
        text: String,
        textColor: Color,
        textSize: TextUnit,
        tint: Color = Color.Unspecified,
        shape: () -> Shape = { RoundedRectangle(cornerRadius = 26.dp) },
        onClick: () -> Unit
)
{
    TextLiquid(modifier = modifier.fillMaxWidth(), tint = tint, shape = shape, backdrop = backdrop, onClick = onClick) {
        Text(
                modifier = Modifier.padding(vertical = 12.dp),
                text = text,
                color = textColor,
                fontSize = textSize,
                style = MaterialTheme.typography.labelSmall
        )
    }
}