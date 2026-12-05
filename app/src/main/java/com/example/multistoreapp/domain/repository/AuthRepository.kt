package com.example.multistoreapp.domain.repository

import com.example.multistoreapp.core.model.AppUser
import com.example.multistoreapp.core.model.UserRole

interface AuthRepository {
    suspend fun registerUser(
        firstName : String,
        lastName : String,
        email : String,
        password : String,
        phone : String,
        role : UserRole
    ) : Result<AppUser>

    suspend fun login(
        email : String,
        password : String
    ) : Result<AppUser>

    suspend fun getCurrentUser() : AppUser?

    fun logout()
}