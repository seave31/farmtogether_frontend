package com.farmtogether.app.feature.farm.presentation.list

import com.farmtogether.app.feature.farm.presentation.components.FarmSceneHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.scene.FarmScene
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.ui.scene.SheetTitle
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatArea
import com.farmtogether.app.feature.farm.domain.model.Farm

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
    SceneSheet(
        sunHeight = 0.6f,
        sceneHeight = FarmSceneHeight,
        onBackClick = onBackClick,
        overlay = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = SunGold,
                    contentColor = FieldGreen,
                    icon = { Icon(painterResource(R.drawable.ic_plus), null, Modifier.size(20.dp)) },
                    text = {
                        Text(
                            text = LanguageManager.getString("Add farm", "បន្ថែមកសិដ្ឋាន"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(20.dp)
                )
            }
        }
    ) {
        LazyColumn(
            // Room at the end so the button never covers the last farm
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 600.dp)
        ) {
            item {
                SheetTitle(
                    title = LanguageManager.getString("My farms", "កសិដ្ឋានរបស់ខ្ញុំ"),
                    subtitle = (state as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }?.totals(),
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp)
                )
            }
            when (state) {
                UiState.Loading -> item { LoadingView(Modifier.padding(vertical = 48.dp)) }
                is UiState.Error -> item { ErrorView(state.message.text, onRetry) }
                is UiState.Success -> if (state.data.isEmpty()) {
                    item {
                        EmptyView(
                            icon = R.drawable.ic_farm,
                            title = LanguageManager.getString("No farms yet", "មិនទាន់មានកសិដ្ឋាន"),
                            message = LanguageManager.getString(
                                "Add your first farm to start tracking your plots.",
                                "បន្ថែមកសិដ្ឋានដំបូងរបស់អ្នក ដើម្បីចាប់ផ្តើមតាមដានដីឡូត៍។"
                            )
                        )
                    }
                } else {
                    items(state.data, key = { it.id }) { farm ->
                        FarmCard(farm = farm, onClick = { onFarmClick(farm.id) })
                    }
                }
            }
        }
    }
}

/** A small picture of the farm with its name and numbers. */
@Composable
private fun FarmCard(farm: Farm, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            FarmScene(
                sunHeight = 0.6f,
                animated = false,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 8.dp)
            ) {
                Text(
                    text = farm.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = farm.province,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = summary(farm.areaHa, farm.plotCount),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

/** All farms together. */
private fun List<Farm>.totals(): String =
    summary(areaHa = mapNotNull { it.areaHa }.takeIf { it.isNotEmpty() }?.sum(), plotCount = sumOf { it.plotCount })

/** "2.5 ha · Plots: 3" */
private fun summary(areaHa: Double?, plotCount: Int): String = listOfNotNull(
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
