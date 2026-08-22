package com.example.proyecto_inter.ui.screens.dashboard
import androidx.compose.foundation.layout.*
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostUi
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostType
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyecto_inter.ui.components.navigation.*
import com.example.proyecto_inter.ui.components.feed.*
import com.example.proyecto_inter.ui.components.profile.*
import com.example.proyecto_inter.ui.components.common.*
import com.example.proyecto_inter.ui.components.book.*
import com.example.proyecto_inter.ui.components.lists.*
import com.example.proyecto_inter.ui.components.library.*
import com.example.proyecto_inter.ui.components.settings.*
import com.example.proyecto_inter.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

// ═══════════════════════════════════════════════════════════════════════════════
// Modelos de UI para el Feed
// ═══════════════════════════════════════════════════════════════════════════════

/** Tipos de publicación del feed */
sealed class FeedPostType {
    /** Una reseña de libro con texto y estrellas */
    data class Review(
        val bookId: String = "",
        val bookTitle: String,
        val reviewText: String,
        val bookCoverUrl: String = "",
        val rating: Float? = null,
        val ratingMode: String? = null,
        val hasSpoilers: Boolean = false
    ) : FeedPostType()

    /** El usuario quiere leer un libro */
    data class WantToRead(
        val bookId: String = "",
        val bookTitle: String,
        val authorName: String,
        val bookCoverUrl: String = ""
    ) : FeedPostType()

    /** Actualización de progreso de lectura */
    data class ReadingProgress(
        val bookTitle: String,
        val quote: String,
        val progress: Float,
        val pageText: String
    ) : FeedPostType()

    /** Cita favorita de un libro */
    data class Quote(val text: String) : FeedPostType()
}

/** Modelo de UI para cada post del feed. */
data class FeedPostUi(
    val postId: String = "",          // ID único: "userId_bookId_listType"
    val userId: String = "",          // ID del creador del post
    val userName: String,
    val userAvatarUri: String = "",
    val actionText: String,
    val timeAgo: String,
    val likes: String,
    val likesCount: Int = 0,          // Contador real desde Firestore
    val likedByMe: Boolean = false,   // ¿Ya le di me gusta yo?
    val content: FeedPostType
)

private val FEED_TABS = listOf("Siguiendo", "Clubes", "Amigos", "Global")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel(LocalContext.current as androidx.activity.ComponentActivity)
) {
    val posts by viewModel.feedPosts.collectAsState()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Tomo",
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = { 
                        viewModel.markNotificationsReadLocally()
                        navController.navigate("notifications") 
                    }) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = ErrorRed,
                                        contentColor = Color.White
                                    )
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.Notifications, "Notificaciones", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Outlined.Search, "Buscar usuarios", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "dashboard",
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadFeed(forceRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {

                // ── Tabs: Siguiendo / Clubes / Amigos / Global ────────────────────
                item {
                    FeedTabRow(
                        tabs = FEED_TABS,
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }

                // ── Posts del feed ────────────────────────────────────────────────
                val filteredPosts = when (selectedTab) {
                    0 -> posts // Siguiendo: actividades de usuarios seguidos + propias
                    3 -> posts // Global: todas las actividades públicas
                    else -> emptyList() // Clubes, Amigos: próximamente
                }

                if (filteredPosts.isEmpty()) {
                    item {
                        when (selectedTab) {
                            1 -> {
                                ComingSoonState(
                                    emoji = "📚",
                                    title = "Clubes de lectura",
                                    subtitle = "Próximamente podrás unirte a clubes de lectura y debatir libros con otros lectores."
                                )
                            }
                            2 -> {
                                ComingSoonState(
                                    emoji = "👥",
                                    title = "Actividad de amigos",
                                    subtitle = "Próximamente verás aquí solo la actividad de tus amigos más cercanos."
                                )
                            }
                            else -> {
                                EmptyFeedState(
                                    onSearchClick = { navController.navigate("search") }
                                )
                            }
                        }
                    }
                } else {
                    items(filteredPosts.size) { index ->
                        val post = filteredPosts[index]

                        FeedPostCard(
                            userName = post.userName,
                            userAvatarUri = post.userAvatarUri,
                            actionText = post.actionText,
                            timeAgo = post.timeAgo,
                            likes = post.likes,
                            likesCount = post.likesCount,
                            likedByMe = post.likedByMe,
                            onLikeToggle = { viewModel.toggleLike(post) },
                            onUserClick = { navController.navigate("publicProfile/${post.userId}") },
                            onDelete = if (post.userId == currentUserId && post.postId.isNotEmpty()) {
                                { viewModel.deletePost(post) }
                            } else null
                        ) {
                            when (val c = post.content) {
                                is FeedPostType.Review ->
                                    PostContentReview(c.bookTitle, c.reviewText, c.bookCoverUrl, c.rating, c.ratingMode, c.hasSpoilers) {
                                        if (c.bookId.isNotEmpty()) navController.navigate("book/${c.bookId}")
                                    }

                                is FeedPostType.WantToRead ->
                                    PostContentWantToRead(
                                        bookTitle = c.bookTitle,
                                        authorName = c.authorName,
                                        bookCoverUrl = c.bookCoverUrl
                                    ) {
                                        if (c.bookId.isNotEmpty()) navController.navigate("book/${c.bookId}")
                                    }

                                is FeedPostType.ReadingProgress ->
                                    PostContentProgress(
                                        bookTitle = c.bookTitle,
                                        comment = c.quote,
                                        progress = c.progress,
                                        progressText = c.pageText
                                    )

                                is FeedPostType.Quote ->
                                    PostContentQuote(c.text)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFeedState(onSearchClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📚", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Tu feed está vacío",
            fontFamily = LoraFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Sigue a otros lectores para ver su actividad aquí. Descubre nuevos perfiles en Buscar.",
            fontFamily = InterFont,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSearchClick,
            colors = ButtonDefaults.buttonColors(containerColor = LogoGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "Descubrir lectores",
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ComingSoonState(emoji: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            title,
            fontFamily = LoraFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            fontFamily = InterFont,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = LogoGreen.copy(alpha = 0.12f)
        ) {
            Text(
                "Próximamente",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = LogoGreen
            )
        }
    }
}
