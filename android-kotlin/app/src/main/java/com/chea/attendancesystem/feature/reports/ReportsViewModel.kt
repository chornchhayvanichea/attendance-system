package com.chea.attendancesystem.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.classes.AttendanceReportDto
import com.chea.attendancesystem.feature.classes.ClassDto
import com.chea.attendancesystem.feature.classes.ClassRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.time.DayOfWeek
import java.time.LocalDate

data class ReportRange(val label: String, val days: Int)

val reportRanges = listOf(
    ReportRange("Last 5 school days", 5),
    ReportRange("Last 10 school days", 10),
    ReportRange("Last 20 school days", 20)
)

class ReportsViewModel(
    private val repo: ClassRepository
) : ViewModel() {
    private val _classes = MutableStateFlow<UiState<List<ClassDto>>>(UiState.Loading)
    val classes = _classes.asStateFlow()

    private val _selectedClassId = MutableStateFlow<String?>(null)
    val selectedClassId = _selectedClassId.asStateFlow()

    private val _selectedRange = MutableStateFlow(0)
    val selectedRange = _selectedRange.asStateFlow()

    private val _report = MutableStateFlow<UiState<AttendanceReportDto>>(UiState.Loading)
    val report = _report.asStateFlow()

    fun refresh() {
        viewModelScope.launch { loadClasses() }
    }

    fun selectClass(id: String) {
        if (_selectedClassId.value == id) return
        _selectedClassId.value = id
        viewModelScope.launch { loadReport() }
    }

    fun selectRange(index: Int) {
        if (_selectedRange.value == index || index !in reportRanges.indices) return
        _selectedRange.value = index
        viewModelScope.launch { loadReport() }
    }

    fun retry() {
        viewModelScope.launch {
            if (_classes.value is UiState.Success) loadReport() else loadClasses()
        }
    }

    private suspend fun loadClasses() {
        _classes.value = UiState.Loading
        try {
            val list = repo.list()
            _classes.value = UiState.Success(list)
            if (_selectedClassId.value == null || list.none { it.id == _selectedClassId.value }) {
                _selectedClassId.value = list.firstOrNull()?.id
            }
            loadReport()
        } catch (e: Exception) {
            _classes.value = UiState.Error(e.toMessage("Failed to load classes"))
        }
    }

    private suspend fun loadReport() {
        val classId = _selectedClassId.value
        if (classId == null) {
            _report.value = UiState.Success(
                AttendanceReportDto("", "", "", "", emptyList())
            )
            return
        }
        _report.value = UiState.Loading
        val days = reportRanges[_selectedRange.value].days
        val today = LocalDate.now()
        val from = lastSchoolDaysStart(today, days)
        _report.value = try {
            UiState.Success(repo.report(classId, from.toString(), today.toString()))
        } catch (e: Exception) {
            UiState.Error(e.toMessage("Failed to load report"))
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

fun lastSchoolDaysStart(today: LocalDate, days: Int): LocalDate {
    var date = today
    var counted = 0
    while (counted < days) {
        if (date.dayOfWeek != DayOfWeek.SATURDAY && date.dayOfWeek != DayOfWeek.SUNDAY) {
            counted++
        }
        if (counted < days) date = date.minusDays(1)
    }
    return date
}
