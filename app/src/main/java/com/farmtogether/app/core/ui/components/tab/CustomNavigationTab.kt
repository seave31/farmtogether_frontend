package com.farmtogether.app.core.ui.components.tab

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CustomNavigationTab(
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        state: NavigationTabState,
        shape: Shape = RoundedCornerShape(size = 0.dp),
        containerColor: Color = Color.Transparent,
        onItemSelected: (NavigationTabDestination) -> Unit = {},
)
{
    var selectedDestination by rememberSaveable { mutableIntStateOf(state.selectedRoute) }

    // Keep local selection in sync when the external state changes
    // (e.g. programmatic navigation, deep link, tab reset from outside this composable)
    LaunchedEffect(state.selectedRoute) {
        selectedDestination = state.selectedRoute
    }

    SecondaryTabRow(
            modifier = modifier
                .fillMaxWidth(fraction = 0.6f)
                .clip(shape = shape),
            selectedTabIndex = selectedDestination,
            containerColor = containerColor,
            contentColor = Color.Transparent,
            divider = {},
            indicator = {},
    ) {
        state.destinations.forEach { destination ->
            val selected = destination.route == selectedDestination
            Tab(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 2.dp)
                        .clip(shape = shape)
                        .layeredBackground(
                                fillColor = colorResource(id = if(selected) destination.paint.first else destination.paint.second),
                                strokeColor = Color.Transparent
                        ),
                    selected = selected,
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    selectedContentColor = Color.Transparent,
                    unselectedContentColor = Color.Transparent,
                    onClick = {
                        onItemSelected(destination)
                        selectedDestination = destination.route
                    },
                    icon = {
                        when(val icon = destination.icon)
                        {
                            is NavigationTabIconState.Vector   -> Icon(
                                    modifier = Modifier
                                        .size(size = 24.dp)
                                        .padding(all = 2.dp),
                                    imageVector = if(selected) icon.after ?: icon.default else icon.default,
                                    contentDescription = stringResource(id = destination.label),
                                    tint = colorResource(id = if(selected) destination.color.first else destination.color.second)
                            )

                            is NavigationTabIconState.Resource -> Icon(
                                    modifier = Modifier
                                        .size(size = 24.dp)
                                        .padding(all = 2.dp),
                                    painter = painterResource(id = if(selected) icon.after ?: icon.default else icon.default),
                                    contentDescription = stringResource(id = destination.label),
                                    tint = colorResource(id = if(selected) destination.color.first else destination.color.second)
                            )

                            is NavigationTabIconState.Image    -> Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                            modifier = Modifier
                                                .size(size = 24.dp)
                                                .padding(all = 2.dp),
                                            contentDescription = stringResource(id = destination.label),
                                            painter = painterResource(id = if(selected) icon.after ?: icon.default else icon.default),
                                    )
                                    Spacer(modifier = Modifier.width(width = 4.dp))
                                    Text(
                                            text = stringResource(id = destination.label),
                                            modifier = Modifier.wrapContentSize(),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorResource(id = if(selected) destination.color.first else destination.color.second),
                                    )
                                }
                            }
                        }
                    },
            )
        }
    }
}

private fun Modifier.layeredBackground(
        inset: Dp = 0.dp,
        cornerRadius: Dp = 32.dp,
        fillColor: Color = Color(0x0DABABAB),
        strokeColor: Color = Color(0x4D6B6760),
        strokeWidth: Dp = 0.5.dp,
): Modifier = this.drawBehind {
    val insetPx = inset.toPx()
    val radiusPx = cornerRadius.toPx()
    val strokePx = strokeWidth.toPx()

    val topLeft = Offset(insetPx, insetPx)
    val rectSize = Size(width = size.width - insetPx * 2, height = size.height - insetPx * 2)
    val corner = CornerRadius(radiusPx, radiusPx)
    drawRoundRect(color = fillColor, topLeft = topLeft, size = rectSize, cornerRadius = corner)
    drawRoundRect(
            color = strokeColor,
            topLeft = topLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = strokePx),
    )
}