package com.farmtogether.app.core.util

import java.math.BigDecimal

/** The backend stores hectares with 8 digits before the decimal point and 2 after. */
private val AREA = Regex("""\d{1,8}([.,]\d{1,2})?""")

/** Hectares typed by the user (`2.5` or `2,5`), or null when it is not a positive number in the accepted range. */
fun parseArea(input: String): Double?
{
    val text = input.trim()
    if(! AREA.matches(text)) return null
    return text.replace(',', '.').toDouble().takeIf { it > 0 }
}

/** `2.5` stays `2.5`, `3.0` becomes `3`. */
fun formatArea(hectares: Double): String = BigDecimal(hectares.toString()).stripTrailingZeros().toPlainString()
