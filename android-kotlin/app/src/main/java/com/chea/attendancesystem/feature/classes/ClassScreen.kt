package com.chea.attendancesystem.feature.classes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary

private data class ClassRowItem(
    val name: String,
    val grade: String,
    val students: Int,
    val marked: Boolean = false
)

private val sampleClasses = listOf(
    ClassRowItem("Maple", "5", 6),
    ClassRowItem("Cedar", "6", 6),
    ClassRowItem("Willow", "7", 6)
)

@Composable
fun ClassesScreen(
    onSignOut: () -> Unit = {},
    onOpenClass: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Your classes",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Sign out",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTeal,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(onClick = onSignOut)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Friday, 27 November 2026", fontSize = 11.sp, color = AppTextSecondary)
        }
        AppDivider()

        // Class rows
        sampleClasses.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenClass(item.name) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Grade ${item.grade} · ${item.students} students",
                        fontSize = 11.sp,
                        color = AppTextSecondary
                    )
                }
                Text(
                    if (item.marked) "Marked" else "Not marked",
                    fontSize = 11.sp,
                    color = AppTextSecondary
                )
            }
            AppDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassesScreenPreview() {
    ClassesScreen()
}