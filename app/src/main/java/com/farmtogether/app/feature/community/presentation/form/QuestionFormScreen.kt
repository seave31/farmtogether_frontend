package com.farmtogether.app.feature.community.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.ChoiceChip
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager

/** How many popular tags are offered. */
private const val SHOWN_TAGS = 8

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionFormScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: QuestionFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isSaving

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit question", "កែប្រែសំណួរ")
        } else {
            LanguageManager.getString("Ask a question", "សួរសំណួរ")
        },
        subtitle = LanguageManager.getString("Every farmer in the app can see it", "កសិករទាំងអស់ក្នុងកម្មវិធីអាចមើលឃើញ"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        AppTextField(
            label = LanguageManager.getString("Question", "សំណួរ"),
            value = state.title,
            onValueChange = viewModel::onTitleChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString("Why are my rice leaves yellow?", "ហេតុអ្វីស្លឹកស្រូវខ្ញុំលឿង?"),
            error = state.titleError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences
        )
        AppTextField(
            label = LanguageManager.getString("Details", "ព័ត៌មានលម្អិត"),
            value = state.body,
            onValueChange = viewModel::onBodyChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString(
                "When did it start, and what have you tried?",
                "តើវាចាប់ផ្តើមពីពេលណា ហើយអ្នកបានសាកល្បងអ្វីខ្លះ?"
            ),
            error = state.bodyError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences,
            minLines = 5
        )
        AppTextField(
            label = LanguageManager.getString("Tags, separated by commas (optional)", "ស្លាក ញែកដោយសញ្ញាក្បៀស (មិនចាំបាច់)"),
            value = state.tags,
            onValueChange = viewModel::onTagsChange,
            icon = R.drawable.ic_seed,
            placeholder = LanguageManager.getString("rice, pests", "ស្រូវ, សត្វល្អិត"),
            error = state.tagsError?.text,
            enabled = enabled,
            onDone = viewModel::save
        )
        if (state.suggestions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.suggestions.take(SHOWN_TAGS).forEach { tag ->
                    ChoiceChip(
                        text = "#$tag",
                        isSelected = tag in state.tagList,
                        onClick = { viewModel.onSuggestionClick(tag) },
                        enabled = enabled
                    )
                }
            }
        }
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = if (state.isEditing) {
                LanguageManager.getString("Save", "រក្សាទុក")
            } else {
                LanguageManager.getString("Post question", "បង្ហោះសំណួរ")
            },
            onClick = viewModel::save,
            isLoading = state.isSaving
        )
    }
}
