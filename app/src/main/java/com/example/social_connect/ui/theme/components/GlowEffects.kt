package com.example.social_connect.ui.theme.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun AnimatedLikeButton(
    isLiked: Boolean,
    onLikeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    Icon(
        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.Favorite, // Fallback dynamically managed below
        contentDescription = "Like",
        tint = if (isLiked) Color(0xFFEC4899) else Color.Gray,
        modifier = modifier
            .size(24.dp)
            .scale(scale.value)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onLikeToggle()
                scope.launch {
                    // Smooth pop bounce animation like Instagram
                    scale.animateTo(1.4f, animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy))
                    scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy))
                }
            }
    )
}