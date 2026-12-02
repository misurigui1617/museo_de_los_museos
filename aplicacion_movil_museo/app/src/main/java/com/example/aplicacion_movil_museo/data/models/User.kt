package com.example.aplicacion_movil_museo.data.models

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String = "demo",
    val role: UserRole,
    val avatarUrl: String = "",
    val preferences: Map<String, String> = emptyMap()
)
