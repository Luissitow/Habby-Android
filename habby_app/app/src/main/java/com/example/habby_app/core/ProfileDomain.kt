package com.example.habby_app.Domain

/**
 * Represents the profile entity used by the app UI and business logic.
 * Holds immutable profile attributes mapped from remote/local data sources.
 *
 */
data class ProfileDomain(
    val idUser: Int,
    val name: String,
    val email: String,
    val coins: Int,
    val tree_level: Int,
    val ranking_league: String?
)
