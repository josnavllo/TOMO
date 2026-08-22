package com.example.proyecto_inter.ui.screens.profile
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.proyecto_inter.domain.model.ReadingChallenge
import com.example.proyecto_inter.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    navController: NavController,
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Retos de Lectura", fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is ChallengeUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }
            is ChallengeUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = Color.Gray)
                }
            }
            is ChallengeUiState.Success -> {
                var showEditDialog by remember { mutableStateOf(false) }

                if (state.challenge == null) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.TrackChanges,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = Color.Gray
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Aún no tienes reto para $currentYear", fontFamily = LoraFont,
                                fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("Establece una meta de libros a leer este año",
                                fontFamily = InterFont, fontSize = 14.sp, color = Color.Gray)
                            Spacer(Modifier.height(24.dp))
                            Button(
                                onClick = { showEditDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = LogoGreen),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text("Crear reto anual", color = Color.White, fontFamily = InterFont, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                ChallengeCard(
                                    challenge = state.challenge,
                                    isCurrentYear = true,
                                    onDelete = { viewModel.deleteChallenge() }
                                )
                                Spacer(Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { showEditDialog = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                                ) {
                                    Text("Modificar meta", fontFamily = InterFont)
                                }
                                Spacer(Modifier.height(24.dp))
                                if (state.readBooks.isNotEmpty()) {
                                    Text(
                                        "Tus lecturas de $currentYear",
                                        fontFamily = LoraFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.align(Alignment.Start)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                        
                        items(state.readBooks.size) { index ->
                            val book = state.readBooks[index]
                            coil.compose.AsyncImage(
                                model = book.coverUrl,
                                contentDescription = book.title,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(0.66f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { navController.navigate("book/${book.id}") }
                            )
                        }
                    }
                }

                if (showEditDialog) {
                    EditChallengeDialog(
                        onDismiss = { showEditDialog = false },
                        onSave = { target ->
                            viewModel.saveChallenge(target)
                            showEditDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengeCard(
    challenge: ReadingChallenge,
    isCurrentYear: Boolean,
    onDelete: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }
    val progress = if (challenge.targetBooks > 0)
        challenge.completedBooks.toFloat() / challenge.targetBooks else 0f
    val completed = challenge.completedBooks >= challenge.targetBooks && challenge.targetBooks > 0

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (completed) LogoGreen.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Reto ${challenge.year}",
                            fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = MaterialTheme.colorScheme.primary
                        )
                        if (isCurrentYear) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = LogoGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("activo", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp, color = LogoGreen, fontFamily = InterFont,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                        if (completed) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color(0xFFF1C40F)
                            )
                        }
                    }
                    Text(
                        "${challenge.completedBooks} / ${challenge.targetBooks} libros leídos",
                        fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray
                    )
                }
                IconButton(onClick = { showConfirm = true }) {
                    Icon(Icons.Default.Delete, "Eliminar reto", tint = Color(0xFFCC4444))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Barra de progreso
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                color    = if (completed) Color(0xFF27AE60) else LogoGreen,
                trackColor = Color(0xFFE8F5EE)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${(progress * 100).toInt()}%",
                fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray,
                modifier = Modifier.align(Alignment.End)
            )

            // Controles solo para el reto activo
            if (completed) {
                Spacer(Modifier.height(8.dp))
                Text("¡Reto completado!", fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold, color = Color(0xFF27AE60),
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title  = { Text("¿Eliminar reto?", fontFamily = LoraFont) },
            text   = { Text("Se eliminará el reto del año ${challenge.year}.", fontFamily = InterFont) },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirm = false }) {
                    Text("Eliminar", color = Color(0xFFCC4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun EditChallengeDialog(
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Meta anual", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column {
                Text("¿Cuántos libros quieres leer este año?", fontFamily = InterFont, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) text = it },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    singleLine = true,
                    placeholder = { Text("Ej. 20") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    text.toIntOrNull()?.let {
                        if (it > 0) onSave(it)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)
            ) {
                Text("Guardar", fontFamily = InterFont, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray, fontFamily = InterFont)
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
}



