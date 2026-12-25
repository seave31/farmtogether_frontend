package com.farmtogether.app.feature.money.presentation

import com.farmtogether.app.core.util.Month
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionType

data class MoneyUiState(
    val farms: List<Farm> = emptyList(),
    /** The farm whose money is shown; null until loaded, and when there are no farms. */
    val farmId: String? = null,
    val month: Month = Month.current(),
    /** Null shows both income and expenses. */
    val filter: TransactionType? = null,
    val content: UiState<MoneyContent> = UiState.Loading,
    val isLoadingMore: Boolean = false,
    val loadMoreError: UiText? = null,
)
{
    val isCurrentMonth: Boolean get() = month >= Month.current()
}

/** One month on one farm. [totals] always cover the whole month, whatever the filter. */
data class MoneyContent(
    val totals: List<MoneyTotals> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val nextCursor: String? = null,
)
