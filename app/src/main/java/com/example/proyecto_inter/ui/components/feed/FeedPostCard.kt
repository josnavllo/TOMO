package com.example.proyecto_inter.ui.components.feed

import androidx.compose.material3.MaterialTheme
import com.example.proyecto_inter.ui.screens.auth.InterFont

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.proyecto_inter.ui.components.common.AvatarImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont

import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

@Composable
fun FeedPostCard(
    modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    userName: String,
    userAvatarUri: String = "",
    actionText: String,
    timeAgo: String,
    likes: String,
    likesCount: Int = 0,
    likedByMe: Boolean = false,
    onLikeToggle: () -> Unit = {},
    onUserClick: () -> Unit = {},
    onDelete: (() -> Unit)? = null,   // null = no es post propio; non-null = mostrar opción eliminar
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUserClick() }
                    .padding(bottom = 4.dp)
            ) {
                AvatarImage(
                    avatarUri = userAvatarUri,
                    name = userName.ifBlank { "?" },
                    size = 36.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = userName, fontFamily = InterFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                    Text(text = actionText, fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = timeAgo, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)

                // Menú de 3 puntos solo para posts propios
                if (onDelete != null) {
                    var showMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Outlined.MoreVert,
                                contentDescription = "Opciones",
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFCC4444),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Eliminar publicación",
                                            fontFamily = InterFont,
                                            color = Color(0xFFCC4444),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Contenido inyectado
            content()

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Animación local para UX instantánea
            val scale by animateFloatAsState(
                targetValue = if (likedByMe) 1.2f else 1f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                label = "likeScale"
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (likedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Me gusta",
                    tint = com.example.proyecto_inter.ui.theme.LogoGreen,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(scale)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onLikeToggle() }
                )
                Spacer(modifier = Modifier.width(4.dp))
                val displayLikes = if (likesCount > 0) likesCount.toString() else likes
                Text(text = displayLikes, fontFamily = InterFont, fontSize = 13.sp, color = com.example.proyecto_inter.ui.theme.LogoGreen)
            }
        }
    }
}







