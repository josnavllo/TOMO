package com.example.proyecto_inter.ui.screens.author

import android.net.Uri
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.domain.model.Author
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.ui.components.navigation.*
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.utils.formatRating
import com.example.proyecto_inter.ui.components.feed.*
import com.example.proyecto_inter.ui.components.profile.*
import com.example.proyecto_inter.ui.components.common.*
import com.example.proyecto_inter.ui.components.book.*
import com.example.proyecto_inter.ui.components.lists.*
import com.example.proyecto_inter.ui.components.library.*
import com.example.proyecto_inter.ui.components.settings.*
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

// ═══════════════════════════════════════════════════════════════════════════════
// PANTALLA DE AUTOR (Conectada a ViewModel)
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorScreen(
    navController: NavController,
    authorId: String?, // Este parámetro ahora trae el nombre del autor codificado en la ruta
    viewModel: AuthorViewModel = hiltViewModel()
) {
    // Observación reactiva del estado emitido por el ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Disparador de la petición de datos al componerse la pantalla
    LaunchedEffect(authorId) {
        authorId?.let { encodedName ->
            val decodedAuthorName = Uri.decode(encodedName)
            viewModel.loadAuthor(decodedAuthorName)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "PERFIL DE AUTOR",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        letterSpacing = 1.5.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.Share, null, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        // Renderizado condicional basado en la máquina de estados
        when (val state = uiState) {
            is AuthorUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }
            is AuthorUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = Color.Gray, fontFamily = InterFont)
                }
            }
            is AuthorUiState.Success -> {
                // Pasamos el modelo de dominio real a la vista
                AuthorContent(navController, padding, state.author, state.books, state.isFollowing) {
                    viewModel.toggleFollow(state.author.name)
                }
            }
        }
    }
}

@Composable
private fun AuthorContent(
    navController: NavController,
    padding: PaddingValues,
    author: Author, // Modelo de dominio real
    books: List<Book>,
    isFollowing: Boolean,
    onFollowClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ── 1. FOTO + NOMBRE + UBICACIÓN ──────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(12.dp))

            AsyncImage(
                model = author.profileImageUrl.ifBlank { null },
                contentDescription = "Fotografía de ${author.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6B8E78))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Enlazado al nombre real de la BD
            Text(
                text = author.name,
                fontFamily = LoraFont,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("📍", fontSize = 13.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    author.location, // Enlazado a la BD
                    fontFamily = InterFont,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("•", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${author.booksCount} Obras", // Enlazado a la BD
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // ── 2. BOTÓN: SEGUIR AUTOR ───────────────────────────────────────
        item {
            Button(
                onClick = onFollowClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else LogoGreen,
                    contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Outlined.PersonAdd, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isFollowing) "Siguiendo" else "Seguir autor",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // ── 3. ESTADÍSTICAS CON SEPARADORES ──────────────────────────────
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthorStatItem(author.readersCount, "LECTORES")

                Box(modifier = Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.surfaceVariant))

                AuthorStatItem(author.rating.formatRating(), "PUNTUACIÓN")

                Box(modifier = Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.surfaceVariant))

                AuthorStatItem(author.reviewsCount, "RESEÑAS")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }

        // ── 4. BIOGRAFÍA ──────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(24.dp))
            ExpandableBiography(bio = author.bio)
            Spacer(modifier = Modifier.height(32.dp))
        }

        // ── 5. OBRAS DESTACADAS ───────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "OBRAS DESTACADAS",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    letterSpacing = 1.5.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Renderizado dinámico de la colección de libros proveniente del DTO
        if (books.isEmpty()) {
            item {
                Text(
                    "No se encontraron obras para este autor.",
                    fontFamily = InterFont,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        } else {
            items(books) { book ->
                AuthorBookListItem(
                    title = book.title,
                    yearAndGenre = "${book.year.takeIf { it.isNotBlank() } ?: "ND"} • ${book.genre.takeIf { it.isNotBlank() } ?: "General"}",
                    ratingInfo = String.format("%.1f", book.rating),
                    coverUrl = book.coverUrl,
                    onClick = { navController.navigate("book/${book.id}") }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
fun ExpandableBiography(bio: String) {
    var isExpanded by remember { mutableStateOf(false) }
    // Guardamos si el texto es suficientemente largo para necesitar el botón.
    // Lo inicializamos como false pero lo actualizamos con onTextLayout.
    var needsExpansion by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "BIOGRAFÍA",
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.Gray,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Cuando está expandido mostramos todo el texto sin límite
        if (isExpanded) {
            Text(
                text = bio,
                fontFamily = InterFont,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 23.sp
            )
        } else {
            // Cuando está colapsado, limitamos a 5 líneas y detectamos si hay overflow
            Text(
                text = bio,
                fontFamily = InterFont,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 23.sp,
                maxLines = 5,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (result.hasVisualOverflow) {
                        needsExpansion = true
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // El botón aparece si hay overflow detectado, o si ya está expandido para poder cerrarlo
        if (needsExpansion || isExpanded) {
            Text(
                text = if (isExpanded) "Ocultar biografía ∧" else "Leer biografía completa >",
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = LogoGreen,
                modifier = Modifier
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp)
            )
        }
    }
}




