package com.example.habby_app.views.Leaderboard.Components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habby_app.R

@Preview
@Composable

fun SpacerItem() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 32.dp),
        color = colorResource(R.color.grey),
        thickness = 1.dp
    )
}
