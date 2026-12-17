package com.chea.attendancesystem.feature.classes

import retrofit2.HttpException

class ClassRepository(
    private val api: ClassApi
) {
    suspend fun list(): List<ClassDto> = api.list()

    suspend fun create(request: ClassRequest): ClassDto = api.create(request)

    suspend fun update(id: String, request: ClassRequest): ClassDto = api.update(id, request)

    suspend fun delete(id: String) {
        val response = api.delete(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun teachers(): List<UserDto> =
        api.users().filter { it.role == "teacher" }

    suspend fun createStudent(request: StudentRequest): StudentDto =
        api.createStudent(request)

    suspend fun updateStudent(id: String, request: StudentRequest): StudentDto =
        api.updateStudent(id, request)

    suspend fun deleteStudent(id: String) {
        val response = api.deleteStudent(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun createUser(request: CreateUserRequest): UserDto =
        api.createUser(request)

    suspend fun updateUser(id: String, request: UpdateUserRequest): UserDto =
        api.updateUser(id, request)

    suspend fun deleteUser(id: String) {
        val response = api.deleteUser(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun roster(classId: String, date: String): List<AttendanceStudentDto> =
        api.roster(classId, date)

    suspend fun saveAttendance(classId: String, request: SaveAttendanceRequest): SaveAttendanceResponse =
        api.saveAttendance(classId, request)

    suspend fun overview(date: String): List<OverviewClassDto> =
        api.overview(date)

    suspend fun report(classId: String, from: String, to: String): AttendanceReportDto =
        api.report(classId, from, to)
}

