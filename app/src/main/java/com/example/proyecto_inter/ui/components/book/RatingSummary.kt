package com.example.proyecto_inter.ui.components.book

import androidx.compose.foundation.layout.*
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

@Composable
fun RatingSummarySection(
    ratingText: String,
    totalCalificaciones: String,
    reviews: List<com.example.proyecto_inter.domain.model.Review>
) {
    // Filtramos sólo reseñas con valoración numérica real
    val numericReviews = reviews.filter { it.ratingMode != "none" && it.rating > 0f }
    val totalNumeric = numericReviews.size

    // Contar cuántas reseñas hay en cada franja de estrella (1-5)
    // Las valoraciones numéricas (modo "numeric") están en escala 0-10;
    // las convertimos dividiendo entre 2 para equipararlas a escala 1-5.
    val counts = IntArray(5)
    for (r in numericReviews) {
        val starsValue = if (r.ratingMode == "numeric") r.rating / 2f else r.rating
        val stars = Math.round(starsValue).coerceIn(1, 5)
        counts[stars - 1]++
    }

    // Calcular fracciones: barras vacías (0f) si no hay reseñas reales
    val fractions = FloatArray(5)
    if (totalNumeric > 0) {
        for (i in 0..4) {
            fractions[i] = counts[i].toFloat() / totalNumeric
        }
    }
    // Si no hay reseñas, fractions queda a 0f en todas (barras vacías — honesto)

    val parsedRating = ratingText.replace(",", ".").toFloatOrNull() ?: 0f

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = ratingText,
                fontFamily = LoraFont,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                repeat(5) { i ->
                    val filled = (i + 1).toFloat() <= parsedRating
                    val half = !filled && (i + 0.5f) <= parsedRating
                    Box(modifier = Modifier.size(16.dp)) {
                        if (filled) {
                            Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.fillMaxSize())
                        } else if (half) {
                            Icon(Icons.AutoMirrored.Filled.StarHalf, null, tint = Color(0xFFFFC107), modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Outlined.StarOutline, null, tint = Color(0xFFDDDDDD), modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
            Text(
                text = totalCalificaciones,
                fontFamily = InterFont,
                fontSize = 12.sp,
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.width(32.dp))

        Column(modifier = Modifier.weight(1f)) {
            RatingBarLine(5, fractions[4])
            RatingBarLine(4, fractions[3])
            RatingBarLine(3, fractions[2])
            RatingBarLine(2, fractions[1])
            RatingBarLine(1, fractions[0])
        }
    }
}

@Composable
fun RatingBarLine(stars: Int, progress: Float) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = stars.toString(),
            fontFamily = InterFont,
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.width(12.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = Color(0xFFFFC107),
            trackColor = MaterialTheme.colorScheme.outline
        )
    }
}



