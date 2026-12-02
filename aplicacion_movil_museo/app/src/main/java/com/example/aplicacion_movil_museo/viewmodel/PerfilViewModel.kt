package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aplicacion_movil_museo.data.models.User
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow

class PerfilViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val currentUser: StateFlow<User> = repository.currentUser

    fun updateUserProfile(name: String, email: String, password: String = "", avatarUrl: String = "") {
        repository.updateUserProfile(name, email, password, avatarUrl)
    }

    fun logout() {
        repository.logout()
    }
}
