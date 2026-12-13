package com.chea.attendancesystem.core.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chea.attendancesystem.feature.auth.LoginScreen
import com.chea.attendancesystem.feature.auth.RegisterScreen
import com.chea.attendancesystem.feature.classes.ClassesScreen
import com.chea.attendancesystem.feature.classes.MarkAttendanceScreen
import com.chea.attendancesystem.feature.overview.OverviewScreen
import com.chea.attendancesystem.feature.reports.ReportsScreen
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    // Mark attendance lives under the Classes tab
    val tabRoute = if (currentRoute == Route.MarkAttendance.route) Route.Classes.route else currentRoute
    val showBottomBar = BottomTab.entries.any { it.route.route == tabRoute }

    fun goToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Route.Overview.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(tabRoute) { tab -> goToTab(tab.route.route) }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Login.route,
            modifier = Modifier.padding(padding),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            composable(Route.Login.route) {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate(Route.Overview.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onRegisterClick = { navController.navigate(Route.Register.route) }
                )
            }

            composable(Route.Register.route) {
                RegisterScreen(
                    onRegister = {
                        navController.navigate(Route.Overview.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onSignInClick = { navController.popBackStack() }
                )
            }

            composable(Route.Overview.route) {
                OverviewScreen(
                    onMarkAttendance = { navController.navigate(Route.MarkAttendance.route) },
                    onViewReport = { goToTab(Route.Reports.route) }
                )
            }

            composable(Route.Classes.route) {
                ClassesScreen(
                    onSignOut = {
                        navController.navigate(Route.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onOpenClass = { navController.navigate(Route.MarkAttendance.route) }
                )
            }

            composable(Route.Reports.route) {
                ReportsScreen(
                    onExportCsv = {
                        Toast.makeText(context, "CSV exported (demo)", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            composable(Route.MarkAttendance.route) {
                MarkAttendanceScreen(
                    onBack = { navController.popBackStack() },
                    onSave = {
                        Toast.makeText(context, "Attendance saved (demo)", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}