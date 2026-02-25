package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CompleteMissionRequest(
    @SerializedName("IDMission")
    val idMission: Int,

    @SerializedName("IDUser")
    val idUser: Int
)