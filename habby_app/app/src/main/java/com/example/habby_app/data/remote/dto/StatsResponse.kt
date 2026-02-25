package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.StatsDomain
import com.google.gson.annotations.SerializedName

data class StatsResponse(
    @SerializedName("Awareness")
    val Awareness: String,

    @SerializedName("Consumption")
    val Consumption: String,

    @SerializedName("Energy")
    val Energy: String,

    @SerializedName("Nature")
    val Nature: String,

    @SerializedName("Transport")
    val Transport: String,

    @SerializedName("Waste")
    val Waste: String,

    @SerializedName("Water")
    val Water: String
) {
    fun toDomain() = StatsDomain(
        Awareness = Awareness,
        Consumption = Consumption,
        Energy = Energy,
        Nature = Nature,
        Transport = Transport,
        Waste = Waste,
        Water = Water
    )
}
