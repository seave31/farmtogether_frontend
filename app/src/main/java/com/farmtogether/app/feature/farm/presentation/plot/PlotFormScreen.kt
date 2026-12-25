package com.farmtogether.app.feature.farm.presentation.plot

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.ui.scene.FormScaffold

@Composable
fun PlotFormScreen(
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: PlotFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved, state.isDeleted) {
        if (state.isSaved) onSaved()
        if (state.isDeleted) onDeleted()
    }

    PlotFormContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onAreaChange = viewModel::onAreaChange,
        onSoilTypeChange = viewModel::onSoilTypeChange,
        onSaveClick = viewModel::save,
        onDelete = viewModel::delete,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    )
}

@Composable
private fun PlotFormContent(
    state: PlotFormUiState,
    onNameChange: (String) -> Unit,
    onAreaChange: (String) -> Unit,
    onSoilTypeChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = LanguageManager.getString("Delete this plot?", "លុបដីឡូត៍នេះ?"),
            message = LanguageManager.getString(
                "Its crops and harvests will be deleted too. This can't be undone.",
                "ដំណាំ និងការប្រមូលផលរបស់វានឹងត្រូវលុបផងដែរ ហើយមិនអាចយកមកវិញបានទេ។"
            ),
            confirmText = LanguageManager.getString("Delete", "លុប"),
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit plot", "កែប្រែដីឡូត៍")
        } else {
            LanguageManager.getString("New plot", "ដីឡូត៍ថ្មី")
        },
        subtitle = LanguageManager.getString("One piece of land on your farm", "ដីមួយកន្លែងនៅក្នុងកសិដ្ឋានរបស់អ្នក"),
        loaded = state.loaded,
        onRetry = onRetry,
        onBackClick = onBackClick
    ) {
        AppTextField(
            label = LanguageManager.getString("Plot name", "ឈ្មោះដីឡូត៍"),
            value = state.name,
            onValueChange = onNameChange,
            icon = R.drawable.ic_seed,
            placeholder = LanguageManager.getString("North field", "ស្រែខាងជើង"),
            error = state.nameError?.text,
            enabled = !state.isBusy,
            capitalization = KeyboardCapitalization.Sentences
        )
        AppTextField(
            label = LanguageManager.getString("Area in hectares (optional)", "ផ្ទៃដីជាហិកតា (មិនចាំបាច់)"),
            value = state.area,
            onValueChange = onAreaChange,
            icon = R.drawable.ic_both,
            placeholder = "0.5",
            error = state.areaError?.text,
            enabled = !state.isBusy,
            keyboardType = KeyboardType.Decimal
        )
        AppTextField(
            label = LanguageManager.getString("Soil type (optional)", "ប្រភេទដី (មិនចាំបាច់)"),
            value = state.soilType,
            onValueChange = onSoilTypeChange,
            icon = R.drawable.ic_farm,
            placeholder = LanguageManager.getString("Clay", "ដីឥដ្ឋ"),
            error = state.soilTypeError?.text,
            enabled = !state.isBusy,
            capitalization = KeyboardCapitalization.Sentences,
            onDone = onSaveClick
        )
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = LanguageManager.getString("Save", "រក្សាទុក"),
            onClick = onSaveClick,
            isLoading = state.isBusy
        )
        if (state.isEditing) {
            TextButton(
                onClick = { showDeleteDialog = true },
                enabled = !state.isBusy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(LanguageManager.getString("Delete plot", "លុបដីឡូត៍"))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlotFormScreenPreview() {
    FarmTogetherTheme {
        PlotFormContent(PlotFormUiState(isEditing = true, name = "North field"), {}, {}, {}, {}, {}, {}, {})
    }
}
