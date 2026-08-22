package com.example.proyecto_inter.ui.components.book

import androidx.compose.foundation.background
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_inter.ui.screens.auth.InterFont
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.theme.*

@Composable
fun TrendingBookCard(
    category: String,
    title: String,
    author: String,
    rating: String,
    reviews: String
) {
    // Envolvemos todo en una Card blanca
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp), // Espacio entre tarjetas
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Elevación sutil o 0 según prefieras
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp) // Padding interno de la tarjeta
                .height(IntrinsicSize.Min) // Para que la columna se centre bien respecto a la imagen
        ) {
            // Portada del libro
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = category.uppercase(),
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = LogoGreen,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = title,
                    fontFamily = LoraFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = author,
                    fontFamily = InterFont,
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "★ $rating",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = " ($reviews reseñas)",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}



