package com.example.proyecto_inter.ui.components.profile

import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.proyecto_inter.ui.components.common.AvatarImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

@Composable
fun ProfileHeader(
    name: String,
    username: String,
    bio: String,
    location: String,
    readCount: String,
    followers: String,
    following: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AvatarImage(
            avatarUri = "", // En ProfileHeader no tenemos la URI actualmente, pero public profile ya usa AvatarImage directamente
            name = name,
            size = 100.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Nombre y Username
        Text(text = name, fontFamily = LoraFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
        Text(text = if (username.startsWith("@")) username else "@$username", fontFamily = InterFont, fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(12.dp))

        // Bio
        Text(
            text = bio,
            fontFamily = InterFont,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Localización
        Text(text = location, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        // Estadísticas (Leídos, Seguidores, Siguiendo)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(label = "LEÍDOS", value = readCount)
            StatItem(label = "SEGUIDORES", value = followers)
            StatItem(label = "SIGUIENDO", value = following)
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontFamily = InterFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        Text(text = label, fontFamily = InterFont, fontSize = 11.sp, color = Color.Gray, letterSpacing = 1.sp)
    }
}




