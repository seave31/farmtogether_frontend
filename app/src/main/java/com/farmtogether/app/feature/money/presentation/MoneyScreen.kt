package com.farmtogether.app.feature.money.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AddButton
import com.farmtogether.app.core.ui.components.ChoiceRow
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.Month
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.formatDate
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.farm.presentation.components.FarmChips
import com.farmtogether.app.feature.farm.presentation.components.NoFarm
import com.farmtogether.app.feature.money.presentation.components.MoneySummaryCard
import com.farmtogether.app.feature.money.presentation.components.icon
import com.farmtogether.app.feature.money.presentation.components.label
import com.farmtogether.app.feature.money.presentation.components.signedAmount

@Composable
fun MoneyScreen(
    onAddClick: (farmId: String) -> Unit,
    onTransactionClick: (transactionId: String) -> Unit,
    onAddFarmClick: () -> Unit,
    viewModel: MoneyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    MoneyScreenContent(
        state = state,
        onFarmChange = viewModel::onFarmChange,
        onMonthChange = viewModel::onMonthChange,
        onFilterChange = viewModel::onFilterChange,
        onLoadMore = viewModel::loadMore,
        onRetry = viewModel::load,
        onAddClick = onAddClick,
        onTransactionClick = onTransactionClick,
        onAddFarmClick = onAddFarmClick
    )
}

@Composable
private fun MoneyScreenContent(
    state: MoneyUiState,
    onFarmChange: (farmId: String) -> Unit,
    onMonthChange: (months: Int) -> Unit,
    onFilterChange: (TransactionType?) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onAddClick: (farmId: String) -> Unit,
    onTransactionClick: (transactionId: String) -> Unit,
    onAddFarmClick: () -> Unit
) {
    val content = state.content
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            // Room at the end so the button never covers the last transaction
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 600.dp)
        ) {
            if (content is UiState.Success && state.farmId == null) {
                item {
                    NoFarm(
                        message = LanguageManager.getString(
                            "Income and expenses are kept for each farm.",
                            "ចំណូល និងចំណាយត្រូវបានកត់ត្រាតាមកសិដ្ឋាននីមួយៗ។"
                        ),
                        onAddFarmClick = onAddFarmClick
                    )
                }
                return@LazyColumn
            }

            item { MonthSwitcher(state.month, canGoForward = !state.isCurrentMonth, onMonthChange = onMonthChange) }
            if (state.farms.size > 1) {
                item { FarmChips(state.farms, state.farmId, onFarmChange) }
            }
            when (content) {
                UiState.Loading -> item { LoadingView(Modifier.padding(vertical = 48.dp)) }
                is UiState.Error -> item { ErrorView(content.message.text, onRetry) }
                is UiState.Success -> {
                    item {
                        MoneySummaryCard(
                            title = LanguageManager.getString("Profit", "ចំណេញ"),
                            totals = UiState.Success(content.data.totals),
                            onRetry = onRetry
                        )
                    }
                    item { TypeFilter(state.filter, onFilterChange) }
                    transactions(content.data, state, onTransactionClick, onLoadMore)
                }
            }
        }

        if (state.farmId != null && content is UiState.Success) {
            AddButton(
                text = LanguageManager.getString("Add", "បន្ថែម"),
                onClick = { onAddClick(state.farmId) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            )
        }
    }
}

private fun LazyListScope.transactions(
    content: MoneyContent,
    state: MoneyUiState,
    onTransactionClick: (transactionId: String) -> Unit,
    onLoadMore: () -> Unit
) {
    if (content.transactions.isEmpty()) {
        item {
            EmptyView(
                icon = R.drawable.ic_wallet,
                title = LanguageManager.getString("Nothing here yet", "មិនទាន់មានអ្វីនៅទីនេះ"),
                message = LanguageManager.getString(
                    "Income and expenses of this month will show up here.",
                    "ចំណូល និងចំណាយក្នុងខែនេះនឹងបង្ហាញនៅទីនេះ។"
                )
            )
        }
        return
    }

    items(content.transactions, key = { it.id }) { transaction ->
        TransactionRow(transaction, onClick = { onTransactionClick(transaction.id) })
    }
    if (content.nextCursor != null) {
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

@Composable
private fun MonthSwitcher(month: Month, canGoForward: Boolean, onMonthChange: (months: Int) -> Unit) {
    val arrowColor = MaterialTheme.colorScheme.onBackground
    val arrowColors = IconButtonDefaults.iconButtonColors(
        contentColor = arrowColor,
        disabledContentColor = arrowColor.copy(alpha = 0.3f)
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onMonthChange(-1) }, colors = arrowColors) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = LanguageManager.getString("Previous month", "ខែមុន"),
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = month.label.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onMonthChange(1) }, enabled = canGoForward, colors = arrowColors) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = LanguageManager.getString("Next month", "ខែបន្ទាប់"),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TypeFilter(selected: TransactionType?, onSelect: (TransactionType?) -> Unit) {
    val options = listOf(
        null to LanguageManager.getString("All", "ទាំងអស់"),
        TransactionType.INCOME to LanguageManager.getString("Income", "ចំណូល"),
        TransactionType.EXPENSE to LanguageManager.getString("Expenses", "ចំណាយ")
    )
    ChoiceRow(options, selected, onSelect, Modifier.padding(top = 4.dp))
}

@Composable
private fun TransactionRow(transaction: Transaction, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isIncome = transaction.type == TransactionType.INCOME
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isIncome) colors.primaryContainer else colors.onSurface.copy(alpha = 0.07f))
            ) {
                Icon(
                    painter = painterResource(transaction.category.icon),
                    contentDescription = null,
                    tint = if (isIncome) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = transaction.note ?: transaction.category.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (transaction.note != null) {
                        "${transaction.category.label} · ${formatDate(transaction.occurredOn).text}"
                    } else {
                        formatDate(transaction.occurredOn).text
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Text(
                text = transaction.signedAmount(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) colors.onPrimaryContainer else colors.onSurface
            )
        }
    }
}
