package com.example.aplicacion_movil_museo.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 1. Microservicio Museos (Puerto 8080 vía adb reverse tcp:8080 tcp:8080)
    private const val MUSEOS_BASE_URL = "http://127.0.0.1:8080/"

    // 2. Microservicio Catálogo y Órdenes (Puerto 8081 vía adb reverse tcp:8081 tcp:8081)
    private const val CATALOGO_BASE_URL = "http://127.0.0.1:8081/"

    // 3. Microservicio Usuarios (Puerto 8082 vía adb reverse tcp:8082 tcp:8082)
    private const val USUARIOS_BASE_URL = "http://127.0.0.1:8082/"

    // 4. API REST Externa pública (Open-Meteo Clima)
    private const val EXTERNAL_WEATHER_BASE_URL = "https://api.open-meteo.com/v1/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val museoApiService: MuseoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MUSEOS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MuseoApiService::class.java)
    }

    val catalogoApiService: CatalogoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(CATALOGO_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogoApiService::class.java)
    }

    val usuariosApiService: UsuariosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(USUARIOS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuariosApiService::class.java)
    }

    val externalApiService: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(EXTERNAL_WEATHER_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}
