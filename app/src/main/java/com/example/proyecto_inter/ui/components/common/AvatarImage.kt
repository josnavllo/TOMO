package com.example.proyecto_inter.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.DarkBlue
import com.example.proyecto_inter.ui.theme.TextGreen
import kotlin.math.abs

@Composable
fun AvatarImage(
    avatarUri: String,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    onClick: (() -> Unit)? = null
) {
    val avatarColors = remember {
        listOf(
            Color(0xFF4CAF78),
            Color(0xFF7B68EE),
            Color(0xFFE67E22),
            Color(0xFFE74C3C),
            DarkBlue,
            TextGreen
        )
    }

    // Usar el nombre para determinar el color de forma consistente
    val colorIndex = remember(name) {
        if (name.isEmpty()) 0 else abs(name.hashCode()) % avatarColors.size
    }
    val backgroundColor = avatarColors[colorIndex]
    
    val baseModifier = modifier
        .size(size)
        .clip(CircleShape)
        .background(backgroundColor)
        .let {
            if (onClick != null) it.clickable(onClick = onClick) else it
        }

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        if (avatarUri.isNotBlank()) {
            AsyncImage(
                model = avatarUri,
                contentDescription = "Avatar de $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initials = if (name.isNotBlank() && name.length >= 2) name.take(2).uppercase() else if (name.isNotBlank()) name.take(1).uppercase() else "?"
            Text(
                text = initials,
                color = Color.White,
                fontSize = (size.value * 0.36).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = LoraFont
            )
        }
    }
}
