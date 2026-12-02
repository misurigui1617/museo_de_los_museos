package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aplicacion_movil_museo.data.models.Museum
import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.data.models.User
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow

class FavoritosViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val currentUser: StateFlow<User> = repository.currentUser

    fun getFavoriteMuseums(): List<Museum> {
        return repository.getFavoriteMuseums()
    }

    fun getFavoriteProducts(): List<ProductCourse> {
        return repository.getFavoriteProducts()
    }

    fun toggleFavorite(museumId: String) {
        repository.toggleFavorite(museumId)
    }

    fun toggleProductFavorite(productId: String) {
        repository.toggleProductFavorite(productId)
    }
}
