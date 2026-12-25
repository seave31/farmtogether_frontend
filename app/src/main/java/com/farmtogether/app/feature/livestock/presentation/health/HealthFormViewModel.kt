package com.farmtogether.app.feature.livestock.presentation.health

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.combined
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HealthFormUiState(
    val loaded: UiState<Unit> = UiState.Loading,
    val isEditing: Boolean = false,
    /** Records that care which was due is done now. */
    val isDueCare: Boolean = false,
    /** The animals to choose from; empty when the animal is already known. */
    val animals: List<Animal> = emptyList(),
    val animalId: String? = null,
    val type: HealthType = HealthType.VACCINE,
    val doneOn: String = today(),
    val nextDue: String? = null,
    val notes: String = "",
    val animalError: UiText? = null,
    val doneOnError: UiText? = null,
    val nextDueError: UiText? = null,
    val notesError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)

/** Adds, edits or deletes a health record, or records that due care is done. */
@HiltViewModel
class HealthFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
    private val livestockRepository: LivestockRepository,
): ViewModel()
{
    /** Arguments of HealthFormRoute. */
    private val animalId: String? = savedStateHandle["animalId"]
    private val recordId: String? = savedStateHandle["recordId"]
    private val isDone: Boolean = savedStateHandle["isDone"] ?: false

    /** The record that said this care was due. */
    private var reminder: HealthRecord? = null

    /** The new record is saved, so trying again only has to clear the [reminder]. */
    private var isCreated = false

    private val _state = MutableStateFlow(
        HealthFormUiState(isEditing = recordId != null && ! isDone, isDueCare = isDone, animalId = animalId)
    )
    val state: StateFlow<HealthFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onAnimalChange(animalId: String) = _state.update { it.copy(animalId = animalId, animalError = null, formError = null) }
    fun onTypeChange(type: HealthType) = _state.update { it.copy(type = type, formError = null) }
    fun onDoneOnChange(date: String) = _state.update { it.copy(doneOn = date, doneOnError = null, nextDueError = null, formError = null) }
    fun onNextDueChange(date: String?) = _state.update { it.copy(nextDue = date, nextDueError = null, formError = null) }
    fun onNotesChange(value: String) = _state.update { it.copy(notes = value, notesError = null, formError = null) }

    fun load()
    {
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            val result: ApiResult<Unit> = when
            {
                animalId == null -> loadAnimals()
                recordId != null -> loadRecord(animalId, recordId)
                else             -> ApiResult.Success(Unit)
            }
            _state.update { it.copy(loaded = result.toUiState()) }
            if(result is ApiResult.Success && animalId == null && _state.value.animals.isEmpty())
            {
                val message = UiText("Add your animals first, on the Livestock tab.", "សូមបន្ថែមសត្វរបស់អ្នកជាមុនសិន នៅផ្ទាំងសត្វ។")
                _state.update { it.copy(loaded = UiState.Error(message)) }
            }
        }
    }

    private suspend fun loadAnimals(): ApiResult<Unit> = farmRepository.getFarms().andThen { farms ->
        val results = coroutineScope {
            farms.map { farm -> async { livestockRepository.getAnimals(farm.id, AnimalStatus.ACTIVE) } }.awaitAll()
        }
        results.combined().andThen { animals ->
            _state.update { it.copy(animals = animals, animalId = it.animalId ?: animals.singleOrNull()?.id) }
            ApiResult.Success(Unit)
        }
    }

    /** The backend has no call for a single record. */
    private suspend fun loadRecord(animalId: String, recordId: String): ApiResult<Unit> =
        livestockRepository.getHealthRecords(animalId).andThen { records ->
            val record = records.find { it.id == recordId }
                ?: return ApiResult.Error(404, ApiError(ApiError.NOT_FOUND))
            if(isDone)
            {
                reminder = record
                _state.update { it.copy(type = record.type) }
            }
            else _state.update {
                it.copy(
                    type = record.type, doneOn = record.doneOn, nextDue = record.nextDue, notes = record.notes.orEmpty(),
                )
            }
            ApiResult.Success(Unit)
        }

    fun save()
    {
        if(_state.value.isBusy) return

        val form = _state.value.let {
            it.copy(
                animalError = if(it.animalId == null) UiText("Choose an animal", "សូមជ្រើសរើសសត្វ") else null,
                nextDueError = if(it.nextDue != null && it.nextDue <= it.doneOn) UiText("Must be after the date above", "ត្រូវនៅក្រោយកាលបរិច្ឆេទខាងលើ") else null,
                formError = null,
            )
        }
        if(form.animalId == null || form.nextDueError != null)
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isBusy = true)
        val input = HealthInput(form.type, form.doneOn, form.nextDue, form.notes.trim().ifEmpty { null })
        viewModelScope.launch {
            val result = if(form.isEditing && recordId != null) livestockRepository.updateHealthRecord(recordId, input)
            else create(form.animalId, input).andThen { clearReminder() }

            result
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            doneOnError = failure.fieldError("doneOn"),
                            nextDueError = failure.fieldError("nextDue"),
                            notesError = failure.fieldError("notes"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    private suspend fun create(animalId: String, input: HealthInput): ApiResult<Any>
    {
        if(isCreated) return ApiResult.Success(Unit)
        return livestockRepository.createHealthRecord(animalId, input).onSuccess { isCreated = true }
    }

    /** Without this the old record would stay due. It is kept, only without its next date. */
    private suspend fun clearReminder(): ApiResult<Any>
    {
        val record = reminder ?: return ApiResult.Success(Unit)
        return livestockRepository.updateHealthRecord(
            record.id, HealthInput(record.type, record.doneOn, nextDue = null, notes = record.notes)
        )
    }

    fun delete()
    {
        if(recordId == null || isDone || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            livestockRepository.deleteHealthRecord(recordId)
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
