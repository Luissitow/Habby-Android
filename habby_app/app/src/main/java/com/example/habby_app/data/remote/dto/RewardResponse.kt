package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.RewardDomain
import com.google.gson.annotations.SerializedName

data class RewardResponse(
    @SerializedName("IDReward")
    val idReward: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("value")
    val value: String
) {
    fun toDomain() = RewardDomain(
        idReward = idReward,
        name = name,
        description = description,
        type = type,
        value = value
    )
}