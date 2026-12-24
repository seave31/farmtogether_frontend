package com.farmtogether.app.core.session

import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.core.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

enum class SessionState
{
    /** Tokens not read from storage yet: show a splash/loading state, not the login screen. */
    Unknown,
    LoggedIn,
    LoggedOut,
}

/** Single source of truth for whether the user is signed in. */
@Singleton
class SessionManager @Inject constructor(
    private val tokenStore: TokenStore,
    @ApplicationScope scope: CoroutineScope,
)
{
    val state: StateFlow<SessionState> = tokenStore.accessToken
        .map { token -> if(token.isNullOrBlank()) SessionState.LoggedOut else SessionState.LoggedIn }
        .stateIn(scope, SharingStarted.Eagerly, SessionState.Unknown)

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when the server ended the session (refresh token rejected), e.g. to show "please sign in again". */
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    /** Call after a successful login or registration. */
    suspend fun onLoggedIn(accessToken: String, refreshToken: String)
    {
        tokenStore.saveTokens(accessToken, refreshToken)
    }

    /** User-initiated logout. */
    suspend fun logout()
    {
        tokenStore.clear()
    }

    /** Called by the network layer when the refresh token is rejected. */
    suspend fun onSessionExpired()
    {
        tokenStore.clear()
        _sessionExpired.tryEmit(Unit)
    }
}
