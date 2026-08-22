package com.example.proyecto_inter.ui.screens.book
import android.app.DatePickerDialog
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.utils.formatRating
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    navController: NavController,
    bookId: String?,
    viewModel: ReviewViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // â”€â”€ Estado local del formulario â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    var ratingMode by remember { mutableStateOf("stars") }        // "stars" | "numeric" | "none"
    var starRating by remember { mutableStateOf(0f) }             // 0.0 a 5.0
    var numericRating by remember { mutableStateOf(5f) }          // 0.0 a 10.0
    var reviewText by remember { mutableStateOf("") }
    var hasSpoilers by remember { mutableStateOf(false) }
    var ownsBook by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedCustomLists by remember { mutableStateOf(setOf<String>()) }

    // Cargar datos existentes cuando el estado esté listo
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            state.existingReview?.let { r ->
                ratingMode = r.ratingMode
                starRating = r.rating
                numericRating = if (r.ratingMode == "numeric") r.rating * 2f else 5f
                reviewText = r.reviewText
                hasSpoilers = r.hasSpoilers
                ownsBook = r.ownsBook
                endDate = r.endDate ?: System.currentTimeMillis()
            }
            startDate = state.startDate
            endDate = state.endDate
        }
    }

    // Navegar atrás al guardar
    LaunchedEffect(state.savedOk) {
        if (state.savedOk) {
            Toast.makeText(context, "Reseña guardada", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    LaunchedEffect(state.errorMsg) {
        state.errorMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    fun showDatePicker(initial: Long, onPick: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = initial }
        DatePickerDialog(context, { _, y, m, d ->
            val picked = Calendar.getInstance().apply { set(y, m, d) }.timeInMillis
            onPick(picked)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (state.existingReview != null) "Editar reseña" else "Añadir reseña",
                        fontFamily = InterFont, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // â”€â”€ 1. Cabecera del libro â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            state.book?.let { book ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = book.title,
                        modifier = Modifier.width(56.dp).height(84.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(book.title, fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        Text(book.author, fontFamily = InterFont, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (book.year.isNotBlank() && book.year != "0") {
                            Text(book.year, fontFamily = InterFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(24.dp))

            // ── 2. Sistema de puntuación ──────────────────────────────────────
            Text("PUNTUACIÓN", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))

            // Selector de modo
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RatingModeChip("Estrellas", ratingMode == "stars") { ratingMode = "stars" }
                RatingModeChip("Numérico", ratingMode == "numeric") { ratingMode = "numeric" }
                RatingModeChip("Sin nota", ratingMode == "none") { ratingMode = "none" }
            }

            Spacer(Modifier.height(16.dp))

            when (ratingMode) {
                "stars" -> {
                    HalfStarRating(
                        rating = starRating,
                        onRatingChange = { starRating = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = starRatingLabel(starRating),
                        fontFamily = InterFont, fontSize = 14.sp,
                        color = StarGold, fontWeight = FontWeight.Medium
                    )
                }
                "numeric" -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        // Color por tramos usando tokens del tema
                        val sliderColor = when {
                            numericRating == 0f  -> MaterialTheme.colorScheme.onSurfaceVariant  // gris oscuro
                            numericRating >= 9f  -> StarGold                                    // dorado
                            numericRating >= 7f  -> LogoGreen                                   // verde claro
                            numericRating >= 5f  -> TextGreen                                   // verde oscuro
                            else                 -> DarkBlue                                    // azul oscuro del tema (< 5)
                        }
                        Box(
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(sliderColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                // Mostrar entero cuando sea exacto (8.0 → "8", 8.5 → "8.5")
                                text = numericRating.formatRating(),
                                color = Color.White, fontFamily = LoraFont,
                                fontSize = 22.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Slider(
                            value = numericRating,
                            // Redondeo a medios SIN perder enteros: round(x*2)/2
                            onValueChange = { raw ->
                                numericRating = (kotlin.math.round(raw * 2).toFloat()) / 2f
                            },
                            valueRange = 0f..10f,
                            steps = 19,   // 0, 0.5, 1.0 … 10.0  →  21 posiciones
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = sliderColor,
                                activeTrackColor = sliderColor,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("/ 10", fontFamily = InterFont, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(numericRatingLabel(numericRating), fontFamily = InterFont,
                        fontSize = 14.sp, color = StarGold, fontWeight = FontWeight.Medium)
                }
                "none" -> {
                    Text("Sin puntuación para este libro.", fontFamily = InterFont,
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontStyle = FontStyle.Italic)
                }
            }

            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(20.dp))

            // ── 3. ¿Poseo este libro? ──────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Lo tengo en mi estantería", fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Poseo una copia física o digital", fontFamily = InterFont,
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = ownsBook, onCheckedChange = { ownsBook = it }
                )
            }

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(20.dp))

            // ── 4. Fechas de lectura ──────────────────────────────────────
            Text("FECHAS DE LECTURA", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Inicio", fontFamily = InterFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = startDate?.let { dateFormat.format(Date(it)) } ?: "No registrada",
                        fontFamily = InterFont, fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp, color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDatePicker(startDate ?: System.currentTimeMillis()) { startDate = it } }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cambiar", fontFamily = InterFont, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Fin", fontFamily = InterFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = dateFormat.format(Date(endDate)),
                        fontFamily = InterFont, fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp, color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDatePicker(endDate) { endDate = it } }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cambiar", fontFamily = InterFont, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(20.dp))

            // ── 5. Reseña escrita ──────────────────────────────────────────────
            Text("RESEÑA", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = reviewText,
                onValueChange = { if (it.length <= 2000) reviewText = it },
                placeholder = { Text("Escribe tu opinión sobre este libro...",
                    fontFamily = InterFont, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().height(160.dp),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                textStyle = LocalTextStyle.current.copy(fontFamily = InterFont)
            )
            Text(
                text = "${reviewText.length}/2000",
                fontFamily = InterFont, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Switch spoilers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Contiene spoilers", fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Se ocultará en feeds públicos", fontFamily = InterFont,
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = hasSpoilers, onCheckedChange = { hasSpoilers = it }
                )
            }

            // â”€â”€ 6. Listas personalizadas (solo si existen) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            val customLists = state.customLists
            if (customLists.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(20.dp))

                Text("AÑADIR A MIS LISTAS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
                Text("El libro se añadirá también a estas listas personalizadas.",
                    fontFamily = InterFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))

                customLists.forEach { list ->
                    CustomListCheckRow(
                        list = list,
                        isChecked = list.id in selectedCustomLists,
                        onToggle = {
                            selectedCustomLists = if (list.id in selectedCustomLists)
                                selectedCustomLists - list.id
                            else
                                selectedCustomLists + list.id
                        }
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // â”€â”€ 7. Botones â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            val finalRating = when (ratingMode) {
                "stars"   -> starRating
                "numeric" -> numericRating / 2f   // 0â€“10 â†’ 0â€“5 para uniformidad
                else      -> 0f
            }

            Button(
                onClick = {
                    viewModel.saveReview(
                        rating = finalRating, ratingMode = ratingMode, reviewText = reviewText,
                        hasSpoilers = hasSpoilers, ownsBook = ownsBook,
                        startDate = startDate, endDate = endDate,
                        selectedCustomListIds = selectedCustomLists
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LogoGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publicar", fontFamily = InterFont,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// â”€â”€ Componentes auxiliares â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun RatingModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, label = "chip")
    val textColor by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, label = "chipText")
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        onClick = onClick,
        tonalElevation = if (selected) 0.dp else 1.dp
    ) {
        Text(
            text = label, fontFamily = InterFont, fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold, color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

/**
 * Componente de 5 estrellas con soporte de medias estrella.
 * Al tocar en la mitad izquierda de una estrella = media estrella.
 * Al tocar en la mitad derecha = estrella completa.
 */
@Composable
private fun HalfStarRating(rating: Float, onRatingChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            val starValue = i.toFloat()
            val halfValue = i - 0.5f

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .padding(end = 2.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            // Si el toque es en la mitad izquierda â†’ media estrella
                            val newRating = if (offset.x < size.width / 2f) halfValue else starValue
                            onRatingChange(newRating)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Estrella de fondo (vacía)
                Icon(Icons.Outlined.StarOutline, null,
                    tint = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.fillMaxSize())

                // Estrella llena o media llena encima
                if (rating >= starValue) {
                    Icon(Icons.Filled.Star, null,
                        tint = StarGold, modifier = Modifier.fillMaxSize())
                } else if (rating >= halfValue) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Outlined.StarOutline, null,
                            tint = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.fillMaxSize())
                        Icon(Icons.AutoMirrored.Filled.StarHalf, null,
                            tint = StarGold, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))
        if (rating > 0f) {
            Text(rating.formatRating(), fontFamily = LoraFont, fontSize = 18.sp,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CustomListCheckRow(list: UserList, isChecked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isFavoritos = list.name.equals("favoritos", ignoreCase = true)
        val activeColor = if (isFavoritos) StarGold else LogoGreen
        
        Checkbox(
            checked = isChecked, onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = activeColor)
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(list.name, fontFamily = InterFont, fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            val n = list.bookIds.size
            Text("$n libro${if (n == 1) "" else "s"}", fontFamily = InterFont,
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (isChecked) Icon(Icons.Default.Check, null, tint = activeColor, modifier = Modifier.size(18.dp))
    }
}

private fun starRatingLabel(rating: Float) = when {
    rating == 0f   -> "Toca para valorar"
    rating <= 1f   -> "No me gustó"
    rating <= 2f   -> "Regular"
    rating <= 3f   -> "Bueno"
    rating <= 4f   -> "Muy bueno"
    else           -> "¡Me encantó!"
}

private fun numericRatingLabel(rating: Float) = when {
    rating == 0f  -> "Sin puntuación"
    rating < 3f   -> "No me gustó"
    rating < 5f   -> "Regular"
    rating < 7f   -> "Bueno"
    rating < 9f   -> "Muy bueno"
    else          -> "¡Obra maestra!"
}



