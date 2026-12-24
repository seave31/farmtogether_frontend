package com.farmtogether.app.feature.farm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.AppTopBar
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.util.UiState

/** Layout of the farm and plot forms. The [content] appears once the item being edited has [loaded]. */
@Composable
fun FormScaffold(
    title: String,
    loaded: UiState<Unit>,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                onBackClick = onBackClick,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            )
        },
        modifier = Modifier.imePadding()
    ) { innerPadding ->
        when (loaded) {
            UiState.Loading -> LoadingView(Modifier.padding(innerPadding))
            is UiState.Error -> ErrorView(loaded.message.text, onRetry, Modifier.padding(innerPadding))
            is UiState.Success -> Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                content = content
            )
        }
    }
}
