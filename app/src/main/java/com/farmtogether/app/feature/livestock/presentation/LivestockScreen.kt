package com.farmtogether.app.feature.livestock.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AddButton
import com.farmtogether.app.core.ui.components.ChoiceRow
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.farm.presentation.components.FarmChips
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard
import com.farmtogether.app.feature.farm.presentation.components.NoFarm
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.presentation.components.CareSection
import com.farmtogether.app.feature.livestock.presentation.components.displayName
import com.farmtogether.app.feature.livestock.presentation.components.summary

@Composable
fun LivestockScreen(
    onAnimalClick: (animalId: String) -> Unit,
    onAddClick: (farmId: String) -> Unit,
    onCareClick: (DueCare) -> Unit,
    onAddFarmClick: () -> Unit,
    viewModel: LivestockViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    LivestockScreenContent(
        state = state,
        onFarmChange = viewModel::onFarmChange,
        onStatusChange = viewModel::onStatusChange,
        onRetry = viewModel::load,
        onAnimalClick = onAnimalClick,
        onAddClick = onAddClick,
        onCareClick = onCareClick,
        onAddFarmClick = onAddFarmClick
    )
}

@Composable
private fun LivestockScreenContent(
    state: LivestockUiState,
    onFarmChange: (farmId: String) -> Unit,
    onStatusChange: (AnimalStatus) -> Unit,
    onRetry: () -> Unit,
    onAnimalClick: (animalId: String) -> Unit,
    onAddClick: (farmId: String) -> Unit,
    onCareClick: (DueCare) -> Unit,
    onAddFarmClick: () -> Unit
) {
    val content = state.content
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            // Room at the end so the button never covers the last animal
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 600.dp)
        ) {
            if (content is UiState.Success && state.farmId == null) {
                item {
                    NoFarm(
                        message = LanguageManager.getString(
                            "Animals are kept for each farm.",
                            "សត្វត្រូវបានកត់ត្រាតាមកសិដ្ឋាននីមួយៗ។"
                        ),
                        onAddFarmClick = onAddFarmClick
                    )
                }
                return@LazyColumn
            }

            if (state.farms.size > 1) {
                item { FarmChips(state.farms, state.farmId, onFarmChange) }
            }
            when (content) {
                UiState.Loading -> item { LoadingView(Modifier.padding(vertical = 48.dp)) }
                is UiState.Error -> item { ErrorView(content.message.text, onRetry) }
                is UiState.Success -> {
                    item { CareSection(UiState.Success(content.data.care), onCareClick, onRetry) }
                    item {
                        SectionHeader(
                            title = LanguageManager.getString("Animals", "សត្វ"),
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    item { ChoiceRow(AnimalStatus.entries.map { it to it.displayName() }, state.status, onStatusChange) }
                    if (content.data.animals.isEmpty()) {
                        item { NoAnimals(state.status) }
                    }
                    items(content.data.animals, key = { it.id }) { animal ->
                        NavigationCard(
                            iconRes = R.drawable.ic_animals,
                            title = animal.displayName(),
                            subtitle = animal.summary(),
                            onClick = { onAnimalClick(animal.id) }
                        )
                    }
                }
            }
        }

        if (state.farmId != null && content is UiState.Success) {
            AddButton(
                text = LanguageManager.getString("Add animals", "បន្ថែមសត្វ"),
                onClick = { onAddClick(state.farmId) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            )
        }
    }
}

@Composable
private fun NoAnimals(status: AnimalStatus) {
    EmptyView(
        icon = R.drawable.ic_animals,
        title = LanguageManager.getString("No animals here", "មិនមានសត្វនៅទីនេះ"),
        message = if (status == AnimalStatus.ACTIVE) {
            LanguageManager.getString(
                "Add an animal, or a whole flock at once, to track its health and production.",
                "បន្ថែមសត្វមួយក្បាល ឬមួយហ្វូងតែម្តង ដើម្បីតាមដានសុខភាព និងផលិតផល។"
            )
        } else {
            LanguageManager.getString(
                "Animals you mark as sold or dead show up here.",
                "សត្វដែលអ្នកកត់ថាបានលក់ ឬងាប់ នឹងបង្ហាញនៅទីនេះ។"
            )
        }
    )
}
