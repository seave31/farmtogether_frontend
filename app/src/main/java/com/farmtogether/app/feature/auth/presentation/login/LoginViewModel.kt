package com.farmtogether.app.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.normalizePhone
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.auth.presentation.phoneError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
): ViewModel()
{
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onPhoneChange(value: String) = _state.update { it.copy(phone = value, phoneError = null, formError = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, formError = null) }

    fun login()
    {
        val form = _state.value
        if(form.isLoading) return

        val phoneError = phoneError(form.phone)
        val passwordError =
            if(form.password.isEmpty()) UiText("Password is required", "សូមបញ្ចូលពាក្យសម្ងាត់") else null
        val phone = normalizePhone(form.phone)
        if(phoneError != null || passwordError != null || phone == null)
        {
            _state.update { it.copy(phoneError = phoneError, passwordError = passwordError, formError = null) }
            return
        }

        _state.update { it.copy(isLoading = true, formError = null) }
        viewModelScope.launch {
            authRepository.login(phone, form.password)
                .onSuccess { _state.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            phoneError = failure.fieldError("phone"),
                            passwordError = failure.fieldError("password"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }
}
