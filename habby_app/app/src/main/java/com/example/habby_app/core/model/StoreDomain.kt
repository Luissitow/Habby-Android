package com.example.habby_app.Domain.model


// This class represents the data of each item in the store
data class StoreDomain(
    val idItem: Int,
    val name: String,
    val state: Boolean,
    val category: String,
    val price: Int,
    val imageName: String,
    val alreadyPurchased: Boolean,
    val imageUrl: String
)
