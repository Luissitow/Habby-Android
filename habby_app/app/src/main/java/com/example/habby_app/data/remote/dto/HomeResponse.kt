package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.example.habby_app.Domain.HomeDomain

/**
 * This function converts the received JSON to variables
 */
data class HomeResponse (
    @SerializedName("IDUser")
    val idUser: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("coins")
    val coins: Int,

    @SerializedName("tree_level")
    val treeLevel: Int,

    )
/**
 * This function maps the variables created to assign the values
 * into the HomeDomain data class
 */

{
    fun toDomain() = HomeDomain(
        idUser = idUser,
        name = name,
        email = email,
        coins = coins,
        treeLevel = treeLevel
    )
}






