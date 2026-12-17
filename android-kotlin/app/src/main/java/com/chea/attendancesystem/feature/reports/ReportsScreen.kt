package com.chea.attendancesystem.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppDropdown
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary

private data class StudentRecord(
    val name: String,
    val present: Int,
    val absent: Int,
    val late: Int
) {
    // Late counts as present
    val percent: Int
        get() {
            val total = present + absent + late
            return if (total == 0) 0 else (present + late) * 100 / total
        }
}

private data class ReportClass(
    val label: String,
    val name: String,
    val students: List<StudentRecord>
)

private data class ReportRange(val label: String, val days: Int)

private val sampleClasses = listOf(
    ReportClass(
        label = "Maple · Grade 5",
        name = "Maple",
        students = listOf(
            StudentRecord("Amelia Brooks", 4, 0, 1),
            StudentRecord("Ethan Carter", 3, 1, 1),
            StudentRecord("Isla Bennett", 5, 0, 0),
            StudentRecord("Leo Martinez", 4, 1, 0),
            StudentRecord("Maya Thompson", 4, 0, 1)
        )
    ),
    ReportClass(
        label = "Cedar · Grade 6",
        name = "Cedar",
        students = listOf(
            StudentRecord("Noah Rivera", 5, 0, 0),
            StudentRecord("Chloe Nguyen", 4, 1, 0),
            StudentRecord("Lucas Bell", 3, 1, 1),
            StudentRecord("Ruby Foster", 5, 0, 0),
            StudentRecord("Owen Price", 4, 0, 1)
        )
    ),
    ReportClass(
        label = "Willow · Grade 7",
        name = "Willow",
        students = listOf(
            StudentRecord("Grace Evans", 5, 0, 0),
            StudentRecord("Henry Lopez", 2, 2, 1),
            StudentRecord("Zoe Hughes", 4, 1, 0),
            StudentRecord("Jack Morris", 5, 0, 0),
            StudentRecord("Ella Parker", 3, 1, 1)
        )
    )
)

private val sampleRanges = listOf(
    ReportRange("Last 5 school days", 5),
    ReportRange("Last 10 school days", 10),
    ReportRange("Last 20 school days", 20)
)

@Composable
fun ReportsScreen(
    onStudentClick: (String) -> Unit = {},
    onExportCsv: () -> Unit = {}
) {
    var selectedClass by remember { mutableStateOf(sampleClasses.first()) }
    var selectedRange by remember { mutableStateOf(sampleRanges.first()) }

    val students = selectedClass.students
    val overall = if (students.isEmpty()) 0 else students.sumOf { it.percent } / students.size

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

        // Filters
        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            FieldLabel("Class")
            Spacer(Modifier.height(8.dp))
            AppDropdown(
                selected = selectedClass.label,
                options = sampleClasses.map { it.label },
                onSelect = { selectedClass = sampleClasses[it] }
            )

            Spacer(Modifier.height(20.dp))

            FieldLabel("Range")
            Spacer(Modifier.height(8.dp))
            AppDropdown(
                selected = selectedRange.label,
                options = sampleRanges.map { it.label },
                onSelect = { selectedRange = sampleRanges[it] }
            )
        }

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
                "Overall attendance for ${selectedClass.name}, ${selectedRange.days} school days",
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
                "Student (tap for calendar)",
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

        // Rows
        students.forEach { student ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStudentClick(student.name) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    student.name,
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
