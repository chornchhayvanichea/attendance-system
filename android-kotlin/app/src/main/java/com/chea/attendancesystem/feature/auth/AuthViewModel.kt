package com.chea.attendancesystem.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class AuthViewModel(
    private val repo: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<Unit>?>(null)
    val state = _state.asStateFlow()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                repo.login(request)
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.toMessage("Login failed"))
            }
        }
    }

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                repo.register(request)
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.toMessage("Registration failed"))
            }
        }
    }

    private fun Exception.toMessage(fallback: String): String {
        if (this is HttpException) {
            val body = response()?.errorBody()?.string()
            val msg = body?.let {
                runCatching { JSONObject(it).optString("error") }.getOrNull()
            }
            if (!msg.isNullOrBlank()) return msg
        }
        return message ?: fallback
    }
}
