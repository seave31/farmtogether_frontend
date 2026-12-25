package com.farmtogether.app.feature.livestock.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.ChoiceChip
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.util.LanguageManager

/** A label with chips below it, for choices that don't fit in one row. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipPicker(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    error: String? = null,
    enabled: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.selectableGroup()
        ) {
            options.forEach { (value, text) ->
                ChoiceChip(text, value == selected, onClick = { onSelect(value) }, enabled = enabled)
            }
        }
        error?.let {
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

/** A red text button that asks before it deletes. */
@Composable
fun DeleteButton(
    text: String,
    title: String,
    message: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    if (showDialog) {
        ConfirmDialog(
            title = title,
            message = message,
            confirmText = LanguageManager.getString("Delete", "លុប"),
            onConfirm = {
                showDialog = false
                onDelete()
            },
            onDismiss = { showDialog = false }
        )
    }
    TextButton(
        onClick = { showDialog = true },
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = modifier
    ) { Text(text) }
}
