package com.farmtogether.app.feature.auth.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.auth.domain.model.User
import kotlinx.coroutines.flow.StateFlow

/** What the app can do with an account. Screens depend on this, never on the data layer. */
interface AuthRepository
{
    /** The signed-in user, once known. Null after signing out. */
    val currentUser: StateFlow<User?>

    suspend fun login(phone: String, password: String): ApiResult<User>

    /** Creates the account and signs in. [language] is "km" or "en". */
    suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        email: String?,
        language: String,
    ): ApiResult<User>

    /** Loads the profile and updates [currentUser]. */
    suspend fun refreshUser(): ApiResult<User>

    /** Signs out on this device at once, even offline. */
    suspend fun logout()
}
