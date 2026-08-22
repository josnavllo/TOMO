package com.example.proyecto_inter.ui.components.navigation

import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont

/**
 * Fila de pestañas con estilo "píldora".
 * - Activa: fondo secundario (verde) + texto sobre él con buen contraste.
 * - Inactiva: transparente + texto onSurfaceVariant.
 */
@Composable
fun FeedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    // secondary = LogoGreen (light) / DarkAccentGreen (dark)
    val activeBg    = MaterialTheme.colorScheme.secondary
    // onSecondary = blanco en light / DarkBackground en dark (siempre contrasta)
    val activeText  = MaterialTheme.colorScheme.onSecondary
    val inactiveText = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) activeBg else Color.Transparent)
                    .clickable { onTabSelected(index) }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = InterFont,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 14.sp,
                    color = if (selected) activeText else inactiveText
                )
            }
        }
    }
}



