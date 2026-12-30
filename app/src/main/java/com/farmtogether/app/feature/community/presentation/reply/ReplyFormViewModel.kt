package com.farmtogether.app.feature.community.presentation.reply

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
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReplyFormUiState(
    val loaded: UiState<Unit> = UiState.Success(Unit),
    /** A comment on an answer; otherwise an answer to the question. */
    val isComment: Boolean = false,
    val isEditing: Boolean = false,
    val body: String = "",
    val bodyError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)
{
    /** The most the backend accepts. */
    val maxLength: Int get() = if(isComment) 1000 else 5000
}

/** Writes, edits or deletes an answer or a comment. */
@HiltViewModel
class ReplyFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val communityRepository: CommunityRepository,
): ViewModel()
{
    /** Arguments of ReplyFormRoute. */
    private val questionId: String = checkNotNull(savedStateHandle["questionId"])
    private val answerId: String? = savedStateHandle["answerId"]
    private val commentId: String? = savedStateHandle["commentId"]
    private val isComment: Boolean = savedStateHandle["isComment"] ?: false

    /** The reply being edited; null for a new one. */
    private val editedId: String? = if(isComment) commentId else answerId

    private val _state = MutableStateFlow(ReplyFormUiState(isComment = isComment, isEditing = editedId != null))
    val state: StateFlow<ReplyFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onBodyChange(value: String) = _state.update { it.copy(body = value, bodyError = null, formError = null) }

    /** Fills in the reply being edited. The backend has no call for a single one. */
    fun load()
    {
        if(editedId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            communityRepository.getQuestion(questionId)
                .andThen { question ->
                    val answer = question.answers.find { it.id == answerId }
                    val body = if(isComment) answer?.comments?.find { it.id == commentId }?.body else answer?.body
                    body?.let { ApiResult.Success(it) } ?: ApiResult.Error(404, ApiError(ApiError.NOT_FOUND))
                }
                .onSuccess { body -> _state.update { it.copy(loaded = UiState.Success(Unit), body = body) } }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        val form = _state.value
        if(form.isBusy) return

        val body = form.body.trim()
        val error = when
        {
            body.isEmpty()               -> UiText("Write something first", "សូមសរសេរអ្វីមួយជាមុនសិន")
            body.length > form.maxLength -> UiText("Use at most ${form.maxLength} characters", "សូមប្រើមិនលើសពី ${form.maxLength} តួអក្សរ")
            else                         -> null
        }
        if(error != null)
        {
            _state.update { it.copy(bodyError = error) }
            return
        }
        run {
            when
            {
                isComment && editedId != null -> communityRepository.updateComment(editedId, body)
                isComment                     -> communityRepository.createComment(checkNotNull(answerId), body)
                editedId != null              -> communityRepository.updateAnswer(editedId, body)
                else                          -> communityRepository.createAnswer(questionId, body)
            }
        }
    }

    fun delete()
    {
        if(editedId == null || _state.value.isBusy) return
        run { if(isComment) communityRepository.deleteComment(editedId) else communityRepository.deleteAnswer(editedId) }
    }

    private fun run(call: suspend () -> ApiResult<Unit>)
    {
        _state.update { it.copy(isBusy = true, bodyError = null, formError = null) }
        viewModelScope.launch {
            call()
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(isBusy = false, bodyError = failure.fieldError("body"), formError = failure.toUiText())
                    }
                }
        }
    }
}
