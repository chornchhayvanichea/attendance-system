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
    @SerializedName("full_name") val fullName: String,
    val role: String
)
