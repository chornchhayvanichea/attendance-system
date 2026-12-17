package com.chea.attendancesystem.core.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chea.attendancesystem.feature.auth.AuthRepository
import com.chea.attendancesystem.feature.auth.LoginScreen
import com.chea.attendancesystem.feature.classes.ClassesScreen
import com.chea.attendancesystem.feature.classes.MarkAttendanceScreen
import com.chea.attendancesystem.feature.manage.ManageScreen
import com.chea.attendancesystem.feature.overview.OverviewScreen
import com.chea.attendancesystem.feature.reports.ReportsScreen
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import org.koin.compose.koinInject

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authRepository: AuthRepository = koinInject()

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var isAdmin by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute) {
        isAdmin = authRepository.currentRole() == "admin"
    }
    val tabs = BottomTab.entries.filter { !it.adminOnly || isAdmin }
    // Mark attendance lives under the Classes tab
    val tabRoute = if (currentRoute == Route.MarkAttendance.route) Route.Classes.route else currentRoute
    val showBottomBar = tabs.any { it.route.route == tabRoute }

    fun goToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Route.Overview.route)
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(tabRoute, tabs) { tab -> goToTab(tab.route.route) }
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
                    }
                )
            }

            composable(Route.Overview.route) {
                OverviewScreen(
                    onMarkAttendance = { classId -> navController.navigate(Route.MarkAttendance.create(classId)) },
                    onViewReport = { goToTab(Route.Reports.route) },
                    onOpenClass = { classId -> navController.navigate(Route.MarkAttendance.create(classId)) }
                )
            }

            composable(Route.Classes.route) {
                ClassesScreen(
                    onSignOut = {
                        navController.navigate(Route.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onOpenClass = { classId -> navController.navigate(Route.MarkAttendance.create(classId)) }
                )
            }

            composable(Route.Reports.route) {
                ReportsScreen(
                    onExportCsv = {
                        Toast.makeText(context, "CSV exported (demo)", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            composable(Route.Manage.route) {
                ManageScreen()
            }

            composable(
                Route.MarkAttendance.route,
                arguments = listOf(navArgument("classId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                MarkAttendanceScreen(
                    classId = entry.arguments?.getString("classId"),
                    onBack = { navController.popBackStack() },
                    onSave = { navController.popBackStack() }
                )
            }
        }
    }
}
