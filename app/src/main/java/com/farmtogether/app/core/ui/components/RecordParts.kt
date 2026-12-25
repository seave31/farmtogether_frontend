package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.util.LanguageManager

/** Heading of a list of records, with a button that adds one. */
@Composable
fun RecordsHeader(
    title: String,
    onAddClick: () -> Unit,
    enabled: Boolean = true,
    addText: String = LanguageManager.getString("+ Add", "+ បន្ថែម")
) {
    SectionHeader(title = title, modifier = Modifier.padding(start = 4.dp, top = 10.dp)) {
        FilledTonalButton(
            onClick = onAddClick,
            enabled = enabled,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Text(text = addText, fontWeight = FontWeight.Bold)
        }
    }
}

/** Says in one line what belongs in an empty list of records. */
@Composable
fun NoRecords(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun ShowAllButton(count: Int, onClick: () -> Unit) {
    SecondaryButton(
        text = LanguageManager.getString("Show all $count", "បង្ហាញទាំង $count"),
        onClick = onClick
    )
}

/** The green card with a few short facts, each a label and its value. */
@Composable
fun StatsCard(vararg stats: Pair<String, String>) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = FieldGreen,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 18.dp)) {
            stats.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
