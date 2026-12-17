package com.chea.attendancesystem.feature.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.auth.AuthRepository
import com.chea.attendancesystem.feature.classes.AttendanceStudentDto
import com.chea.attendancesystem.feature.classes.ClassDto
import com.chea.attendancesystem.feature.classes.ClassRepository
import com.chea.attendancesystem.feature.classes.ClassRequest
import com.chea.attendancesystem.feature.classes.CreateUserRequest
import com.chea.attendancesystem.feature.classes.StudentRequest
import com.chea.attendancesystem.feature.classes.UpdateUserRequest
import com.chea.attendancesystem.feature.classes.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.time.LocalDate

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

    private val _students = MutableStateFlow<UiState<List<AttendanceStudentDto>>>(UiState.Loading)
    val students = _students.asStateFlow()

    private val _studentAction = MutableStateFlow<UiState<Unit>?>(null)
    val studentAction = _studentAction.asStateFlow()

    private val _users = MutableStateFlow<UiState<List<UserDto>>>(UiState.Loading)
    val users = _users.asStateFlow()

    private val _userAction = MutableStateFlow<UiState<Unit>?>(null)
    val userAction = _userAction.asStateFlow()

    private var rosterClassId: String? = null

    init {
        viewModelScope.launch {
            val admin = authRepository.currentRole() == "admin"
            _isAdmin.value = admin
            if (admin) {
                loadClasses()
                loadUsers()
            } else {
                _classes.value = UiState.Success(emptyList())
                _users.value = UiState.Success(emptyList())
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            loadClasses()
            loadUsers()
        }
    }

    fun loadStudents(classId: String?) {
        rosterClassId = classId
        if (classId == null) {
            _students.value = UiState.Success(emptyList())
            return
        }
        viewModelScope.launch { loadStudentsInternal(classId) }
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

    fun saveStudent(editingId: String?, fullName: String, classId: String?) {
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
                val request = StudentRequest(fullName = name, classId = classId)
                if (editingId == null) repo.createStudent(request) else repo.updateStudent(editingId, request)
                loadStudentsInternal(classId)
                _studentAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _studentAction.value = UiState.Error(e.toMessage("Save failed"))
            }
        }
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            _studentAction.value = UiState.Loading
            try {
                repo.deleteStudent(id)
                rosterClassId?.let { loadStudentsInternal(it) }
                _studentAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _studentAction.value = UiState.Error(e.toMessage("Delete failed"))
            }
        }
    }

    fun saveUser(editingId: String?, fullName: String, username: String, email: String, password: String) {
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
        if (editingId == null && password.length < 8) {
            _userAction.value = UiState.Error("Password must be at least 8 characters")
            return
        }
        viewModelScope.launch {
            _userAction.value = UiState.Loading
            try {
                if (editingId == null) {
                    repo.createUser(
                        CreateUserRequest(
                            username = user,
                            email = mail,
                            password = password,
                            fullName = name
                        )
                    )
                } else {
                    repo.updateUser(
                        editingId,
                        UpdateUserRequest(username = user, email = mail, fullName = name)
                    )
                }
                loadUsersInternal()
                _userAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _userAction.value = UiState.Error(e.toMessage("Save user failed"))
            }
        }
    }

    fun deleteUser(id: String) {
        viewModelScope.launch {
            _userAction.value = UiState.Loading
            try {
                repo.deleteUser(id)
                loadUsersInternal()
                _userAction.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _userAction.value = UiState.Error(e.toMessage("Delete failed"))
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

    private suspend fun loadStudentsInternal(classId: String) {
        _students.value = UiState.Loading
        val result = try {
            UiState.Success(repo.roster(classId, LocalDate.now().toString()))
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load roster"))
        }
        if (rosterClassId == classId) _students.value = result
    }

    private suspend fun loadUsers() {
        _users.value = UiState.Loading
        _users.value = try {
            UiState.Success(repo.teachers())
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load users"))
        }
    }

    private suspend fun loadUsersInternal() {
        _users.value = try {
            UiState.Success(repo.teachers())
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load users"))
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
