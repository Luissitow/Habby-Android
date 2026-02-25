package com.example.habby_app.views.Perfil.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.Domain.ProfileRewardDomain
import com.example.habby_app.Domain.StatsDomain
import com.example.habby_app.R

/**
 * Chooses which profile section to display based on the selected tab.
 * Delegates to missions, rewards, or badges content.
 *
 */
@Composable
fun StatsInfo(selectedTab: Int, stats: StatsDomain?, rewards: List<ProfileRewardDomain>) {
    when(selectedTab){
        0 -> stats?.let { StatsMissions(it) }
        1 -> RewardsInfo(rewards = rewards)
        2 -> BadgesInfo()
    }
}

/**
 * Shows completed missions by category with icon and value.
 * Renders a header and a vertical list of categories.
 *
 */
@Composable
fun StatsMissions(
    stats: StatsDomain
){
    val items = listOf("Awareness", "Consumption", "Energy", "Nature", "Transport", "Waste", "Water")
    val icons = listOf("\uD83E\uDDE0", "\uD83D\uDECD\uFE0F", "\uD83D\uDD0B", "\uD83C\uDF31", "\uD83D\uDEB2", "♻️", "\uD83D\uDCA7")
    val statsValue = listOf(stats.Awareness, stats.Consumption, stats.Energy, stats.Nature, stats.Transport, stats.Waste, stats.Water)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
            .height(220.dp)
            .background(colorResource(R.color.white))
    ) {
        Text(
            text = "Completed Missions",
            color = colorResource(R.color.primary3),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "24",
                    color = colorResource(R.color.primary4),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = icons[index],
                            fontSize = 14.sp,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item,
                            color = colorResource(R.color.primary4),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            horizontalAlignment = Alignment.End
                        ){
                            Text(
                                text = statsValue[index],
                                color = colorResource(R.color.primary4),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays a grid of rewards with an icon and name for each item.
 * Uses a two-column grid and centers content in each cell.
 *
 */
@Composable
fun RewardsInfo(rewards: List<ProfileRewardDomain>) {
    val itemsList = rewards
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
            .height(220.dp)
            .background(colorResource(R.color.white)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(rewards) { reward ->
                /**
                 * Renders a single reward cell with icon and label.
                 * Centers the content inside a rounded container.
                 *
                 */
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .border(
                            width = 1.dp,
                            color = colorResource(R.color.grey_light),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .background(Color.White, shape = RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when(reward.type) {
                                "nonMonetary" -> "\uD83C\uDFC6"
                                "monetary" -> "\uD83D\uDCB0"
                                else -> "\uD83C\uDF81"
                            },
                            fontSize = 32.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reward.name,
                            color = colorResource(R.color.black),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shows the earned badges list with simple styling.
 * Displays badges as text rows inside a vertical column.
 *
 */
@Preview
@Composable
fun BadgesInfo() {
    val badges = listOf("🌟 Beginner", "🔥 Streak Master", "💚 Eco Warrior", "⚡ Energy Saver")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
            .height(220.dp)
            .background(colorResource(R.color.white))
    ) {
        Text(
            text = "Earned Badges",
            color = colorResource(R.color.primary3),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 16.dp)
        )
        badges.forEach { badge ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge,
                    color = colorResource(R.color.primary4),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
