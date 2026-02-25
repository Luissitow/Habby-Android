package com.example.habby_app.views.Leaderboard.Components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.Domain.LeaderBoardDomain
import com.example.habby_app.R

@Composable
fun PodiumComponent(
    firstPlace: LeaderBoardDomain? = null,
    secondPlace: LeaderBoardDomain? = null,
    thirdPlace: LeaderBoardDomain? = null
) {
    Column(
        Modifier
            .background(color = Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .background(color = colorResource(R.color.gold_medal), shape = RoundedCornerShape(50))
                    .padding(16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.medalgold),
                    contentDescription = "Gold Medal",
                    modifier = Modifier.size(98.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = firstPlace?.name ?: "---",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3748)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))


        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .background(color = colorResource(R.color.silver_medal), shape = RoundedCornerShape(50))
                        .padding(16.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.silvermedal),
                        contentDescription = "Silver Medal",
                        modifier = Modifier.size(98.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = secondPlace?.name ?: "---",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D3748)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))


            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(color = colorResource(R.color.bronze_medal), shape = RoundedCornerShape(50))
                        .padding(16.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.medalcooper),
                        contentDescription = "Bronze Medal",
                        modifier = Modifier.size(98.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = thirdPlace?.name ?: "---",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D3748)
                )
            }
        }
    }
}

@Preview
@Composable
fun PodiumComponentPreview() {
    PodiumComponent()
}