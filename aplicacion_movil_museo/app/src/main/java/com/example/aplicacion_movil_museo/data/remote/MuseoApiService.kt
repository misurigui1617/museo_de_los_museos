package com.example.aplicacion_movil_museo.data.remote

import com.example.aplicacion_movil_museo.data.models.Museum
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface MuseoApiService {

    @GET("api/museos")
    suspend fun getMuseums(): Response<List<Museum>>

    @POST("api/museos")
    suspend fun createMuseum(@Body museum: Museum): Response<Museum>

    @PUT("api/museos/{id}")
    suspend fun updateMuseum(@Path("id") id: String, @Body museum: Museum): Response<Museum>

    @DELETE("api/museos/{id}")
    suspend fun deleteMuseum(@Path("id") id: String): Response<Void>

    @GET("api/museos/{id}/imagen")
    suspend fun getMuseumImage(@Path("id") id: String): Response<ResponseBody>
}
