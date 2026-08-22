package com.example.proyecto_inter.ui.screens.profile
import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostUi
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostType
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.proyecto_inter.ui.components.common.AvatarImage
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto_inter.domain.model.User
import com.example.proyecto_inter.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    navController: NavController,
    viewModel: PublicProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Perfil", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is PublicProfileUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = LogoGreen
                    )
                }
                is PublicProfileUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⚠️", fontSize = 48.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(state.message, color = Color.Gray, fontFamily = InterFont)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)
                        ) {
                            Text("Volver")
                        }
                    }
                }
                is PublicProfileUiState.Success -> {
                    PublicProfileContent(
                        user = state.user,
                        isFollowing = state.isFollowing,
                        activities = state.activities,
                        challenge = state.challenge,
                        onToggleFollow = { viewModel.toggleFollow() },
                        navController = navController
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicProfileContent(
    user: User,
    isFollowing: Boolean,
    activities: List<com.example.proyecto_inter.ui.screens.dashboard.FeedPostUi>,
    challenge: com.example.proyecto_inter.domain.model.ReadingChallenge?,
    onToggleFollow: () -> Unit,
    navController: NavController
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                AvatarImage(
                    avatarUri = user.profileImageUrl,
                    name = user.name.ifBlank { user.username.removePrefix("@") },
                    size = 100.dp
                )
                
                Spacer(modifier = Modifier.width(24.dp))
                
                // Name, Username, Location
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name.ifBlank { "Lector sin nombre" },
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (user.username.startsWith("@")) user.username else "@${user.username}",
                        fontFamily = InterFont,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    if (user.location.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = user.location,
                                fontFamily = InterFont,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bio
        item {
            if (user.bio.isNotBlank()) {
                Text(
                    text = user.bio,
                    fontFamily = InterFont,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Stats (Leídos, Siguiendo, Seguidores)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(label = "Leídos", value = user.readBooksCount)
                StatColumn(label = "Seguidores", value = user.followersCount)
                StatColumn(label = "Siguiendo", value = user.followingCount)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Follow Button
        item {
            Button(
                onClick = onToggleFollow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else LogoGreen,
                    contentColor = if (isFollowing) MaterialTheme.colorScheme.primary else Color.White
                )
            ) {
                Text(
                    text = if (isFollowing) "Siguiendo" else "Seguir",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Reto de Lectura
        if (challenge != null) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    Text(
                        "RETO DE LECTURA ${challenge.year}",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(12.dp))

                    val progress = if (challenge.targetBooks > 0)
                        challenge.completedBooks.toFloat() / challenge.targetBooks else 0f
                    val pct = (progress * 100).toInt()

                    androidx.compose.material3.Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = androidx.compose.material3.CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${challenge.completedBooks} / ${challenge.targetBooks} libros",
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
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = LogoGreen,
                                trackColor = Color(0xFFE8F5EE)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Actividades
        if (activities.isNotEmpty()) {
            item {
                Text(
                    text = "Actividad reciente",
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Start
                )
            }

            items(activities.size) { index ->
                val post = activities[index]

                com.example.proyecto_inter.ui.components.feed.FeedPostCard(
                    userName = post.userName,
                    userAvatarUri = post.userAvatarUri,
                    actionText = post.actionText,
                    timeAgo = post.timeAgo,
                    likes = post.likes,
                    likesCount = post.likesCount,
                    likedByMe = post.likedByMe,
                    onLikeToggle = { } // Solo visualización
                ) {
                    when (val c = post.content) {
                        is com.example.proyecto_inter.ui.screens.dashboard.FeedPostType.Review ->
                            com.example.proyecto_inter.ui.components.feed.PostContentReview(c.bookTitle, c.reviewText, c.bookCoverUrl, c.rating, c.ratingMode, c.hasSpoilers) {
                                if (c.bookId.isNotEmpty()) navController.navigate("book/${c.bookId}")
                            }

                        is com.example.proyecto_inter.ui.screens.dashboard.FeedPostType.WantToRead ->
                            com.example.proyecto_inter.ui.components.feed.PostContentWantToRead(
                                bookTitle = c.bookTitle,
                                authorName = c.authorName,
                                bookCoverUrl = c.bookCoverUrl
                            ) {
                                if (c.bookId.isNotEmpty()) navController.navigate("book/${c.bookId}")
                            }

                        is com.example.proyecto_inter.ui.screens.dashboard.FeedPostType.ReadingProgress ->
                            com.example.proyecto_inter.ui.components.feed.PostContentProgress(
                                bookTitle = c.bookTitle,
                                comment = c.quote,
                                progress = c.progress,
                                progressText = c.pageText
                            )

                        is com.example.proyecto_inter.ui.screens.dashboard.FeedPostType.Quote ->
                            com.example.proyecto_inter.ui.components.feed.PostContentQuote(c.text)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontFamily = InterFont,
            fontSize = 13.sp,
            color = Color.Gray
        )
    }
}








