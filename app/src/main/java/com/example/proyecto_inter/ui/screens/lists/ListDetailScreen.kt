package com.example.proyecto_inter.ui.screens.lists
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.ui.components.navigation.BottomNavBar
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.utils.formatRating

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    navController: NavController,
    listId: String = "",
    viewModel: ListDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    if (uiState is ListDetailUiState.Success) {
                        Text(
                            (uiState as ListDetailUiState.Success).list.name,
                            fontFamily = LoraFont,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp,
                            color      = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "library",
                onNavigate   = { route -> navController.navigate(route) }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is ListDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = LogoGreen) }
            }
            is ListDetailUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { Text(state.message, color = Color.Gray, fontFamily = InterFont) }
            }
            is ListDetailUiState.Success -> {
                val list  = state.list
                val books = if (state.showOnlyOwned) {
                    state.books.filter { it.id in state.ownedBookIds }
                } else {
                    state.books
                }
                val ownedCount = state.books.count { it.id in state.ownedBookIds }

                if (books.isEmpty() && !state.showOnlyOwned) {
                    // Lista vacía
                    Box(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 56.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Esta lista está vacía",
                                fontFamily = LoraFont,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 20.sp,
                                color      = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Añade libros desde su página de detalle",
                                fontFamily = InterFont,
                                fontSize   = 14.sp,
                                color      = Color.Gray
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier       = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            // Cabecera con contador y filtro de poseídos
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${books.size} libro${if (books.size == 1) "" else "s"}",
                                    fontFamily = InterFont,
                                    fontSize   = 13.sp,
                                    color      = Color.Gray
                                )
                                if (ownedCount > 0) {
                                    FilterChip(
                                        selected = state.showOnlyOwned,
                                        onClick  = { viewModel.toggleOwnedFilter() },
                                        label = {
                                            Text(
                                                "📚 Poseo ($ownedCount)",
                                                fontFamily = InterFont,
                                                fontSize = 12.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DarkBlue,
                                            selectedLabelColor     = Color.White
                                        )
                                    )
                                }
                            }
                            if (list.description.isNotBlank()) {
                                Text(
                                    list.description,
                                    fontFamily = InterFont,
                                    fontSize   = 12.sp,
                                    color      = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        if (books.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("📚", fontSize = 40.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "No tienes ninguno de estos libros en tu estantería todavía",
                                            fontFamily = InterFont,
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            items(books, key = { it.id }) { book ->
                                ListDetailBookCard(
                                    book       = book,
                                    canRemove  = !list.isDefault,
                                    isOwned    = book.id in state.ownedBookIds,
                                    userRatingInfo = state.userRatings[book.id],
                                    onNavigate = { navController.navigate("book/${book.id}") },
                                    onRemove   = { viewModel.removeBook(book.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Tarjeta de libro en el detalle de lista ───────────────────────────────────
@Composable
private fun ListDetailBookCard(
    book: Book,
    canRemove: Boolean,
    isOwned: Boolean = false,
    userRatingInfo: Pair<Float, String>?,
    onNavigate: () -> Unit,
    onRemove: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }

    Card(
        onClick   = onNavigate,
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model              = book.coverUrl.ifBlank { null },
                contentDescription = book.title,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier
                    .width(52.dp)
                    .height(76.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    book.title,
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    color      = MaterialTheme.colorScheme.primary,
                    maxLines   = 2
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    book.author,
                    fontFamily = InterFont,
                    fontSize   = 13.sp,
                    color      = Color.Gray
                )
                if (userRatingInfo != null && userRatingInfo.second != "none" && userRatingInfo.first > 0f) {
                    Spacer(modifier = Modifier.height(4.dp))
                    if (userRatingInfo.second == "numeric") {
                        Text(
                            "${(userRatingInfo.first * 2f).formatRating()}/10",
                            fontFamily = InterFont,
                            fontSize   = 12.sp,
                            color      = StarGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            "★ ${userRatingInfo.first.formatRating()}",
                            fontFamily = InterFont,
                            fontSize   = 12.sp,
                            color      = StarGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else if (book.rating > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "★ ${book.rating.formatRating()}",
                        fontFamily = InterFont,
                        fontSize   = 12.sp,
                        color      = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (isOwned) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "📗 En mi estantería",
                        fontFamily = InterFont,
                        fontSize   = 11.sp,
                        color      = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            if (canRemove) {
                IconButton(onClick = { showConfirm = true }) {
                    Icon(Icons.Default.Delete, "Quitar de lista", tint = Color(0xFFCC4444))
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title  = { Text("¿Quitar libro?", fontFamily = LoraFont) },
            text   = { Text("Se quitará \"${book.title}\" de esta lista.", fontFamily = InterFont) },
            confirmButton = {
                TextButton(onClick = { onRemove(); showConfirm = false }) {
                    Text("Quitar", color = Color(0xFFCC4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}




