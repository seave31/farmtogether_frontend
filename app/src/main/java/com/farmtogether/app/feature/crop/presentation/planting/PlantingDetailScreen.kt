package com.farmtogether.app.feature.crop.presentation.planting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.DeleteButton
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.NoRecords
import com.farmtogether.app.core.ui.components.RecordsHeader
import com.farmtogether.app.core.ui.components.ShowAllButton
import com.farmtogether.app.core.ui.components.StatsCard
import com.farmtogether.app.core.ui.scene.CompactSceneHeight
import com.farmtogether.app.core.ui.scene.SceneEditButton
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.ui.scene.SheetTitle
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatDate
import com.farmtogether.app.core.util.formatMoney
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.presentation.components.amountText
import com.farmtogether.app.feature.crop.presentation.components.displayName
import com.farmtogether.app.feature.crop.presentation.components.summary
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard

/** How many records are shown before "Show all". */
private const val SHORT_LIST = 3

@Composable
fun PlantingDetailScreen(
    onEditClick: () -> Unit,
    onAddActivityClick: () -> Unit,
    onActivityClick: (activityId: String) -> Unit,
    onAddHarvestClick: () -> Unit,
    onHarvestClick: (harvestId: String) -> Unit,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: PlantingDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val content = state.content

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    SceneSheet(
        sunHeight = 0.6f,
        sceneHeight = CompactSceneHeight,
        onBackClick = onBackClick,
        trailing = {
            if (content is UiState.Success) SceneEditButton(onClick = onEditClick, enabled = !state.isDeleting)
        }
    ) {
        when (content) {
            UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(content.message.text, viewModel::load, Modifier.padding(top = 24.dp))
            is UiState.Success -> History(
                data = content.data,
                deleteError = state.deleteError?.text,
                isDeleting = state.isDeleting,
                onAddActivityClick = onAddActivityClick,
                onActivityClick = onActivityClick,
                onAddHarvestClick = onAddHarvestClick,
                onHarvestClick = onHarvestClick,
                onDelete = viewModel::delete
            )
        }
    }
}

@Composable
private fun History(
    data: PlantingHistory,
    deleteError: String?,
    isDeleting: Boolean,
    onAddActivityClick: () -> Unit,
    onActivityClick: (activityId: String) -> Unit,
    onAddHarvestClick: () -> Unit,
    onHarvestClick: (harvestId: String) -> Unit,
    onDelete: () -> Unit
) {
    var showAllActivities by rememberSaveable { mutableStateOf(false) }
    var showAllHarvests by rememberSaveable { mutableStateOf(false) }
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val planting = data.planting

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp + navigationBar),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
    ) {
        item {
            SheetTitle(
                title = planting.crop.displayName(),
                subtitle = planting.plotName + " · " + planting.summary(),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp)
            )
        }
        item {
            val total = formatMoney(data.harvestedKg, "")
            StatsCard(
                LanguageManager.getString("Planted", "ថ្ងៃដាំ") to shortDate(planting.plantedOn),
                LanguageManager.getString("Harvest due", "ត្រូវប្រមូលផល") to (planting.harvestDue?.let(::shortDate) ?: "–"),
                LanguageManager.getString("Total kg", "សរុប (គីឡូក្រាម)") to total
            )
        }

        item {
            RecordsHeader(LanguageManager.getString("Activities", "សកម្មភាព"), onAddActivityClick, enabled = !isDeleting)
        }
        if (data.activities.isEmpty()) {
            item {
                NoRecords(
                    LanguageManager.getString(
                        "Record watering, fertilizing, spraying and weeding.",
                        "កត់ត្រាការស្រោចទឹក ដាក់ជី បាញ់ថ្នាំ និងដកស្មៅ។"
                    )
                )
            }
        }
        items(
            if (showAllActivities) data.activities else data.activities.take(SHORT_LIST),
            key = { it.id }
        ) { activity ->
            NavigationCard(
                iconRes = R.drawable.ic_check,
                title = activity.type.displayName(),
                subtitle = listOfNotNull(formatDate(activity.doneOn).text, activity.notes).joinToString(" · "),
                onClick = { onActivityClick(activity.id) }
            )
        }
        if (!showAllActivities && data.activities.size > SHORT_LIST) {
            item { ShowAllButton(data.activities.size, onClick = { showAllActivities = true }) }
        }

        item {
            RecordsHeader(LanguageManager.getString("Harvests", "ការប្រមូលផល"), onAddHarvestClick, enabled = !isDeleting)
        }
        if (data.harvests.isEmpty()) {
            item {
                NoRecords(LanguageManager.getString("Record how much you harvest.", "កត់ត្រាបរិមាណដែលអ្នកប្រមូលបាន។"))
            }
        }
        items(if (showAllHarvests) data.harvests else data.harvests.take(SHORT_LIST), key = { it.id }) { harvest ->
            NavigationCard(
                iconRes = R.drawable.ic_report,
                title = harvest.amountText(),
                subtitle = formatDate(harvest.harvestedOn).text,
                onClick = { onHarvestClick(harvest.id) }
            )
        }
        if (!showAllHarvests && data.harvests.size > SHORT_LIST) {
            item { ShowAllButton(data.harvests.size, onClick = { showAllHarvests = true }) }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                deleteError?.let { FormError(message = it) }
                DeleteButton(
                    text = if (isDeleting) {
                        LanguageManager.getString("Deleting…", "កំពុងលុប…")
                    } else {
                        LanguageManager.getString("Delete crop", "លុបដំណាំ")
                    },
                    title = LanguageManager.getString("Delete this crop?", "លុបដំណាំនេះ?"),
                    message = LanguageManager.getString(
                        "Its activities and harvests will be deleted too. If the season is over, change its status " +
                            "instead. This can't be undone.",
                        "សកម្មភាព និងការប្រមូលផលរបស់វានឹងត្រូវលុបផងដែរ។ បើរដូវបានបញ្ចប់ សូមប្តូរស្ថានភាពជំនួសវិញ។ " +
                            "មិនអាចយកមកវិញបានទេ។"
                    ),
                    onDelete = onDelete,
                    enabled = !isDeleting
                )
            }
        }
    }
}

/** "5/12/26": day, month and year, short enough for the card. */
private fun shortDate(date: String): String {
    val (year, month, day) = date.split("-").map { it.toInt() }
    return "$day/$month/${year % 100}"
}
