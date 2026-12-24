package com.farmtogether.app.feature.auth.presentation

import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.normalizePhone

/** Same minimum as the backend. */
const val MIN_PASSWORD_LENGTH = 8

fun phoneError(phone: String): UiText? = when
{
    phone.isBlank()                -> UiText("Phone number is required", "សូមបញ្ចូលលេខទូរស័ព្ទ")
    normalizePhone(phone) == null  -> UiText("Enter a valid Cambodian phone number", "លេខទូរស័ព្ទមិនត្រឹមត្រូវ")
    else                           -> null
}
