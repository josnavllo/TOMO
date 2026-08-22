package com.example.proyecto_inter.ui.components.library

import androidx.compose.foundation.BorderStroke
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

// ─── COMPONENTE 1: PESTAÑAS CON CONTADOR ─────────────────────────────────────
@Composable
fun LibraryTabs(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    ScrollableTabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.primary,
        edgePadding = 24.dp,
        indicator = { tabPositions ->
            if (selectedTabIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = LogoGreen
                )
            }
        },
        divider = { HorizontalDivider(color = Color(0xFFE0E0E0)) }
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTabIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        fontFamily = InterFont,
                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTabIndex == index) LogoGreen else Color.Gray,
                        fontSize = 14.sp
                    )
                }
            )
        }
    }
}

// ─── COMPONENTE 2: TARJETA "LECTURA ACTUAL" ──────────────────────────────────

/**
 * Tarjeta de lectura en curso. Muestra portada, título, autor y barra de progreso.
 * TODO: Reemplazar los parámetros con datos del ViewModel cuando la BD esté lista.
 */
@Composable
fun CurrentReadingCard(
    title: String,
    author: String,
    /** Color de placeholder de portada. TODO: reemplazar con imagen real */
    coverColor: Color = Color(0xFF5C4A3A),
    currentPage: Int,
    totalPages: Int,
    progress: Float,    // 0.0 – 1.0
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Portada placeholder
            Box(
                modifier = Modifier
                    .width(62.dp)
                    .height(95.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(coverColor)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(author, fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = LogoGreen,
                    trackColor = Color(0xFFE0E0E0)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Página $currentPage",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        "${(progress * 100).toInt()}%",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ─── COMPONENTE 3: CHIPS DE FILTRO SCROLLABLES ───────────────────────────────

/**
 * Fila de chips de filtro para la biblioteca (Todos / Ficción / No Ficción / …).
 * El chip activo tiene fondo [MaterialTheme.colorScheme.primary]; los inactivos son transparentes con borde suave.
 * TODO: Los filtros y sus conteos vendrán del ViewModel cuando la BD esté lista.
 *
 * @param filters Lista de pares (etiqueta, conteo), p.ej. [("Todos", 142), ("Ficción", 86)]
 */
@Composable
fun LibraryFilterChips(
    filters: List<Pair<String, Int>>,
    selectedIndex: Int,
    onFilterSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEachIndexed { index, (label, count) ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .then(
                        if (!selected) Modifier.then(
                            Modifier.clip(RoundedCornerShape(50))
                        ) else Modifier
                    )
                    .clickable { onFilterSelected(index) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (count > 0) "$label $count" else label,
                    fontFamily = InterFont,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = if (selected) Color.White else Color.Gray
                )
            }
        }
    }
}

// ─── COMPONENTE 4: ÍTEM DE CUADRÍCULA ────────────────────────────────────────
@Composable
fun LibraryGridItem(
    title: String,
    author: String,
    rating: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.65f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            fontFamily = LoraFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = author,
            fontFamily = InterFont,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (rating.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "★", color = StarGold, fontSize = 10.sp)
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = rating,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}



