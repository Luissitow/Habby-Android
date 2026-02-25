package com.example.habby_app.Domain

/**
 * Domain model representing the stats doamin
 *
 * This data class encapsulates the essential information of
 * all the stats about the user has completed
 */
data class StatsDomain(
    val Awareness: String,
    val Consumption: String,
    val Energy: String,
    val Nature: String,
    val Transport: String,
    val Waste: String,
    val Water: String
)