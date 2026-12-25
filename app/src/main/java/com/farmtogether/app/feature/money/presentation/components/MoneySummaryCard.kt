package com.farmtogether.app.feature.money.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.MoneyTotals

/** Profit, income and expenses, for each currency that was used. */
@Composable
fun MoneySummaryCard(
    title: String,
    totals: UiState<List<MoneyTotals>>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.8f))
            when (totals) {
                UiState.Loading -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) { CircularProgressIndicator(color = SunGold) }

                is UiState.Error -> {
                    Text(
                        text = totals.message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    TextButton(onClick = onRetry, colors = ButtonDefaults.textButtonColors(contentColor = SunGold)) {
                        Text(LanguageManager.getString("Try again", "ព្យាយាមម្តងទៀត"), fontWeight = FontWeight.Bold)
                    }
                }

                is UiState.Success -> {
                    // Riel first; a month without transactions still shows a zero
                    val shown = totals.data.sortedBy { it.currency }.ifEmpty { listOf(MoneyTotals(Currency.KHR, 0.0, 0.0)) }
                    shown.forEachIndexed { index, total ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                        CurrencyTotals(total)
                    }
                }
            }
        }
    }

    val shape = RoundedCornerShape(24.dp)
    if (onClick != null) {
        Surface(onClick, modifier.fillMaxWidth(), shape = shape, color = FieldGreen, contentColor = Color.White) { content() }
    } else {
        Surface(modifier.fillMaxWidth(), shape = shape, color = FieldGreen, contentColor = Color.White) { content() }
    }
}

@Composable
private fun CurrencyTotals(totals: MoneyTotals) {
    Text(
        text = totals.currency.format(totals.profit),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(16.dp))
    // All income: what is left of it, and what was spent
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
    ) {
        val kept = if (totals.profit > 0) (totals.profit / totals.income).toFloat() else 0f
        if (kept > 0f) BarPart(weight = kept, color = SunGold)
        if (kept < 1f) BarPart(weight = 1f - kept, color = Color.White.copy(alpha = 0.3f))
    }
    Spacer(modifier = Modifier.height(16.dp))
    Row {
        Amount(LanguageManager.getString("Income", "ចំណូល"), totals.currency.format(totals.income), Modifier.weight(1f))
        Amount(LanguageManager.getString("Expenses", "ចំណាយ"), totals.currency.format(totals.expense), Modifier.weight(1f))
    }
}

@Composable
private fun RowScope.BarPart(weight: Float, color: Color) = Box(
    modifier = Modifier
        .weight(weight)
        .fillMaxHeight()
        .background(color)
)

@Composable
private fun Amount(label: String, amount: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
        Text(text = amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
