package com.farmtogether.app.feature.crop.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.RecordsHeader
import com.farmtogether.app.core.ui.scene.CompactSceneHeight
import com.farmtogether.app.core.ui.scene.SceneEditButton
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.ui.scene.SheetTitle
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatArea
import com.farmtogether.app.core.util.formatDate
import com.farmtogether.app.feature.crop.presentation.components.displayName
import com.farmtogether.app.feature.crop.presentation.components.summary
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard

@Composable
fun CropListScreen(
    onEditPlotClick: () -> Unit,
    onAddClick: () -> Unit,
    onPlantingClick: (plantingId: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: CropListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val content = state

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    SceneSheet(
        sunHeight = 0.6f,
        sceneHeight = CompactSceneHeight,
        onBackClick = onBackClick,
        trailing = { if (content is UiState.Success) SceneEditButton(onClick = onEditPlotClick) }
    ) {
        when (content) {
            UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(content.message.text, viewModel::load, Modifier.padding(top = 24.dp))
            is UiState.Success -> Plantings(content.data, onAddClick, onPlantingClick)
        }
    }
}

@Composable
private fun Plantings(data: PlotWithCrops, onAddClick: () -> Unit, onPlantingClick: (plantingId: String) -> Unit) {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp + navigationBar),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
    ) {
        item {
            val area = data.plot.areaHa?.let { formatArea(it) + " " + LanguageManager.getString("ha", "ហិកតា") }
            SheetTitle(
                title = data.plot.name,
                subtitle = listOfNotNull(area, data.plot.soilType).joinToString(" · ").ifEmpty { null },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        item {
            RecordsHeader(
                title = LanguageManager.getString("Crops", "ដំណាំ"),
                onAddClick = onAddClick,
                addText = LanguageManager.getString("+ Plant crop", "+ ដាំដំណាំ")
            )
        }
        if (data.plantings.isEmpty()) {
            item {
                EmptyView(
                    icon = R.drawable.ic_vegetables,
                    title = LanguageManager.getString("Nothing planted yet", "មិនទាន់បានដាំអ្វីទេ"),
                    message = LanguageManager.getString(
                        "Add what grows on this plot to track its care and harvests.",
                        "បន្ថែមដំណាំលើដីឡូត៍នេះ ដើម្បីតាមដានការថែទាំ និងការប្រមូលផល។"
                    )
                )
            }
        }
        items(data.plantings, key = { it.id }) { planting ->
            NavigationCard(
                iconRes = R.drawable.ic_vegetables,
                title = planting.crop.displayName(),
                subtitle = planting.summary() + " · " + LanguageManager.getString(
                    "planted ${formatDate(planting.plantedOn).en}",
                    "ដាំ ${formatDate(planting.plantedOn).km}"
                ),
                onClick = { onPlantingClick(planting.id) }
            )
        }
    }
}
