package com.farmtogether.app.core.util

import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult

/** Message to show the user for a failed call. */
fun ApiResult<Nothing>.toUiText(): UiText = when(this)
{
    is ApiResult.NetworkError -> UiText(
        "Can't reach the server. Check your connection and try again.",
        "មិនអាចភ្ជាប់ទៅម៉ាស៊ីនមេបានទេ។ សូមពិនិត្យអ៊ីនធឺណិត ហើយព្យាយាមម្តងទៀត។",
    )

    is ApiResult.Error        -> when(error.code)
    {
        ApiError.INVALID_CREDENTIALS -> UiText("Wrong phone number or password.", "លេខទូរស័ព្ទ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវ។")
        ApiError.ACCOUNT_SUSPENDED   -> UiText("This account is suspended.", "គណនីនេះត្រូវបានផ្អាក។")
        ApiError.PHONE_TAKEN         -> UiText("This phone number is already registered.", "លេខទូរស័ព្ទនេះបានចុះឈ្មោះរួចហើយ។")
        ApiError.EMAIL_TAKEN         -> UiText("This email is already registered.", "អ៊ីមែលនេះបានចុះឈ្មោះរួចហើយ។")
        ApiError.QUESTION_CLOSED     -> UiText("This question is closed, so it can't get new answers.", "សំណួរនេះត្រូវបានបិទ ដូច្នេះមិនអាចឆ្លើយបានទៀតទេ។")
        ApiError.TOO_MANY_ATTEMPTS   -> UiText("Too many attempts. Please try again later.", "ព្យាយាមច្រើនដងពេក។ សូមព្យាយាមម្តងទៀតនៅពេលក្រោយ។")
        ApiError.VALIDATION_ERROR    -> UiText("Please check the highlighted fields.", "សូមពិនិត្យព័ត៌មានដែលបានបំពេញ។")
        ApiError.NOT_FOUND           -> UiText("This no longer exists.", "ទិន្នន័យនេះមិនមានទៀតទេ។")
        else                         -> UiText("Something went wrong. Please try again.", "មានបញ្ហាកើតឡើង។ សូមព្យាយាមម្តងទៀត។")
    }

    is ApiResult.Success      -> error("Not a failure")
}

/** The backend's complaint about one request field. Its text is English only, so Khmer gets a general message. */
fun ApiResult<Nothing>.fieldError(field: String): UiText? =
    (this as? ApiResult.Error)?.error?.fields?.get(field)?.let { UiText(it, "ព័ត៌មាននេះមិនត្រឹមត្រូវ") }
