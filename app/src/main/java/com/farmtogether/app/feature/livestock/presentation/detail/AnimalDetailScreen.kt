package com.farmtogether.app.feature.livestock.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.ui.scene.CompactSceneHeight
import com.farmtogether.app.core.ui.scene.SceneControlColor
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.ui.scene.SheetTitle
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatDate
import com.farmtogether.app.core.util.formatMoney
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.presentation.components.DeleteButton
import com.farmtogether.app.feature.livestock.presentation.components.age
import com.farmtogether.app.feature.livestock.presentation.components.displayName
import com.farmtogether.app.feature.livestock.presentation.components.unitName

/** How many records are shown before "Show all". */
private const val SHORT_LIST = 3

@Composable
fun AnimalDetailScreen(
    onEditClick: () -> Unit,
    onAddHealthClick: () -> Unit,
    onHealthClick: (recordId: String) -> Unit,
    onAddProductionClick: () -> Unit,
    onProductionClick: (logId: String) -> Unit,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AnimalDetailViewModel = hiltViewModel()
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
            is UiState.Error -> ErrorView(content.message.text, viewModel::load, Modifier.padding(top = 24.dp))
            is UiState.Success -> AnimalHistory(
                data = content.data,
                deleteError = state.deleteError?.text,
                isDeleting = state.isDeleting,
                onAddHealthClick = onAddHealthClick,
                onHealthClick = onHealthClick,
                onAddProductionClick = onAddProductionClick,
                onProductionClick = onProductionClick,
                onDelete = viewModel::delete
            )
        }
    }
}

@Composable
private fun AnimalHistory(
    data: AnimalWithHistory,
    deleteError: String?,
    isDeleting: Boolean,
    onAddHealthClick: () -> Unit,
    onHealthClick: (recordId: String) -> Unit,
    onAddProductionClick: () -> Unit,
    onProductionClick: (logId: String) -> Unit,
    onDelete: () -> Unit
) {
    var showAllHealth by rememberSaveable { mutableStateOf(false) }
    var showAllProduction by rememberSaveable { mutableStateOf(false) }
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val animal = data.animal

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp + navigationBar),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
    ) {
        item {
            SheetTitle(
                title = animal.displayName(),
                subtitle = listOfNotNull(
                    animal.species.displayName().takeIf { animal.tag != null },
                    animal.breed,
                    animal.sex?.displayName()
                ).joinToString(" · ").ifEmpty { null },
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp)
            )
        }
        item { AnimalStats(animal) }

        item {
            HistoryHeader(LanguageManager.getString("Health", "សុខភាព"), onAddHealthClick, enabled = !isDeleting)
        }
        if (data.health.isEmpty()) {
            item {
                NoRecords(
                    LanguageManager.getString(
                        "Record vaccines, treatments and checkups, and get reminded of the next one.",
                        "កត់ត្រាវ៉ាក់សាំង ការព្យាបាល និងការពិនិត្យ ហើយទទួលការរំលឹកលើកក្រោយ។"
                    )
                )
            }
        }
        items(if (showAllHealth) data.health else data.health.take(SHORT_LIST), key = { it.id }) { record ->
            NavigationCard(
                iconRes = R.drawable.ic_medicine,
                title = record.type.displayName(),
                subtitle = listOfNotNull(
                    formatDate(record.doneOn).text,
                    record.nextDue?.let {
                        LanguageManager.getString("next ${formatDate(it).en}", "លើកក្រោយ ${formatDate(it).km}")
                    },
                    record.notes
                ).joinToString(" · "),
                onClick = { onHealthClick(record.id) }
            )
        }
        if (!showAllHealth && data.health.size > SHORT_LIST) {
            item { ShowAllButton(data.health.size, onClick = { showAllHealth = true }) }
        }

        item {
            HistoryHeader(
                LanguageManager.getString("Production", "ផលិតផល"), onAddProductionClick, enabled = !isDeleting
            )
        }
        if (data.production.isEmpty()) {
            item {
                NoRecords(LanguageManager.getString("Record eggs, milk or weight.", "កត់ត្រាស៊ុត ទឹកដោះ ឬទម្ងន់។"))
            }
        }
        items(if (showAllProduction) data.production else data.production.take(SHORT_LIST), key = { it.id }) { log ->
            NavigationCard(
                iconRes = R.drawable.ic_report,
                title = "${formatMoney(log.quantity, "")} ${unitName(log.unit)}",
                subtitle = "${log.type.displayName()} · ${formatDate(log.loggedOn).text}",
                onClick = { onProductionClick(log.id) }
            )
        }
        if (!showAllProduction && data.production.size > SHORT_LIST) {
            item { ShowAllButton(data.production.size, onClick = { showAllProduction = true }) }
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
                        LanguageManager.getString("Delete animal", "លុបសត្វ")
                    },
                    title = LanguageManager.getString("Delete ${animal.displayName()}?", "លុប ${animal.displayName()}?"),
                    message = LanguageManager.getString(
                        "Its health and production records will be deleted too. If it was sold or died, change its " +
                            "status instead. This can't be undone.",
                        "កំណត់ត្រាសុខភាព និងផលិតផលរបស់វានឹងត្រូវលុបផងដែរ។ បើបានលក់ ឬងាប់ សូមប្តូរស្ថានភាពជំនួសវិញ។ " +
                            "មិនអាចយកមកវិញបានទេ។"
                    ),
                    onDelete = onDelete,
                    enabled = !isDeleting
                )
            }
        }
    }
}

@Composable
private fun HistoryHeader(title: String, onAddClick: () -> Unit, enabled: Boolean) {
    SectionHeader(title = title, modifier = Modifier.padding(start = 4.dp, top = 10.dp)) {
        FilledTonalButton(
            onClick = onAddClick,
            enabled = enabled,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Text(LanguageManager.getString("+ Add", "+ បន្ថែម"), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NoRecords(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ShowAllButton(count: Int, onClick: () -> Unit) {
    SecondaryButton(
        text = LanguageManager.getString("Show all $count", "បង្ហាញទាំង $count"),
        onClick = onClick
    )
}

@Composable
private fun AnimalStats(animal: Animal) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = FieldGreen,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 18.dp)) {
            Stat(LanguageManager.getString("Head", "ក្បាល"), animal.quantity.toString(), Modifier.weight(1f))
            Stat(LanguageManager.getString("Age", "អាយុ"), animal.age() ?: "–", Modifier.weight(1f))
            Stat(LanguageManager.getString("Status", "ស្ថានភាព"), animal.status.displayName(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
    }
}
