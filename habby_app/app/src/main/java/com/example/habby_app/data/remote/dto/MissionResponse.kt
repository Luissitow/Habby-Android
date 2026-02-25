    package com.example.habby_app.data.remote.dto

    import com.google.gson.annotations.SerializedName
    import com.example.habby_app.Domain.MissionDomain
    import com.example.habby_app.Domain.RewardDomain

    data class MissionResponse(
        @SerializedName("IDMission")
        val idMission: Int,

        @SerializedName("category")
        val category: String,

        @SerializedName("missionDescription")
        val description: String,

        @SerializedName("experience")
        val experience: Int,

        @SerializedName("isCompleted")
        val isCompleted: Int,   // ⚡ cámbialo a Int porque viene 0 o 1

        @SerializedName("rewards")
        val rewards: List<RewardResponse>
    ) {
        fun toDomain() = MissionDomain(
            idMission = idMission,
            category = category,
            description = description,
            experience = experience,
            isCompleted = isCompleted == 1,   // ⚡ ahora sí lo mapeas bien
            rewards = rewards.map { it.toDomain() } // ⚡ ahora sí lo pasas correctamente
        )
    }
