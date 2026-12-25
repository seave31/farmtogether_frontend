package com.farmtogether.app.feature.livestock.presentation.production

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.amountToInput
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.parseAmount
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductionFormUiState(
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val type: ProductionType = ProductionType.EGGS,
    val quantity: String = "",
    val unit: String = defaultUnit(ProductionType.EGGS),
    val loggedOn: String = today(),
    val quantityError: UiText? = null,
    val loggedOnError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)

/** Every kind of production is counted in one unit, so that the numbers can be compared. */
fun defaultUnit(type: ProductionType): String = when(type)
{
    ProductionType.EGGS   -> "eggs"
    ProductionType.MILK   -> "L"
    ProductionType.WEIGHT -> "kg"
}

/** The most the backend accepts. */
private const val MAX_PRODUCTION = 10_000_000_000.0

/** Adds, edits or deletes a production log. */
@HiltViewModel
class ProductionFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val livestockRepository: LivestockRepository,
): ViewModel()
{
    /** Arguments of ProductionFormRoute. */
    private val animalId: String = checkNotNull(savedStateHandle["animalId"])
    private val logId: String? = savedStateHandle["logId"]

    private val _state = MutableStateFlow(ProductionFormUiState(isEditing = logId != null))
    val state: StateFlow<ProductionFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onTypeChange(type: ProductionType) = _state.update {
        if(it.type == type) it else it.copy(type = type, unit = defaultUnit(type), formError = null)
    }

    fun onQuantityChange(value: String) = _state.update { it.copy(quantity = value, quantityError = null, formError = null) }
    fun onLoggedOnChange(date: String) = _state.update { it.copy(loggedOn = date, loggedOnError = null, formError = null) }

    /** Fills in the log being edited. The backend has no call for a single one. */
    fun load()
    {
        if(logId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            livestockRepository.getProductionLogs(animalId)
                .andThen { logs ->
                    logs.find { it.id == logId }?.let { ApiResult.Success(it) }
                        ?: ApiResult.Error(404, ApiError(ApiError.NOT_FOUND))
                }
                .onSuccess { log ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            type = log.type,
                            quantity = amountToInput(log.quantity),
                            unit = log.unit,
                            loggedOn = log.loggedOn,
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        val form = _state.value
        if(form.isBusy) return

        val quantity = parseAmount(form.quantity)?.takeIf { it <= MAX_PRODUCTION }
        if(quantity == null)
        {
            _state.update { it.copy(quantityError = UiText("Enter a number, for example 12.5", "សូមបញ្ចូលចំនួន ឧទាហរណ៍ 12.5")) }
            return
        }

        _state.update { it.copy(isBusy = true, formError = null) }
        val input = ProductionInput(form.type, quantity, form.unit, form.loggedOn)
        viewModelScope.launch {
            val result = if(logId == null) livestockRepository.createProductionLog(animalId, input)
            else livestockRepository.updateProductionLog(logId, input)

            result
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            quantityError = failure.fieldError("quantity"),
                            loggedOnError = failure.fieldError("loggedOn"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    fun delete()
    {
        if(logId == null || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            livestockRepository.deleteProductionLog(logId)
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
