package com.farmtogether.app.feature.money.data

import com.farmtogether.app.feature.money.data.dto.CategoryDto
import com.farmtogether.app.feature.money.data.dto.SaveTransactionRequest
import com.farmtogether.app.feature.money.data.dto.TotalsDto
import com.farmtogether.app.feature.money.data.dto.TransactionDto
import com.farmtogether.app.feature.money.data.dto.TransactionTypeDto
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionType

fun CategoryDto.toDomain(): Category = Category(id = id, name = name, type = type.toDomain())

private fun TransactionTypeDto.toDomain(): TransactionType = when(this)
{
    TransactionTypeDto.INCOME  -> TransactionType.INCOME
    TransactionTypeDto.EXPENSE -> TransactionType.EXPENSE
}

fun TransactionDto.toDomain(): Transaction = Transaction(
    id = id,
    farmId = farmId,
    category = category.toDomain(),
    amount = amount,
    currency = currency,
    occurredOn = occurredOn,
    note = note,
)

fun TotalsDto.toDomain(): MoneyTotals = MoneyTotals(currency = currency, income = income, expense = expense)

fun TransactionInput.toRequest(): SaveTransactionRequest = SaveTransactionRequest(
    categoryId = categoryId,
    amount = amount,
    currency = currency,
    occurredOn = occurredOn,
    note = note,
)
