package com.farmtogether.app.feature.auth.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.auth.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
): ViewModel()
{
    private val _state = MutableStateFlow<UiState<User>>(
        authRepository.currentUser.value?.let { UiState.Success(it) } ?: UiState.Loading
    )
    val state: StateFlow<UiState<User>> = _state.asStateFlow()

    init
    {
        load()
    }

    fun load()
    {
        val hasProfile = _state.value is UiState.Success
        if(! hasProfile) _state.value = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.refreshUser()
            // Keep showing the known profile when only the refresh failed
            if(result is ApiResult.Success || ! hasProfile) _state.value = result.toUiState()
        }
    }

    /** The app returns to the welcome screen by itself once the session is gone. */
    fun logout()
    {
        viewModelScope.launch { authRepository.logout() }
    }
}
