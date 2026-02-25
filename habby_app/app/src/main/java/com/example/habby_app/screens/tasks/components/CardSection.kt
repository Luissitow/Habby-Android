package com.example.habby_app.views.missions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.RewardDomain
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.MissionViewModel.MissionViewModel

/**
 *
 * Describes the unresolved missions and allows to mark them as completed
 * viewModel, Provides the data of the mission and its actions
 * mission Provides the structure of the missions
 */

@Composable
fun CardSection(
    mission: MissionDomain,
    viewModel: MissionViewModel? = null
) {
    // Estados del ViewModel
    val isCompletingMission by (viewModel?.isCompletingMission?.collectAsState() ?: remember { androidx.compose.runtime.mutableStateOf(false) })

    val puntos = mission.rewards
        .filter { it.type == "monetary" }
        .mapNotNull { it.value.toIntOrNull() }
        .sum()

    Row(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                color = Color(0xFFE0E0E0),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // Fila de descripción y XP + monedas
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = mission.description,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.primary1),
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Mostrar XP y recompensas
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // XP
                    Text(
                        text = "Xp ${mission.experience}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.primary1)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Todas las recompensas con su color según tipo
                    mission.rewards.forEach { reward ->
                        val value = reward.value.toIntOrNull() ?: 0
                        if (value > 0) {
                            Text(
                                text = "+ $value",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (reward.type == "monetary") {
                                    Color(0xFFFABC2F) // Amarillo para monetary
                                } else {
                                    colorResource(R.color.primary1) // Verde/Primary para nonMonetary
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón de completar misión
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        //IF the mission has been completed and the viewModel is not null, the complete mission is updated in the repository
                        if (!mission.isCompleted && viewModel != null) {
                            viewModel.completeMission(mission.idMission)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            mission.isCompleted -> colorResource(R.color.grey)
                            isCompletingMission -> Color(0xFF81C784) // Verde más claro cuando está cargando
                            else -> Color(0xFF4CAF50)
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp),
                    enabled = !isCompletingMission && viewModel != null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {

                        //IF the mission is in progress to be completed, a loading indicator is shown
                        if (isCompletingMission) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Completing...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (mission.isCompleted) "Mission Completed" else "Complete Mission",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }


}

@Preview(showBackground = true)
@Composable
fun ExpenseItemPreview() {
    val sampleMission = MissionDomain(
        idMission = 1,
        category = "Salud",
        description = "Plant a Tree",
        experience = 50,
        isCompleted = false,
        rewards = listOf(
            RewardDomain(
                idReward = 1,
                name = "Medalla de caminata",
                description = "Reconocimiento por caminar 5000 pasos",
                type = "nonMonetary",
                value = "100"
            )
        )
    )

    CardSection(mission = sampleMission, viewModel = null)
}