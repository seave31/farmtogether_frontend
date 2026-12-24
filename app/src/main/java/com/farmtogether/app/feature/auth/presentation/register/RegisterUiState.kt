package com.farmtogether.app.feature.auth.presentation.register

import com.farmtogether.app.core.util.UiText

enum class RegisterStep
{
    /** Name, phone and email. */
    DETAILS,

    /** Password and terms. */
    PASSWORD,
}

data class RegisterUiState(
    val step: RegisterStep = RegisterStep.DETAILS,
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val agreedToTerms: Boolean = false,
    val fullNameError: UiText? = null,
    val phoneError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val termsError: UiText? = null,
    val formError: UiText? = null,
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false,
)
{
    val hasDetailsErrors: Boolean
        get() = fullNameError != null || phoneError != null || emailError != null

    val hasPasswordErrors: Boolean
        get() = passwordError != null || confirmPasswordError != null || termsError != null
}
