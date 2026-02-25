package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PurchaseItemResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: PurchaseData?
)

data class PurchaseData(
    @SerializedName("IDUserShop")
    val idUserShop: Int,

    @SerializedName("message")
    val message: String
)