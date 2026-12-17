package com.chea.attendancesystem.feature.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.auth.AuthRepository
import com.chea.attendancesystem.feature.classes.ClassDto
import com.chea.attendancesystem.feature.classes.ClassRepository
import com.chea.attendancesystem.feature.classes.ClassRequest
import com.chea.attendancesystem.feature.classes.CreateUserRequest
import com.chea.attendancesystem.feature.classes.StudentRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class ManageViewModel(
    private val repo: ClassRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _isAdmin = MutableStateFlow<Boolean?>(null)
    val isAdmin = _isAdmin.asStateFlow()

    private val _classes = MutableStateFlow<UiState<List<ClassDto>>>(UiState.Loading)
    val classes = _classes.asStateFlow()

    private val _classAction = MutableStateFlow<UiState<Unit>?>(null)
    val classAction = _classAction.asStateFlow()

    private val _studentAction = MutableStateFlow<UiState<Unit>?>(null)
    val studentAction = _studentAction.asStateFlow()

    private val _userAction = MutableStateFlow<UiState<Unit>?>(null)
    val userAction = _userAction.asStateFlow()

    init {
        viewModelScope.launch {
            val admin = authRepository.currentRole() == "admin"
            _isAdmin.value = admin
            if (admin) loadClasses() else _classes.value = UiState.Success(emptyList())
        }
    }

    fun refresh() {
        viewModelScope.launch { loadClasses() }
    }

    fun saveClass(name: String, grade: String) {
        val request = ClassRequest(
            name = name.trim(),
            grade = grade.trim(),
            teacherId = null
        )
        if (request.name.isBlank() || request.grade.isBlank()) {
            _classAction.value = UiState.Error("Class name and grade are required")
            return
        }
        viewModelScope.launch {
            _classAction.value = UiState.Loading
            try {
                repo.create(request)
                loadClasses()
                _classAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _classAction.value = UiState.Error(e.toMessage("Save failed"))
            }
        }
    }

    fun addStudent(fullName: String, classId: String?) {
        val name = fullName.trim()
        if (name.isBlank()) {
            _studentAction.value = UiState.Error("Full name is required")
            return
        }
        if (classId.isNullOrBlank()) {
            _studentAction.value = UiState.Error("Select a class")
            return
        }
        viewModelScope.launch {
            _studentAction.value = UiState.Loading
            try {
                repo.createStudent(StudentRequest(fullName = name, classId = classId))
                _studentAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _studentAction.value = UiState.Error(e.toMessage("Add failed"))
            }
        }
    }

    fun createUser(fullName: String, username: String, email: String, password: String) {
        val name = fullName.trim()
        val user = username.trim()
        val mail = email.trim().lowercase()
        if (name.isBlank()) {
            _userAction.value = UiState.Error("Full name is required")
            return
        }
        if (user.length < 3) {
            _userAction.value = UiState.Error("Username must be at least 3 characters")
            return
        }
        if (mail.isBlank() || !mail.contains("@")) {
            _userAction.value = UiState.Error("Enter a valid email")
            return
        }
        if (password.length < 8) {
            _userAction.value = UiState.Error("Password must be at least 8 characters")
            return
        }
        viewModelScope.launch {
            _userAction.value = UiState.Loading
            try {
                repo.createUser(
                    CreateUserRequest(
                        username = user,
                        email = mail,
                        password = password,
                        fullName = name
                    )
                )
                _userAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _userAction.value = UiState.Error(e.toMessage("Create user failed"))
            }
        }
    }

    fun clearClassAction() {
        _classAction.value = null
    }

    fun clearStudentAction() {
        _studentAction.value = null
    }

    fun clearUserAction() {
        _userAction.value = null
    }

    private suspend fun loadClasses() {
        _classes.value = UiState.Loading
        _classes.value = try {
            UiState.Success(repo.list())
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load classes"))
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
