package com.chea.attendancesystem.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.util.UiState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterScreen(onRegister: () -> Unit, onSignInClick: () -> Unit) {
    val vm: AuthViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val loading = state is UiState.Loading
    var localError by remember { mutableStateOf<String?>(null) }
    val error = localError ?: (state as? UiState.Error)?.message

    LaunchedEffect(state) {
        if (state is UiState.Success) onRegister()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "SIMS",
            fontSize = 12.sp,
            color = Color(0xFF126F78)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Create your account.",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202B2D)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Get started managing your classes and attendance.",
            fontSize = 12.sp,
            color = Color(0xFF667174)
        )
        Spacer(modifier = Modifier.height(28.dp))

// Full name
        Text(
            text = "Full name",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        var fullName by remember { mutableStateOf("") }

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = {
                Text("Enter your full name", fontSize = 12.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(0.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

// School email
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
                Text("name@school.edu", fontSize = 12.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(0.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

// Password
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
                Text("Create a password", fontSize = 12.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(0.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

// Confirm password
        Text(
            text = "Confirm password",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        var confirmPassword by remember { mutableStateOf("") }

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = {
                Text("Enter your password again", fontSize = 12.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(0.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                localError = when {
                    fullName.isBlank() || email.isBlank() || password.isBlank() ->
                        "Please fill in all fields"
                    password != confirmPassword -> "Passwords do not match"
                    else -> null
                }
                if (localError == null) {
                    val trimmedEmail = email.trim()
                    vm.register(
                        RegisterRequest(
                            username = trimmedEmail.substringBefore("@"),
                            email = trimmedEmail,
                            password = password,
                            fullName = fullName.trim()
                        )
                    )
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(0.dp)
        ) {
            Text(
                text = if (loading) "Creating account..." else "Create account",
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

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account? ",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
                text = "Sign in",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF126F78),
                modifier = Modifier.clickable {
                    onSignInClick()
                }
            )
        }
    }
}