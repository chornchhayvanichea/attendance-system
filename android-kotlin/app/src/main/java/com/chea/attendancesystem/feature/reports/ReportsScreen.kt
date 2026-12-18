package com.chea.attendancesystem.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppDropdown
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.classes.AttendanceReportDto
import com.chea.attendancesystem.feature.classes.ClassDto
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReportsScreen(
    onStudentClick: (String) -> Unit = {},
    onExportCsv: () -> Unit = {},
    vm: ReportsViewModel = koinViewModel()
) {
    val classesState by vm.classes.collectAsStateWithLifecycle()
    val selectedClassId by vm.selectedClassId.collectAsStateWithLifecycle()
    val selectedRange by vm.selectedRange.collectAsStateWithLifecycle()
    val reportState by vm.report.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Text(
                "Attendance report",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppTextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "P present · A absent · L late. Late counts as present.",
                fontSize = 11.sp,
                color = AppTextSecondary
            )
        }
        AppDivider()

        when (val classes = classesState) {
            UiState.Loading -> LoadingBox()

            is UiState.Error -> ErrorBox(classes.message) { vm.retry() }

            is UiState.Success -> {
                if (classes.data.isEmpty()) {
                    Text(
                        "No classes yet",
                        fontSize = 12.sp,
                        color = AppTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    val selectedClass = classes.data.firstOrNull { it.id == selectedClassId } ?: classes.data.first()
                    ReportContent(
                        classes = classes.data,
                        selectedClass = selectedClass,
                        selectedRange = selectedRange,
                        reportState = reportState,
                        onSelectClass = vm::selectClass,
                        onSelectRange = vm::selectRange,
                        onRetry = { vm.retry() },
                        onStudentClick = onStudentClick,
                        onExportCsv = onExportCsv
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportContent(
    classes: List<ClassDto>,
    selectedClass: ClassDto,
    selectedRange: Int,
    reportState: UiState<AttendanceReportDto>,
    onSelectClass: (String) -> Unit,
    onSelectRange: (Int) -> Unit,
    onRetry: () -> Unit,
    onStudentClick: (String) -> Unit,
    onExportCsv: () -> Unit
) {
    // Filters
    Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
        FieldLabel("Class")
        Spacer(Modifier.height(8.dp))
        AppDropdown(
            selected = "${selectedClass.name} · Grade ${selectedClass.grade}",
            options = classes.map { "${it.name} · Grade ${it.grade}" },
            onSelect = { onSelectClass(classes[it].id) }
        )

        Spacer(Modifier.height(20.dp))

        FieldLabel("Range")
        Spacer(Modifier.height(8.dp))
        AppDropdown(
            selected = reportRanges[selectedRange].label,
            options = reportRanges.map { it.label },
            onSelect = onSelectRange
        )
    }

    when (reportState) {
        UiState.Loading -> LoadingBox()

        is UiState.Error -> ErrorBox(reportState.message, onRetry)

        is UiState.Success -> {
            val report = reportState.data
            val students = report.students
            val overall = if (students.isEmpty()) 0 else students.sumOf { it.percent } / students.size

            // Overall figure
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    "$overall%",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Overall attendance for ${report.className}, ${reportRanges[selectedRange].days} school days",
                    fontSize = 11.sp,
                    color = AppTextSecondary
                )
            }

            Spacer(Modifier.height(24.dp))

            // Table header
            AppDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Student",
                    fontSize = 10.sp,
                    color = AppTextSecondary,
                    modifier = Modifier.weight(1f)
                )
                HeaderCell("P", Modifier.width(32.dp))
                HeaderCell("A", Modifier.width(32.dp))
                HeaderCell("L", Modifier.width(32.dp))
                HeaderCell("%", Modifier.width(48.dp))
            }
            AppDivider()

            if (students.isEmpty()) {
                Text(
                    "No students in this class",
                    fontSize = 12.sp,
                    color = AppTextSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                students.forEach { student ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStudentClick(student.fullName) }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            student.fullName,
                            fontSize = 13.sp,
                            color = AppTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        ValueCell("${student.present}", Modifier.width(32.dp))
                        ValueCell("${student.absent}", Modifier.width(32.dp))
                        ValueCell("${student.late}", Modifier.width(32.dp))
                        ValueCell("${student.percent}%", Modifier.width(48.dp))
                    }
                    AppDivider()
                }
            }

            // Export
            Spacer(Modifier.height(20.dp))
            AppButton(
                text = "Export CSV",
                onClick = onExportCsv,
                filled = false,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = AppTeal)
    }
}

@Composable
private fun ErrorBox(message: String, onRetry: () -> Unit) {
    Column(Modifier.padding(16.dp)) {
        Text(message, fontSize = 12.sp, color = Color(0xFFB3261E))
        Spacer(Modifier.height(12.dp))
        AppButton(text = "Retry", onClick = onRetry, filled = false)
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
private fun HeaderCell(text: String, modifier: Modifier) {
    Text(
        text,
        fontSize = 10.sp,
        color = AppTextSecondary,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}

@Composable
private fun ValueCell(text: String, modifier: Modifier) {
    Text(
        text,
        fontSize = 12.sp,
        color = AppTextPrimary,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}
