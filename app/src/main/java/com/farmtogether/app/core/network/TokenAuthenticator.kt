package com.farmtogether.app.core.network

import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.core.di.BaseUrl
import com.farmtogether.app.core.network.AuthInterceptor.Companion.HEADER_AUTHORIZATION
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.feature.auth.data.dto.RefreshRequest
import com.farmtogether.app.feature.auth.data.dto.TokensDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * On a 401: refreshes the access token once and retries the request.
 * If the server rejects the refresh token, the session ends ([SessionManager.onSessionExpired]).
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val sessionManager: SessionManager,
    private val json: Json,
    @BaseUrl private val baseUrl: String,
): Authenticator
{
    private val lock = Any()

    // Plain client without this authenticator, so the refresh call cannot recurse
    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    override fun authenticate(route: Route?, response: Response): Request?
    {
        // Already retried once with a fresh token: give up and let the 401 through
        if(response.priorResponse != null) return null

        // Requests sent without a token (login, register) can't be fixed by refreshing
        val failedToken = response.request.header(HEADER_AUTHORIZATION)?.removePrefix("Bearer ")?.trim()
        if(failedToken.isNullOrBlank()) return null

        synchronized(lock) {
            // Another request may have refreshed the token while this one waited for the lock
            val current = runBlocking { tokenStore.getAccessToken() }
            if(! current.isNullOrBlank() && current != failedToken)
            {
                return response.request.withToken(current)
            }

            val refreshToken = runBlocking { tokenStore.getRefreshToken() }
            if(refreshToken.isNullOrBlank())
            {
                runBlocking { sessionManager.onSessionExpired() }
                return null
            }

            return when(val result = refresh(refreshToken))
            {
                is RefreshResult.Refreshed ->
                {
                    runBlocking { tokenStore.saveTokens(result.accessToken, result.refreshToken) }
                    response.request.withToken(result.accessToken)
                }

                RefreshResult.Rejected     ->
                {
                    runBlocking { sessionManager.onSessionExpired() }
                    null
                }

                // Network/server problem: keep the session, just fail this request
                RefreshResult.Failed       -> null
            }
        }
    }

    private fun refresh(refreshToken: String): RefreshResult
    {
        val body = json.encodeToString(RefreshRequest(refreshToken)).toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(baseUrl + REFRESH_PATH)
            .post(body)
            .build()

        return try
        {
            refreshClient.newCall(request).execute().use { resp ->
                when
                {
                    resp.code == 401 || resp.code == 403 -> RefreshResult.Rejected
                    ! resp.isSuccessful                  -> RefreshResult.Failed
                    else                                 ->
                    {
                        val tokens = json.decodeFromString<ApiResponse<TokensDto>>(resp.body.string()).data
                        RefreshResult.Refreshed(tokens.accessToken, tokens.refreshToken)
                    }
                }
            }
        }
        catch(_: IOException)
        {
            RefreshResult.Failed
        }
        catch(_: SerializationException)
        {
            RefreshResult.Failed
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header(HEADER_AUTHORIZATION, "Bearer $token").build()

    private sealed interface RefreshResult
    {
        data class Refreshed(val accessToken: String, val refreshToken: String): RefreshResult
        data object Rejected: RefreshResult
        data object Failed: RefreshResult
    }

    private companion object
    {
        /** Refresh endpoint, relative to the base URL. */
        const val REFRESH_PATH = "auth/refresh"
    }
}
