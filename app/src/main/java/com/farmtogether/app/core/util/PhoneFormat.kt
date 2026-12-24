package com.farmtogether.app.core.util

private val CAMBODIAN_PHONE = Regex("""^(?:\+?855|0)?([1-9]\d{7,8})$""")
private val SEPARATORS = Regex("""[\s().-]""")

/**
 * `012 345 678`, `12345678`, `85512345678` and `+855 12 345 678` all become `+85512345678`.
 * Returns null when [input] is not a Cambodian number. Same rule as the backend, which also needs the leading 0 or 855.
 */
fun normalizePhone(input: String): String?
{
    val match = CAMBODIAN_PHONE.matchEntire(input.replace(SEPARATORS, "")) ?: return null
    return "+855${match.groupValues[1]}"
}
