package com.chea.attendancesystem.feature.manage

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import com.chea.attendancesystem.feature.classes.ClassDto
import org.koin.compose.viewmodel.koinViewModel

private enum class ManageTab(val label: String) {
    Class("Class"),
    Student("Student"),
    User("User"),
}

@Composable
fun ManageScreen(vm: ManageViewModel = koinViewModel()) {
    val context = LocalContext.current
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val classesState by vm.classes.collectAsStateWithLifecycle()
    val classAction by vm.classAction.collectAsStateWithLifecycle()
    val studentAction by vm.studentAction.collectAsStateWithLifecycle()
    val userAction by vm.userAction.collectAsStateWithLifecycle()

    if (isAdmin != true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            if (isAdmin == false) {
                Text(
                    "Only admins can manage classes, students, and users.",
                    fontSize = 12.sp,
                    color = AppTextSecondary
                )
            } else {
                CircularProgressIndicator(color = AppTeal)
            }
        }
        return
    }

    val classList = when (val current = classesState) {
        is UiState.Success -> current.data
        else -> emptyList()
    }

    var tab by remember { mutableStateOf(ManageTab.Class) }
    var className by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var studentName by remember { mutableStateOf("") }
    var selectedClassId by remember { mutableStateOf<String?>(null) }
    var userName by remember { mutableStateOf("") }
    var userUsername by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var userPassword by remember { mutableStateOf("") }

    LaunchedEffect(classesState) {
        val list = when (val current = classesState) {
            is UiState.Success -> current.data
            else -> return@LaunchedEffect
        }
        if (list.none { it.id == selectedClassId }) {
            selectedClassId = list.firstOrNull()?.id
        }
    }
    LaunchedEffect(classAction) {
        if (classAction is UiState.Success) {
            className = ""
            grade = ""
            Toast.makeText(context, "Class saved", Toast.LENGTH_SHORT).show()
            vm.clearClassAction()
        }
    }
    LaunchedEffect(studentAction) {
        if (studentAction is UiState.Success) {
            studentName = ""
            Toast.makeText(context, "Student added", Toast.LENGTH_SHORT).show()
            vm.clearStudentAction()
        }
    }
    LaunchedEffect(userAction) {
        if (userAction is UiState.Success) {
            userName = ""
            userUsername = ""
            userEmail = ""
            userPassword = ""
            Toast.makeText(context, "User created", Toast.LENGTH_SHORT).show()
            vm.clearUserAction()
        }
    }

    val classLoading = classAction is UiState.Loading
    val classError = (classAction as? UiState.Error)?.message
    val studentLoading = studentAction is UiState.Loading
    val studentError = (studentAction as? UiState.Error)?.message
    val userLoading = userAction is UiState.Loading
    val userError = (userAction as? UiState.Error)?.message

    val selectedIndex = classList.indexOfFirst { it.id == selectedClassId }.coerceAtLeast(0)
    val classLabels = classList.map { "${it.name} · Grade ${it.grade}" }
    val selectedLabel = classLabels.getOrNull(selectedIndex) ?: "Select class"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
            Text(
                "Manage",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppTextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Create classes and keep rosters up to date.",
                fontSize = 11.sp,
                color = AppTextSecondary
            )
        }
        AppDivider()
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ManageTab.entries.forEach { item ->
                val selected = tab == item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { tab = item },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        item.label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) AppTextPrimary else AppTextSecondary,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (selected) AppTeal else Color.Transparent)
                    )
                }
            }
        }
        AppDivider()

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            when (tab) {
                ManageTab.Class -> {
                    Text(
                        "New class",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    FormLabel("Class name")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        placeholder = { Text("Birch", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Grade")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = grade,
                        onValueChange = { grade = it },
                        placeholder = { Text("5", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    AppButton(
                        text = if (classLoading) "Saving..." else "Save class",
                        enabled = !classLoading,
                        onClick = { vm.saveClass(className, grade) }
                    )
                    if (classError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(classError, fontSize = 12.sp, color = Color(0xFFB3261E))
                    }
                }

                ManageTab.Student -> {
                    Text(
                        "New student",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    FormLabel("Full name")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        placeholder = { Text("Olivia Parker", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Class")
                    Spacer(Modifier.height(6.dp))
                    AppDropdown(
                        selected = selectedLabel,
                        options = classLabels,
                        onSelect = { selectedClassId = classList.getOrNull(it)?.id }
                    )
                    when (val current = classesState) {
                        is UiState.Loading -> {
                            Spacer(Modifier.height(8.dp))
                            Text("Loading classes...", fontSize = 11.sp, color = AppTextSecondary)
                        }

                        is UiState.Error -> {
                            Spacer(Modifier.height(8.dp))
                            Text(current.message, fontSize = 12.sp, color = Color(0xFFB3261E))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Retry",
                                fontSize = 12.sp,
                                color = AppTeal,
                                modifier = Modifier.clickable { vm.refresh() }
                            )
                        }

                        is UiState.Success -> if (current.data.isEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Create a class first, then add students to it.",
                                fontSize = 11.sp,
                                color = AppTextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    AppButton(
                        text = if (studentLoading) "Adding..." else "Add student",
                        enabled = !studentLoading && classList.isNotEmpty(),
                        onClick = { vm.addStudent(studentName, selectedClassId) }
                    )
                    if (studentError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(studentError, fontSize = 12.sp, color = Color(0xFFB3261E))
                    }
                }

                ManageTab.User -> {
                    Text(
                        "New user",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Creates a teacher account.",
                        fontSize = 11.sp,
                        color = AppTextSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    FormLabel("Full name")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        placeholder = { Text("Ms. Dara", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Username")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userUsername,
                        onValueChange = { userUsername = it },
                        placeholder = { Text("dara", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Email")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userEmail,
                        onValueChange = { userEmail = it },
                        placeholder = { Text("dara@school.edu", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Password")
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userPassword,
                        onValueChange = { userPassword = it },
                        placeholder = { Text("At least 8 characters", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    AppButton(
                        text = if (userLoading) "Creating..." else "Create user",
                        enabled = !userLoading,
                        onClick = { vm.createUser(userName, userUsername, userEmail, userPassword) }
                    )
                    if (userError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(userError, fontSize = 12.sp, color = Color(0xFFB3261E))
                    }
                }
            }
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = AppTextPrimary
    )
}
