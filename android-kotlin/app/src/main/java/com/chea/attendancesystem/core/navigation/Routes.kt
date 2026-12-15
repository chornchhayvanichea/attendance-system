package com.chea.attendancesystem.core.navigation

sealed class Route(val route: String) {
    data object Login : Route("login")
    data object Register : Route("register")
    data object Overview : Route("overview")
    data object Classes : Route("classes")
    data object MarkAttendance : Route("mark_attendance")
    data object Reports : Route("reports")
}
