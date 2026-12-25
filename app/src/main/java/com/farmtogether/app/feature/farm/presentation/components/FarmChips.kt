package com.farmtogether.app.feature.farm.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.ChoiceChip
import com.farmtogether.app.feature.farm.domain.model.Farm

/** Chooses one of the user's farms. */
@Composable
fun FarmChips(farms: List<Farm>, selectedId: String?, onSelect: (farmId: String) -> Unit, enabled: Boolean = true) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
    ) {
        farms.forEach { farm ->
            ChoiceChip(
                text = farm.name,
                isSelected = farm.id == selectedId,
                onClick = { onSelect(farm.id) },
                modifier = Modifier.widthIn(max = 220.dp),
                enabled = enabled
            )
        }
    }
}
