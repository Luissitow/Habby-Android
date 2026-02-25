package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PurchaseItemRequest(
    @SerializedName("IDUser")
    val idUser: Int,

    @SerializedName("IDItem")
    val idItem: Int
)