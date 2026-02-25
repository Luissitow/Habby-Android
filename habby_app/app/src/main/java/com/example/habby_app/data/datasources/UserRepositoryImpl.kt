package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.UserDomain
import com.example.habby_app.Domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val authManager: AuthManager
) : UserRepository {

    override suspend fun getCurrentUser(): UserDomain? {
        return authManager.getUser()
    }

    override suspend fun updateUserCoins(newBalance: Int): Boolean {
        return try {
            val currentUser = authManager.getUser()
            if (currentUser != null) {
                val updatedUser = currentUser.copy(coins = newBalance)
                authManager.saveUser(updatedUser)
                Log.d("UserRepository", "User coins updated: $newBalance")
                true
            } else {
                Log.e("UserRepository", "Cannot update coins: user not found")
                false
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "Error updating coins: ${e.message}")
            false
        }
    }

    override suspend fun updateUser(user: UserDomain): Boolean {
        return try {
            authManager.saveUser(user)
            Log.d("UserRepository", "User updated successfully")
            true
        } catch (e: Exception) {
            Log.e("UserRepository", "Error updating user: ${e.message}")
            false
        }
    }
}
