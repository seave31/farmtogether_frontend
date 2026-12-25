package com.farmtogether.app.feature.money.data.dto

import com.farmtogether.app.feature.money.domain.model.Currency
import kotlinx.serialization.Serializable

/**
 * Body of `POST farms/:farmId/transactions` and `PATCH transactions/:transactionId`.
 * [note] must not get a default value: it would then be left out when null, and PATCH would keep the old note.
 * The planting or animal a transaction belongs to is left out on purpose, so that editing never removes it.
 */
@Serializable
data class SaveTransactionRequest(
    val categoryId: String,
    val amount: Double,
    val currency: Currency,
    val occurredOn: String,
    val note: String?,
)
