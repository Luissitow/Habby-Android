package com.example.habby_app.views.home.components

import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.R

/**
 * Renders a compact top bar with profile icon, tree indicator, and XP wallet.
 * Uses a row layout to align icons and values with spacing and brand colors.
 *
 */
@Preview
@Composable
fun TopNavBar(){
    Row (
        modifier = Modifier

            .fillMaxWidth()
            .height(56.dp)
            .background(colorResource(R.color.white))
            .padding(horizontal = 16.dp),


        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically

    ){
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = "Profile",
            modifier = Modifier.width(28.dp)

        )

        Row (
            verticalAlignment = Alignment.CenterVertically
        ){
            Row(
                verticalAlignment = Alignment.CenterVertically
            ){
                Icon(
                    imageVector = Icons.Filled.LocalFlorist,
                    tint = colorResource(R.color.primary1),
                    contentDescription = "Tree",
                    modifier = Modifier.width(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "45",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.primary1)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row (
                verticalAlignment = Alignment.CenterVertically
            ){
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    tint = Color(0xFFFABC2F),
                    contentDescription = "XP",
                    modifier = Modifier.width(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "1200",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFABC2F)
                )
            }

        }
    }
}
