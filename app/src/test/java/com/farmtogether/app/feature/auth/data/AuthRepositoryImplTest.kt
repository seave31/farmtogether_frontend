package com.farmtogether.app.feature.auth.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.AuthInterceptor
import com.farmtogether.app.core.network.TokenAuthenticator
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.core.session.SessionState
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Runs the real network stack against a server answering in the backend's format. */
class AuthRepositoryImplTest
{
    private val server = MockWebServer()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tokenStore = TokenStore(InMemoryDataStore())
    private lateinit var sessionManager: SessionManager
    private lateinit var repository: AuthRepository

    @Before
    fun setUp()
    {
        server.start()
        val baseUrl = server.url("/api/v1/").toString()
        val json = NetworkModule.provideJson()
        sessionManager = SessionManager(tokenStore, scope)
        val client = NetworkModule.provideOkHttpClient(
            AuthInterceptor(tokenStore), TokenAuthenticator(tokenStore, sessionManager, json, baseUrl)
        )
        val api = ApiModule.provideAuthApi(NetworkModule.provideRetrofit(baseUrl, client, json))
        repository = AuthRepositoryImpl(api, sessionManager, tokenStore, scope)
    }

    @After
    fun tearDown()
    {
        scope.cancel()
        server.close()
    }

    @Test
    fun `login stores the session`() = runBlocking {
        reply(200, SESSION)

        val result = repository.login("+85512345678", "password123")

        assertEquals("Sok Dara", (result as ApiResult.Success).data.fullName)
        assertEquals("access-1" to "refresh-1", tokenStore.getAccessToken() to tokenStore.getRefreshToken())
        assertEquals("Sok Dara", repository.currentUser.value?.fullName)
        awaitState(SessionState.LoggedIn)
        val request = takeRequest()
        assertEquals("/api/v1/auth/login", request.url.encodedPath)
        assertEquals("""{"phone":"+85512345678","password":"password123"}""", request.body?.utf8())
    }

    @Test
    fun `wrong password is an error and leaves the user signed out`() = runBlocking {
        reply(401, """{"error":{"code":"INVALID_CREDENTIALS","message":"Wrong phone or password"}}""")

        val result = repository.login("+85512345678", "nope") as ApiResult.Error

        assertEquals(ApiError.INVALID_CREDENTIALS, result.error.code)
        assertNull(tokenStore.getAccessToken())
        assertEquals("must not try to refresh", 1, server.requestCount)
    }

    @Test
    fun `register leaves out an empty email and reports field errors`() = runBlocking {
        reply(409, """{"error":{"code":"PHONE_TAKEN","message":"Taken","fields":{"phone":"Already registered"}}}""")

        val result = repository.register("Sok Dara", "+85512345678", "password123", null, "km") as ApiResult.Error

        assertEquals(mapOf("phone" to "Already registered"), result.error.fields)
        assertEquals(
            """{"fullName":"Sok Dara","phone":"+85512345678","password":"password123","language":"km"}""",
            takeRequest().body?.utf8(),
        )
    }

    @Test
    fun `an expired access token is refreshed and the request retried`() = runBlocking {
        tokenStore.saveTokens("old", "refresh-1")
        reply(401, UNAUTHORIZED)
        reply(200, """{"data":{"accessToken":"new","refreshToken":"refresh-2"}}""")
        reply(200, """{"data":$USER}""")

        assertTrue(repository.refreshUser() is ApiResult.Success)

        assertEquals("Bearer old", takeRequest().headers["Authorization"])
        val refresh = takeRequest()
        assertEquals("/api/v1/auth/refresh", refresh.url.encodedPath)
        assertEquals("""{"refreshToken":"refresh-1"}""", refresh.body?.utf8())
        assertEquals("Bearer new", takeRequest().headers["Authorization"])
        assertEquals("new" to "refresh-2", tokenStore.getAccessToken() to tokenStore.getRefreshToken())
    }

    @Test
    fun `a rejected refresh token ends the session`() = runBlocking {
        tokenStore.saveTokens("old", "used")
        awaitState(SessionState.LoggedIn)
        reply(401, UNAUTHORIZED)
        reply(401, """{"error":{"code":"INVALID_REFRESH_TOKEN","message":"Please log in again"}}""")

        assertEquals(401, (repository.refreshUser() as ApiResult.Error).code)

        awaitState(SessionState.LoggedOut)
        assertNull(tokenStore.getRefreshToken())
    }

    @Test
    fun `a server failure during refresh keeps the session`() = runBlocking {
        tokenStore.saveTokens("old", "refresh-1")
        reply(401, UNAUTHORIZED)
        reply(500, """{"error":{"code":"INTERNAL_ERROR","message":"Something went wrong"}}""")

        assertTrue(repository.refreshUser() is ApiResult.Error)

        assertEquals("refresh-1", tokenStore.getRefreshToken())
    }

    @Test
    fun `logout clears the session and revokes the refresh token`() = runBlocking {
        tokenStore.saveTokens("access-1", "refresh-1")
        server.enqueue(MockResponse(code = 204))

        repository.logout()

        assertNull(tokenStore.getAccessToken())
        val request = takeRequest()
        assertEquals("/api/v1/auth/logout", request.url.encodedPath)
        assertEquals("""{"refreshToken":"refresh-1"}""", request.body?.utf8())
    }

    @Test
    fun `unexpected answers and an unreachable server do not crash`() = runBlocking {
        reply(200, "<html>captive portal</html>")
        assertEquals(ApiError.INVALID_RESPONSE, (repository.login("+85512345678", "x") as ApiResult.Error).error.code)

        reply(502, "<html>Bad gateway</html>")
        assertEquals(ApiError.UNKNOWN, (repository.login("+85512345678", "x") as ApiResult.Error).error.code)

        server.close()
        assertTrue(repository.login("+85512345678", "x") is ApiResult.NetworkError)
    }

    private fun reply(code: Int, body: String) = server.enqueue(
        MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build()
    )

    private fun takeRequest() = server.takeRequest(5, TimeUnit.SECONDS) ?: error("No request was sent")

    private suspend fun awaitState(expected: SessionState) = withTimeout(5_000) {
        sessionManager.state.first { it == expected }
    }

    private class InMemoryDataStore: DataStore<Preferences>
    {
        override val data = MutableStateFlow(emptyPreferences())

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(data.value).also { data.value = it }
    }

    private companion object
    {
        const val UNAUTHORIZED = """{"error":{"code":"UNAUTHORIZED","message":"Please log in"}}"""
        const val USER = """{"id":"7b0c","phone":"+85512345678","email":null,"fullName":"Sok Dara","avatarUrl":null,"bio":null,"province":null,"experienceLevel":null,"language":"km","role":"farmer","interests":[{"type":"crop","name":"rice"}],"createdAt":"2026-12-20T00:00:00.000Z","updatedAt":"2026-12-20T00:00:00.000Z"}"""
        const val SESSION = """{"data":{"user":$USER,"accessToken":"access-1","refreshToken":"refresh-1"}}"""
    }
}
