package com.example.habby_app.data.remote.api


import com.example.habby_app.data.remote.dto.StatsResponse
import retrofit2.Response
import retrofit2.http.GET

interface StatsApiService {

    @GET("api/users/stats2/{userId}")
    suspend fun getStats(@retrofit2.http.Path("userId") userId: Int): Response<StatsResponse>

}