package com.chea.attendancesystem.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TextPrimary = Color(0xFF202B2D)
private val TextSecondary = Color(0xFF667174)
private val Teal = Color(0xFF126F78)
private val DividerColor = Color(0xFFE6ECEC)

data class ClassItem(
    val name: String,
    val grade: Int,
    val students: Int,
    val marked: Boolean = false
)

private val sampleClasses = listOf(
    ClassItem("Maple", 5, 6),
    ClassItem("Cedar", 6, 6),
    ClassItem("Willow", 7, 6)
)

@Composable
fun OverviewScreen(
    classes: List<ClassItem> = sampleClasses,
    onMarkAttendance: () -> Unit = {},
    onViewReport: () -> Unit = {},
    onOpenClass: (ClassItem) -> Unit = {}
) {
    val markedCount = classes.count { it.marked }
    val notMarked = classes.filter { !it.marked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Text("Friday, 27 November 2026", fontSize = 11.sp, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Overview",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider()

        // Count
        Column(Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "$markedCount",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "/${classes.size}",
                    fontSize = 18.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                )
            }
            Text("classes marked today", fontSize = 11.sp, color = TextSecondary)
        }
        HorizontalDivider()

        // Quick actions
        SectionLabel("Quick actions")
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().height(70.dp)) {
            QuickAction(
                title = "Mark attendance",
                subtitle = "Next: ${notMarked.firstOrNull()?.name ?: "-"}",
                highlighted = true,
                onClick = onMarkAttendance,
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                title = "View report",
                subtitle = "Attendance by class",
                highlighted = false,
                onClick = onViewReport,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider()

        // Not marked yet
        SectionLabel("Not marked yet")
        HorizontalDivider()
        notMarked.forEach { item ->
            ClassRow(item, onClick = { onOpenClass(item) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun HorizontalDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(DividerColor))
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 10.dp)
    )
}

@Composable
private fun QuickAction(
    title: String,
    subtitle: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlighted) Teal else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) Color.White else TextPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            fontSize = 10.sp,
            color = if (highlighted) Color.White else TextSecondary
        )
    }
}

@Composable
private fun ClassRow(item: ClassItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Grade ${item.grade} · ${item.students} students",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Text("Open", fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
fun test() {
    Column(
        modifier = Modifier.fillMaxHeight()
    ) {
    }
}

@Preview(showBackground = true)
@Composable
private fun OverviewScreenPreview() {
    OverviewScreen()
}
