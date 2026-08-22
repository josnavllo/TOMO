package com.example.proyecto_inter.ui.screens.book
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.data.local.entities.UserEntity
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.Review
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.ui.components.navigation.*
import com.example.proyecto_inter.ui.components.feed.*
import com.example.proyecto_inter.ui.components.profile.*
import com.example.proyecto_inter.ui.components.common.*
import com.example.proyecto_inter.ui.components.book.*
import com.example.proyecto_inter.ui.components.lists.*
import com.example.proyecto_inter.ui.components.library.*
import com.example.proyecto_inter.ui.components.settings.*
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.utils.formatRating
import java.text.SimpleDateFormat
import java.util.*

import com.example.proyecto_inter.ui.screens.lists.BookStatus
import com.example.proyecto_inter.ui.screens.lists.AddToListViewModel
import com.example.proyecto_inter.ui.screens.book.BookDetailViewModel
// ═══════════════════════════════════════════════════════════════════════════════
// PANTALLA
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    navController: NavController,
    bookId: String?,
    viewModel: BookDetailViewModel = hiltViewModel(),
    addToListViewModel: AddToListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(bookId) {
        if (bookId != null) {
            viewModel.loadBook(bookId)
            viewModel.loadReviews(bookId)
            addToListViewModel.loadForBook(bookId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.Share, null, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is BookDetailUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }
            is BookDetailUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = Color.Gray, fontFamily = InterFont)
                }
            }
            is BookDetailUiState.Success -> {
                BookDetailContent(navController, padding, state.book, addToListViewModel, currentUser)
            }
        }
    }
}

@Composable
fun BookDetailContent(
    navController: NavController,
    padding: PaddingValues,
    book: Book,
    addToListViewModel: AddToListViewModel,
    currentUser: UserEntity?,
    bookDetailViewModel: BookDetailViewModel = hiltViewModel()
) {
    var synopsisExpanded by remember { mutableStateOf(false) }
    var showStatusDropdown by remember { mutableStateOf(false) }

    val addUiState by addToListViewModel.uiState.collectAsState()
    val reviews by bookDetailViewModel.reviews.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar estado del libro
    LaunchedEffect(book.id) {
        addToListViewModel.loadForBook(book.id)
        bookDetailViewModel.loadReviews(book.id)
    }

    // Snackbar de mensajes
    LaunchedEffect(addUiState.saveMessage) {
        addUiState.saveMessage?.let {
            snackbarHostState.showSnackbar(it)
            addToListViewModel.clearMessage()
        }
    }

    // Navegar a ReviewScreen cuando proceda
    LaunchedEffect(addUiState.navigateToReview) {
        addUiState.navigateToReview?.let { (bookId, targetListId) ->
            navController.navigate("review/$bookId?targetListId=$targetListId")
            addToListViewModel.clearNavigateToReview()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val numericReviews = reviews.filter { it.ratingMode != "none" && it.rating > 0f }
        val realAverage = if (numericReviews.isNotEmpty()) {
            numericReviews.map { it.rating }.average()
        } else {
            book.rating // fallback to book.rating if no numeric reviews
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {

            // ── 1. HEADER: portada lateral + info ────────────────────────────
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    AsyncImage(
                        model = book.coverUrl.ifBlank { null },
                        contentDescription = "Portada de ${book.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(90.dp)
                            .height(130.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            fontFamily = LoraFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            lineHeight = 28.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = book.author,
                            fontFamily = InterFont,
                            fontSize = 15.sp,
                            color = LogoGreen,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                            modifier = Modifier.clickable {
                                val encodedAuthorName = android.net.Uri.encode(book.author)
                                navController.navigate("author/$encodedAuthorName")
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("★★★★★", color = StarGold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                realAverage.formatRating(),
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── 2. BOTONES DE ACCIÓN ──────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botón dinámico de estado del libro
                    Box(modifier = Modifier.weight(1.6f)) {
                        val (btnLabel, btnColor) = when (addUiState.currentStatus) {
                            BookStatus.NONE    -> "Añadir" to LogoGreen
                            BookStatus.WANT    -> "Pendientes" to Color(0xFF8B9DC3)
                            BookStatus.READING -> "Leyendo" to MaterialTheme.colorScheme.primary
                            BookStatus.READ    -> "Leído" to Color(0xFF5A7D5A)
                            BookStatus.DNF     -> "Abandonados" to Color(0xFFB07070)
                        }
                        Button(
                            onClick = { showStatusDropdown = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(btnLabel, fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
                        }

                        DropdownMenu(
                            expanded = showStatusDropdown,
                            onDismissRequest = { showStatusDropdown = false },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            when (addUiState.currentStatus) {
                                BookStatus.NONE -> {
                                    StatusMenuItem("Pendientes") {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.WANT)
                                        showStatusDropdown = false
                                    }
                                    StatusMenuItem("Leyendo") {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.READING)
                                        showStatusDropdown = false
                                    }
                                    StatusMenuItem("Leído") {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.READ)
                                        showStatusDropdown = false
                                    }
                                }
                                BookStatus.WANT -> {
                                    StatusMenuItem("Empezar a leer") {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.READING)
                                        showStatusDropdown = false
                                    }
                                    StatusMenuItem("Eliminar de Pendientes", isDestructive = true) {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.NONE)
                                        showStatusDropdown = false
                                    }
                                }
                                BookStatus.READING -> {
                                    StatusMenuItem("Marcar como leído") {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.READ)
                                        showStatusDropdown = false
                                    }
                                    StatusMenuItem("Abandonar lectura", isDestructive = true) {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.DNF)
                                        showStatusDropdown = false
                                    }
                                }
                                BookStatus.READ, BookStatus.DNF -> {
                                    StatusMenuItem("Editar reseña") {
                                        navController.navigate("review/${book.id}")
                                        showStatusDropdown = false
                                    }
                                    StatusMenuItem("Eliminar de biblioteca", isDestructive = true) {
                                        addToListViewModel.setBookStatus(book.id, BookStatus.NONE)
                                        showStatusDropdown = false
                                    }
                                }
                            }
                        }
                    }

                    // Botón secundario: Comprar
                    val context = LocalContext.current
                    OutlinedButton(
                        onClick = {
                            val searchUrl = "https://www.google.com/search?q=comprar+${android.net.Uri.encode(book.title)}+${android.net.Uri.encode(book.author)}"
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(searchUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LogoGreen)
                    ) {
                        Text("Comprar", fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = LogoGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, tint = LogoGreen, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // ── 3. SINOPSIS ──────────────────────────────────────────────────
            item {
                Text(
                    "SINOPSIS",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (synopsisExpanded) book.description
                    else book.description.take(300) + if (book.description.length > 300) "…" else "",
                    fontFamily = InterFont,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 23.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (book.description.length > 300) {
                    TextButton(
                        onClick = { synopsisExpanded = !synopsisExpanded },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            if (synopsisExpanded) "Menos información ∧" else "Más información ∨",
                            fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── 4. METADATOS ──────────────────────────────────────────────────
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetadataCell("Publicado originalmente", book.year.takeIf { it.isNotBlank() && it != "0" } ?: "ND", Modifier.weight(1f))
                    MetadataCell("Género", book.genre.takeIf { it.isNotBlank() } ?: "General", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetadataCell("Editorial", book.publisher.takeIf { it.isNotBlank() } ?: "ND", Modifier.weight(1f))
                    MetadataCell("Páginas", if (book.pageCount > 0) "${book.pageCount}" else "ND", Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
                Spacer(modifier = Modifier.height(32.dp))
            }

            // ── 5. RESEÑAS ────────────────────────────────────────────────────
            item {
                Text("Reseñas", fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                    fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))

                RatingSummarySection(
                    ratingText = realAverage.formatRating(),
                    totalCalificaciones = if (numericReviews.isEmpty()) "—" else "${numericReviews.size} valoraciones",
                    reviews = reviews
                )
                Spacer(Modifier.height(12.dp))
            }

            // Reseñas reales
            if (reviews.isNotEmpty()) {
                items(reviews.size) { i ->
                    ReviewCard(review = reviews[i], currentUser = currentUser)
                }
            } else {
                item {
                    Text("Aún no hay reseñas. ¡Sé el primero!",
                        fontFamily = InterFont, fontSize = 14.sp, color = Color.Gray,
                        fontStyle = FontStyle.Italic, modifier = Modifier.padding(bottom = 16.dp))
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }

}


@Composable
private fun ListPickerRow(list: UserList, isIn: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isFavoritos = list.name.equals("favoritos", ignoreCase = true)
        val activeColor = if (isFavoritos) StarGold else LogoGreen

        Checkbox(
            checked  = isIn,
            onCheckedChange = { onToggle() },
            colors   = CheckboxDefaults.colors(checkedColor = activeColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(list.name, fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            val n = list.bookIds.size
            Text("$n libro${if (n == 1) "" else "s"}", fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
        }
        if (isIn) Icon(Icons.Default.Check, null, tint = activeColor, modifier = Modifier.size(18.dp))
    }
}

// ─── StatusMenuItem ────────────────────────────────────────────────────────────
@Composable
fun StatusMenuItem(label: String, isDestructive: Boolean = false, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Text(
                label, fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                color = if (isDestructive) Color(0xFFB07070) else MaterialTheme.colorScheme.primary
            )
        },
        onClick = onClick
    )
}

// ─── ReviewCard ────────────────────────────────────────────────────────────────
@Composable
fun ReviewCard(review: com.example.proyecto_inter.domain.model.Review, currentUser: UserEntity?) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    
    val isCurrentUser = review.userId == "user_default" || review.userId == auth.currentUser?.uid
    val displayUserName = if (isCurrentUser) {
        val dbName = currentUser?.name
        if (!dbName.isNullOrBlank()) dbName else auth.currentUser?.displayName ?: "Yo"
    } else "Usuario"
    
    val avatarUrl = if (isCurrentUser) {
        val dbAvatar = currentUser?.avatarUri
        if (!dbAvatar.isNullOrBlank()) dbAvatar else auth.currentUser?.photoUrl?.toString() ?: ""
    } else ""

    var showSpoiler by remember(review.hasSpoilers) { mutableStateOf(!review.hasSpoilers) }
    
    val actionText = if (review.ratingMode == "none") "dejó una reseña" else "puntuó este libro"
    val timeAgo = review.endDate?.let { dateFormat.format(Date(it)) } ?: "Recientemente"

    FeedPostCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        userName = displayUserName,
        userAvatarUri = avatarUrl,
        actionText = actionText,
        timeAgo = timeAgo,
        likes = "0",
        content = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Puntuación
                if (review.ratingMode != "none" && review.rating > 0f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (review.ratingMode == "numeric") {
                            Text(
                                text = "%.1f/10".format(review.rating * 2f),
                                fontFamily = InterFont, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            repeat(5) { i ->
                                val filled = (i + 1).toFloat() <= review.rating
                                val half   = !filled && (i + 0.5f) < review.rating
                                Box(modifier = Modifier.size(18.dp)) {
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
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "%.1f/5".format(review.rating),
                                fontFamily = InterFont, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (review.hasSpoilers) {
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
                    Spacer(Modifier.height(8.dp))
                } else if (review.hasSpoilers) {
                    // Si no hay puntuación pero sí spoilers, mostrar el badge solo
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
                    Spacer(Modifier.height(8.dp))
                }

                // Texto de reseña
                if (review.reviewText.isNotBlank()) {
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
                        Text(review.reviewText, fontFamily = InterFont, fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary, lineHeight = 21.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Fechas
                val datesText = buildString {
                    review.startDate?.let { append("Inicio: ${dateFormat.format(Date(it))}   ") }
                    review.endDate?.let { append("Fin: ${dateFormat.format(Date(it))}") }
                }
                if (datesText.isNotBlank()) {
                    Text(datesText, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    )
}

// ─── Celda de metadato ────────────────────────────────────────────────────────
@Composable
private fun MetadataCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(bottom = 12.dp)) {
        Text(label, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontFamily = InterFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
    }
}





