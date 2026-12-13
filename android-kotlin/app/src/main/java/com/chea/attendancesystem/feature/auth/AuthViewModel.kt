package com.chea.attendancesystem.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repo: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<Unit>?>(null)
    val state = _state.asStateFlow()


    suspend fun login(request: LoginRequest) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                repo.login(request)
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Login Failed")
            }
        }
    }
}