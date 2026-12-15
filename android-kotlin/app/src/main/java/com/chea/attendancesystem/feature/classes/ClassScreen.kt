package com.chea.attendancesystem.feature.classes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chea.attendancesystem.core.ui.components.AppButton
import com.chea.attendancesystem.core.ui.components.AppDivider
import com.chea.attendancesystem.core.ui.components.AppDropdown
import com.chea.attendancesystem.core.ui.components.AppTeal
import com.chea.attendancesystem.core.ui.components.AppTextPrimary
import com.chea.attendancesystem.core.ui.components.AppTextSecondary
import com.chea.attendancesystem.core.util.UiState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassesScreen(
    onSignOut: () -> Unit = {},
    onOpenClass: (String) -> Unit = {},
    vm: ClassesViewModel = koinViewModel()
) {
    val state by vm.classes.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val teachers by vm.teachers.collectAsStateWithLifecycle()
    val action by vm.action.collectAsStateWithLifecycle()
    val signedOut by vm.signedOut.collectAsStateWithLifecycle()

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ClassDto?>(null) }
    var deleting by remember { mutableStateOf<ClassDto?>(null) }

    LaunchedEffect(signedOut) {
        if (signedOut) onSignOut()
    }
    LaunchedEffect(action) {
        if (action is UiState.Success) {
            showForm = false
            editing = null
            deleting = null
            vm.clearAction()
        }
    }

    if (showForm) {
        ClassFormDialog(
            initial = editing,
            teachers = teachers,
            loading = action is UiState.Loading,
            error = (action as? UiState.Error)?.message,
            onDismiss = {
                if (action !is UiState.Loading) {
                    showForm = false
                    editing = null
                    vm.clearAction()
                }
            },
            onSave = { name, grade, teacherId ->
                vm.save(editing?.id, name, grade, teacherId)
            }
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = {
                if (action !is UiState.Loading) {
                    deleting = null
                    vm.clearAction()
                }
            },
            title = { Text("Delete class") },
            text = {
                Column {
                    Text("Delete ${item.name}?")
                    val error = (action as? UiState.Error)?.message
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, fontSize = 12.sp, color = Color(0xFFB3261E))
                    }
                }
            },
            confirmButton = {
                Text(
                    if (action is UiState.Loading) "Deleting..." else "Delete",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (action is UiState.Loading) AppTextSecondary else Color(0xFFB3261E),
                    modifier = Modifier
                        .clickable(enabled = action !is UiState.Loading) { vm.delete(item.id) }
                        .padding(8.dp)
                )
            },
            dismissButton = {
                Text(
                    "Cancel",
                    fontSize = 13.sp,
                    color = AppTextSecondary,
                    modifier = Modifier
                        .clickable(enabled = action !is UiState.Loading) {
                            deleting = null
                            vm.clearAction()
                        }
                        .padding(8.dp)
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isAdmin) "Classes" else "Your classes",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Sign out",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTeal,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { vm.signOut() }
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Friday, 27 November 2026", fontSize = 11.sp, color = AppTextSecondary)
            if (isAdmin) {
                Spacer(Modifier.height(16.dp))
                AppButton(
                    text = "Add class",
                    onClick = {
                        vm.clearAction()
                        editing = null
                        showForm = true
                    }
                )
            }
        }
        AppDivider()

        when (val current = state) {
            UiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppTeal)
            }

            is UiState.Error -> Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(current.message, fontSize = 12.sp, color = Color(0xFFB3261E))
                Spacer(Modifier.height(12.dp))
                AppButton(text = "Retry", onClick = { vm.refresh() }, filled = false)
            }

            is UiState.Success -> {
                val teacherNames = teachers.associate {
                    it.id to it.fullName.ifBlank { it.username }
                }
                if (current.data.isEmpty()) {
                    Text(
                        "No classes yet",
                        fontSize = 12.sp,
                        color = AppTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    current.data.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isAdmin) {
                                        vm.clearAction()
                                        editing = item
                                        showForm = true
                                    } else {
                                        onOpenClass(item.name)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                val teacherLabel = item.teacherId?.let { teacherNames[it] }
                                Text(
                                    if (teacherLabel != null) {
                                        "Grade ${item.grade} · $teacherLabel"
                                    } else {
                                        "Grade ${item.grade}"
                                    },
                                    fontSize = 11.sp,
                                    color = AppTextSecondary
                                )
                            }
                            if (isAdmin) {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text(
                                        "Edit",
                                        fontSize = 11.sp,
                                        color = AppTeal,
                                        modifier = Modifier.clickable {
                                            vm.clearAction()
                                            editing = item
                                            showForm = true
                                        }
                                    )
                                    Text(
                                        "Delete",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB3261E),
                                        modifier = Modifier.clickable {
                                            vm.clearAction()
                                            deleting = item
                                        }
                                    )
                                }
                            } else {
                                Text(
                                    "Open",
                                    fontSize = 11.sp,
                                    color = AppTextSecondary
                                )
                            }
                        }
                        AppDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassFormDialog(
    initial: ClassDto?,
    teachers: List<UserDto>,
    loading: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var grade by remember(initial) { mutableStateOf(initial?.grade ?: "") }
    var teacherId by remember(initial) { mutableStateOf(initial?.teacherId) }

    val teacherChoices = listOf<UserDto?>(null) + teachers
    val labels = listOf("Unassigned") + teachers.map { it.fullName.ifBlank { it.username } }
    val selectedIndex = teacherChoices
        .indexOfFirst { it?.id == teacherId }
        .coerceAtLeast(0)

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        title = { Text(if (initial == null) "Add class" else "Edit class") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Grade") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text(
                        "Teacher",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    AppDropdown(
                        selected = labels.getOrElse(selectedIndex) { labels.first() },
                        options = labels,
                        onSelect = { teacherId = teacherChoices.getOrNull(it)?.id }
                    )
                }
                if (error != null) {
                    Text(error, fontSize = 12.sp, color = Color(0xFFB3261E))
                }
            }
        },
        confirmButton = {
            Text(
                if (loading) "Saving..." else "Save",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (loading) AppTextSecondary else AppTeal,
                modifier = Modifier
                    .clickable(enabled = !loading) { onSave(name, grade, teacherId) }
                    .padding(8.dp)
            )
        },
        dismissButton = {
            Text(
                "Cancel",
                fontSize = 13.sp,
                color = AppTextSecondary,
                modifier = Modifier
                    .clickable(enabled = !loading, onClick = onDismiss)
                    .padding(8.dp)
            )
        }
    )
}
