package com.farmtogether.app.feature.livestock.presentation.production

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
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.presentation.components.DeleteButton
import com.farmtogether.app.feature.livestock.presentation.components.displayName
import com.farmtogether.app.feature.livestock.presentation.components.unitName

@Composable
fun ProductionFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: ProductionFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isBusy

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit production", "កែប្រែផលិតផល")
        } else {
            LanguageManager.getString("New production", "ផលិតផលថ្មី")
        },
        subtitle = LanguageManager.getString("Eggs, milk or weight", "ស៊ុត ទឹកដោះ ឬទម្ងន់"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        ChoiceRow(
            options = ProductionType.entries.map { it to it.displayName() },
            selected = state.type,
            onSelect = viewModel::onTypeChange,
            enabled = enabled
        )
        AppTextField(
            label = LanguageManager.getString("Quantity", "បរិមាណ") + " (${unitName(state.unit)})",
            value = state.quantity,
            onValueChange = viewModel::onQuantityChange,
            icon = R.drawable.ic_report,
            placeholder = "12",
            error = state.quantityError?.text,
            enabled = enabled,
            keyboardType = KeyboardType.Decimal,
            onDone = viewModel::save
        )
        DateField(
            label = LanguageManager.getString("Date", "កាលបរិច្ឆេទ"),
            date = state.loggedOn,
            onDateChange = viewModel::onLoggedOnChange,
            error = state.loggedOnError?.text,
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
                text = LanguageManager.getString("Delete record", "លុបកំណត់ត្រា"),
                title = LanguageManager.getString("Delete this record?", "លុបកំណត់ត្រានេះ?"),
                message = LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។"),
                onDelete = viewModel::delete,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = enabled
            )
        }
    }
}
