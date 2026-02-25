package com.example.habby_app.views.Perfil.Components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.habby_app.Domain.ProfileDomain
import com.example.habby_app.R

/**
 * Shows the main profile info section (avatar, name, email, level badge).
 * Composes a vertical layout using the provided ProfileDomain data.
 *
 */
@Composable
fun MainInfo(profile: ProfileDomain){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.profileimage),
            contentDescription = "Profile Image",
            modifier = Modifier
                .size(120.dp)
                .clip(shape = RoundedCornerShape(42.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = profile.name,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = profile.email,
            color = Color.Black.copy(alpha = 0.8f),
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .clip(shape = RoundedCornerShape(8.dp))
                .background(colorResource(R.color.primary1))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Level ${profile.tree_level /1000}", // derive level number from tree_level value
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * Preview for design-time rendering of MainInfo.
 * Uses a dummy profile to visualize the component in tooling.
 *
 */
@Preview
@Composable
fun MainInfoPreview() {
    val dummyProfile = ProfileDomain(
        idUser = 1,
        name = "Sebastian Oso",
        email = "sebastian@oso.com",
        coins = 100,
        tree_level = 5,
        ranking_league = "Gold"
    )
    MainInfo(profile = dummyProfile)
}
