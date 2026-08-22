package com.example.proyecto_inter.ui.screens.library

import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inbox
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
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.ui.components.navigation.BottomNavBar
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.utils.formatRating


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Mi Biblioteca",
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Outlined.Search, "Buscar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "library",
                onNavigate   = { route -> navController.navigate(route) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick       = { navController.navigate("user_lists") },
                containerColor = LogoGreen,
                contentColor  = Color.White,
                shape         = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Gestionar listas")
            }
        }
    ) { padding ->

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = LogoGreen) }
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Pestañas de todas las listas ──────────────────────────
            val tabLists = uiState.defaultLists + uiState.customLists
            val selectedIdx = tabLists.indexOfFirst { it.id == uiState.selectedListId }
                .coerceAtLeast(0)

            if (tabLists.isNotEmpty()) {
                SecondaryScrollableTabRow(
                    selectedTabIndex = selectedIdx,
                    containerColor   = MaterialTheme.colorScheme.background,
                    contentColor     = MaterialTheme.colorScheme.primary,
                    edgePadding      = 16.dp,
                    divider          = {}
                ) {
                    tabLists.forEachIndexed { idx, list ->
                        val iconVector = when (list.name.lowercase()) {
                            "leído"        -> Icons.Outlined.CheckCircle
                            "leyendo"      -> Icons.Outlined.MenuBook
                            "pendientes"  -> Icons.Outlined.BookmarkBorder
                            "abandonados" -> Icons.Outlined.Cancel
                            "favoritos"    -> androidx.compose.material.icons.Icons.Default.Star
                            else           -> Icons.Outlined.Folder
                        }
                        val iconTint = if (list.name.lowercase() == "favoritos") com.example.proyecto_inter.ui.theme.StarGold else MaterialTheme.colorScheme.primary
                        Tab(
                            selected = idx == selectedIdx,
                            onClick  = { viewModel.selectList(list.id) },
                            icon     = { Icon(iconVector, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (idx == selectedIdx) iconTint else iconTint.copy(alpha = 0.6f)) },
                            text     = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        list.name,
                                        fontSize   = 12.sp,
                                        fontFamily = InterFont,
                                        fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                                        color      = if (idx == selectedIdx) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                    val n = list.bookIds.size
                                    Text(
                                        "$n",
                                        fontSize   = 11.sp,
                                        fontFamily = InterFont,
                                        color      = if (idx == selectedIdx) LogoGreen else Color.Gray
                                    )
                                }
                            }
                        )
                    }
                }
            }


            val books = uiState.booksInSelectedList
            val ownedCount = books.count { uiState.ownedBookIds.contains(it.id) }
            val displayBooks = if (uiState.showOnlyOwned) books.filter { uiState.ownedBookIds.contains(it.id) } else books

            if (books.isEmpty()) {
                EmptyListContent()
            } else {
                LazyColumn(
                    modifier            = Modifier.fillMaxSize(),
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${displayBooks.size} libro${if (displayBooks.size == 1) "" else "s"}",
                                fontFamily = InterFont,
                                fontSize   = 13.sp,
                                color      = Color.Gray
                            )
                            Spacer(Modifier.weight(1f))
                            if (ownedCount > 0) {
                                FilterChip(
                                    selected = uiState.showOnlyOwned,
                                    onClick = { viewModel.toggleOwnedFilter() },
                                    label = { Text("📚 Poseo ($ownedCount)", fontFamily = InterFont, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DarkBlue,
                                        selectedLabelColor     = Color.White
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    items(displayBooks, key = { it.id }) { book ->
                        LibraryBookRow(
                            book    = book,
                            ownsBook = uiState.ownedBookIds.contains(book.id),
                            userRatingInfo = uiState.userRatings[book.id],
                            onClick = { navController.navigate("book/${book.id}") }
                        )
                    }
                }
            }
        }
    }
}



// ── Fila de libro en la biblioteca ────────────────────────────────────────────
@Composable
private fun LibraryBookRow(book: Book, ownsBook: Boolean, userRatingInfo: Pair<Float, String>?, onClick: () -> Unit) {
    Card(
        onClick   = onClick,
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Portada
            AsyncImage(
                model              = book.coverUrl.ifBlank { null },
                contentDescription = book.title,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier
                    .width(50.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    book.title,
                    fontFamily  = LoraFont,
                    fontWeight  = FontWeight.Bold,
                    fontSize    = 15.sp,
                    color       = MaterialTheme.colorScheme.primary,
                    maxLines    = 2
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
                if (ownsBook) {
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
        }
    }
}

// ── Estado vacío ──────────────────────────────────────────────────────────────
@Composable
private fun EmptyListContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.Inbox,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = Color.Gray
            )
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
}





