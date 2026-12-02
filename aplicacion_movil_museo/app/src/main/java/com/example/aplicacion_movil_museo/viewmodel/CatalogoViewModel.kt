package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.data.models.User
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CatalogoViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val currentUser: StateFlow<User> = repository.currentUser
    val catalog: StateFlow<List<ProductCourse>> = repository.catalog

    fun addToCart(product: ProductCourse, quantity: Int = 1) {
        repository.addToCart(product, quantity)
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            repository.refreshCatalogApi()
        }
    }

    fun toggleProductFavorite(productId: String) {
        repository.toggleProductFavorite(productId)
    }

    fun isProductFavorite(productId: String): Boolean {
        return repository.isProductFavorite(productId)
    }

    fun addProductCourse(item: ProductCourse) {
        viewModelScope.launch {
            repository.createProductApi(item)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProductApi(productId)
        }
    }
}
