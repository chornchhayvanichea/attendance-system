package com.chea.attendancesystem.feature.classes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.time.LocalDate

class MarkAttendanceViewModel(
    private val repo: ClassRepository
) : ViewModel() {
    private val _classes = MutableStateFlow<UiState<List<ClassDto>>>(UiState.Loading)
    val classes = _classes.asStateFlow()

    private val _selectedClassId = MutableStateFlow<String?>(null)
    val selectedClassId = _selectedClassId.asStateFlow()

    private val _date = MutableStateFlow(LocalDate.now().toString())
    val date = _date.asStateFlow()

    private val _roster = MutableStateFlow<UiState<List<AttendanceStudentDto>>>(UiState.Loading)
    val roster = _roster.asStateFlow()

    private val _save = MutableStateFlow<UiState<Unit>?>(null)
    val save = _save.asStateFlow()

    init {
        viewModelScope.launch { loadClassesInternal() }
    }

    fun selectClass(id: String) {
        if (_selectedClassId.value == id) return
        _selectedClassId.value = id
        viewModelScope.launch { loadRosterInternal() }
    }

    fun setDate(isoDate: String) {
        if (_date.value == isoDate) return
        _date.value = isoDate
        viewModelScope.launch { loadRosterInternal() }
    }

    fun retry() {
        viewModelScope.launch {
            if (_classes.value is UiState.Success) loadRosterInternal() else loadClassesInternal()
        }
    }

    fun save(selections: Map<String, String>) {
        val classId = _selectedClassId.value ?: return
        if (selections.isEmpty()) {
            _save.value = UiState.Error("Mark at least one student")
            return
        }
        viewModelScope.launch {
            _save.value = UiState.Loading
            try {
                repo.saveAttendance(
                    classId,
                    SaveAttendanceRequest(
                        date = _date.value,
                        records = selections.map { AttendanceRecordRequest(it.key, it.value) }
                    )
                )
                loadRosterInternal()
                _save.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _save.value = UiState.Error(e.toMessage("Save failed"))
            }
        }
    }

    fun clearSave() {
        _save.value = null
    }

    private suspend fun loadClassesInternal() {
        _classes.value = UiState.Loading
        try {
            val list = repo.list()
            _classes.value = UiState.Success(list)
            val current = _selectedClassId.value
            if (current == null || list.none { it.id == current }) {
                _selectedClassId.value = list.firstOrNull()?.id
            }
            loadRosterInternal()
        } catch (e: Exception) {
            _classes.value = UiState.Error(e.toMessage("Failed to load classes"))
        }
    }

    private suspend fun loadRosterInternal() {
        val classId = _selectedClassId.value
        if (classId == null) {
            _roster.value = UiState.Success(emptyList())
            return
        }
        _roster.value = UiState.Loading
        _roster.value = try {
            UiState.Success(repo.roster(classId, _date.value))
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load students"))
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
