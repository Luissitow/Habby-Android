package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.ProfileDomain
import com.google.gson.annotations.SerializedName

/**
 * Describes the profile payload received from the API for use in the app.
 * Defines JSON field mapping with @SerializedName and provides conversion to the domain model.
 *
 */
data class ProfileResponse(
    // Mapping the JSON field "IDUser" to the Kotlin property "idUser"
    @SerializedName("IDUser")
    val idUser: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("coins")
    val coins: Int,

    @SerializedName("tree_level")
    val tree_level: Int,

    @SerializedName("ranking_league")
    val ranking_league: String
) {

    /**
     * Converts this response to the domain model used by logic and UI.
     * Maps fields from ProfileResponse to ProfileDomain.
     *
     */
    fun toDomain() = ProfileDomain(
        idUser = idUser ,
        name = name,
        email = email,
        coins = coins,
        tree_level = tree_level,
        ranking_league = ranking_league ?: "Bronce"
    )
}
