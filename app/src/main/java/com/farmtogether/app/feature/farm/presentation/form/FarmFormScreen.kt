package com.farmtogether.app.feature.farm.presentation.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.farm.presentation.components.FormScaffold

@Composable
fun FarmFormScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: FarmFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    FarmFormContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onProvinceChange = viewModel::onProvinceChange,
        onAreaChange = viewModel::onAreaChange,
        onSaveClick = viewModel::save,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    )
}

@Composable
private fun FarmFormContent(
    state: FarmFormUiState,
    onNameChange: (String) -> Unit,
    onProvinceChange: (String) -> Unit,
    onAreaChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit farm", "កែប្រែកសិដ្ឋាន")
        } else {
            LanguageManager.getString("New farm", "កសិដ្ឋានថ្មី")
        },
        subtitle = LanguageManager.getString("Its name, place and size", "ឈ្មោះ ទីតាំង និងទំហំ"),
        loaded = state.loaded,
        onRetry = onRetry,
        onBackClick = onBackClick
    ) {
        AppTextField(
            label = LanguageManager.getString("Farm name", "ឈ្មោះកសិដ្ឋាន"),
            value = state.name,
            onValueChange = onNameChange,
            icon = R.drawable.ic_farm,
            placeholder = "Dara Family Farm",
            error = state.nameError?.text,
            enabled = !state.isSaving,
            capitalization = KeyboardCapitalization.Words
        )
        AppTextField(
            label = LanguageManager.getString("Province / City", "ខេត្ត / រាជធានី"),
            value = state.province,
            onValueChange = onProvinceChange,
            icon = R.drawable.ic_location,
            placeholder = LanguageManager.getString("Takeo", "តាកែវ"),
            error = state.provinceError?.text,
            enabled = !state.isSaving,
            capitalization = KeyboardCapitalization.Words
        )
        AppTextField(
            label = LanguageManager.getString("Area in hectares (optional)", "ផ្ទៃដីជាហិកតា (មិនចាំបាច់)"),
            value = state.area,
            onValueChange = onAreaChange,
            icon = R.drawable.ic_both,
            placeholder = "2.5",
            error = state.areaError?.text,
            enabled = !state.isSaving,
            keyboardType = KeyboardType.Decimal,
            onDone = onSaveClick
        )
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = LanguageManager.getString("Save", "រក្សាទុក"),
            onClick = onSaveClick,
            isLoading = state.isSaving
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FarmFormScreenPreview() {
    FarmTogetherTheme {
        FarmFormContent(FarmFormUiState(), {}, {}, {}, {}, {}, {})
    }
}
