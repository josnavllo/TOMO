package com.example.proyecto_inter.ui.screens.lists
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListsScreen(
    navController: NavController,
    viewModel: UserListsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Listas",
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = LogoGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Nueva lista")
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is UserListsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }
            is UserListsUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = Color.Gray, fontFamily = InterFont)
                }
            }
            is UserListsUiState.Success -> {
                if (state.lists.isEmpty()) {
                    EmptyListsPlaceholder(modifier = Modifier.padding(padding))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(state.lists, key = { it.id }) { userList ->
                            UserListCard(
                                userList   = userList,
                                onClick    = { navController.navigate("list_detail/${userList.id}") },
                                onDelete   = { viewModel.deleteList(userList.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateListDialog(
            onDismiss = { showCreateDialog = false },
            onCreate  = { name, desc ->
                viewModel.createList(name, desc)
                showCreateDialog = false
            }
        )
    }
}

// ── Tarjeta de lista ──────────────────────────────────────────────────────────
@Composable
fun UserListCard(userList: UserList, onClick: () -> Unit, onDelete: () -> Unit) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    val iconVector = when (userList.name.lowercase()) {
        "leído"        -> Icons.Outlined.CheckCircle
        "leyendo"      -> Icons.Outlined.MenuBook
        "pendientes"  -> Icons.Outlined.BookmarkBorder
        "abandonados" -> Icons.Outlined.Cancel
        "favoritos"    -> Icons.Filled.Star
        else           -> Icons.Outlined.Folder
    }
    
    val iconTint = if (userList.name.lowercase() == "favoritos") com.example.proyecto_inter.ui.theme.StarGold else MaterialTheme.colorScheme.primary

    Card(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (userList.isDefault) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (userList.isDefault) LogoGreen.copy(alpha = 0.2f)
                        else LogoGreen.copy(alpha = 0.12f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconVector, contentDescription = null, tint = iconTint)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        userList.name,
                        fontFamily  = InterFont,
                        fontWeight  = FontWeight.SemiBold,
                        fontSize    = 16.sp,
                        color       = MaterialTheme.colorScheme.primary
                    )
                    if (userList.isDefault) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = LogoGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "predeterminada",
                                modifier   = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                fontSize   = 10.sp,
                                color      = LogoGreen,
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                val bookCount = userList.bookIds.size
                Text(
                    if (bookCount == 0) "Sin libros" else "$bookCount libro${if (bookCount == 1) "" else "s"}",
                    fontFamily = InterFont,
                    fontSize   = 13.sp,
                    color      = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (userList.description.isNotBlank()) {
                    Text(
                        userList.description,
                        fontFamily = InterFont,
                        fontSize   = 12.sp,
                        color      = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines   = 1
                    )
                }
            }
            // Solo mostrar el botón eliminar en listas personales
            if (!userList.isDefault) {
                IconButton(onClick = { showConfirmDelete = true }) {
                    Icon(Icons.Default.Delete, "Eliminar lista", tint = Color(0xFFCC4444))
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title   = { Text("¿Eliminar lista?", fontFamily = LoraFont) },
            text    = { Text("Se eliminará \"${userList.name}\" permanentemente.", fontFamily = InterFont) },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirmDelete = false }) {
                    Text("Eliminar", color = Color(0xFFCC4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ── Diálogo crear nueva lista ─────────────────────────────────────────────────
@Composable
fun CreateListDialog(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text("Nueva lista", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value          = name,
                    onValueChange  = { name = it },
                    label          = { Text("Nombre de la lista") },
                    singleLine     = true,
                    modifier       = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences
                    )
                )
                OutlinedTextField(
                    value          = description,
                    onValueChange  = { description = it },
                    label          = { Text("Descripción (opcional)") },
                    maxLines       = 3,
                    modifier       = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick  = { if (name.isNotBlank()) onCreate(name, description) },
                enabled  = name.isNotBlank(),
                colors   = ButtonDefaults.buttonColors(containerColor = LogoGreen)
            ) { Text("Crear") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// ── Placeholder vacío ─────────────────────────────────────────────────────────
@Composable
fun EmptyListsPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.List,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Aún no tienes listas",
                fontFamily  = LoraFont,
                fontWeight  = FontWeight.Bold,
                fontSize    = 20.sp,
                color       = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Pulsa el botón + para crear tu primera lista",
                fontFamily = InterFont,
                fontSize   = 14.sp,
                color      = Color.Gray
            )
        }
    }
}




