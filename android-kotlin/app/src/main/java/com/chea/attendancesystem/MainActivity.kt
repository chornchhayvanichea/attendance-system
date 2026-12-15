package com.chea.attendancesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.chea.attendancesystem.core.navigation.AppNavigation
import com.chea.attendancesystem.core.ui.theme.AttendancesystemTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
               // your theme name from Theme.kt
                AppNavigation()
        }
    }
}



// TODO: create architecture structure later
// feature/
//├── auth/
//│   ├── LoginScreen.kt
//│   ├── RegisterScreen.kt
//│   ├── AuthViewModel.kt
//│   ├── AuthRepository.kt
//│   └── AuthDto.kt
//│
//├── attendance/
//│   ├── AttendanceScreen.kt
//│   ├── AttendanceViewModel.kt
//│   ├── AttendanceRepository.kt
//│   └── AttendanceDto.kt
//│
//└── dashboard/
//    ├── DashboardScreen.kt
//    └── DashboardViewModel.kt
