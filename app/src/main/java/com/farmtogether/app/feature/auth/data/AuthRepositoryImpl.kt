package com.farmtogether.app.feature.auth.data

import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.core.di.ApplicationScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.core.session.SessionState
import com.farmtogether.app.feature.auth.data.dto.AuthResponse
import com.farmtogether.app.feature.auth.data.dto.LoginRequest
import com.farmtogether.app.feature.auth.data.dto.RefreshRequest
import com.farmtogether.app.feature.auth.data.dto.RegisterRequest
import com.farmtogether.app.feature.auth.domain.model.User
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager,
    private val tokenStore: TokenStore,
    @ApplicationScope private val appScope: CoroutineScope,
): AuthRepository
{
    private val _currentUser = MutableStateFlow<User?>(null)

    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init
    {
        // Also covers a session ended by the server
        appScope.launch {
            sessionManager.state.collect { if(it == SessionState.LoggedOut) _currentUser.value = null }
        }
    }

    override suspend fun login(phone: String, password: String): ApiResult<User> =
        startSession { api.login(LoginRequest(phone = phone, password = password)) }

    override suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        email: String?,
        language: String,
    ): ApiResult<User> = startSession {
        api.register(
            RegisterRequest(fullName = fullName, phone = phone, password = password, language = language, email = email)
        )
    }

    override suspend fun refreshUser(): ApiResult<User> =
        safeApiCall { api.me() }.map { it.data.toDomain() }.onSuccess { _currentUser.value = it }

    /** The refresh token is revoked on the server in the background, if it can be reached. */
    override suspend fun logout()
    {
        val refreshToken = tokenStore.getRefreshToken()
        sessionManager.logout()
        if(refreshToken != null)
        {
            appScope.launch { safeApiCall { api.logout(RefreshRequest(refreshToken)) } }
        }
    }

    private suspend fun startSession(call: suspend () -> Response<ApiResponse<AuthResponse>>): ApiResult<User> =
        safeApiCall(call).map { it.data }.onSuccess {
            sessionManager.onLoggedIn(accessToken = it.accessToken, refreshToken = it.refreshToken)
            _currentUser.value = it.user.toDomain()
        }.map { it.user.toDomain() }
}
