package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.dateToUtcMillis
import com.farmtogether.app.core.util.formatDate
import com.farmtogether.app.core.util.today
import com.farmtogether.app.core.util.utcMillisToDate

/**
 * Shows a "YYYY-MM-DD" [date] and lets the user pick another one, between [earliest] and [latest] when given.
 * With [onClear] the date is optional.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    label: String,
    date: String?,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    earliest: String? = null,
    latest: String? = today(),
    onClear: (() -> Unit)? = null
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date?.let(::dateToUtcMillis),
            selectableDates = object : SelectableDates {
                private val first = earliest?.let(::dateToUtcMillis) ?: Long.MIN_VALUE
                private val last = latest?.let(::dateToUtcMillis) ?: Long.MAX_VALUE
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis in first..last
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onDateChange(utcMillisToDate(it)) }
                        showPicker = false
                    }
                ) { Text(LanguageManager.getString("OK", "យល់ព្រម")) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(LanguageManager.getString("Cancel", "បោះបង់")) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            onClick = { showPicker = true },
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, if (error != null) colors.error else colors.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = date?.let { formatDate(it).text } ?: LanguageManager.getString("Not set", "មិនបានកំណត់"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (date != null) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
                if (onClear != null && date != null) {
                    Text(
                        text = LanguageManager.getString("Clear", "សម្អាត"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClear)
                    )
                }
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
