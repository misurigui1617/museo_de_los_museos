package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacion_movil_museo.data.models.*
import com.example.aplicacion_movil_museo.data.remote.WeatherResponse
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PrincipalViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val currentUser: StateFlow<User> = repository.currentUser
    val museums: StateFlow<List<Museum>> = repository.museums
    val catalog: StateFlow<List<ProductCourse>> = repository.catalog
    val orders: StateFlow<List<RequestOrder>> = repository.orders
    val qrRecords: StateFlow<List<QrRecord>> = repository.qrRecords

    private val _weatherState = MutableStateFlow<WeatherResponse?>(null)
    val weatherState: StateFlow<WeatherResponse?> = _weatherState.asStateFlow()

    private val _weatherError = MutableStateFlow(false)
    val weatherError: StateFlow<Boolean> = _weatherError.asStateFlow()

    fun loadWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            _weatherError.value = false
            val result = repository.getWeatherForLocation(lat, lon)
            if (result != null) {
                _weatherState.value = result
                _weatherError.value = false
            } else {
                _weatherError.value = true
            }
        }
    }

    fun createMuseum(museum: Museum) {
        viewModelScope.launch {
            repository.createMuseumApi(museum)
        }
    }

    fun deleteMuseum(museumId: String) {
        viewModelScope.launch {
            repository.deleteMuseumApi(museumId)
        }
    }

    fun updateMuseumDescription(museumId: String, newDescription: String) {
        viewModelScope.launch {
            val museum = museums.value.find { it.id == museumId }
            if (museum != null) {
                repository.updateMuseumApi(museum.copy(description = newDescription))
            } else {
                repository.updateMuseumDescription(museumId, newDescription)
            }
        }
    }
}
