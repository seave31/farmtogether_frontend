package com.farmtogether.app.feature.livestock.presentation.health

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
import com.farmtogether.app.core.ui.components.DateField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.FormScaffold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.dayAfter
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.presentation.components.ChipPicker
import com.farmtogether.app.feature.livestock.presentation.components.DeleteButton
import com.farmtogether.app.feature.livestock.presentation.components.displayName

@Composable
fun HealthFormScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: HealthFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val enabled = !state.isBusy

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    FormScaffold(
        title = when {
            state.isDueCare -> LanguageManager.getString("Mark as done", "កត់ថាធ្វើរួច")
            state.isEditing -> LanguageManager.getString("Edit health record", "កែប្រែកំណត់ត្រាសុខភាព")
            else -> LanguageManager.getString("New health record", "កំណត់ត្រាសុខភាពថ្មី")
        },
        subtitle = LanguageManager.getString("Vaccines, treatments and checkups", "វ៉ាក់សាំង ការព្យាបាល និងការពិនិត្យ"),
        loaded = state.loaded,
        onRetry = viewModel::load,
        onBackClick = onBackClick
    ) {
        if (state.animals.isNotEmpty()) {
            ChipPicker(
                label = LanguageManager.getString("Animal", "សត្វ"),
                options = state.animals.map { it.id to it.displayName() },
                selected = state.animalId,
                onSelect = { id -> id?.let(viewModel::onAnimalChange) },
                error = state.animalError?.text,
                enabled = enabled
            )
        }
        ChipPicker(
            label = LanguageManager.getString("What was done", "អ្វីដែលបានធ្វើ"),
            options = HealthType.entries.map { it to it.displayName() },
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
        DateField(
            label = LanguageManager.getString("Next time (optional)", "លើកក្រោយ (មិនចាំបាច់)"),
            date = state.nextDue,
            onDateChange = viewModel::onNextDueChange,
            error = state.nextDueError?.text,
            enabled = enabled,
            earliest = dayAfter(state.doneOn),
            latest = null,
            onClear = { viewModel.onNextDueChange(null) }
        )
        AppTextField(
            label = LanguageManager.getString("Note (optional)", "កំណត់ចំណាំ (មិនចាំបាច់)"),
            value = state.notes,
            onValueChange = viewModel::onNotesChange,
            icon = R.drawable.ic_report,
            placeholder = LanguageManager.getString("Newcastle vaccine", "វ៉ាក់សាំងញូវកាស"),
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
                text = LanguageManager.getString("Delete record", "លុបកំណត់ត្រា"),
                title = LanguageManager.getString("Delete this record?", "លុបកំណត់ត្រានេះ?"),
                message = LanguageManager.getString("This can't be undone.", "មិនអាចយកមកវិញបានទេ។"),
                onDelete = viewModel::delete,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = enabled
            )
        }
    }
}
