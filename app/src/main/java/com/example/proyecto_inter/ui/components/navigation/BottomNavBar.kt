package com.example.proyecto_inter.ui.components.navigation

import androidx.compose.material3.MaterialTheme
import com.example.proyecto_inter.ui.screens.auth.InterFont

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.theme.LogoGreen

@Composable
fun BottomNavBar(currentRoute: String, onNavigate: (String) -> Unit) {
    Column {
        // Este es el bordecito sutil
        HorizontalDivider(
            color = Color.Gray.copy(alpha = 0.15f), // Gris muy suave
            thickness = 1.dp
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.background, // Fondo igual que el resto de la app
            contentColor = MaterialTheme.colorScheme.primary,
            tonalElevation = 0.dp // MUY IMPORTANTE: A 0 para que no altere el color de fondo
        ) {

            val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = LogoGreen,     // Icono seleccionado en verde
                selectedTextColor = LogoGreen,     // Texto seleccionado en verde
                unselectedIconColor = Color.Gray,  // No seleccionado en gris
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent // Sin píldora de fondo
            )

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "dashboard") Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Inicio"
                    )
                },
                label = { Text("Inicio", fontFamily = InterFont, fontWeight = FontWeight.Medium) },
                selected = currentRoute == "dashboard",
                onClick = { onNavigate("dashboard") },
                colors = navColors
            )

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "search") Icons.Filled.Search else Icons.Outlined.Search,
                        contentDescription = "Buscar"
                    )
                },
                label = { Text("Buscar", fontFamily = InterFont, fontWeight = FontWeight.Medium) },
                selected = currentRoute == "search",
                onClick = { onNavigate("search") },
                colors = navColors
            )

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Book,
                        contentDescription = "Biblioteca"
                    )
                },
                label = {
                    Text(
                        "Biblioteca",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Medium
                    )
                },
                selected = currentRoute == "library",
                onClick = { onNavigate("library") },
                colors = navColors
            )

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "profile") Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = "Perfil"
                    )
                },
                label = { Text("Perfil", fontFamily = InterFont, fontWeight = FontWeight.Medium) },
                selected = currentRoute == "profile",
                onClick = { onNavigate("profile") },
                colors = navColors
            )
        }
    }

}




