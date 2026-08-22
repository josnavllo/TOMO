package com.example.proyecto_inter.ui.components.feed

import androidx.compose.foundation.BorderStroke
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.proyecto_inter.utils.formatRating

// ─── 1. Reseña con portada lateral ───────────────────────────────────────────
@Composable
fun PostContentReview(
    bookTitle: String,
    reviewText: String,
    bookCoverUrl: String = "",
    rating: Float? = null,
    ratingMode: String? = null,
    hasSpoilers: Boolean = false,
    onBookClick: () -> Unit = {}
) {
    var showSpoiler by remember(hasSpoilers) { mutableStateOf(!hasSpoilers) }

    Row(modifier = Modifier.clickable { onBookClick() }.fillMaxWidth()) {
        if (bookCoverUrl.isNotBlank()) {
            AsyncImage(
                model = bookCoverUrl,
                contentDescription = "Portada de $bookTitle",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(70.dp)
                    .height(105.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(105.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF2D4A3E))
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            if (ratingMode != null && ratingMode != "none" && rating != null && rating > 0f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (ratingMode == "numeric") {
                        Text(
                            text = "${(rating * 2f).formatRating()}/10",
                            fontFamily = InterFont, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        repeat(5) { i ->
                            val filled = (i + 1).toFloat() <= rating
                            val half   = !filled && (i + 0.5f) < rating
                            Box(modifier = Modifier.size(14.dp)) {
                                if (!filled) {
                                    Icon(Icons.Outlined.StarOutline, null, tint = Color(0xFFDDDDDD), modifier = Modifier.fillMaxSize())
                                }
                                if (filled) {
                                    Icon(Icons.Filled.Star, null, tint = StarGold, modifier = Modifier.fillMaxSize())
                                } else if (half) {
                                    Icon(Icons.AutoMirrored.Filled.StarHalf, null, tint = StarGold, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${rating.formatRating()}/5",
                            fontFamily = InterFont, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = bookTitle,
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                if (hasSpoilers) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = ErrorRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, ErrorRed),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "Spoiler",
                            color = ErrorRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (!showSpoiler) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .clickable { showSpoiler = true }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Reseña oculta por spoilers.\nToca para ver.",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontFamily = InterFont
                    )
                }
            } else {
                Text(
                    text = reviewText,
                    fontFamily = InterFont,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── 2. Progreso de lectura ───────────────────────────────────────────────────
@Composable
fun PostContentProgress(
    bookTitle: String,
    comment: String,
    progress: Float,
    progressText: String
) {
    Column {
        Text(
            text = "\"$comment\"",
            fontFamily = InterFont,
            fontStyle = FontStyle.Italic,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            lineHeight = 21.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = LogoGreen,
            trackColor = Color(0xFFE0E0E0)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = progressText, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
            Text(
                text = "${(progress * 100).toInt()}%",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = LogoGreen
            )
        }
    }
}

// ─── 3. Quiere leer (con mini portada + botón estantería) ─────────────────────
@Composable
fun PostContentWantToRead(
    bookTitle: String,
    authorName: String,
    bookCoverUrl: String = "",
    /** Color placeholder de portada. TODO: Reemplazar con imagen real */
    coverColor: Color = Color(0xFF3B5E4A),
    onAddToShelf: () -> Unit = {},
    onBookClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onBookClick() }
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (bookCoverUrl.isNotBlank()) {
            coil.compose.AsyncImage(
                model = bookCoverUrl,
                contentDescription = "Portada de $bookTitle",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .width(50.dp)
                    .height(75.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(75.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(coverColor)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bookTitle,
                fontFamily = LoraFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = authorName, fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onAddToShelf,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    "Añadir a Estantería",
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ─── 4. Cita (quote decorativo con comillas grandes) ─────────────────────────
@Composable
fun PostContentQuote(quote: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column {
            Text(
                text = "\u201c",
                fontFamily = LoraFont,
                fontSize = 48.sp,
                color = Color(0xFFCBC8BE),
                lineHeight = 24.sp
            )
            Text(
                text = quote,
                fontFamily = LoraFont,
                fontStyle = FontStyle.Italic,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 23.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u201d",
                fontFamily = LoraFont,
                fontSize = 48.sp,
                color = Color(0xFFCBC8BE),
                lineHeight = 24.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}



