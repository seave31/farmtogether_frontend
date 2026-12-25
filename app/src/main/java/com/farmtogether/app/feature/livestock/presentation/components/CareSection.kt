package com.farmtogether.app.feature.livestock.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.daysBetween
import com.farmtogether.app.core.util.dueText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.presentation.CARE_DAYS

/** Vaccines, treatments and checkups that are due. Shows at most [limit], with [onShowAll] for the rest. */
@Composable
fun CareSection(
    care: UiState<List<DueCare>>,
    onCareClick: (DueCare) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    limit: Int = Int.MAX_VALUE,
    onShowAll: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth()) {
        SectionHeader(LanguageManager.getString("Care due", "ការថែទាំដែលត្រូវធ្វើ")) {
            if (care is UiState.Success && care.data.isNotEmpty()) {
                Text(
                    text = care.data.size.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        when (care) {
            UiState.Loading -> LoadingView(Modifier.padding(vertical = 24.dp))
            is UiState.Error -> ErrorView(care.message.text, onRetry)
            is UiState.Success -> {
                if (care.data.isEmpty()) {
                    Text(
                        text = LanguageManager.getString(
                            "Nothing is due in the next $CARE_DAYS days.",
                            "គ្មានអ្វីត្រូវធ្វើក្នុងរយៈពេល $CARE_DAYS ថ្ងៃខាងមុខទេ។"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                care.data.take(limit).forEach { CareCard(it, onClick = { onCareClick(it) }) }
                if (care.data.size > limit) {
                    SecondaryButton(
                        text = LanguageManager.getString("View all", "មើលទាំងអស់"),
                        onClick = onShowAll
                    )
                }
            }
        }
    }
}

@Composable
private fun CareCard(care: DueCare, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isOverdue = daysBetween(today(), care.dueOn) < 0
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.primaryContainer)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${care.type.displayName()} · ${care.tag ?: care.species.displayName()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dueText(care.dueOn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isOverdue) colors.error else colors.onSurfaceVariant
                )
            }
            Text(
                text = LanguageManager.getString("Mark done", "ធ្វើរួច"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer
            )
        }
    }
}
