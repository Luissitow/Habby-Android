package com.example.habby_app.views.store.components

import android.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.habby_app.Domain.model.InventoryDomain


@Composable
fun InventoryCard(
    item: InventoryDomain,
    selected: Boolean,
    isActive: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onUseItem: () -> Unit = {},
    onRemoveItem: () -> Unit = {}
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "",)
    OutlinedCard (
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                        onClick()
                    },
                )
            },
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color.LightGray else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, Color(0xFF4CAF50)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(item.imageUrl),
                contentDescription = item.itemName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)

            )
            
            Spacer(modifier = Modifier.size(8.dp))
            
            Button(
                onClick = if (isActive) onRemoveItem else onUseItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp) // Aumenté la altura del botón
                    .padding(horizontal = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) Color(0xFFFF5722) else Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = if (isActive) "Remove Item" else "Use Item",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
