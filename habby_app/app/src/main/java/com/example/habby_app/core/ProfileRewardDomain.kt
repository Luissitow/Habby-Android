package com.example.habby_app.Domain

/**
 * Domain model representing a Reward
 *
 * This data class encapsulates the essential information of
 * a rewards to display all this information to the user in their rewards stats section
 */
data class ProfileRewardDomain(
    val idReward: Int,
    val name: String,
    val description: String,
    val type: String,
    val available: Int,
    val value: String,
    val IDUserReward: Int
)