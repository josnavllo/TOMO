package com.example.proyecto_inter.ui.screens.profile
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import com.example.proyecto_inter.ui.components.common.AvatarImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.ui.components.navigation.BottomNavBar
import com.example.proyecto_inter.ui.components.feed.FeedPostCard
import com.example.proyecto_inter.ui.components.feed.PostContentReview
import com.example.proyecto_inter.ui.components.feed.PostContentWantToRead
import com.example.proyecto_inter.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState     by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val editOpen    by viewModel.editDialogOpen.collectAsState()
    val followsDialogMode by viewModel.followsDialogMode.collectAsState()
    val followsList by viewModel.followsList.collectAsState()
    val isLoadingFollows by viewModel.isLoadingFollows.collectAsState()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.loadProfile()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Ignore if the provider doesn't support persistable permissions
            }
            viewModel.saveAvatarUri(uri.toString())
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Perfil", fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                        fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                },
                actions = {
                    IconButton(onClick = { navController.navigate("stats") }) {
                        Icon(Icons.Outlined.BarChart, "Estadísticas", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.openEditDialog() }) {
                        Icon(Icons.Outlined.Edit, "Editar perfil", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Outlined.Settings, "Ajustes", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            BottomNavBar(currentRoute = "profile",
                onNavigate = { navController.navigate(it) })
        }
    ) { padding ->
        when (val state = uiState) {
            is ProfileUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LogoGreen)
                }
            }
            is ProfileUiState.Success -> {
                val data = state.data
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadProfile(forceRefresh = true) },
                    modifier = Modifier.fillMaxSize().padding(padding)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                    // ── Avatar + stats ────────────────────────────────────────
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Avatar (iniciales o foto)
                                AvatarImage(
                                    avatarUri = data.avatarUri,
                                    name = data.name.ifBlank { data.username.removePrefix("@") },
                                    size = 100.dp,
                                    onClick = {
                                        galleryLauncher.launch(
                                            androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                )
                                
                                Spacer(Modifier.width(24.dp))
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(data.name, fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                                    val displayUsername = if (data.username.startsWith("@")) data.username else "@${data.username}"
                                    Text(displayUsername, fontFamily = InterFont, fontSize = 14.sp, color = Color.Gray)
                                    if (data.location.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.LocationOn, null, tint = Color.Gray,
                                                modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(data.location, fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                            
                            if (data.bio.isNotBlank()) {
                                Spacer(Modifier.height(16.dp))
                                Text(data.bio, fontFamily = InterFont, fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                            }
                            
                            Spacer(Modifier.height(24.dp))
                            // Stats row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatBox("Leídos",     "${data.readBooksCount}")
                                VerticalDivider(modifier = Modifier.height(40.dp), color = MaterialTheme.colorScheme.outline)
                                StatBox("Seguidores", "${data.followersCount}", onClick = { viewModel.openFollowsDialog("followers") })
                                VerticalDivider(modifier = Modifier.height(40.dp), color = MaterialTheme.colorScheme.outline)
                                StatBox("Siguiendo",  "${data.followingCount}", onClick = { viewModel.openFollowsDialog("following") })
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }

                    // ── Reto de lectura ───────────────────────────────────────
                    item {
                        Spacer(Modifier.height(20.dp))
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text("RETO DE LECTURA ${data.challengeYear}", fontFamily = InterFont,
                                fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                color = Color.Gray, letterSpacing = 1.sp)
                            Spacer(Modifier.height(12.dp))

                            if (!data.hasChallenge) {
                                // Sin reto activo
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    elevation = CardDefaults.cardElevation(2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Outlined.TrackChanges,
                                            contentDescription = null,
                                            modifier = Modifier.size(40.dp),
                                            tint = Color.Gray
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text("Sin reto activo", fontFamily = LoraFont,
                                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("¿Cuántos libros quieres leer este año?",
                                            fontFamily = InterFont, color = Color.Gray, fontSize = 13.sp)
                                        Spacer(Modifier.height(16.dp))
                                        Button(
                                            onClick = { navController.navigate("challenge_list") },
                                            colors = ButtonDefaults.buttonColors(containerColor = LogoGreen),
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text("Establecer meta anual") }
                                    }
                                }
                            } else {
                                // Reto activo con barra de progreso
                                val progress = if (data.challengeTarget > 0)
                                    data.challengeCompleted.toFloat() / data.challengeTarget else 0f
                                val pct = (progress * 100).toInt()

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    elevation = CardDefaults.cardElevation(2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("${data.challengeCompleted} / ${data.challengeTarget} libros",
                                                    fontFamily = LoraFont, fontWeight = FontWeight.Bold,
                                                    fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                                                Text("$pct% completado",
                                                    fontFamily = InterFont, fontSize = 13.sp, color = Color.Gray)
                                            }
                                            Icon(
                                                Icons.Outlined.TrackChanges,
                                                contentDescription = null,
                                                modifier = Modifier.size(32.dp),
                                                tint = LogoGreen
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().height(10.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            color = LogoGreen,
                                            trackColor = Color(0xFFE8F5EE)
                                        )
                                        Spacer(Modifier.height(16.dp))

                                        TextButton(
                                            onClick = { navController.navigate("challenge_list") },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("Gestionar reto →", color = LogoGreen,
                                                fontFamily = InterFont, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }

                    // ── Actividad Reciente ───────────────────────────────────
                    if (data.recentActivity.isNotEmpty()) {
                        item {
                            Text(
                                "Actividad reciente",
                                fontFamily = LoraFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }

                        items(data.recentActivity) { item ->
                            val book = item.book
                            val listType = item.listType
                            val actionText = when (listType) {
                                "read" -> "ha terminado de leer"
                                "reading" -> "ha empezado a leer"
                                "want" -> "quiere leer"
                                "dnf" -> "ha abandonado"
                                else -> "guardó"
                            }
                            FeedPostCard(
                                userName = data.name,
                                userAvatarUri = data.avatarUri,
                                actionText = actionText,
                                timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(item.timestamp),
                                likes = "0"
                            ) {
                                when (listType) {
                                    "want" -> {
                                        PostContentWantToRead(
                                            bookTitle = book.title,
                                            authorName = book.author,
                                            bookCoverUrl = book.coverUrl,
                                            onBookClick = { navController.navigate("book/${book.id}") }
                                        )
                                    }
                                    else -> {
                                        val finalReviewText = item.reviewText ?: when(listType) {
                                            "reading" -> "¡Tengo muchas ganas de ver qué tal está!"
                                            "dnf" -> "No era para mí, lo dejo a medias."
                                            else -> "¡He terminado de leer este libro y lo recomiendo mucho!"
                                        }
                                        PostContentReview(
                                            bookTitle = book.title,
                                            reviewText = finalReviewText,
                                            bookCoverUrl = book.coverUrl,
                                            rating = item.rating,
                                            ratingMode = item.ratingMode,
                                            hasSpoilers = item.hasSpoilers,
                                            onBookClick = { navController.navigate("book/${book.id}") }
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
    }

    if (editOpen) {
        val state = uiState as? ProfileUiState.Success
        EditProfileDialog(
            initialName     = state?.data?.name     ?: "",
            initialUsername = state?.data?.username ?: "",
            initialBio      = state?.data?.bio      ?: "",
            initialLocation = state?.data?.location ?: "",
            onDismiss       = { viewModel.closeEditDialog() },
            onSave          = { name, username, bio, location ->
                viewModel.saveProfile(name, username, bio, location)
            }
        )
    }

    if (followsDialogMode != null) {
        AlertDialog(
            onDismissRequest = { viewModel.closeFollowsDialog() },
            title = { Text(if (followsDialogMode == "followers") "Seguidores" else "Siguiendo", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                when {
                    isLoadingFollows -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LogoGreen)
                        }
                    }
                    followsList.isEmpty() -> {
                        Text("Aún no hay nadie aquí.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    else -> {
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                            items(followsList) { user ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.closeFollowsDialog()
                                            navController.navigate("publicProfile/${user["id"]}")
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarImage(
                                        avatarUri = user["avatarUri"] as? String
                                            ?: user["profileImageUrl"] as? String
                                            ?: "",
                                        name = user["name"] as? String ?: "U",
                                        size = 40.dp,
                                        onClick = { }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(user["name"] as? String ?: "Usuario", fontFamily = InterFont, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                        val rawUsername = user["username"] as? String ?: "@usuario"
                                        val displayUsername = if (rawUsername.startsWith("@")) rawUsername else "@$rawUsername"
                                        Text(displayUsername, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.closeFollowsDialog() }) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, onClick: (() -> Unit)? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick).padding(8.dp) else Modifier.padding(8.dp)
    ) {
        Text(value, fontFamily = LoraFont, fontWeight = FontWeight.Bold,
            fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
        Text(label, fontFamily = InterFont, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialUsername: String,
    initialBio: String,
    initialLocation: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name     by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(initialUsername) }
    var bio      by remember { mutableStateOf(initialBio) }
    var location by remember { mutableStateOf(initialLocation) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Editar perfil", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it },
                    label = { Text("Usuario (@)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it },
                    label = { Text("Biografía") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it },
                    label = { Text("Ubicación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, username, bio, location) },
                colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}







