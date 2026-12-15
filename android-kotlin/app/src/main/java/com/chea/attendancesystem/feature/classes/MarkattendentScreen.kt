package com.chea.attendancesystem.feature.classes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppDropdown
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary

private enum class MarkStatus(val label: String, val color: Color) {
    Present("Present", Color(0xFF126F78)),
    Absent("Absent", Color(0xFFC0392B)),
    Late("Late", Color(0xFFC98A1B))
}

private data class MarkStudent(val name: String, val code: String)

private data class MarkClass(val label: String, val students: List<MarkStudent>)

private val sampleClasses = listOf(
    MarkClass(
        "Maple · Grade 5", listOf(
            MarkStudent("Amelia Brooks", "MW-5A-01"),
            MarkStudent("Ethan Carter", "MW-5A-02"),
            MarkStudent("Isla Bennett", "MW-5A-03"),
            MarkStudent("Leo Martinez", "MW-5A-04"),
            MarkStudent("Maya Thompson", "MW-5A-05"),
            MarkStudent("Noah Wilson", "MW-5A-06")
        )
    ),
    MarkClass(
        "Cedar · Grade 6", listOf(
            MarkStudent("Noah Rivera", "MW-6A-01"),
            MarkStudent("Chloe Nguyen", "MW-6A-02"),
            MarkStudent("Lucas Bell", "MW-6A-03"),
            MarkStudent("Ruby Foster", "MW-6A-04"),
            MarkStudent("Owen Price", "MW-6A-05"),
            MarkStudent("Ava Collins", "MW-6A-06")
        )
    ),
    MarkClass(
        "Willow · Grade 7", listOf(
            MarkStudent("Grace Evans", "MW-7A-01"),
            MarkStudent("Henry Lopez", "MW-7A-02"),
            MarkStudent("Zoe Hughes", "MW-7A-03"),
            MarkStudent("Jack Morris", "MW-7A-04"),
            MarkStudent("Ella Parker", "MW-7A-05"),
            MarkStudent("Finn Murphy", "MW-7A-06")
        )
    )
)

@Composable
fun MarkAttendanceScreen(
    onBack: () -> Unit = {},
    onSave: () -> Unit = {}
) {
    var selectedClass by remember { mutableStateOf(sampleClasses.first()) }
    // Reset the selections whenever the class changes
    val selections = remember(selectedClass) { mutableStateMapOf<String, MarkStatus>() }

    val students = selectedClass.students
    val presentCount = selections.values.count { it == MarkStatus.Present }
    val absentCount = selections.values.count { it == MarkStatus.Absent }
    val lateCount = selections.values.count { it == MarkStatus.Late }
    val notMarked = students.size - selections.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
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

            FieldLabel("Date")
            Spacer(Modifier.height(8.dp))
            DateField(text = "11/27/2026")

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
                    students.forEach { selections[it.code] = MarkStatus.Present }
                }
            )
        }
        AppDivider()

        // Students
        students.forEach { student ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        student.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(student.code, fontSize = 10.sp, color = AppTextSecondary)
                }
                StatusToggle(
                    selected = selections[student.code],
                    onSelect = { selections[student.code] = it }
                )
            }
            AppDivider()
        }

        // Save
        Spacer(Modifier.height(20.dp))
        AppButton(
            text = "Save attendance",
            onClick = onSave,
            enabled = selections.isNotEmpty(),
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
private fun DateField(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(1.dp, Color(0xFFB8C2C4), RoundedCornerShape(2.dp))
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
