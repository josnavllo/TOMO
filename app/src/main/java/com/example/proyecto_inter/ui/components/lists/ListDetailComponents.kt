package com.example.proyecto_inter.ui.components.lists

import androidx.compose.foundation.BorderStroke
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

import com.example.proyecto_inter.ui.screens.lists.BookStatus
// ─── MODELOS DE DATOS ─ Reemplazar con modelos del dominio cuando la BD esté lista ──────────────

/**
 * Representa un libro dentro de una lista/colección.
 * TODO: Reemplazar con la entidad del dominio (Book + UserBookStatus) desde el ViewModel.
 */
data class ListBookItemUi(
    val title: String,
    val author: String,
    /** Color de placeholder para la portada. TODO: Reemplazar con URL de imagen real */
    val coverColor: Color = Color(0xFFBEBEBE),
    /** Puntuación del usuario (null = sin valorar aún) */
    val rating: Float? = null,
    /** Fecha de lectura formateada, p.ej. "15 Ene" (null = no aplica) */
    val date: String? = null,
    val status: ListBookStatus = ListBookStatus.READ,
    /** Progreso de lectura 0.0–1.0 (null = no aplica) */
    val progress: Float? = null
)

enum class ListBookStatus {
    READ,          // Badge verde "Leído"
    READING,       // Barra de progreso
    WANT_TO_READ,  // Badge outline "Pendientes"
    DNF            // Badge naranja "DNF"
}

// ─── COMPONENTE ──────────────────────────────────────────────────────────────────────────────────

/**
 * Ítem de fila para una lista/colección de libros.
 * Muestra portada, título, autor, puntuación y el estado correspondiente.
 */
@Composable
fun ListDetailBookItem(item: ListBookItemUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Portada (placeholder de color hasta que lleguen URLs de imagen)
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(88.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(item.coverColor)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {

            // ── Fila: Título + Puntuación ──
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = item.title,
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                item.rating?.let { r ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$r",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = StarGold
                    )
                    Text(text = " ★", color = StarGold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Autor en cursiva
            Text(
                text = item.author,
                fontFamily = InterFont,
                fontSize = 13.sp,
                color = Color.Gray,
                fontStyle = FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(10.dp))

            // ── Estado según tipo ──
            when (item.status) {

                ListBookStatus.READ -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item.date?.let { date ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.CalendarToday, null,
                                    modifier = Modifier.size(12.dp),
                                    tint = Color.Gray
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(date, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "Leído",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = LogoGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                ListBookStatus.READING -> {
                    item.progress?.let { p ->
                        LinearProgressIndicator(
                            progress = { p },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color(0xFFE0E0E0)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${(p * 100).toInt()}%",
                            fontFamily = InterFont,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                ListBookStatus.WANT_TO_READ -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .border(BorderStroke(1.dp, Color(0xFFCCCCCC)), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Pendientes", fontFamily = InterFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                ListBookStatus.DNF -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFF3E0))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "DNF",
                            fontFamily = InterFont,
                            fontSize = 11.sp,
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}




