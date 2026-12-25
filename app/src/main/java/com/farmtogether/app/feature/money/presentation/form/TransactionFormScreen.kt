package com.farmtogether.app.feature.money.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.ChoiceChip
import com.farmtogether.app.core.ui.components.ChoiceRow
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.farm.presentation.components.FarmChips
import com.farmtogether.app.feature.money.presentation.components.label

@Composable
fun TransactionFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: TransactionFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    TransactionFormContent(
        state = state,
        onFarmChange = viewModel::onFarmChange,
        onTypeChange = viewModel::onTypeChange,
        onCategoryChange = viewModel::onCategoryChange,
        onAmountChange = viewModel::onAmountChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onDateChange = viewModel::onDateChange,
        onNoteChange = viewModel::onNoteChange,
        onSaveClick = viewModel::save,
        onDelete = viewModel::delete,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    )
}

@Composable
private fun TransactionFormContent(
    state: TransactionFormUiState,
    onFarmChange: (farmId: String) -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onCategoryChange: (categoryId: String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (Currency) -> Unit,
    onDateChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = LanguageManager.getString("Delete this transaction?", "លុបប្រតិបត្តិការនេះ?"),
            message = LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។"),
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
            LanguageManager.getString("Edit transaction", "កែប្រែប្រតិបត្តិការ")
        } else {
            LanguageManager.getString("New transaction", "ប្រតិបត្តិការថ្មី")
        },
        subtitle = LanguageManager.getString("Money in or out of your farm", "ប្រាក់ចូល ឬចេញពីកសិដ្ឋានរបស់អ្នក"),
        loaded = state.loaded,
        onRetry = onRetry,
        onBackClick = onBackClick
    ) {
        if (state.farms.size > 1) {
            FarmChips(state.farms, state.farmId, onFarmChange, enabled = !state.isBusy)
        }

        ChoiceRow(
            options = listOf(
                TransactionType.EXPENSE to LanguageManager.getString("Expense", "ចំណាយ"),
                TransactionType.INCOME to LanguageManager.getString("Income", "ចំណូល")
            ),
            selected = state.type,
            onSelect = onTypeChange,
            enabled = !state.isBusy
        )
        AppTextField(
            label = LanguageManager.getString("Amount", "ចំនួនទឹកប្រាក់"),
            value = state.amount,
            onValueChange = onAmountChange,
            icon = R.drawable.ic_wallet,
            placeholder = if (state.currency == Currency.KHR) "10,000" else "2.50",
            error = state.amountError?.text,
            enabled = !state.isBusy,
            keyboardType = KeyboardType.Decimal
        )
        ChoiceRow(
            options = listOf(
                Currency.KHR to LanguageManager.getString("៛ Riel", "៛ រៀល"),
                Currency.USD to LanguageManager.getString("$ Dollar", "$ ដុល្លារ")
            ),
            selected = state.currency,
            onSelect = onCurrencyChange,
            enabled = !state.isBusy
        )
        CategoryPicker(state, onCategoryChange)
        DateField(
            label = LanguageManager.getString("Date", "កាលបរិច្ឆេទ"),
            date = state.occurredOn,
            onDateChange = onDateChange,
            error = state.dateError?.text,
            enabled = !state.isBusy
        )
        AppTextField(
            label = LanguageManager.getString("Note (optional)", "កំណត់ចំណាំ (មិនចាំបាច់)"),
            value = state.note,
            onValueChange = onNoteChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString("Sold 40 kg of chicken", "លក់មាន់ 40 គីឡូ"),
            error = state.noteError?.text,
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
                Text(LanguageManager.getString("Delete transaction", "លុបប្រតិបត្តិការ"))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(state: TransactionFormUiState, onCategoryChange: (categoryId: String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = LanguageManager.getString("Category", "ប្រភេទ"),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.selectableGroup()
        ) {
            state.categoriesOfType.forEach { category ->
                ChoiceChip(
                    text = category.label,
                    isSelected = category.id == state.categoryId,
                    onClick = { onCategoryChange(category.id) },
                    enabled = !state.isBusy
                )
            }
        }
        state.categoryError?.let {
            Text(text = it.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
