package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aplicacion_movil_museo.data.models.User
import com.example.aplicacion_movil_museo.data.models.UserRole
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val currentUser: StateFlow<User> = repository.currentUser

    fun login(email: String, password: String): Boolean {
        return repository.login(email, password)
    }

    suspend fun registerUser(name: String, email: String, password: String, avatarUrl: String): Boolean {
        return repository.registerUserApi(name, email, password, avatarUrl)
    }

    fun selectUserRole(role: UserRole) {
        repository.selectUserRole(role)
    }

    fun logout() {
        repository.logout()
    }
}
