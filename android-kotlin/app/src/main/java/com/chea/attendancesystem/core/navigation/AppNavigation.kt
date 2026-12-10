package com.chea.attendancesystem.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chea.attendancesystem.feature.auth.LoginScreen
import com.chea.attendancesystem.feature.auth.RegisterScreen
import com.chea.attendancesystem.feature.overview.OverviewScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Login.route
    ) {

        // 1. Login screen
        composable(Route.Login.route) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Route.Overview.route) {
                        popUpTo(Route.Login.route) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Route.Register.route)
                }
            )
        }

        // 2. Register screen
        composable(Route.Register.route) {
            RegisterScreen(
                onRegister = {
                    navController.navigate(Route.Overview.route) {
                        popUpTo(Route.Register.route) {
                            inclusive = true
                        }
                    }
                },
                onSignInClick = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Overview screen
        composable(Route.Overview.route) {
            OverviewScreen()
        }
    }
}
