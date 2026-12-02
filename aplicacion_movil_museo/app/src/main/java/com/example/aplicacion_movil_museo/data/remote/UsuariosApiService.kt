package com.example.aplicacion_movil_museo.data.remote

import retrofit2.Response
import retrofit2.http.*

interface UsuariosApiService {

    @GET("api/usuarios")
    suspend fun getUsers(): Response<List<UserResponseDto>>

    @POST("api/usuarios")
    suspend fun registerUser(@Body user: UserRequestDto): Response<UserResponseDto>

    @PUT("api/usuarios/{id}")
    suspend fun updateUserProfile(
        @Path("id") id: String,
        @Body user: UserRequestDto
    ): Response<UserResponseDto>
}
