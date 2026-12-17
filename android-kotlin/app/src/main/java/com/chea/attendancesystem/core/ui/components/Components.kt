package com.chea.attendancesystem.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val AppTextPrimary = Color(0xFF202B2D)
val AppTextSecondary = Color(0xFF667174)
val AppTeal = Color(0xFF126F78)
val AppDividerColor = Color(0xFFE6ECEC)

@Composable
fun AppDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(AppDividerColor))
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = AppTextSecondary,
        modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 10.dp)
    )
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
        Text(subtitle, fontSize = 11.sp, color = AppTextSecondary)
        Spacer(Modifier.height(6.dp))
        Text(
            title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AppTextPrimary
        )
    }
}
