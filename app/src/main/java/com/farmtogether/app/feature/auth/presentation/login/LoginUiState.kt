package com.farmtogether.app.feature.auth.presentation.login

import com.farmtogether.app.core.util.UiText

data class LoginUiState(
    val phone: String = "",
    val password: String = "",
    val phoneError: UiText? = null,
    val passwordError: UiText? = null,
    val formError: UiText? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)
