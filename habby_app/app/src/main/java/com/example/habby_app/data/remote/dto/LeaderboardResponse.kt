package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.LeaderBoardDomain
import java.util.logging.Level


/**
 * in this function defines the api response for leaderboard
 */
data class LeaderboardResponse(
    val name: String,
    val level: Int,
    val league:String
)

/**
 * in this function maps the response to domain model
 */

fun LeaderboardResponse.toDomain(): LeaderBoardDomain{
  return LeaderBoardDomain(
      name = name,
      level = level,
      league = league
  )
}