package com.farmtogether.app.feature.crop.presentation.activity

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
import com.farmtogether.app.core.ui.components.ChipPicker
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.DeleteButton
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.presentation.components.displayName

@Composable
fun ActivityFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: ActivityFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isBusy

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    FormScaffold(
        title = if (state.isEditing) {
            LanguageManager.getString("Edit activity", "កែប្រែសកម្មភាព")
        } else {
            LanguageManager.getString("New activity", "សកម្មភាពថ្មី")
        },
        subtitle = LanguageManager.getString("What you did for this crop", "អ្វីដែលអ្នកបានធ្វើសម្រាប់ដំណាំនេះ"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        ChipPicker(
            label = LanguageManager.getString("What was done", "អ្វីដែលបានធ្វើ"),
            options = ActivityType.entries.map { it to it.displayName() },
            selected = state.type,
            onSelect = viewModel::onTypeChange,
            enabled = enabled
        )
        DateField(
            label = LanguageManager.getString("Done on", "ថ្ងៃធ្វើ"),
            date = state.doneOn,
            onDateChange = viewModel::onDoneOnChange,
            error = state.doneOnError?.text,
            enabled = enabled
        )
        AppTextField(
            label = LanguageManager.getString("Note (optional)", "កំណត់ចំណាំ (មិនចាំបាច់)"),
            value = state.notes,
            onValueChange = viewModel::onNotesChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString("2 bags of compost", "ជីកំប៉ុស 2 បាវ"),
            error = state.notesError?.text,
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences,
            onDone = viewModel::save
        )
        state.formError?.let { FormError(message = it.text) }
        PrimaryButton(
            text = LanguageManager.getString("Save", "រក្សាទុក"),
            onClick = viewModel::save,
            isLoading = state.isBusy
        )
        if (state.isEditing) {
            DeleteButton(
                text = LanguageManager.getString("Delete activity", "លុបសកម្មភាព"),
                title = LanguageManager.getString("Delete this activity?", "លុបសកម្មភាពនេះ?"),
                message = LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។"),
                onDelete = viewModel::delete,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = enabled
            )
        }
    }
}
