package com.example.habby_app.data.remote

import dagger.Lazy
import com.example.habby_app.data.repository.LoginRepository
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

@Singleton
class AuthInterceptor @Inject constructor(
    private val loginRepository: Lazy<LoginRepository>
) : Interceptor {
    private val TAG = "AuthInterceptor"

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val authManager = loginRepository.get().authManager

        // Skip token refresh logic for the refresh-token endpoint
        if (originalRequest.url.toString().endsWith("/api/users/refresh-token")) {
            Log.d(TAG, "Skipping token refresh for refresh-token endpoint: ${originalRequest.url}")
            return chain.proceed(originalRequest)
        }

        Log.d(TAG, "Checking token status for request: ${originalRequest.url}")
        var accessToken = authManager.getAccessToken()

        // Proactively refresh token if nearing expiration
        if (authManager.isLoggedIn() && authManager.isRefreshTokenNearingExpiration() && !authManager.isRefreshing()) {
            Log.d(TAG, "Refresh token nearing expiration, refreshing")
            authManager.setRefreshing(true)
            try {
                val refreshResult = runBlocking { loginRepository.get().refreshAccessToken() }
                if (refreshResult.isSuccess) {
                    accessToken = refreshResult.getOrNull()
                    Log.d(TAG, "Token refreshed successfully, new access token: $accessToken")
                } else {
                    Log.e(TAG, "Proactive refresh failed: ${refreshResult.exceptionOrNull()?.message}")
                    authManager.clearSession()
                    authManager.setRefreshing(false)
                    return chain.proceed(originalRequest)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during proactive refresh: ${e.message}")
                authManager.clearSession()
                authManager.setRefreshing(false)
                return chain.proceed(originalRequest)
            } finally {
                authManager.setRefreshing(false)
            }
        }

        // Add Authorization header if token exists
        val requestBuilder = originalRequest.newBuilder()
        if (accessToken != null) {
            Log.d(TAG, "Adding Authorization header with token: $accessToken")
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }

        var response = chain.proceed(requestBuilder.build())

        // Handle 401 Unauthorized response
        if (response.code == 401) {
            Log.d(TAG, "Received 401, attempting to refresh token")
            if (!authManager.isRefreshing()) {
                authManager.setRefreshing(true)
                try {
                    val refreshResult = runBlocking { loginRepository.get().refreshAccessToken() }
                    if (refreshResult.isSuccess) {
                        val newAccessToken = refreshResult.getOrNull()
                        if (newAccessToken != null) {
                            Log.d(TAG, "Retrying request with new token: $newAccessToken")
                            val newRequest = originalRequest.newBuilder()
                                .header("Authorization", "Bearer $newAccessToken")
                                .build()
                            response.close()
                            response = chain.proceed(newRequest)
                        } else {
                            Log.e(TAG, "No new access token after refresh")
                            authManager.clearSession()
                        }
                    } else {
                        Log.e(TAG, "Refresh failed on 401: ${refreshResult.exceptionOrNull()?.message}")
                        authManager.clearSession()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error during 401 refresh: ${e.message}")
                    authManager.clearSession()
                } finally {
                    authManager.setRefreshing(false)
                }
            } else {
                Log.d(TAG, "Refresh already in progress, proceeding with original request")
            }
        }

        return response
    }
}