package com.chea.attendancesystem.feature.classes

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppDropdown
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary
import com.chea.attendancesystem.core.util.UiState
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private enum class MarkStatus(val apiValue: String, val label: String, val color: Color) {
    Present("present", "Present", Color(0xFF126F78)),
    Absent("absent", "Absent", Color(0xFFC0392B)),
    Late("late", "Late", Color(0xFFC98A1B));

    companion object {
        fun fromApi(value: String?): MarkStatus? = entries.firstOrNull { it.apiValue == value }
    }
}

@Composable
fun MarkAttendanceScreen(
    classId: String? = null,
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
    vm: MarkAttendanceViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val classesState by vm.classes.collectAsStateWithLifecycle()
    val selectedClassId by vm.selectedClassId.collectAsStateWithLifecycle()
    val date by vm.date.collectAsStateWithLifecycle()
    val rosterState by vm.roster.collectAsStateWithLifecycle()
    val saveState by vm.save.collectAsStateWithLifecycle()

    val selections = remember { mutableStateMapOf<String, String>() }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(classId) {
        if (classId != null) vm.selectClass(classId)
    }
    LaunchedEffect(rosterState) {
        val current = rosterState
        if (current is UiState.Success) {
            selections.clear()
            current.data.forEach { student ->
                if (student.status != null) selections[student.id] = student.status
            }
        }
    }
    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            Toast.makeText(context, "Attendance saved", Toast.LENGTH_SHORT).show()
            vm.clearSave()
            onSave()
        }
    }

    val classList = (classesState as? UiState.Success)?.data.orEmpty()
    val selectedIndex = classList.indexOfFirst { it.id == selectedClassId }.coerceAtLeast(0)
    val classLabels = classList.map { "${it.name} · Grade ${it.grade}" }
    val selectedLabel = classLabels.getOrNull(selectedIndex) ?: "Select class"
    val students = (rosterState as? UiState.Success)?.data.orEmpty()
    val presentCount = selections.values.count { it == MarkStatus.Present.apiValue }
    val absentCount = selections.values.count { it == MarkStatus.Absent.apiValue }
    val lateCount = selections.values.count { it == MarkStatus.Late.apiValue }
    val notMarked = students.size - selections.size
    val saving = saveState is UiState.Loading
    val saveError = (saveState as? UiState.Error)?.message
    val dateDisplay = remember(date) {
        runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MM/dd/yyyy")) }
            .getOrDefault(date)
    }

    if (showDatePicker) {
        val initialMillis = remember(date) {
            LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Text(
                    "OK",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppTeal,
                    modifier = Modifier
                        .clickable {
                            pickerState.selectedDateMillis?.let { millis ->
                                val picked = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                    .toString()
                                vm.setDate(picked)
                            }
                            showDatePicker = false
                        }
                        .padding(8.dp)
                )
            },
            dismissButton = {
                Text(
                    "Cancel",
                    fontSize = 13.sp,
                    color = AppTextSecondary,
                    modifier = Modifier
                        .clickable { showDatePicker = false }
                        .padding(8.dp)
                )
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)) {
            Text(
                "‹ Back",
                fontSize = 11.sp,
                color = AppTextSecondary,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(bottom = 8.dp)
            )
            Text(
                "Mark attendance",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = AppTextPrimary
            )
        }
        AppDivider()

        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            FieldLabel("Class")
            Spacer(Modifier.height(8.dp))
            when (val current = classesState) {
                UiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppTeal, modifier = Modifier.size(24.dp))
                }

                is UiState.Error -> {
                    Text(current.message, fontSize = 12.sp, color = Color(0xFFB3261E))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Retry",
                        fontSize = 12.sp,
                        color = AppTeal,
                        modifier = Modifier.clickable { vm.retry() }
                    )
                }

                is UiState.Success -> if (current.data.isEmpty()) {
                    Text("No classes yet", fontSize = 12.sp, color = AppTextSecondary)
                } else {
                    AppDropdown(
                        selected = selectedLabel,
                        options = classLabels,
                        onSelect = { index -> classList.getOrNull(index)?.let { vm.selectClass(it.id) } }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            FieldLabel("Date")
            Spacer(Modifier.height(8.dp))
            DateField(text = dateDisplay, onClick = { showDatePicker = true })

            if (students.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "$presentCount present · $absentCount absent · $lateCount late · $notMarked not marked",
                    fontSize = 11.sp,
                    color = AppTextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Mark all present",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTeal,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        students.forEach { selections[it.id] = MarkStatus.Present.apiValue }
                    }
                )
            }
        }
        AppDivider()

        when (val current = rosterState) {
            UiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppTeal)
            }

            is UiState.Error -> Column(Modifier.padding(16.dp)) {
                Text(current.message, fontSize = 12.sp, color = Color(0xFFB3261E))
                Spacer(Modifier.height(12.dp))
                AppButton(text = "Retry", onClick = { vm.retry() }, filled = false)
            }

            is UiState.Success -> {
                if (current.data.isEmpty()) {
                    Text(
                        "No students in this class yet",
                        fontSize = 12.sp,
                        color = AppTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    current.data.forEach { student ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                student.fullName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusToggle(
                                selected = MarkStatus.fromApi(selections[student.id]),
                                onSelect = { selections[student.id] = it.apiValue }
                            )
                        }
                        AppDivider()
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        AppButton(
            text = if (saving) "Saving..." else "Save attendance",
            onClick = { vm.save(selections.toMap()) },
            enabled = selections.isNotEmpty() && !saving && rosterState is UiState.Success,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (saveError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                saveError,
                fontSize = 12.sp,
                color = Color(0xFFB3261E),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppTextPrimary
    )
}

@Composable
private fun DateField(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(1.dp, Color(0xFFB8C2C4), RoundedCornerShape(2.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            fontSize = 13.sp,
            color = AppTextPrimary,
            modifier = Modifier.weight(1f)
        )
        CalendarIcon()
    }
}

// Small drawn calendar icon, so no extra icon dependency is needed
@Composable
private fun CalendarIcon() {
    Box(
        modifier = Modifier
            .size(14.dp)
            .border(1.5.dp, AppTextPrimary, RoundedCornerShape(2.dp))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(AppTextPrimary)
        )
    }
}

@Composable
private fun StatusToggle(
    selected: MarkStatus?,
    onSelect: (MarkStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .border(1.dp, Color(0xFFE0E6E7), RoundedCornerShape(2.dp))
    ) {
        MarkStatus.entries.forEachIndexed { index, status ->
            val isSelected = selected == status
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(40.dp)
                    .background(if (isSelected) status.color else Color.White)
                    .clickable { onSelect(status) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    status.label,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    color = if (isSelected) Color.White else AppTextSecondary
                )
            }
            if (index != MarkStatus.entries.lastIndex) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(Color(0xFFE0E6E7))
                )
            }
        }
    }
}
