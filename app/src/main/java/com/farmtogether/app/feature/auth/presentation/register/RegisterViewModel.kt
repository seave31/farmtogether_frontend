package com.farmtogether.app.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.ui.components.AppLanguage
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.normalizePhone
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.auth.presentation.MIN_PASSWORD_LENGTH
import com.farmtogether.app.feature.auth.presentation.phoneError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
): ViewModel()
{
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onFullNameChange(value: String) = _state.update { it.copy(fullName = value, fullNameError = null, formError = null) }
    fun onPhoneChange(value: String) = _state.update { it.copy(phone = value, phoneError = null, formError = null) }
    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, formError = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null, formError = null) }
    fun onConfirmPasswordChange(value: String) = _state.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    fun onAgreedToTermsChange(value: Boolean) = _state.update { it.copy(agreedToTerms = value, termsError = null) }

    /** Moves on to the password once the details are valid. */
    fun continueToPassword()
    {
        val form = validateDetails(_state.value)
        _state.value = if(form.hasDetailsErrors) form else form.copy(step = RegisterStep.PASSWORD)
    }

    fun backToDetails() = _state.update { if(it.isLoading) it else it.copy(step = RegisterStep.DETAILS, formError = null) }

    fun register()
    {
        if(_state.value.isLoading) return

        val form = validatePassword(validateDetails(_state.value))
        val phone = normalizePhone(form.phone)
        if(form.hasDetailsErrors || form.hasPasswordErrors || phone == null)
        {
            _state.value = form.showStepWithErrors()
            return
        }

        _state.value = form.copy(isLoading = true)
        viewModelScope.launch {
            authRepository.register(
                fullName = form.fullName.trim(),
                phone = phone,
                password = form.password,
                email = form.email.trim().ifEmpty { null },
                language = if(LanguageManager.currentLanguage == AppLanguage.KHMER) "km" else "en",
            )
                .onSuccess { _state.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            fullNameError = failure.fieldError("fullName"),
                            phoneError = failure.fieldError("phone"),
                            emailError = failure.fieldError("email"),
                            passwordError = failure.fieldError("password"),
                            formError = failure.toUiText(),
                        ).showStepWithErrors()
                    }
                }
        }
    }

    /** E.g. a phone number that is already registered is only found out at the end, but belongs to the first step. */
    private fun RegisterUiState.showStepWithErrors(): RegisterUiState =
        if(hasDetailsErrors) copy(step = RegisterStep.DETAILS) else this

    private fun validateDetails(form: RegisterUiState): RegisterUiState = form.copy(
        fullNameError =
            if(form.fullName.isBlank()) UiText("Full name is required", "សូមបញ្ចូលឈ្មោះពេញ") else null,
        phoneError = phoneError(form.phone),
        // Only catches obvious mistakes; the backend does the full check
        emailError =
            if(form.email.isBlank() || Regex("""\S+@\S+\.\S+""").matches(form.email.trim())) null
            else UiText("Enter a valid email", "អ៊ីមែលមិនត្រឹមត្រូវ"),
        formError = null,
    )

    private fun validatePassword(form: RegisterUiState): RegisterUiState = form.copy(
        passwordError =
            if(form.password.length < MIN_PASSWORD_LENGTH)
                UiText("Use at least 8 characters", "ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច ៨ តួអក្សរ")
            else null,
        confirmPasswordError =
            if(form.confirmPassword != form.password) UiText("Passwords do not match", "ពាក្យសម្ងាត់មិនដូចគ្នា") else null,
        termsError =
            if(! form.agreedToTerms) UiText("You must agree to the Terms & Conditions", "សូមយល់ព្រមតាមលក្ខខណ្ឌ") else null,
    )
}
