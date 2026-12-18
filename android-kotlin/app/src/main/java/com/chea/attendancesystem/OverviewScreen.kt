package com.chea.attendancesystem.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.classes.OverviewClassDto
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val TextPrimary = Color(0xFF202B2D)
private val TextSecondary = Color(0xFF667174)
private val Teal = Color(0xFF126F78)
private val DividerColor = Color(0xFFE6ECEC)

@Composable
fun OverviewScreen(
    onMarkAttendance: (String?) -> Unit = {},
    onViewReport: () -> Unit = {},
    onOpenClass: (String) -> Unit = {},
    vm: OverviewViewModel = koinViewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    val dateLabel = remember(vm.today) {
        runCatching {
            LocalDate.parse(vm.today).format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
        }.getOrDefault(vm.today)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Text(dateLabel, fontSize = 11.sp, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Overview",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider()

        when (val current = state) {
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
                AppButton(text = "Retry", onClick = { vm.refresh() }, filled = false)
            }

            is UiState.Success -> {
                val classes = current.data
                val markedCount = classes.count { it.marked }
                val notMarked = classes.filter { !it.marked }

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

                SectionLabel("Quick actions")
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().height(70.dp)) {
                    QuickAction(
                        title = "Mark attendance",
                        subtitle = "Next: ${notMarked.firstOrNull()?.name ?: "-"}",
                        highlighted = true,
                        onClick = { onMarkAttendance(notMarked.firstOrNull()?.id) },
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

                SectionLabel("Not marked yet")
                HorizontalDivider()
                if (notMarked.isEmpty()) {
                    Text(
                        if (classes.isEmpty()) "No classes yet" else "All classes marked today",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    notMarked.forEach { item ->
                        ClassRow(item, onClick = { onOpenClass(item.id) })
                        HorizontalDivider()
                    }
                }
            }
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
        text,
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
private fun ClassRow(item: OverviewClassDto, onClick: () -> Unit) {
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
                "Grade ${item.grade} · ${item.studentCount} students",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Text("Open", fontSize = 11.sp, color = TextSecondary)
    }
}
