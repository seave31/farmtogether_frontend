package com.farmtogether.app.feature.crop.presentation.harvest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.ChoiceRow
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.DeleteButton
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.presentation.components.displayName

@Composable
fun HarvestFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: HarvestFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isBusy

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit harvest", "កែប្រែការប្រមូលផល")
        } else {
            LanguageManager.getString("New harvest", "ការប្រមូលផលថ្មី")
        },
        subtitle = LanguageManager.getString("How much you harvested", "បរិមាណដែលអ្នកប្រមូលបាន"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        AppTextField(
            label = LanguageManager.getString("Quantity", "បរិមាណ"),
            value = state.quantity,
            onValueChange = viewModel::onQuantityChange,
            icon = R.drawable.ic_report,
            placeholder = "120",
            error = state.quantityError?.text,
            enabled = enabled,
            keyboardType = KeyboardType.Decimal,
            onDone = viewModel::save
        )
        ChoiceRow(
            options = HarvestUnit.entries.map { it to it.displayName() },
            selected = state.unit,
            onSelect = viewModel::onUnitChange,
            enabled = enabled
        )
        DateField(
            label = LanguageManager.getString("Harvested on", "ថ្ងៃប្រមូលផល"),
            date = state.harvestedOn,
            onDateChange = viewModel::onHarvestedOnChange,
            error = state.harvestedOnError?.text,
            enabled = enabled
        )
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = LanguageManager.getString("Save", "រក្សាទុក"),
            onClick = viewModel::save,
            isLoading = state.isBusy
        )
        if (state.isEditing) {
            DeleteButton(
                text = LanguageManager.getString("Delete harvest", "លុបការប្រមូលផល"),
                title = LanguageManager.getString("Delete this harvest?", "លុបការប្រមូលផលនេះ?"),
                message = LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។"),
                onDelete = viewModel::delete,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = enabled
            )
        }
    }
}
