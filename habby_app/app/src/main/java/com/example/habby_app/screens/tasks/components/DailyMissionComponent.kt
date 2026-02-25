package com.example.habby_app.views.missions.components

import android.R.attr.fontWeight
import android.widget.Space
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults.shape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.RewardDomain
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.MissionViewModel.MissionViewModel

/**
 *
 * Describes the unresolved Daily Missions and allows to mark them as completed
 * viewModel, Provides the data for the Daily mission and its actions
 * mission Provides the structure for the Daily missions
 */

@Composable

fun DailyMision(mission: MissionDomain,
                viewModel: MissionViewModel? = null) {

    /**
     *
     *Returns a color to daily mission background base in type of mission
     *
     * Depending on the type of mission, will return a color that later will
     * be use as the background of the card
     *
     *  the category name
     * the Color associated with type, or light green if not recognized
     */

    fun typecolor(categoria : String): Color{

        return when(categoria.lowercase()) {

            "awareness" -> Color(0xff00BCAC)
            "transport" -> Color(0xff007DBC)
            "water" -> Color(0xff004CBC)
            "waste" -> Color(0xffBC1C00)
            "energy" -> Color(0xffFABC2F)
            "consumption" -> Color(0xffBC0045)
            "nature" -> Color(0xff74BC00)
            else -> {Color(0xFF9CCC65)}
        }}

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .padding(horizontal = 16.dp)
            .clip(shape = RoundedCornerShape(12.dp))
            .background(typecolor(mission.category)),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Category and XP/Rewards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mission.category,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.white),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Show XP and all rewards
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // XP
                    Text(
                        text = "Xp ${mission.experience}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.white)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // All rewards with their color according to type
                    mission.rewards.forEach { reward ->
                        val value = reward.value.toIntOrNull() ?: 0
                        if (value > 0) {
                            Text(
                                text = "$value",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (reward.type == "monetary") {
                                    Color(0xFFFABC2F) // Yellow for monetary
                                } else {
                                    colorResource(R.color.white) // Blank for nonMonetary
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description centered horizontally
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mission.description,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // "Mark as done" button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(50)
                    )
                    .background(
                        color = if (mission.isCompleted) colorResource(R.color.grey) else Color.White,
                        shape = RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        enabled = !mission.isCompleted,
                        onClick = {
                            //Mark the mission as copied and updates it in the repository
                            if (!mission.isCompleted && viewModel != null) {
                                viewModel.completeMission(mission.idMission)
                            }
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (mission.isCompleted) "Mission Completed" else "Mark as done",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (mission.isCompleted) Color.White else Color(0xFF3E659B)
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DailyMisionPreview(){
    val sampleMission = MissionDomain(
        idMission = 1,
        category = "Daily Mission",
        description = "Last less than 5 minutes taking a shower",
        experience = 50,
        isCompleted = false,
        rewards = listOf(
            RewardDomain(
                idReward = 1,
                name = "Medalla de caminata",
                description = "Reconocimiento por caminar 5000 pasos",
                type = "badge",
                value = "STEP5000"
            )
        )
    )

    DailyMision(mission = sampleMission) 
}

