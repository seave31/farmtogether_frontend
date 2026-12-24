package com.farmtogether.app.feature.farm.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.auth.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    authRepository: AuthRepository,
): ViewModel()
{
    /** For the greeting; null until loaded. */
    val user: StateFlow<User?> = authRepository.currentUser

    init
    {
        // Already known right after login; after an app restart it has to be fetched
        if(user.value == null) viewModelScope.launch { authRepository.refreshUser() }
    }
}
