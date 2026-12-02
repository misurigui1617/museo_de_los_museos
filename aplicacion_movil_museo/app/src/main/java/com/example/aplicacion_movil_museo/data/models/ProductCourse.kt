package com.example.aplicacion_movil_museo.data.models

import com.google.gson.annotations.SerializedName

enum class ItemType { PRODUCT, COURSE }

data class ProductCourse(
    val id: String,
    @SerializedName(value = "name", alternate = ["title"])
    val title: String,
    val category: String,
    val price: Double,
    val description: String,
    val type: ItemType,
    val isAvailable: Boolean = true,
    val stock: Int = 15,
    val imageUrl: String = "",
    val imageResId: Int = 0
)
