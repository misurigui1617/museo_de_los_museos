package com.example.aplicacion_movil_museo.data.models

data class Museum(
    val id: String,
    val name: String,
    val country: String,
    val city: String,
    val description: String,
    val classification: String,
    val virtualTourUrl: String,
    val imageUrl: String = "",
    val imageResId: Int = 0,
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = false
)
