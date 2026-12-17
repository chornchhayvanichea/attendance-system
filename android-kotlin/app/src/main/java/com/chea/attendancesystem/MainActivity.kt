package com.chea.attendancesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chea.attendancesystem.core.navigation.AppNavigation
import com.chea.attendancesystem.core.ui.theme.AttendancesystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendancesystemTheme {
                AppNavigation()
            }
        }
    }
}

// TODO: create architecture structure later
// feature/
// ├── auth/
// │   ├── LoginScreen.kt
// │   ├── RegisterScreen.kt
// │   ├── AuthViewModel.kt
// │   ├── AuthRepository.kt
// │   └── AuthDto.kt
// │
// ├── attendance/
// │   ├── AttendanceScreen.kt
// │   ├── AttendanceViewModel.kt
// │   ├── AttendanceRepository.kt
// │   └── AttendanceDto.kt
// │
// └── dashboard/
//    ├── DashboardScreen.kt
//    └── DashboardViewModel.kt
