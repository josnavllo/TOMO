package com.example.proyecto_inter.ui.components.book

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

// --- COMPONENTE: TARJETA DE LIBRO DEL AUTOR ---
@Composable
fun AuthorBookListItem(
    title: String,
    yearAndGenre: String,
    ratingInfo: String,
    coverUrl: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Implementación de AsyncImage para renderizado asíncrono de recursos de red.
        // Se mantiene el placeholder gris (background) mientras la imagen carga o si el string está vacío.
        AsyncImage(
            model = coverUrl.ifBlank { null },
            contentDescription = "Portada de la obra $title",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(60.dp)
                .height(90.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Información del libro
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = LoraFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = yearAndGenre.uppercase(),
                fontFamily = InterFont,
                fontSize = 11.sp,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "★", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ratingInfo,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Botón de guardar/añadir
        IconButton(onClick = { /* Acción para guardar el libro */ }) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = "Guardar",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// --- COMPONENTE: ESTADÍSTICAS DEL AUTOR ---
@Composable
fun AuthorStatsSection(rating: String, readers: String, reviews: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AuthorStatItem(value = rating, label = "PUNTUACIÓN")
        AuthorStatItem(value = readers, label = "LECTORES")
        AuthorStatItem(value = reviews, label = "RESEÑAS")
    }
}

@Composable
fun AuthorStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (label == "PUNTUACIÓN" && value != "0" && value != "0.0") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = com.example.proyecto_inter.ui.theme.StarGold,
                    modifier = Modifier.size(14.dp).padding(start = 2.dp)
                )
            }
        } else {
            Text(
                text = value,
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = InterFont,
            fontSize = 10.sp,
            color = Color.Gray,
            letterSpacing = 1.sp
        )
    }
}



