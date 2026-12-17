package com.chea.attendancesystem.core.navigation

sealed class Route(
    val route: String,
) {
    data object Login : Route("login")

    data object Register : Route("register")

    data object Overview : Route("overview")

    data object Classes : Route("classes")

    data object Reports : Route("reports")

    data object Manage : Route("manage")

    data object MarkAttendance : Route("mark_attendance?classId={classId}") {
        fun create(classId: String? = null): String =
            if (classId == null) "mark_attendance" else "mark_attendance?classId=$classId"
    }
}

enum class BottomTab(
    val route: Route,
    val label: String,
    val adminOnly: Boolean = false,
) {
    Overview(Route.Overview, "Overview"),
    Classes(Route.Classes, "Classes"),
    Reports(Route.Reports, "Reports"),
    Manage(Route.Manage, "Manage", adminOnly = true),
}

