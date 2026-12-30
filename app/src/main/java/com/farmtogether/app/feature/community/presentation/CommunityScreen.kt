package com.farmtogether.app.feature.community.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AddButton
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.ChoiceChip
import com.farmtogether.app.core.ui.components.ChoiceRow
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.presentation.components.QuestionCard

/** How many popular tags are offered. */
private const val SHOWN_TAGS = 12

@Composable
fun CommunityScreen(
    onQuestionClick: (questionId: String) -> Unit,
    onAskClick: () -> Unit,
    viewModel: CommunityViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            // Room at the end so the button never covers the last question
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 600.dp)
        ) {
            item(key = "search") {
                AppTextField(
                    label = LanguageManager.getString("Search the community", "ស្វែងរកក្នុងសហគមន៍"),
                    value = state.search,
                    onValueChange = viewModel::onSearchChange,
                    icon = R.drawable.ic_search,
                    placeholder = LanguageManager.getString("Rice pests", "សត្វល្អិតស្រូវ"),
                    onDone = {}
                )
            }
            item(key = "filter") {
                ChoiceRow(
                    options = listOf(
                        QuestionFilter.ALL to LanguageManager.getString("All", "ទាំងអស់"),
                        QuestionFilter.OPEN to LanguageManager.getString("Open", "កំពុងបើក"),
                        QuestionFilter.MINE to LanguageManager.getString("Mine", "របស់ខ្ញុំ")
                    ),
                    selected = state.filter,
                    onSelect = viewModel::onFilterChange
                )
            }
            if (state.tags.isNotEmpty()) {
                item(key = "tags") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        state.tags.take(SHOWN_TAGS).forEach { tag ->
                            ChoiceChip("#$tag", isSelected = tag == state.tag, onClick = { viewModel.onTagClick(tag) })
                        }
                    }
                }
            }
            when (val content = state.content) {
                UiState.Loading -> item { LoadingView(Modifier.padding(vertical = 48.dp)) }
                is UiState.Error -> item { ErrorView(content.message.text, viewModel::load) }
                is UiState.Success -> questions(content.data, state, onQuestionClick, viewModel::loadMore)
            }
        }
        AddButton(
            text = LanguageManager.getString("Ask", "សួរ"),
            onClick = onAskClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }
}

private fun LazyListScope.questions(
    page: QuestionPage,
    state: CommunityUiState,
    onQuestionClick: (questionId: String) -> Unit,
    onLoadMore: () -> Unit
) {
    if (page.questions.isEmpty()) {
        item {
            EmptyView(
                icon = R.drawable.ic_person,
                title = LanguageManager.getString("No questions found", "រកមិនឃើញសំណួរ"),
                message = LanguageManager.getString(
                    "Ask a question and other farmers can help you.",
                    "សូមសួរសំណួរ ដើម្បីឱ្យកសិករផ្សេងទៀតជួយអ្នក។"
                )
            )
        }
        return
    }
    items(page.questions, key = { it.id }) { QuestionCard(it, onClick = { onQuestionClick(it.id) }) }
    if (page.nextCursor != null) {
        item {
            Column {
                state.loadMoreError?.let { FormError(message = it.text) }
                SecondaryButton(
                    text = if (state.isLoadingMore) {
                        LanguageManager.getString("Loading…", "កំពុងផ្ទុក…")
                    } else {
                        LanguageManager.getString("Show more", "បង្ហាញបន្ថែម")
                    },
                    onClick = onLoadMore
                )
            }
        }
    }
}
