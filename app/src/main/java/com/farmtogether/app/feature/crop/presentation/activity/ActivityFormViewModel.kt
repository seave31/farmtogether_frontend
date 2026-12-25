package com.farmtogether.app.feature.crop.presentation.activity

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
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityFormUiState(
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val type: ActivityType = ActivityType.WATER,
    val doneOn: String = today(),
    val notes: String = "",
    val doneOnError: UiText? = null,
    val notesError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)

/** Adds, edits or deletes something that was done for a crop. */
@HiltViewModel
class ActivityFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cropRepository: CropRepository,
): ViewModel()
{
    /** Arguments of ActivityFormRoute. */
    private val plantingId: String = checkNotNull(savedStateHandle["plantingId"])
    private val activityId: String? = savedStateHandle["activityId"]

    private val _state = MutableStateFlow(ActivityFormUiState(isEditing = activityId != null))
    val state: StateFlow<ActivityFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onTypeChange(type: ActivityType) = _state.update { it.copy(type = type, formError = null) }
    fun onDoneOnChange(date: String) = _state.update { it.copy(doneOn = date, doneOnError = null, formError = null) }
    fun onNotesChange(value: String) = _state.update { it.copy(notes = value, notesError = null, formError = null) }

    /** Fills in the activity being edited. The backend has no call for a single one. */
    fun load()
    {
        if(activityId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            cropRepository.getPlanting(plantingId)
                .andThen { history ->
                    history.activities.find { it.id == activityId }?.let { ApiResult.Success(it) }
                        ?: ApiResult.Error(404, ApiError(ApiError.NOT_FOUND))
                }
                .onSuccess { activity ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            type = activity.type,
                            doneOn = activity.doneOn,
                            notes = activity.notes.orEmpty(),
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

        _state.update { it.copy(isBusy = true, formError = null) }
        val input = ActivityInput(form.type, form.doneOn, form.notes.trim().ifEmpty { null })
        viewModelScope.launch {
            val result = if(activityId == null) cropRepository.createActivity(plantingId, input)
            else cropRepository.updateActivity(activityId, input)

            result
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            doneOnError = failure.fieldError("doneOn"),
                            notesError = failure.fieldError("notes"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    fun delete()
    {
        if(activityId == null || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            cropRepository.deleteActivity(activityId)
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
