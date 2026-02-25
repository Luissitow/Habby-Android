package com.example.habby_app.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.R
import com.example.habby_app.views.missions.components.DailyMision
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.RewardDomain

@Composable
fun InfoCard(
    mission: MissionDomain,
    navergarDailyMissions:() -> Unit
) {

    /**
     *Returns a color to daily mission background base in type of mission
     *
     * Depending on the type of mission, will return a color that later will
     * be use as the background of the card
     *
     *  categoria the category name
     *  the Color associated with type, or light green if not recognized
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
            .height(110.dp)
            .padding(horizontal = 16.dp)
            .clip(shape = RoundedCornerShape(12.dp))
            .background(typecolor(mission.category))
            .clickable(onClick = {navergarDailyMissions()}),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Fila de categoría y XP/Recompensas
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

                // Mostrar XP y todas las recompensas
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

                    // Todas las recompensas con su color según tipo
                    mission.rewards.forEach { reward ->
                        val value = reward.value.toIntOrNull() ?: 0
                        if (value > 0) {
                            Text(
                                text = "$value",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (reward.type == "monetary") {
                                    Color(0xFFFABC2F) // Amarillo para monetary
                                } else {
                                    colorResource(R.color.white) // Blanco para nonMonetary
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Descripción centrada horizontalmente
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
        }
    }
}


@Preview(showBackground = true)
@Composable
fun InfoCardPreview(navergarDailyMissions:() -> Unit){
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

    InfoCard(navergarDailyMissions = navergarDailyMissions, mission = sampleMission) // Corregido para llamar a InfoCard
}