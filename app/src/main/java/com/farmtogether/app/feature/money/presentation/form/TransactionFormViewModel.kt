package com.farmtogether.app.feature.money.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.amountToInput
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.parseAmount
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Adds, edits or deletes a transaction. */
@HiltViewModel
class TransactionFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
    private val moneyRepository: MoneyRepository,
): ViewModel()
{
    /** Arguments of TransactionFormRoute. */
    private val transactionId: String? = savedStateHandle["transactionId"]
    private val preferredFarmId: String? = savedStateHandle["farmId"]

    private val _state = MutableStateFlow(TransactionFormUiState(isEditing = transactionId != null))
    val state: StateFlow<TransactionFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onFarmChange(farmId: String) = _state.update { it.copy(farmId = farmId, formError = null) }

    /** Every category belongs to one type, so the chosen one no longer fits. */
    fun onTypeChange(type: TransactionType) = _state.update {
        if(it.type == type) it else it.copy(type = type, categoryId = null, categoryError = null, formError = null)
    }

    fun onCategoryChange(categoryId: String) =
        _state.update { it.copy(categoryId = categoryId, categoryError = null, formError = null) }

    fun onAmountChange(value: String) = _state.update { it.copy(amount = value, amountError = null, formError = null) }
    fun onCurrencyChange(currency: Currency) = _state.update { it.copy(currency = currency, formError = null) }
    fun onDateChange(date: String) = _state.update { it.copy(occurredOn = date, dateError = null, formError = null) }
    fun onNoteChange(value: String) = _state.update { it.copy(note = value, noteError = null, formError = null) }

    fun load()
    {
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            val categories = async { moneyRepository.getCategories() }
            val rest = if(transactionId == null) loadFarms() else loadTransaction(transactionId)
            val failure = rest ?: categories.await().let { result ->
                result.onSuccess { list -> _state.update { it.copy(categories = list) } }
                (result.toUiState() as? UiState.Error)?.message
            }
            _state.update { it.copy(loaded = if(failure == null) UiState.Success(Unit) else UiState.Error(failure)) }
        }
    }

    /** Returns what went wrong, or null. */
    private suspend fun loadFarms(): UiText?
    {
        val result = farmRepository.getFarms().toUiState()
        val farms = (result as? UiState.Success)?.data ?: return (result as? UiState.Error)?.message
        if(farms.isEmpty()) return UiText("Add a farm first, then you can track its money.", "សូមបន្ថែមកសិដ្ឋានជាមុនសិន ដើម្បីកត់ត្រាប្រាក់របស់វា។")

        _state.update { state ->
            val chosen = farms.find { it.id == (state.farmId ?: preferredFarmId) } ?: farms.first()
            state.copy(farms = farms, farmId = chosen.id)
        }
        return null
    }

    private suspend fun loadTransaction(id: String): UiText?
    {
        val result = moneyRepository.getTransaction(id).toUiState()
        val transaction = (result as? UiState.Success)?.data ?: return (result as? UiState.Error)?.message
        _state.update {
            it.copy(
                farmId = transaction.farmId,
                type = transaction.type,
                categoryId = transaction.category.id,
                amount = amountToInput(transaction.amount),
                currency = transaction.currency,
                occurredOn = transaction.occurredOn,
                note = transaction.note.orEmpty(),
            )
        }
        return null
    }

    fun save()
    {
        if(_state.value.isBusy) return

        val amount = parseAmount(_state.value.amount)
        val form = _state.value.let {
            it.copy(
                amountError = if(amount == null) UiText("Enter an amount, for example 10,000", "សូមបញ្ចូលចំនួនទឹកប្រាក់ ឧទាហរណ៍ 10,000") else null,
                categoryError = if(it.categoryId == null) UiText("Choose a category", "សូមជ្រើសរើសប្រភេទ") else null,
                formError = null,
            )
        }
        val farmId = form.farmId
        if(amount == null || form.categoryId == null || farmId == null)
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isBusy = true)
        val input = TransactionInput(
            categoryId = form.categoryId,
            amount = amount,
            currency = form.currency,
            occurredOn = form.occurredOn,
            note = form.note.trim().ifEmpty { null },
        )
        viewModelScope.launch {
            val result = if(transactionId == null) moneyRepository.createTransaction(farmId, input)
            else moneyRepository.updateTransaction(transactionId, input)

            result
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            amountError = failure.fieldError("amount"),
                            categoryError = failure.fieldError("categoryId"),
                            dateError = failure.fieldError("occurredOn"),
                            noteError = failure.fieldError("note"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    fun delete()
    {
        if(transactionId == null || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            moneyRepository.deleteTransaction(transactionId)
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
