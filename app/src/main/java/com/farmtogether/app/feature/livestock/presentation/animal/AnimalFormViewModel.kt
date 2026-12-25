package com.farmtogether.app.feature.livestock.presentation.animal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalSex
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.Species
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_QUANTITY = 1_000_000

data class AnimalFormUiState(
    /** Success straight away for new animals; for existing ones, once their values are filled in. */
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val species: Species = Species.CHICKEN,
    val tag: String = "",
    val breed: String = "",
    val quantity: String = "1",
    val sex: AnimalSex? = null,
    val bornOn: String? = null,
    val status: AnimalStatus = AnimalStatus.ACTIVE,
    val tagError: UiText? = null,
    val breedError: UiText? = null,
    val quantityError: UiText? = null,
    val bornOnError: UiText? = null,
    val formError: UiText? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)

/** Adds or edits an animal or a flock. */
@HiltViewModel
class AnimalFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val livestockRepository: LivestockRepository,
): ViewModel()
{
    /** Arguments of AnimalFormRoute; one of them is always set. */
    private val animalId: String? = savedStateHandle["animalId"]
    private val farmId: String? = savedStateHandle["farmId"]

    private val _state = MutableStateFlow(AnimalFormUiState(isEditing = animalId != null))
    val state: StateFlow<AnimalFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onSpeciesChange(species: Species) = _state.update { it.copy(species = species, formError = null) }
    fun onTagChange(value: String) = _state.update { it.copy(tag = value, tagError = null, formError = null) }
    fun onBreedChange(value: String) = _state.update { it.copy(breed = value, breedError = null, formError = null) }
    fun onQuantityChange(value: String) = _state.update { it.copy(quantity = value, quantityError = null, formError = null) }
    fun onSexChange(sex: AnimalSex?) = _state.update { it.copy(sex = sex, formError = null) }
    fun onBornOnChange(date: String?) = _state.update { it.copy(bornOn = date, bornOnError = null, formError = null) }
    fun onStatusChange(status: AnimalStatus) = _state.update { it.copy(status = status, formError = null) }

    /** Fills in the animal being edited. */
    fun load()
    {
        if(animalId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            livestockRepository.getAnimal(animalId)
                .onSuccess { animal ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            species = animal.species,
                            tag = animal.tag.orEmpty(),
                            breed = animal.breed.orEmpty(),
                            quantity = animal.quantity.toString(),
                            sex = animal.sex,
                            bornOn = animal.bornOn,
                            status = animal.status,
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        val form = _state.value
        if(form.isSaving) return

        val quantity = form.quantity.trim().toIntOrNull()?.takeIf { it in 1..MAX_QUANTITY }
        if(quantity == null)
        {
            _state.update {
                it.copy(quantityError = UiText("Enter a number from 1 to 1,000,000", "សូមបញ្ចូលចំនួនពី 1 ដល់ 1,000,000"))
            }
            return
        }

        _state.update { it.copy(isSaving = true, formError = null) }
        val input = AnimalInput(
            species = form.species,
            breed = form.breed.trim().ifEmpty { null },
            tag = form.tag.trim().ifEmpty { null },
            quantity = quantity,
            sex = form.sex,
            bornOn = form.bornOn,
            status = form.status,
        )
        viewModelScope.launch {
            val result = if(animalId == null) livestockRepository.createAnimal(checkNotNull(farmId), input)
            else livestockRepository.updateAnimal(animalId, input)

            result
                .onSuccess { _state.update { it.copy(isSaved = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            tagError = failure.fieldError("tag"),
                            breedError = failure.fieldError("breed"),
                            quantityError = failure.fieldError("quantity"),
                            bornOnError = failure.fieldError("bornOn"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }
}
