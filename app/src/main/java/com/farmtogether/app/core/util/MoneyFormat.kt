package com.farmtogether.app.core.util

import com.farmtogether.app.feature.money.presentation.components.format
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** The largest amount the backend accepts. */
private const val MAX_AMOUNT = 999_999_999_999.0

/** `10000`, `10,000` or `12.50`. */
private val AMOUNT = Regex("""(\d{1,12}|\d{1,3}(,\d{3}){1,3})(\.\d{1,2})?""")

/** An amount typed by the user, or null when it is not a positive number in the accepted range. */
fun parseAmount(input: String): Double?
{
    val text = input.trim()
    if(! AMOUNT.matches(text)) return null
    return text.replace(",", "").toDouble().takeIf { it > 0 && it <= MAX_AMOUNT }
}

/** The amount as it is typed: `12000`, `12.5`. */
fun amountToInput(amount: Double): String = BigDecimal(amount.toString()).stripTrailingZeros().toPlainString()

/** `$1,250.50` or `−៛12,000`. Cents only appear when there are any. */
fun formatMoney(amount: Double, symbol: String): String
{
    val value = BigDecimal(amount.toString())
    val isWhole = value.stripTrailingZeros().scale() <= 0
    val digits = DecimalFormat(if(isWhole) "#,##0" else "#,##0.00", DecimalFormatSymbols(Locale.US)).format(value.abs())
    return (if(value.signum() < 0) "−" else "") + symbol + digits
}
