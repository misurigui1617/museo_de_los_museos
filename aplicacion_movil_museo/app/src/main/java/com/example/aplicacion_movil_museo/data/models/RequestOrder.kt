package com.example.aplicacion_movil_museo.data.models

enum class RequestStatus(val label: String) {
    PENDING("Pendiente"),
    CONFIRMED("Confirmado"),
    SHIPPED("Enviado"),
    DELIVERED("Entregado")
}

data class RequestOrder(
    val id: String,
    val userId: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val shippingCost: Double,
    val isInternational: Boolean,
    val shippingAddress: String,
    val date: String,
    val status: RequestStatus = RequestStatus.PENDING
)
