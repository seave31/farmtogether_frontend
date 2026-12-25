package com.farmtogether.app.feature.livestock.presentation.animal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.livestock.domain.model.AnimalSex
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.Species
import com.farmtogether.app.feature.livestock.presentation.components.ChipPicker
import com.farmtogether.app.feature.livestock.presentation.components.displayName

@Composable
fun AnimalFormScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AnimalFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isSaving

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit animal", "កែប្រែសត្វ")
        } else {
            LanguageManager.getString("Add animals", "បន្ថែមសត្វ")
        },
        subtitle = LanguageManager.getString("One animal or a whole flock", "សត្វមួយក្បាល ឬមួយហ្វូង"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        ChipPicker(
            label = LanguageManager.getString("Kind", "ប្រភេទ"),
            options = Species.entries.map { it to it.displayName() },
            selected = state.species,
            onSelect = viewModel::onSpeciesChange,
            enabled = enabled
        )
        AppTextField(
            label = LanguageManager.getString("Name or tag (optional)", "ឈ្មោះ ឬលេខសម្គាល់ (មិនចាំបាច់)"),
            value = state.tag,
            onValueChange = viewModel::onTagChange,
            icon = R.drawable.ic_animals,
            placeholder = LanguageManager.getString("Batch A", "ក្រុម A"),
            error = state.tagError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences
        )
        AppTextField(
            label = LanguageManager.getString("How many", "ចំនួនក្បាល"),
            value = state.quantity,
            onValueChange = viewModel::onQuantityChange,
            icon = R.drawable.ic_report,
            placeholder = "1",
            error = state.quantityError?.text,
            enabled = enabled,
            keyboardType = KeyboardType.Number
        )
        AppTextField(
            label = LanguageManager.getString("Breed (optional)", "ពូជ (មិនចាំបាច់)"),
            value = state.breed,
            onValueChange = viewModel::onBreedChange,
            icon = R.drawable.ic_seed,
            placeholder = LanguageManager.getString("Local", "ពូជក្នុងស្រុក"),
            error = state.breedError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences
        )
        ChipPicker(
            label = LanguageManager.getString("Sex", "ភេទ"),
            options = listOf(null to LanguageManager.getString("Mixed or unknown", "ចម្រុះ ឬមិនដឹង")) +
                AnimalSex.entries.map { it to it.displayName() },
            selected = state.sex,
            onSelect = viewModel::onSexChange,
            enabled = enabled
        )
        DateField(
            label = LanguageManager.getString("Born on (optional)", "ថ្ងៃកំណើត (មិនចាំបាច់)"),
            date = state.bornOn,
            onDateChange = viewModel::onBornOnChange,
            error = state.bornOnError?.text,
            enabled = enabled,
            onClear = { viewModel.onBornOnChange(null) }
        )
        if (state.isEditing) {
            ChipPicker(
                label = LanguageManager.getString("Status", "ស្ថានភាព"),
                options = AnimalStatus.entries.map { it to it.displayName() },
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
