package com.example.aplicacion_movil_museo.data.models

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val targetScreenRoute: String? = null,
    val isRead: Boolean = false
)

data class QrRecord(
    val id: String,
    val code: String,
    val title: String,
    val type: String,
    val targetId: String,
    val timestamp: String
)
