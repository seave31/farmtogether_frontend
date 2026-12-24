package com.farmtogether.app.feature.farm.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTopBar
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatArea
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard

@Composable
fun FarmListScreen(
    onFarmClick: (farmId: String) -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: FarmListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    FarmListContent(
        state = state,
        onFarmClick = onFarmClick,
        onAddClick = onAddClick,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    )
}

@Composable
private fun FarmListContent(
    state: UiState<List<Farm>>,
    onFarmClick: (farmId: String) -> Unit,
    onAddClick: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = LanguageManager.getString("My farms", "កសិដ្ឋានរបស់ខ្ញុំ"),
                onBackClick = onBackClick,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            )
        },
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    contentColor = MaterialTheme.colorScheme.primaryContainer,
                    icon = { Icon(painterResource(R.drawable.ic_plus), null, Modifier.size(20.dp)) },
                    text = { Text(LanguageManager.getString("Add farm", "បន្ថែមកសិដ្ឋាន")) }
                )
            }
        }
    ) { innerPadding ->
        when (state) {
            UiState.Loading -> LoadingView(Modifier.padding(innerPadding))
            is UiState.Error -> ErrorView(state.message.text, onRetry, Modifier.padding(innerPadding))
            is UiState.Success -> if (state.data.isEmpty()) {
                EmptyView(
                    icon = R.drawable.ic_farm,
                    title = LanguageManager.getString("No farms yet", "មិនទាន់មានកសិដ្ឋាន"),
                    message = LanguageManager.getString(
                        "Add your first farm to start tracking your plots.",
                        "បន្ថែមកសិដ្ឋានដំបូងរបស់អ្នក ដើម្បីចាប់ផ្តើមតាមដានដីឡូត៍។"
                    ),
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                LazyColumn(
                    // Room at the end so the button never covers the last farm
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(state.data, key = { it.id }) { farm ->
                        NavigationCard(
                            iconRes = R.drawable.ic_farm,
                            title = farm.name,
                            subtitle = farm.summary(),
                            onClick = { onFarmClick(farm.id) }
                        )
                    }
                }
            }
        }
    }
}

/** "Takeo · 2.5 ha · Plots: 3" */
private fun Farm.summary(): String = listOfNotNull(
    province,
    areaHa?.let { "${formatArea(it)} ${LanguageManager.getString("ha", "ហិកតា")}" },
    "${LanguageManager.getString("Plots", "ដីឡូត៍")}: $plotCount"
).joinToString(" · ")

@Preview(showBackground = true)
@Composable
private fun FarmListScreenPreview() {
    FarmTogetherTheme {
        FarmListContent(
            state = UiState.Success(listOf(Farm("1", "Dara Family Farm", "Takeo", 2.5, plotCount = 3, animalCount = 12))),
            onFarmClick = {},
            onAddClick = {},
            onRetry = {},
            onBackClick = {}
        )
    }
}
