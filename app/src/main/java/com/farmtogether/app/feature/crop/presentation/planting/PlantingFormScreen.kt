package com.farmtogether.app.feature.crop.presentation.planting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.core.ui.components.ChipPicker
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.crop.presentation.components.displayName

@Composable
fun PlantingFormScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: PlantingFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isSaving

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit crop", "កែប្រែដំណាំ")
        } else {
            LanguageManager.getString("Plant a crop", "ដាំដំណាំ")
        },
        subtitle = LanguageManager.getString("One crop for one season", "ដំណាំមួយមុខសម្រាប់មួយរដូវ"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        ChipPicker(
            label = LanguageManager.getString("Crop", "ដំណាំ"),
            options = state.crops.map { it.id to it.displayName() },
            selected = state.cropId,
            onSelect = { id -> id?.let(viewModel::onCropChange) },
            error = state.cropError?.text,
            enabled = enabled
        )
        DateField(
            label = LanguageManager.getString("Planted on", "ថ្ងៃដាំ"),
            date = state.plantedOn,
            onDateChange = viewModel::onPlantedOnChange,
            error = state.plantedOnError?.text,
            enabled = enabled
        )
        DateField(
            label = LanguageManager.getString("Harvest due (optional)", "ថ្ងៃត្រូវប្រមូលផល (មិនចាំបាច់)"),
            date = state.harvestDue,
            onDateChange = viewModel::onHarvestDueChange,
            error = state.harvestDueError?.text,
            enabled = enabled,
            earliest = state.plantedOn,
            latest = null,
            onClear = { viewModel.onHarvestDueChange(null) }
        )
        if (state.isEditing) {
            ChipPicker(
                label = LanguageManager.getString("Status", "ស្ថានភាព"),
                options = PlantingStatus.entries.map { it to it.displayName() },
                selected = state.status,
                onSelect = viewModel::onStatusChange,
                enabled = enabled
            )
        }
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = LanguageManager.getString("Save", "រក្សាទុក"),
            onClick = viewModel::save,
            isLoading = state.isSaving
        )
    }
}
