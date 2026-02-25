package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.ProfileRewardDomain
import com.example.habby_app.Domain.RewardDomain
import com.google.gson.annotations.SerializedName

data class ProfileRewardResponse(
    @SerializedName("IDReward")
    val idReward: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("available")
    val available: Int,

    @SerializedName("value")
    val value: String,

    @SerializedName("IDUserReward")
    val IDUserReward: Int
) {
    fun toDomain() = ProfileRewardDomain(
        idReward = idReward,
        name = name,
        description = description,
        type = type,
        available = available,
        value = value,
        IDUserReward = IDUserReward
    )
}