package com.farmtogether.app.feature.community.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.community.domain.model.QuestionSummary

fun answersText(count: Int): String =
    LanguageManager.getString(if (count == 1) "1 answer" else "$count answers", "$count ចម្លើយ")

@Composable
fun QuestionCard(question: QuestionSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(18.dp)) {
            AuthorRow(question.author, question.createdAt) {
                when {
                    question.hasAcceptedAnswer -> SolvedBadge(LanguageManager.getString("Solved", "ដោះស្រាយរួច"))
                    question.isClosed -> Badge(
                        text = LanguageManager.getString("Closed", "បានបិទ"),
                        containerColor = colors.onSurface.copy(alpha = 0.08f),
                        contentColor = colors.onSurfaceVariant
                    )
                }
            }
            Text(
                text = question.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = question.excerpt,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            TagLine(question.tags)
            val votes = LanguageManager.getString(
                if (question.score == 1) "1 vote" else "${question.score} votes",
                "${question.score} សំឡេង"
            )
            Text(
                text = answersText(question.answerCount) + " · " + votes,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/** The newest questions, for Home. */
@Composable
fun LatestQuestions(
    questions: UiState<List<QuestionSummary>>,
    onQuestionClick: (questionId: String) -> Unit,
    onRetry: () -> Unit,
    onShowAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        SectionHeader(LanguageManager.getString("From the community", "សហគមន៍")) {
            TextButton(onClick = onShowAll) {
                Text(
                    text = LanguageManager.getString("View all", "មើលទាំងអស់"),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        when (questions) {
            UiState.Loading -> LoadingView(Modifier.padding(vertical = 24.dp))
            is UiState.Error -> ErrorView(questions.message.text, onRetry)
            is UiState.Success -> {
                if (questions.data.isEmpty()) {
                    Text(
                        text = LanguageManager.getString(
                            "No questions yet. Ask the first one!",
                            "មិនទាន់មានសំណួរទេ។ សូមសួរសំណួរដំបូង!"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                questions.data.forEach { QuestionCard(it, onClick = { onQuestionClick(it.id) }) }
            }
        }
    }
}
