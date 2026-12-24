package com.farmtogether.app.feature.farm.presentation.detail

import com.farmtogether.app.feature.farm.presentation.components.FarmSceneHeight
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.ui.scene.SceneControlColor
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.ui.scene.SheetTitle
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.FieldGreen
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

    SceneSheet(
        sunHeight = 0.6f,
        sceneHeight = FarmSceneHeight,
        onBackClick = onBackClick,
        trailing = {
            if (content is UiState.Success) {
                TextButton(
                    onClick = onEditClick,
                    enabled = !state.isDeleting,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = SceneControlColor,
                        contentColor = FieldGreen,
                        disabledContainerColor = SceneControlColor
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = LanguageManager.getString("Edit", "កែប្រែ"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    ) {
        when (content) {
            UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(content.message.text, onRetry, Modifier.padding(top = 24.dp))
            is UiState.Success -> FarmWithPlotsList(
                data = content.data,
                deleteError = state.deleteError?.text,
                isDeleting = state.isDeleting,
                onAddPlotClick = onAddPlotClick,
                onPlotClick = onPlotClick,
                onDeleteClick = { showDeleteDialog = true }
            )
        }
    }
}

@Composable
private fun FarmWithPlotsList(
    data: FarmWithPlots,
    deleteError: String?,
    isDeleting: Boolean,
    onAddPlotClick: () -> Unit,
    onPlotClick: (plotId: String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp + navigationBar),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
    ) {
        item {
            SheetTitle(data.farm.name, data.farm.province, Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp))
        }
        item { FarmStats(data.farm) }
        item {
            SectionHeader(
                title = LanguageManager.getString("Plots", "ដីឡូត៍"),
                modifier = Modifier.padding(start = 4.dp, top = 10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddPlotClick,
                    enabled = !isDeleting,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(LanguageManager.getString("+ Add plot", "+ បន្ថែមដីឡូត៍"), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (data.plots.isEmpty()) {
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
            items(data.plots, key = { it.id }) { plot ->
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
                    .padding(top = 12.dp)
            ) {
                deleteError?.let { FormError(message = it) }
                TextButton(
                    onClick = onDeleteClick,
                    enabled = !isDeleting,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        if (isDeleting) {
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

@Composable
private fun FarmStats(farm: Farm) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = FieldGreen,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 18.dp)) {
            Stat(
                label = LanguageManager.getString("Hectares", "ហិកតា"),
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

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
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
