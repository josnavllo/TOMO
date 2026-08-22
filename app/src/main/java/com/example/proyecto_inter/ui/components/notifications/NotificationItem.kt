package com.example.proyecto_inter.ui.components.notifications

import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.domain.model.Notification
import com.example.proyecto_inter.ui.theme.LogoGreen
import com.example.proyecto_inter.ui.screens.auth.InterFont
import android.text.format.DateUtils

import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.proyecto_inter.R

import coil.compose.SubcomposeAsyncImage

@Composable
fun NotificationItem(
    notification: Notification,
    onClick: () -> Unit
) {
    val timeAgo = DateUtils.getRelativeTimeSpanString(
        notification.timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8F5E9)),
            contentAlignment = Alignment.Center
        ) {
            if (notification.fromUserAvatarUrl.isNotBlank() && notification.fromUserAvatarUrl != "null") {
                SubcomposeAsyncImage(
                    model = notification.fromUserAvatarUrl,
                    contentDescription = "Avatar de ${notification.fromUserName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Icon(
                            imageVector = if (notification.type == "like") Icons.Default.Favorite else Icons.Default.Person,
                            contentDescription = null,
                            tint = LogoGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    error = {
                        Icon(
                            imageVector = if (notification.type == "like") Icons.Default.Favorite else Icons.Default.Person,
                            contentDescription = null,
                            tint = LogoGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )
            } else {
                Icon(
                    imageVector = if (notification.type == "like") Icons.Default.Favorite else Icons.Default.Person,
                    contentDescription = null,
                    tint = LogoGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Texto
        Column(modifier = Modifier.weight(1f)) {
            val textToDisplay = if (notification.type == "like") {
                "A ${notification.fromUserName} le ha gustado tu publicación."
            } else {
                "${notification.fromUserName} ha empezado a seguirte."
            }

            Text(
                text = textToDisplay,
                fontFamily = InterFont,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = timeAgo,
                fontFamily = InterFont,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
        
        // Punto de no leído (opcional, ahora mismo se marcan todas como leídas al entrar)
        if (!notification.isRead) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(LogoGreen)
            )
        }
    }
}



