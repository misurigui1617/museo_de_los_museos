package com.example.aplicacion_movil_museo.data.remote

import com.google.gson.annotations.SerializedName

data class UserRequestDto(
    @SerializedName(value = "name", alternate = ["nombre", "nombreCompleto"])
    val name: String,

    @SerializedName(value = "email", alternate = ["correo", "emailAddress"])
    val email: String,

    @SerializedName(value = "password", alternate = ["clave", "contrasena"])
    val password: String,

    @SerializedName(value = "role", alternate = ["rol", "userRole"])
    val role: String = "CLIENT",

    @SerializedName(value = "avatarUrl", alternate = ["avatar", "fotoUrl"])
    val avatarUrl: String = ""
)

data class UserResponseDto(
    @SerializedName(value = "id", alternate = ["userId", "id_usuario", "idUsuario"])
    val id: String? = null,

    @SerializedName(value = "name", alternate = ["nombre", "nombreCompleto"])
    val name: String? = null,

    @SerializedName(value = "email", alternate = ["correo"])
    val email: String? = null,

    @SerializedName(value = "role", alternate = ["rol"])
    val role: String? = null,

    @SerializedName(value = "avatarUrl", alternate = ["avatar"])
    val avatarUrl: String? = null
)
