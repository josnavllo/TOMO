package com.example.proyecto_inter.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.example.proyecto_inter.ui.screens.library.LibraryScreen
import com.example.proyecto_inter.ui.screens.book.AddBookScreen
import com.example.proyecto_inter.ui.screens.book.BookDetailScreen
import com.example.proyecto_inter.ui.screens.book.BookScreen
import com.example.proyecto_inter.ui.screens.profile.ChallengeScreen
import com.example.proyecto_inter.ui.screens.dashboard.DashboardScreen
import com.example.proyecto_inter.ui.screens.lists.ListDetailScreen
import com.example.proyecto_inter.ui.screens.auth.LoginScreen
import com.example.proyecto_inter.ui.screens.profile.ProfileScreen
import com.example.proyecto_inter.ui.screens.book.ReviewScreen
import com.example.proyecto_inter.ui.screens.search.SearchScreen
import com.example.proyecto_inter.ui.screens.settings.SettingsScreen
import com.example.proyecto_inter.ui.screens.lists.UserListsScreen
import com.example.proyecto_inter.ui.screens.profile.PublicProfileScreen
import com.example.proyecto_inter.ui.screens.settings.SuggestionsScreen
import com.example.proyecto_inter.ui.screens.profile.StatsScreen
import com.example.proyecto_inter.ui.screens.onboarding.OnboardingScreen
import com.example.proyecto_inter.ui.screens.notifications.NotificationsScreen
import com.example.proyecto_inter.ui.screens.author.AuthorScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Si ya hay sesión activa, ir directo al dashboard; si no, al login
    val startDestination = remember { if (FirebaseAuth.getInstance().currentUser != null) "dashboard" else "login" }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("dashboard") {
            DashboardScreen(navController = navController)
        }
        composable("notifications") {
            NotificationsScreen(navController = navController)
        }
        composable("book_list") {
            BookScreen(navController = navController)
        }
        composable("add_book") {
            AddBookScreen(navController = navController)
        }
        composable(
            route = "book/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            BookDetailScreen(navController, bookId)
        }
        composable("challenge_list") {
            ChallengeScreen(navController = navController)
        }
        composable("user_lists") {
            UserListsScreen(navController = navController)
        }
        composable(
            route = "list_detail/{listId}",
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId") ?: ""
            ListDetailScreen(navController = navController, listId = listId)
        }
        composable("profile") {
            ProfileScreen(navController)
        }
        composable(
            route = "publicProfile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) {
            PublicProfileScreen(navController)
        }
        composable("search") { SearchScreen(navController) }
        composable(
            route = "author/{authorId}",
            arguments = listOf(navArgument("authorId") { type = NavType.StringType })
        ) { backStackEntry ->
            val authorId = backStackEntry.arguments?.getString("authorId")
            AuthorScreen(navController, authorId)
        }
        composable(
            route = "review/{bookId}?targetListId={targetListId}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.StringType },
                navArgument("targetListId") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            ReviewScreen(navController, bookId)
        }
        composable("library") { LibraryScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
        composable("suggestions") { SuggestionsScreen(navController) }
        composable("stats") { StatsScreen(navController) }
        composable("onboarding") { OnboardingScreen(navController) }
    }
}
