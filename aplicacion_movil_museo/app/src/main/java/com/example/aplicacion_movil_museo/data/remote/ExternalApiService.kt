package com.example.aplicacion_movil_museo.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

data class CurrentWeather(
    val temperature: Double = 0.0,
    val windspeed: Double = 0.0,
    val weathercode: Int = 0
)

data class WeatherResponse(
    val current_weather: CurrentWeather = CurrentWeather()
)

interface ExternalApiService {
    @GET("forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): Response<WeatherResponse>
}
