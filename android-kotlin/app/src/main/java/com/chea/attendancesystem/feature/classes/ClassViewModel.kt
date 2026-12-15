package com.chea.attendancesystem.feature.classes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class ClassesViewModel(
    private val repo: ClassRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _classes = MutableStateFlow<UiState<List<ClassDto>>>(UiState.Loading)
    val classes = _classes.asStateFlow()

    private val _teachers = MutableStateFlow<List<UserDto>>(emptyList())
    val teachers = _teachers.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin = _isAdmin.asStateFlow()

    private val _action = MutableStateFlow<UiState<Unit>?>(null)
    val action = _action.asStateFlow()

    private val _signedOut = MutableStateFlow(false)
    val signedOut = _signedOut.asStateFlow()

    init {
        viewModelScope.launch {
            _isAdmin.value = authRepository.currentRole() == "admin"
            load()
            if (_isAdmin.value) loadTeachers()
        }
    }

    fun refresh() {
        viewModelScope.launch { load() }
    }

    fun save(editingId: String?, name: String, grade: String, teacherId: String?) {
        val request = ClassRequest(
            name = name.trim(),
            grade = grade.trim(),
            teacherId = teacherId?.takeIf { it.isNotBlank() }
        )
        if (request.name.isBlank() || request.grade.isBlank()) {
            _action.value = UiState.Error("Name and grade are required")
            return
        }
        viewModelScope.launch {
            _action.value = UiState.Loading
            try {
                if (editingId == null) repo.create(request) else repo.update(editingId, request)
                load()
                _action.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _action.value = UiState.Error(e.toMessage("Save failed"))
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            _action.value = UiState.Loading
            try {
                repo.delete(id)
                load()
                _action.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _action.value = UiState.Error(e.toMessage("Delete failed"))
            }
        }
    }

    fun clearAction() {
        _action.value = null
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.logout()
            _signedOut.value = true
        }
    }

    private suspend fun load() {
        _classes.value = UiState.Loading
        _classes.value = try {
            UiState.Success(repo.list())
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load classes"))
        }
    }

    private suspend fun loadTeachers() {
        _teachers.value = try {
            repo.teachers()
        } catch (_: Exception) {
            emptyList()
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
