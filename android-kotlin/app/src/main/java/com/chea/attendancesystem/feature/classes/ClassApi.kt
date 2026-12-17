package com.chea.attendancesystem.feature.classes

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ClassApi {
    @GET("classes")
    suspend fun list(): List<ClassDto>

    @POST("classes")
    suspend fun create(
        @Body body: ClassRequest,
    ): ClassDto

    @PUT("classes/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body body: ClassRequest,
    ): ClassDto

    @DELETE("classes/{id}")
    suspend fun delete(
        @Path("id") id: String,
    ): Response<Unit>

    @GET("users")
    suspend fun users(): List<UserDto>

    @POST("students")
    suspend fun createStudent(
        @Body body: StudentRequest,
    ): StudentDto

    @PUT("students/{id}")
    suspend fun updateStudent(
        @Path("id") id: String,
        @Body body: StudentRequest,
    ): StudentDto

    @DELETE("students/{id}")
    suspend fun deleteStudent(
        @Path("id") id: String,
    ): Response<Unit>

    @POST("users")
    suspend fun createUser(
        @Body body: CreateUserRequest,
    ): UserDto

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Body body: UpdateUserRequest,
    ): UserDto

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") id: String,
    ): Response<Unit>

    @GET("classes/{id}/students")
    suspend fun roster(
        @Path("id") classId: String,
        @Query("date") date: String,
    ): List<AttendanceStudentDto>

    @POST("classes/{id}/attendance")
    suspend fun saveAttendance(
        @Path("id") classId: String,
        @Body body: SaveAttendanceRequest,
    ): SaveAttendanceResponse

    @GET("overview")
    suspend fun overview(
        @Query("date") date: String,
    ): List<OverviewClassDto>

    @GET("reports/attendance")
    suspend fun report(
        @Query("class_id") classId: String,
        @Query("from") from: String,
        @Query("to") to: String,
    ): AttendanceReportDto
}
