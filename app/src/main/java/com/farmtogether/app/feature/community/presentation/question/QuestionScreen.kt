package com.farmtogether.app.feature.community.presentation.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.core.navigation.ReplyFormRoute
import com.farmtogether.app.core.ui.components.DeleteButton
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.NoRecords
import com.farmtogether.app.core.ui.components.RecordsHeader
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.ui.components.SectionHeader
import com.farmtogether.app.core.ui.scene.CompactSceneHeight
import com.farmtogether.app.core.ui.scene.SceneEditButton
import com.farmtogether.app.core.ui.scene.SceneSheet
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.timeAgo
import com.farmtogether.app.feature.community.domain.model.Answer
import com.farmtogether.app.feature.community.domain.model.Comment
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.presentation.components.AuthorRow
import com.farmtogether.app.feature.community.presentation.components.SolvedBadge
import com.farmtogether.app.feature.community.presentation.components.TagLine
import com.farmtogether.app.feature.community.presentation.components.VoteBar
import com.farmtogether.app.feature.community.presentation.components.answersText
import com.farmtogether.app.feature.community.presentation.components.displayName

@Composable
fun QuestionScreen(
    onEditClick: () -> Unit,
    onReplyClick: (ReplyFormRoute) -> Unit,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: QuestionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val content = state.content
    val snackbar = remember { SnackbarHostState() }
    val isOwn = content is UiState.Success && state.userId != null && content.data.author.id == state.userId

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }
    val actionError = state.actionError?.text
    LaunchedEffect(actionError) {
        if (actionError != null) {
            snackbar.showSnackbar(actionError)
            viewModel.onActionErrorShown()
        }
    }

    SceneSheet(
        sunHeight = 0.6f,
        sceneHeight = CompactSceneHeight,
        onBackClick = onBackClick,
        trailing = { if (isOwn) SceneEditButton(onClick = onEditClick, enabled = !state.isBusy) },
        overlay = {
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    ) {
        when (content) {
            UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(content.message.text, viewModel::load, Modifier.padding(top = 24.dp))
            is UiState.Success -> QuestionWithAnswers(
                question = content.data,
                userId = state.userId,
                isOwn = isOwn,
                isBusy = state.isBusy,
                onVote = viewModel::voteQuestion,
                onVoteAnswer = viewModel::voteAnswer,
                onAccept = viewModel::setAccepted,
                onSetClosed = viewModel::setClosed,
                onDelete = viewModel::delete,
                onReplyClick = onReplyClick
            )
        }
    }
}

@Composable
private fun QuestionWithAnswers(
    question: Question,
    userId: String?,
    isOwn: Boolean,
    isBusy: Boolean,
    onVote: (value: Int) -> Unit,
    onVoteAnswer: (answerId: String, value: Int) -> Unit,
    onAccept: (answerId: String, isAccepted: Boolean) -> Unit,
    onSetClosed: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onReplyClick: (ReplyFormRoute) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp + navigationBar),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = question.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                AuthorRow(question.author, question.createdAt)
                Text(text = question.body, style = MaterialTheme.typography.bodyLarge, color = colors.onBackground)
                TagLine(question.tags)
                VoteBar(question.score, question.myVote, enabled = !isOwn && userId != null && !isBusy, onVote = onVote)
            }
        }
        item {
            if (question.isClosed) {
                SectionHeader(
                    title = answersText(question.answers.size),
                    modifier = Modifier.padding(start = 4.dp, top = 10.dp)
                )
            } else {
                RecordsHeader(
                    title = answersText(question.answers.size),
                    onAddClick = { onReplyClick(ReplyFormRoute(question.id)) },
                    addText = LanguageManager.getString("+ Answer", "+ ឆ្លើយ")
                )
            }
        }
        if (question.isClosed) {
            item {
                NoRecords(
                    LanguageManager.getString("This question is closed for new answers.", "សំណួរនេះលែងទទួលចម្លើយថ្មីហើយ។")
                )
            }
        } else if (question.answers.isEmpty()) {
            item { NoRecords(LanguageManager.getString("Be the first to help.", "សូមក្លាយជាអ្នកជួយដំបូង។")) }
        }
        items(question.answers, key = { it.id }) { answer ->
            AnswerCard(
                answer = answer,
                userId = userId,
                canAccept = isOwn,
                isBusy = isBusy,
                onVote = { onVoteAnswer(answer.id, it) },
                onAccept = { onAccept(answer.id, it) },
                onEditClick = { onReplyClick(ReplyFormRoute(question.id, answer.id)) },
                onAddCommentClick = { onReplyClick(ReplyFormRoute(question.id, answer.id, isComment = true)) },
                onEditCommentClick = { onReplyClick(ReplyFormRoute(question.id, answer.id, it, isComment = true)) }
            )
        }
        if (isOwn) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    SecondaryButton(
                        text = if (question.isClosed) {
                            LanguageManager.getString("Open again", "បើកឡើងវិញ")
                        } else {
                            LanguageManager.getString("Close question", "បិទសំណួរ")
                        },
                        onClick = { onSetClosed(!question.isClosed) }
                    )
                    DeleteButton(
                        text = LanguageManager.getString("Delete question", "លុបសំណួរ"),
                        title = LanguageManager.getString("Delete this question?", "លុបសំណួរនេះ?"),
                        message = LanguageManager.getString(
                            "All its answers and comments will be deleted too. This can't be undone.",
                            "ចម្លើយ និងមតិទាំងអស់នឹងត្រូវលុបផងដែរ ហើយមិនអាចយកមកវិញបានទេ។"
                        ),
                        onDelete = onDelete,
                        enabled = !isBusy
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerCard(
    answer: Answer,
    userId: String?,
    /** The user asked the question, so they pick the best answer. */
    canAccept: Boolean,
    isBusy: Boolean,
    onVote: (value: Int) -> Unit,
    onAccept: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onAddCommentClick: () -> Unit,
    onEditCommentClick: (commentId: String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isOwn = userId != null && answer.author.id == userId
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp)
        ) {
            AuthorRow(answer.author, answer.createdAt) {
                if (answer.isAccepted) SolvedBadge(LanguageManager.getString("Best answer", "ចម្លើយល្អបំផុត"))
            }
            Text(text = answer.body, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            Row(verticalAlignment = Alignment.CenterVertically) {
                VoteBar(answer.score, answer.myVote, enabled = !isOwn && userId != null && !isBusy, onVote = onVote)
                Spacer(modifier = Modifier.weight(1f))
                if (isOwn) TextAction(LanguageManager.getString("Edit", "កែប្រែ"), onEditClick)
                TextAction(LanguageManager.getString("Comment", "មតិ"), onAddCommentClick)
            }
            if (canAccept) {
                TextAction(
                    text = if (answer.isAccepted) {
                        LanguageManager.getString("Undo best answer", "ដកចេញពីចម្លើយល្អបំផុត")
                    } else {
                        LanguageManager.getString("Mark as best answer", "ជ្រើសជាចម្លើយល្អបំផុត")
                    },
                    onClick = { onAccept(!answer.isAccepted) },
                    enabled = !isBusy
                )
            }
            answer.comments.forEach { comment ->
                CommentRow(
                    comment = comment,
                    onEditClick = if (userId != null && comment.author.id == userId) {
                        { onEditCommentClick(comment.id) }
                    } else null
                )
            }
        }
    }
}

@Composable
private fun CommentRow(comment: Comment, onEditClick: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = comment.author.displayName() + " · " + timeAgo(comment.createdAt).text,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Text(text = comment.body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
        }
        if (onEditClick != null) TextAction(LanguageManager.getString("Edit", "កែប្រែ"), onEditClick)
    }
}

@Composable
private fun TextAction(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
    ) {
        Text(text = text, fontWeight = FontWeight.Bold)
    }
}
