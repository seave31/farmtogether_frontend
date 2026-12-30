package com.farmtogether.app.feature.community.presentation.reply

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.DeleteButton
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager

@Composable
fun ReplyFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: ReplyFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isBusy

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    FormScaffold(
        title = when {
            state.isComment && state.isEditing -> LanguageManager.getString("Edit comment", "កែប្រែមតិ")
            state.isComment -> LanguageManager.getString("New comment", "មតិថ្មី")
            state.isEditing -> LanguageManager.getString("Edit answer", "កែប្រែចម្លើយ")
            else -> LanguageManager.getString("Your answer", "ចម្លើយរបស់អ្នក")
        },
        subtitle = LanguageManager.getString("Every farmer in the app can see it", "កសិករទាំងអស់ក្នុងកម្មវិធីអាចមើលឃើញ"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        AppTextField(
            label = if (state.isComment) {
                LanguageManager.getString("Comment", "មតិ")
            } else {
                LanguageManager.getString("Answer", "ចម្លើយ")
            },
            value = state.body,
            onValueChange = viewModel::onBodyChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString("Share what you know", "ចែករំលែកអ្វីដែលអ្នកដឹង"),
            error = state.bodyError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences,
            minLines = if (state.isComment) 3 else 6
        )
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = if (state.isEditing) {
                LanguageManager.getString("Save", "រក្សាទុក")
            } else {
                LanguageManager.getString("Post", "បង្ហោះ")
            },
            onClick = viewModel::save,
            isLoading = state.isBusy
        )
        if (state.isEditing) {
            DeleteButton(
                text = LanguageManager.getString("Delete", "លុប"),
                title = if (state.isComment) {
                    LanguageManager.getString("Delete this comment?", "លុបមតិនេះ?")
                } else {
                    LanguageManager.getString("Delete this answer?", "លុបចម្លើយនេះ?")
                },
                message = if (state.isComment) {
                    LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។")
                } else {
                    LanguageManager.getString(
                        "Its comments will be deleted too. This can't be undone.",
                        "មតិរបស់វានឹងត្រូវលុបផងដែរ ហើយមិនអាចយកមកវិញបានទេ។"
                    )
                },
                onDelete = viewModel::delete,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = enabled
            )
        }
    }
}
