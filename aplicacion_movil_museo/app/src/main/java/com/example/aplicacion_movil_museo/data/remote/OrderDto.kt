package com.example.aplicacion_movil_museo.data.remote

import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.data.models.ItemType
import com.google.gson.annotations.SerializedName

data class ProductCreateRequestDto(
    val name: String,
    val category: String,
    val type: ItemType,
    val description: String,
    val price: Double,
    val isAvailable: Boolean,
    val stock: Int,
    val imageUrl: String
)

data class OrderItemRequestDto(
    val productId: Long,
    val quantity: Int
)

data class OrderRequestDto(
    @SerializedName(value = "userId", alternate = ["usuarioId", "user_id"])
    val userId: Long,

    val items: List<OrderItemRequestDto>,
    val shippingAddress: String,
    val isInternational: Boolean
)

data class OrderItemResponseDto(
    val productCourse: ProductCourse? = null,
    val quantity: Int? = null
)

data class OrderResponseDto(
    @SerializedName(value = "id", alternate = ["orderId", "id_orden", "idOrden"])
    val id: Long? = null,

    @SerializedName(value = "productId", alternate = ["productoId", "product_id"])
    val productId: Long? = null,

    @SerializedName(value = "userId", alternate = ["usuarioId", "user_id"])
    val userId: Long? = null,

    @SerializedName(value = "quantity", alternate = ["cantidad"])
    val quantity: Int? = null,

    @SerializedName(value = "total", alternate = ["montoTotal", "totalAmount"])
    val total: Double? = null,

    @SerializedName(value = "status", alternate = ["estado"])
    val status: String? = null,

    val items: List<OrderItemResponseDto>? = null,
    val subtotal: Double? = null,
    val shippingCost: Double? = null,
    val isInternational: Boolean? = null,
    val shippingAddress: String? = null,
    val date: String? = null
)
