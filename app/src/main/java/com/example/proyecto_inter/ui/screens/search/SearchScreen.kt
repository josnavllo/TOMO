package com.example.proyecto_inter.ui.screens.search
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.proyecto_inter.ui.components.common.AvatarImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.ui.components.navigation.*
import com.example.proyecto_inter.ui.components.feed.*
import com.example.proyecto_inter.ui.components.profile.*
import com.example.proyecto_inter.ui.components.common.*
import com.example.proyecto_inter.ui.components.book.*
import com.example.proyecto_inter.ui.components.lists.*
import com.example.proyecto_inter.ui.components.library.*
import com.example.proyecto_inter.ui.components.settings.*
import com.example.proyecto_inter.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsState()
    val searchMode by viewModel.searchMode.collectAsState()
    val searchResult by viewModel.searchResult.collectAsState()
    val trendingBooks by viewModel.trendingBooks.collectAsState()

    // Estado local puro: sin LaunchedEffect, sin StateFlow.
    // Así el IME puede componer acentos y ñ sin interrupciones.
    var localQuery by remember { mutableStateOf("") }

    val popularGenres = listOf("Ficción", "No ficción", "Fantasía", "Clásicos", "Misterio", "Romance", "Ciencia Ficción", "Historia")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                currentRoute = "search",
                onNavigate = { route -> navController.navigate(route) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            // Título
            item {
                Text(
                    text = "Búsqueda",
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            // Barra de búsqueda
            item {
                OutlinedTextField(
                    value = localQuery,
                    onValueChange = { newText ->
                        localQuery = newText
                        viewModel.onQueryChanged(newText)
                    },
                    placeholder = { Text(if (searchMode == 0) "Buscar libros, autores..." else "Buscar usuarios...", color = Color.Gray) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 1,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                FeedTabRow(
                    tabs = listOf("Libros", "Usuarios"),
                    selectedIndex = searchMode,
                    onTabSelected = { viewModel.onSearchModeChanged(it) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── Zona dinámica según el estado de la búsqueda ─────────────────
            when (val result = searchResult) {

                // Sin búsqueda activa → mostrar géneros y trending
                is SearchUiResult.Idle -> {
                    item {
                        Text(
                            "Géneros populares",
                            fontFamily = LoraFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(16.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(popularGenres) { genre -> GenreTag(genre) }
                        }
                        Spacer(Modifier.height(32.dp))
                    }

                    if (trendingBooks.isNotEmpty()) {
                        item {
                            Text(
                                "Tendencias ahora",
                                fontFamily = LoraFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        items(trendingBooks.take(10)) { book ->
                            SearchBookRow(book = book, onClick = {
                                navController.navigate("book/${book.id}")
                            })
                        }
                    }
                }

                // Cargando
                is SearchUiResult.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = LogoGreen)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    if (searchMode == 0) "Buscando en millones de libros..." else "Buscando usuarios...",
                                    color = Color.Gray,
                                    fontFamily = InterFont,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Resultados obtenidos (Libros)
                is SearchUiResult.SuccessBooks -> {
                    if (result.books.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("📭", fontSize = 48.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "No encontramos resultados para \"$query\"",
                                        color = Color.Gray,
                                        fontFamily = InterFont,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                "${result.books.size} resultados para \"$query\"",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                        items(result.books) { book ->
                            SearchBookRow(book = book, onClick = {
                                navController.navigate("book/${book.id}")
                            })
                        }
                    }
                }

                // Resultados obtenidos (Usuarios)
                is SearchUiResult.SuccessUsers -> {
                    if (result.users.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("📭", fontSize = 48.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "No encontramos usuarios para \"$query\"",
                                        color = Color.Gray,
                                        fontFamily = InterFont,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                "${result.users.size} usuarios encontrados",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                        items(result.users) { user ->
                            SearchUserRow(user = user, onClick = {
                                navController.navigate("publicProfile/${user.id}")
                            })
                        }
                    }
                }

                // Error de red
                is SearchUiResult.Error -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("⚠️", fontSize = 40.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    result.message,
                                    color = Color.Gray,
                                    fontFamily = InterFont,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.performSearch(query) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)
                                ) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/**
 * Fila compacta para mostrar un libro en los resultados de búsqueda.
 * Portada (Coil) + Título + Autor + Género + Rating
 */
@Composable
private fun SearchBookRow(book: Book, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Portada con Coil
        AsyncImage(
            model = book.coverUrl.ifBlank { null },
            contentDescription = "Portada de ${book.title}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 56.dp, height = 80.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = book.title,
                fontFamily = LoraFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = book.author,
                fontFamily = InterFont,
                fontSize = 13.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (book.genre.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = book.genre,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = LogoGreen,
                )
            }
        }

        if (book.rating > 0.0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⭐", fontSize = 14.sp)
                Text(
                    text = String.format("%.1f", book.rating),
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
}

/**
 * Fila compacta para mostrar un usuario en los resultados de búsqueda.
 */
@Composable
private fun SearchUserRow(user: com.example.proyecto_inter.domain.model.User, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar
        AvatarImage(
            avatarUri = user.profileImageUrl,
            name = user.name.ifBlank { user.username.removePrefix("@") },
            size = 48.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.name.ifBlank { "Lector sin nombre" },
                fontFamily = LoraFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (user.username.startsWith("@")) user.username else "@${user.username}",
                fontFamily = InterFont,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
}






