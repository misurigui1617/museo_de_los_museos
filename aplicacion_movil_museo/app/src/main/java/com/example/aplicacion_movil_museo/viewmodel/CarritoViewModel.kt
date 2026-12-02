package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aplicacion_movil_museo.data.models.CartItem
import com.example.aplicacion_movil_museo.data.models.RequestOrder
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow

class CarritoViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val cart: StateFlow<List<CartItem>> = repository.cart
    val orders: StateFlow<List<RequestOrder>> = repository.orders

    fun updateCartQuantity(productId: String, quantity: Int) {
        repository.updateCartQuantity(productId, quantity)
    }

    fun calculateShipping(isInternational: Boolean, itemsCount: Int): Double {
        return repository.calculateShipping(isInternational, itemsCount)
    }

    suspend fun submitOrder(address: String, isInternational: Boolean): RequestOrder? {
        return repository.submitOrderApi(address, isInternational)
    }
}
