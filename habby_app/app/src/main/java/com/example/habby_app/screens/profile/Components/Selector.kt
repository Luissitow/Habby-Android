package com.example.habby_app.views.Perfil.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habby_app.R
import java.net.BindException

@Preview
@Composable
        /**
         * Renders a two-option selector for the profile screen (Stats / Rewards).
         * Builds a segmented control UI and notifies selection via onSelectedChange.
         *
         */
fun Selector(
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit
) {
    // options to display in the segmented control
    val items = listOf("Stats", "Rewards")

    // horizontal segmented container
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // draw each segment and handle selection
        items.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selectedIndex == index) colorResource(R.color.primary1)
                        else Color.Transparent
                    )
                    .border(
                        1.dp,
                        if (selectedIndex == index) colorResource(R.color.primary1)
                        else colorResource(R.color.primary1),
                        RoundedCornerShape(50)
                    )
                    .clickable { onSelectedChange(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selectedIndex == index) colorResource(R.color.white)
                    else colorResource(R.color.primary1),
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
