package com.example.proyecto_inter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
//  COLORES DE LA APP
// ─────────────────────────────────────────────────────────────────────────────

// Light mode
val BackgroundCream  = Color(0xFFF9F5F0) // Fondo principal
val LogoGreen        = Color(0xFF188D47) // Verde del logo
val DarkBlue         = Color(0xFF2C3E50) // Títulos y texto principal
val TextGreen        = Color(0xFF4F6D5B) // Verde apagado secundario
val TextBlack        = Color(0xFF1A1A1A) // Negro para texto
val SurfaceWhite     = Color(0xFFFFFFFF) // Tarjetas y campos
val ErrorRed         = Color(0xFFF25C5C) // Errores
val StarGold         = Color(0xFFD4A017) // Estrellas de valoración

// Dark Academia palette
val DarkBackground   = Color(0xFF1A1C18) // Carbón cálido con tinte oliva
val DarkSurface      = Color(0xFF22251E) // Tarjetas
val DarkSurfaceHigh  = Color(0xFF2B2F26) // Dialogs y cards elevadas
val DarkPrimaryText  = Color(0xFFE8E3D5) // Pergamino cálido
val DarkSecondaryText = Color(0xFF9E9A8E) // Gris-beige apagado
val DarkAccentGreen  = Color(0xFF4CAF78) // Verde forestal suave
val DarkOutline      = Color(0xFF3A3E34) // Bordes y divisores sutiles

// ─────────────────────────────────────────────────────────────────────────────
//  ESQUEMAS DE COLOR
// ─────────────────────────────────────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary          = DarkBlue,
    secondary        = LogoGreen,
    tertiary         = TextGreen,
    background       = BackgroundCream,
    surface          = SurfaceWhite,
    surfaceVariant   = Color(0xFFF0EDE8),
    onPrimary        = SurfaceWhite,
    onSecondary      = SurfaceWhite,
    onBackground     = TextBlack,
    onSurface        = TextBlack,
    onSurfaceVariant = Color(0xFF6B6B6B),
    outline          = Color(0xFFDAD5CF),
    error            = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
    primary          = DarkPrimaryText,
    secondary        = DarkAccentGreen,
    tertiary         = DarkSecondaryText,
    background       = DarkBackground,
    surface          = DarkSurface,
    surfaceVariant   = DarkSurfaceHigh,
    onPrimary        = DarkBackground,
    onSecondary      = DarkBackground,
    onBackground     = DarkPrimaryText,
    onSurface        = DarkPrimaryText,
    onSurfaceVariant = DarkSecondaryText,
    outline          = DarkOutline,
    error            = ErrorRed,
)

// ─────────────────────────────────────────────────────────────────────────────
//  TEMA
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun Proyecto_intermodularTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
