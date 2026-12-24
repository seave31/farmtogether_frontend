package com.farmtogether.app.core.ui.scene

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SheetOverlap = 28.dp
private val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

/**
 * The farm scene with a rounded sheet over it that holds the content of the screen.
 * The scene shrinks while the keyboard is open, to leave room for the fields.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SceneSheet(
    sunHeight: Float,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    sceneHeight: Dp = 256.dp,
    /** At the end of the top bar. */
    trailing: @Composable () -> Unit = {},
    /** Drawn over the sheet, e.g. for a floating button. */
    overlay: @Composable BoxScope.() -> Unit = {},
    sheet: @Composable () -> Unit
) {
    val visibleHeight by animateDpAsState(
        targetValue = if (WindowInsets.isImeVisible) 112.dp else sceneHeight,
        label = "sceneHeight"
    )
    val height = visibleHeight + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        FarmScene(
            sunHeight = sunHeight,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        )
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = height - SheetOverlap)
                .clip(SheetShape)
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
            sheet()
        }
        SceneTopBar(onBackClick = onBackClick, trailing = trailing)
        overlay()
    }
}

/** A [SceneSheet] with a title and a scrolling column, for forms. */
@Composable
fun SceneFormScaffold(
    title: String,
    sunHeight: Float,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sceneHeight: Dp = 256.dp,
    trailing: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    SceneSheet(sunHeight, onBackClick, modifier, sceneHeight, trailing) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
            ) {
                SheetTitle(title, subtitle)
                Spacer(modifier = Modifier.height(24.dp))
                content()
            }
        }
    }
}

@Composable
fun SheetTitle(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
