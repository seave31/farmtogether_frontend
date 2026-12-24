package com.farmtogether.app.feature.farm.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.scene.SceneFormScaffold
import com.farmtogether.app.core.util.UiState

/** Layout of the farm and plot forms. The [content] appears once the item being edited has [loaded]. */
@Composable
fun FormScaffold(
    title: String,
    subtitle: String,
    loaded: UiState<Unit>,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    SceneFormScaffold(
        title = title,
        subtitle = subtitle,
        sunHeight = 0.6f,
        sceneHeight = FarmSceneHeight,
        onBackClick = onBackClick
    ) {
        when (loaded) {
            UiState.Loading -> LoadingView(Modifier.padding(vertical = 48.dp))
            is UiState.Error -> ErrorView(loaded.message.text, onRetry)
            is UiState.Success -> Column(verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
        }
    }
}

/** Lower than on the account screens: these are opened often, so the content comes first. */
val FarmSceneHeight = 200.dp
