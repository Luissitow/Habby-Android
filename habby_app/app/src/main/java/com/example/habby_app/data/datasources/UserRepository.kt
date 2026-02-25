package com.example.habby_app.Domain.repository

import com.example.habby_app.Domain.UserDomain

interface UserRepository {
    suspend fun getCurrentUser(): UserDomain?
    suspend fun updateUserCoins(newBalance: Int): Boolean
    suspend fun updateUser(user: UserDomain): Boolean
}