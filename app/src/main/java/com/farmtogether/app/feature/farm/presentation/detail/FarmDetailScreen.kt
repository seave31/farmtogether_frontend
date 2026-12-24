package com.farmtogether.app.feature.farm.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTopBar
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatArea
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard

@Composable
fun FarmDetailScreen(
    onEditClick: () -> Unit,
    onAddPlotClick: () -> Unit,
    onPlotClick: (plotId: String) -> Unit,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: FarmDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    FarmDetailContent(
        state = state,
        onEditClick = onEditClick,
        onAddPlotClick = onAddPlotClick,
        onPlotClick = onPlotClick,
        onDelete = viewModel::delete,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    )
}

@Composable
private fun FarmDetailContent(
    state: FarmDetailUiState,
    onEditClick: () -> Unit,
    onAddPlotClick: () -> Unit,
    onPlotClick: (plotId: String) -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val content = state.content

    if (showDeleteDialog) {
        ConfirmDialog(
            title = LanguageManager.getString("Delete this farm?", "លុបកសិដ្ឋាននេះ?"),
            message = LanguageManager.getString(
                "Its plots, crops, animals and money records will be deleted too. This can't be undone.",
                "ដីឡូត៍ ដំណាំ សត្វ និងកំណត់ត្រាប្រាក់ទាំងអស់របស់វានឹងត្រូវលុបផងដែរ ហើយមិនអាចយកមកវិញបានទេ។"
            ),
            confirmText = LanguageManager.getString("Delete", "លុប"),
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = LanguageManager.getString("Farm", "កសិដ្ឋាន"),
                onBackClick = onBackClick,
                trailing = {
                    if (content is UiState.Success) {
                        TextButton(onClick = onEditClick, enabled = !state.isDeleting) {
                            Text(
                                text = LanguageManager.getString("Edit", "កែប្រែ"),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            )
        }
    ) { innerPadding ->
        when (content) {
            UiState.Loading -> LoadingView(Modifier.padding(innerPadding))
            is UiState.Error -> ErrorView(content.message.text, onRetry, Modifier.padding(innerPadding))
            is UiState.Success -> LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item { FarmSummaryCard(content.data.farm) }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = LanguageManager.getString("Plots", "ដីឡូត៍"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onAddPlotClick, enabled = !state.isDeleting) {
                            Text(
                                text = LanguageManager.getString("+ Add plot", "+ បន្ថែមដីឡូត៍"),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (content.data.plots.isEmpty()) {
                    item {
                        EmptyView(
                            icon = R.drawable.ic_seed,
                            title = LanguageManager.getString("No plots yet", "មិនទាន់មានដីឡូត៍"),
                            message = LanguageManager.getString(
                                "Divide your farm into plots to track what grows where.",
                                "បែងចែកកសិដ្ឋានជាដីឡូត៍ ដើម្បីតាមដានដំណាំនៅកន្លែងនីមួយៗ។"
                            )
                        )
                    }
                } else {
                    items(content.data.plots, key = { it.id }) { plot ->
                        NavigationCard(
                            iconRes = R.drawable.ic_seed,
                            title = plot.name,
                            subtitle = plot.summary(),
                            onClick = { onPlotClick(plot.id) }
                        )
                    }
                }

                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        state.deleteError?.let { FormError(message = it.text) }
                        TextButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !state.isDeleting,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(
                                if (state.isDeleting) {
                                    LanguageManager.getString("Deleting…", "កំពុងលុប…")
                                } else {
                                    LanguageManager.getString("Delete farm", "លុបកសិដ្ឋាន")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmSummaryCard(farm: Farm) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = farm.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(text = farm.province, style = MaterialTheme.typography.bodyLarge)
            Row(modifier = Modifier.padding(top = 18.dp)) {
                Stat(
                    label = LanguageManager.getString("Area (ha)", "ផ្ទៃដី (ហិកតា)"),
                    value = farm.areaHa?.let(::formatArea) ?: "–",
                    modifier = Modifier.weight(1f)
                )
                Stat(
                    label = LanguageManager.getString("Plots", "ដីឡូត៍"),
                    value = farm.plotCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                Stat(
                    label = LanguageManager.getString("Livestock", "សត្វ"),
                    value = farm.animalCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

private fun Plot.summary(): String = listOfNotNull(
    areaHa?.let { "${formatArea(it)} ${LanguageManager.getString("ha", "ហិកតា")}" },
    soilType
).joinToString(" · ").ifEmpty { LanguageManager.getString("Tap to add details", "ចុចដើម្បីបន្ថែមព័ត៌មាន") }

@Preview(showBackground = true)
@Composable
private fun FarmDetailScreenPreview() {
    FarmTogetherTheme {
        FarmDetailContent(
            state = FarmDetailUiState(
                UiState.Success(
                    FarmWithPlots(
                        Farm("1", "Dara Family Farm", "Takeo", 2.5, plotCount = 1, animalCount = 12),
                        listOf(Plot("1", "1", "North field", 1.0, "Clay"))
                    )
                )
            ),
            onEditClick = {},
            onAddPlotClick = {},
            onPlotClick = {},
            onDelete = {},
            onRetry = {},
            onBackClick = {}
        )
    }
}
