package com.farmtogether.app.feature.community.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_TAGS = 5
private const val MAX_TAG_LENGTH = 30
private const val MAX_BODY_LENGTH = 5000

data class QuestionFormUiState(
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val title: String = "",
    val body: String = "",
    /** As typed, separated by commas. */
    val tags: String = "",
    /** Popular tags to choose from. */
    val suggestions: List<String> = emptyList(),
    val titleError: UiText? = null,
    val bodyError: UiText? = null,
    val tagsError: UiText? = null,
    val formError: UiText? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)
{
    /** The same way the backend reads them: lowercase, each only once. */
    val tagList: List<String> get() =
        tags.split(',', '#').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
}

/** Asks a question, or edits one. */
@HiltViewModel
class QuestionFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val communityRepository: CommunityRepository,
): ViewModel()
{
    /** Argument of QuestionFormRoute. */
    private val questionId: String? = savedStateHandle["questionId"]

    private val _state = MutableStateFlow(QuestionFormUiState(isEditing = questionId != null))
    val state: StateFlow<QuestionFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onTitleChange(value: String) = _state.update { it.copy(title = value, titleError = null, formError = null) }
    fun onBodyChange(value: String) = _state.update { it.copy(body = value, bodyError = null, formError = null) }
    fun onTagsChange(value: String) = _state.update { it.copy(tags = value, tagsError = null, formError = null) }

    /** Adds a suggested tag, or removes it again. */
    fun onSuggestionClick(tag: String)
    {
        val tags = _state.value.tagList
        onTagsChange((if(tag in tags) tags - tag else tags + tag).joinToString(", "))
    }

    fun load()
    {
        // Only a help: without a connection the user can still type tags
        viewModelScope.launch {
            communityRepository.getTags().onSuccess { tags -> _state.update { it.copy(suggestions = tags) } }
        }
        if(questionId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            communityRepository.getQuestion(questionId)
                .onSuccess { question ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            title = question.title,
                            body = question.body,
                            tags = question.tags.joinToString(", "),
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        if(_state.value.isSaving) return

        val form = _state.value.let {
            it.copy(
                titleError = if(it.title.trim().length in 5..200) null
                else UiText("Use 5 to 200 characters", "សូមប្រើពី 5 ដល់ 200 តួអក្សរ"),
                bodyError = when
                {
                    it.body.isBlank()                       -> UiText("Describe your question", "សូមពិពណ៌នាសំណួររបស់អ្នក")
                    it.body.trim().length > MAX_BODY_LENGTH -> UiText("Use at most 5,000 characters", "សូមប្រើមិនលើសពី 5,000 តួអក្សរ")
                    else                                    -> null
                },
                tagsError = if(it.tagList.size <= MAX_TAGS && it.tagList.all { tag -> tag.length <= MAX_TAG_LENGTH }) null
                else UiText("Use at most 5 short tags", "សូមប្រើស្លាកខ្លីៗមិនលើសពី 5"),
                formError = null,
            )
        }
        if(form.titleError != null || form.bodyError != null || form.tagsError != null)
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isSaving = true)
        val input = QuestionInput(form.title.trim(), form.body.trim(), form.tagList)
        viewModelScope.launch {
            val result = if(questionId == null) communityRepository.createQuestion(input)
            else communityRepository.updateQuestion(questionId, input)

            result
                .onSuccess { _state.update { it.copy(isSaved = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            titleError = failure.fieldError("title"),
                            bodyError = failure.fieldError("body"),
                            tagsError = failure.fieldError("tags"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }
}
