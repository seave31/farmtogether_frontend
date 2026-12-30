package com.farmtogether.app.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Backend error, sent as `{ "error": { "code": "VALIDATION_ERROR", "message": "…", "fields": { "phone": "…" } } }`.
 * [code] is one of the constants below or another backend code; [fields] maps a request field to its problem.
 */
@Serializable
data class ApiError(
    val code: String = UNKNOWN,
    val message: String? = null,
    val fields: Map<String, String>? = null,
)
{
    @Serializable
    private data class Body(val error: ApiError)

    companion object
    {
        const val UNKNOWN = "UNKNOWN"
        const val INVALID_RESPONSE = "INVALID_RESPONSE"
        const val NOT_FOUND = "NOT_FOUND"
        const val VALIDATION_ERROR = "VALIDATION_ERROR"
        const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
        const val ACCOUNT_SUSPENDED = "ACCOUNT_SUSPENDED"
        const val PHONE_TAKEN = "PHONE_TAKEN"
        const val EMAIL_TAKEN = "EMAIL_TAKEN"
        const val QUESTION_CLOSED = "QUESTION_CLOSED"
        const val TOO_MANY_ATTEMPTS = "TOO_MANY_ATTEMPTS"

        private val json = Json { ignoreUnknownKeys = true }

        /** Parses an error body; anything that is not the backend's format (e.g. a proxy page) becomes [UNKNOWN]. */
        fun parse(raw: String?): ApiError = try
        {
            json.decodeFromString<Body>(raw.orEmpty()).error
        }
        catch(_: SerializationException)
        {
            ApiError()
        }
    }
}
