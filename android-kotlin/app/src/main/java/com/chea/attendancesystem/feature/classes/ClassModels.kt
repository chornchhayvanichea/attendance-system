package com.chea.attendancesystem.feature.classes

import com.google.gson.annotations.SerializedName

data class ClassDto(
    val id: String,
    val name: String,
    val grade: String,
    @SerializedName("teacher_id") val teacherId: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
)

data class ClassRequest(
    val name: String,
    val grade: String,
    @SerializedName("teacher_id") val teacherId: String?
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String = "",
    @SerializedName("full_name") val fullName: String,
    val role: String
)

data class UpdateUserRequest(
    val username: String,
    val email: String,
    @SerializedName("full_name") val fullName: String
)

data class StudentRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("class_id") val classId: String
)

data class StudentDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("class_id") val classId: String
)

data class CreateUserRequest(
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String
)

data class AttendanceStudentDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("class_id") val classId: String,
    val status: String?
)

data class AttendanceRecordRequest(
    @SerializedName("student_id") val studentId: String,
    val status: String
)

data class SaveAttendanceRequest(
    val date: String,
    val records: List<AttendanceRecordRequest>
)

data class SaveAttendanceResponse(
    val saved: Int
)

data class OverviewClassDto(
    val id: String,
    val name: String,
    val grade: String,
    @SerializedName("student_count") val studentCount: Int,
    val marked: Boolean
)

data class ReportStudentDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    val present: Int,
    val absent: Int,
    val late: Int,
    val percent: Int
)

data class AttendanceReportDto(
    @SerializedName("class_id") val classId: String,
    @SerializedName("class_name") val className: String,
    val from: String,
    val to: String,
    val students: List<ReportStudentDto>
)


