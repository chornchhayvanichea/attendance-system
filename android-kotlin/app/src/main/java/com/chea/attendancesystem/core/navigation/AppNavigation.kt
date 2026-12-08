package com.chea.attendancesystem.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chea.attendancesystem.feature.auth.LoginScreen
import com.chea.attendancesystem.feature.auth.RegisterScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Route.Login.route) {
        composable(Route.Login.route) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Route.Overview.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                    }
                },
            )
            RegisterScreen(
                onRegister = {
                    navController.navigate(Route.Overview.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Route.Overview.route) { Text("Overview") }
    }
}
