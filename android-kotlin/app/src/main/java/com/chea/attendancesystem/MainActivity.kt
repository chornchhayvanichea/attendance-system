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
import com.chea.attendancesystem.core.ui.theme.AttendancesystemTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AttendancesystemTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android", modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!", modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AttendancesystemTheme {
        Greeting("testtttt cmiit")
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
