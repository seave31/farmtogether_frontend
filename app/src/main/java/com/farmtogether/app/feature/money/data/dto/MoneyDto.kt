package com.farmtogether.app.feature.money.data.dto

import com.farmtogether.app.feature.money.domain.model.Currency
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TransactionTypeDto
{
    @SerialName("income") INCOME,
    @SerialName("expense") EXPENSE,
}

@Serializable
data class CategoryDto(val id: String, val name: String, val type: TransactionTypeDto)

@Serializable
data class TransactionDto(
    val id: String,
    val farmId: String,
    val amount: Double,
    val currency: Currency,
    val occurredOn: String,
    val category: CategoryDto,
    val note: String? = null,
)

/** Answer of `GET farms/:farmId/summary`. */
@Serializable
data class SummaryDto(val totals: List<TotalsDto>)

@Serializable
data class TotalsDto(val currency: Currency, val income: Double, val expense: Double)
