package com.farmtogether.app.feature.money.domain.model

enum class TransactionType { INCOME, EXPENSE }

enum class Currency { KHR, USD }

/** What money was spent on or earned with. It decides whether a transaction is income or an expense. */
data class Category(val id: String, val name: String, val type: TransactionType)

data class Transaction(
    val id: String,
    val farmId: String,
    val category: Category,
    val amount: Double,
    val currency: Currency,
    /** "YYYY-MM-DD" */
    val occurredOn: String,
    val note: String?,
)
{
    val type: TransactionType get() = category.type
}

/** What the user fills in for a transaction. */
data class TransactionInput(
    val categoryId: String,
    val amount: Double,
    val currency: Currency,
    val occurredOn: String,
    val note: String?,
)

/** Part of a longer list; [nextCursor] is null on the last page. */
data class TransactionPage(val transactions: List<Transaction>, val nextCursor: String?)

/** Money in and out. Currencies are never added together. */
data class MoneyTotals(val currency: Currency, val income: Double, val expense: Double)
{
    val profit: Double get() = income - expense
}

/** Adds up the totals of several farms, per currency. */
fun List<MoneyTotals>.sumByCurrency(): List<MoneyTotals> =
    groupBy { it.currency }.map { (currency, totals) ->
        MoneyTotals(currency, totals.sumOf { it.income }, totals.sumOf { it.expense })
    }
