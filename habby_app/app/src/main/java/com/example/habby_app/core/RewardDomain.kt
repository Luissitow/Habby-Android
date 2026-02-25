package com.example.habby_app.Domain


/**
 * in this function defines reward data for domain layer
 */
data class RewardDomain(
    val idReward: Int,
    val name: String,
    val description: String,
    val type: String,
    val value: String
)