package com.example.habby_app.Domain

/**
 * Domain model representing a mission
 *
 * This data class encapsulates the essential information of
 * a mission to display all the valuable information in the app
 */
data class MissionDomain(
    val idMission: Int,
    val category: String,
    val description: String,
    val experience: Int,
    val isCompleted: Boolean,
    val rewards: List<RewardDomain>
)