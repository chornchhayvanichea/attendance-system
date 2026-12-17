package com.chea.attendancesystem.feature.classes

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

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

    @POST("users")
    suspend fun createUser(
        @Body body: CreateUserRequest,
    ): UserDto
}
