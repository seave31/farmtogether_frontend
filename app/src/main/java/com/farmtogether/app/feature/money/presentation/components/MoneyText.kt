package com.farmtogether.app.feature.money.presentation.components

import androidx.annotation.DrawableRes
import com.farmtogether.app.R
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.formatMoney
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionType

val Currency.symbol: String
    get() = when (this) {
        Currency.KHR -> "៛"
        Currency.USD -> "$"
    }

fun Currency.format(amount: Double): String = formatMoney(amount, symbol)

/** "+៛12,000" for income, "−៛12,000" for an expense. */
fun Transaction.signedAmount(): String = when (type) {
    TransactionType.INCOME -> "+" + currency.format(amount)
    TransactionType.EXPENSE -> currency.format(-amount)
}

/** The backend's built-in categories have English names only. The user's own are shown as they typed them. */
private val BUILT_IN_KHMER = mapOf(
    "Seeds" to "គ្រាប់ពូជ",
    "Fertilizer" to "ជី",
    "Pesticide" to "ថ្នាំកសិកម្ម",
    "Animal feed" to "ចំណីសត្វ",
    "Veterinary" to "ពេទ្យសត្វ",
    "Labor" to "ពលកម្ម",
    "Equipment" to "ឧបករណ៍",
    "Fuel" to "ប្រេងឥន្ធនៈ",
    "Water and irrigation" to "ទឹក និងស្រោចស្រព",
    "Transport" to "ដឹកជញ្ជូន",
    "Other expense" to "ចំណាយផ្សេងៗ",
    "Crop sales" to "លក់ដំណាំ",
    "Livestock sales" to "លក់សត្វ",
    "Eggs and milk" to "ស៊ុត និងទឹកដោះ",
    "Other income" to "ចំណូលផ្សេងៗ"
)

val Category.label: String get() = LanguageManager.getString(name, BUILT_IN_KHMER[name] ?: name)

@get:DrawableRes
val Category.icon: Int
    get() = when (name) {
        "Seeds" -> R.drawable.ic_seed
        "Crop sales" -> R.drawable.ic_vegetables
        "Livestock sales", "Eggs and milk" -> R.drawable.ic_animals
        "Animal feed" -> R.drawable.ic_feed
        "Veterinary" -> R.drawable.ic_medicine
        else -> R.drawable.ic_wallet
    }
