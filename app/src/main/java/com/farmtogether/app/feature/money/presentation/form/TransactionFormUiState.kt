package com.farmtogether.app.feature.money.presentation.form

import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.TransactionType

data class TransactionFormUiState(
    /** Success once the categories, the farms and the transaction being edited are there. */
    val loaded: UiState<Unit> = UiState.Loading,
    val isEditing: Boolean = false,
    /** The farms to choose from; empty when editing, because a transaction stays on its farm. */
    val farms: List<Farm> = emptyList(),
    val farmId: String? = null,
    val categories: List<Category> = emptyList(),
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: String? = null,
    val amount: String = "",
    val currency: Currency = Currency.KHR,
    val occurredOn: String = today(),
    val note: String = "",
    val amountError: UiText? = null,
    val categoryError: UiText? = null,
    val dateError: UiText? = null,
    val noteError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)
{
    val categoriesOfType: List<Category> get() = categories.filter { it.type == type }
}
