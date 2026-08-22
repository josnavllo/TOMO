package com.example.proyecto_inter.ui.screens.profile
import androidx.compose.animation.core.*
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.proyecto_inter.ui.theme.LogoGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Estadísticas",
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is StatsUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }

            is StatsUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😔", fontSize = 48.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            state.message,
                            fontFamily = InterFont,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadStats() },
                            colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is StatsUiState.Success -> {
                val data = state.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // ── Título de sección ─────────────────────────────────────
                    item {
                        SectionLabel("RESUMEN GENERAL")
                        Spacer(Modifier.height(12.dp))
                    }

                    // ── 4 tarjetas de estadísticas principales ─────────────────
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.MenuBook,
                                    value = "${data.totalBooksRead}",
                                    label = "Libros leídos",
                                    iconTint = LogoGreen
                                )
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Article,
                                    value = formatNumber(data.totalPagesRead),
                                    label = "Páginas leídas",
                                    iconTint = Color(0xFF7B68EE)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.RateReview,
                                    value = "${data.reviewsCount}",
                                    label = "Reseñas escritas",
                                    iconTint = Color(0xFFE67E22)
                                )
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Star,
                                    value = if (data.avgRating > 0f) "${"%.1f".format(data.avgRating)} ⭐" else "–",
                                    label = "Valoración media",
                                    iconTint = Color(0xFFF1C40F)
                                )
                            }
                        }
                        Spacer(Modifier.height(28.dp))
                    }

                    // ── Gráfico de barras ───────────────────────────────────────
                    item {
                        SectionLabel("LIBROS LEÍDOS POR MES (${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)})")
                        Spacer(Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            if (data.booksPerMonth.all { it == 0 }) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("📚", fontSize = 32.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "Aún sin datos para este año",
                                            fontFamily = InterFont,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            } else {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    BarChart(
                                        values = data.booksPerMonth,
                                        barColor = LogoGreen,
                                        modifier = Modifier.fillMaxWidth().height(160.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(28.dp))
                    }

                    // ── Favoritos ──────────────────────────────────────────────
                    item {
                        SectionLabel("TUS FAVORITOS")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FavoriteCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.Category,
                                label = "Género favorito",
                                value = data.favoriteGenre
                            )
                            FavoriteCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.Person,
                                label = "Autor más leído",
                                value = data.topAuthor
                            )
                        }
                        Spacer(Modifier.height(32.dp))
                    }

                    // ── Pie motivacional ──────────────────────────────────────
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LogoGreen.copy(alpha = 0.12f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📖", fontSize = 32.sp)
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(
                                        "Sigue leyendo",
                                        fontFamily = LoraFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Cada libro que terminas es una nueva perspectiva del mundo.",
                                        fontFamily = InterFont,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = Color.Gray,
        letterSpacing = 1.sp
    )
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = value,
                fontFamily = LoraFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontFamily = InterFont,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FavoriteCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LogoGreen,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                fontFamily = InterFont,
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = LoraFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BarChart(
    values: List<Int>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val months = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
    val maxValue = values.maxOrNull()?.toFloat() ?: 1f
    val safeMax = if (maxValue == 0f) 1f else maxValue

    // Animación de las barras
    var animationPlayed by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = EaseOutCubic),
        label = "barAnimation"
    )
    LaunchedEffect(Unit) { animationPlayed = true }

    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val barColorWithAlpha = barColor

    Column {
        // El canvas para las barras
        Canvas(modifier = modifier.fillMaxWidth()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barAreaHeight = canvasHeight - 28.dp.toPx() // espacio para etiquetas
            val barWidth = (canvasWidth / 12f) * 0.6f
            val gap = canvasWidth / 12f

            values.forEachIndexed { index, value ->
                val barHeight = (value / safeMax) * barAreaHeight * animProgress
                val left = gap * index + (gap - barWidth) / 2f
                val top = barAreaHeight - barHeight

                if (barHeight > 0) {
                    drawRoundRect(
                        color = barColorWithAlpha,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                } else {
                    // Barra mínima de 2dp cuando el valor es 0
                    drawRoundRect(
                        color = barColorWithAlpha.copy(alpha = 0.2f),
                        topLeft = Offset(left, barAreaHeight - 4.dp.toPx()),
                        size = Size(barWidth, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            }
        }

        // Etiquetas de meses debajo
        Row(modifier = Modifier.fillMaxWidth()) {
            months.forEach { month ->
                Text(
                    text = month,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 9.sp,
                    color = textColor,
                    fontFamily = InterFont
                )
            }
        }
    }
}

private fun formatNumber(n: Int): String {
    return when {
        n >= 1_000_000 -> "${"%.1f".format(n / 1_000_000f)}M"
        n >= 1_000 -> "${"%.1f".format(n / 1_000f)}k"
        else -> n.toString()
    }
}


