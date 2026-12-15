package com.chea.attendancesystem.feature.auth


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.util.UiState
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun LoginScreen(onLoggedIn: () -> Unit, onRegisterClick: () ->Unit) {
    val vm: AuthViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val error = (state as? UiState.Error)?.message
    val loading = state is UiState.Loading

    LaunchedEffect(state) {
        if (state is UiState.Success) onLoggedIn()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
    ) {

        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "SIMS",
            fontSize = 12.sp,
            color = Color(0xFF126F78)
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Take attendance in under a minute.",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202B2D),
            lineHeight = 27.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Sign in to mark your classes and see attendance reports.",
            fontSize = 12.sp,
            color = Color(0xFF667174)
        )
        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "School email",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        var email by remember { mutableStateOf("") }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = {
                Text(
                    text = "name@school.edu",
                    fontSize = 12.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(0.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Password",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        var password by remember { mutableStateOf("") }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = {
                Text("Your password", fontSize = 12.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(0.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                vm.login(LoginRequest(login = email.trim(), password = password))
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(0.dp)
        ) {
            Text(
                text = if (loading) "Signing in..." else "Sign in as teacher",
                fontSize = 13.sp
            )
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                fontSize = 12.sp,
                color = Color(0xFFB3261E)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                onRegisterClick()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(0.dp)
        ) {
            Text(
                text = "Register",
                fontSize = 13.sp,
                color = Color(0xFF126F78)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Don't have an account? ",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
                text = "Register",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF126F78),
                modifier = Modifier.clickable {
                    onRegisterClick()
                }
            )
        }


    }
}