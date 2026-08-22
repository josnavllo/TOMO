package com.example.proyecto_inter.ui.screens.onboarding
import android.net.Uri
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.proyecto_inter.ui.theme.LogoGreen
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accentColor: Color
)

private val PAGES = listOf(
    OnboardingPage(
        icon = Icons.Outlined.Search,
        title = "Descubre tus próximas lecturas",
        subtitle = "Busca entre millones de libros con la base de datos de Google Books. Explora géneros, autores y tendencias.",
        accentColor = Color(0xFF4CAF78)
    ),
    OnboardingPage(
        icon = Icons.Outlined.LibraryBooks,
        title = "Lleva un registro completo",
        subtitle = "Marca los libros que lees, los que quieres leer y los que abandonas. Pon valoraciones, reseñas y fechas de lectura.",
        accentColor = Color(0xFF7B68EE)
    ),
    OnboardingPage(
        icon = Icons.Outlined.People,
        title = "Conecta con otros lectores",
        subtitle = "Sigue a amigos, descubre qué están leyendo y comparte tus lecturas en un feed social pensado para libros.",
        accentColor = Color(0xFFE67E22)
    ),
    OnboardingPage(
        icon = Icons.Outlined.ImportExport,
        title = "Importa tu biblioteca",
        subtitle = "¿Tienes años de lecturas en Goodreads? Importa tu historial con un solo toque y empieza donde lo dejaste.",
        accentColor = Color(0xFFE74C3C)
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { PAGES.size })
    val scope = coroutineScope()
    val context = LocalContext.current
    val importState by viewModel.importState.collectAsState()

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importGoodreadsCSV(context, uri)
        }
    }

    // Mostrar Toast cuando termine la importación
    LaunchedEffect(importState) {
        when (val s = importState) {
            is OnboardingImportState.Success -> {
                Toast.makeText(
                    context,
                    "✅ ${s.count} libros importados de Goodreads",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetImport()
            }
            is OnboardingImportState.Error -> {
                Toast.makeText(context, "❌ ${s.message}", Toast.LENGTH_LONG).show()
                viewModel.resetImport()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { navController.navigate("dashboard") {
                    popUpTo("onboarding") { inclusive = true }
                }}) {
                    Text(
                        "Omitir",
                        fontFamily = InterFont,
                        color = Color.Gray
                    )
                }
            }

            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val onboardingPage = PAGES[page]
                OnboardingPageContent(
                    page = onboardingPage,
                    isLastPage = page == PAGES.size - 1,
                    importState = importState,
                    onImportClick = {
                        csvLauncher.launch(arrayOf("text/comma-separated-values", "text/csv", "*/*"))
                    }
                )
            }

            // Indicadores de página
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(PAGES.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                        },
                        label = "dot$index"
                    ) { selected ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) LogoGreen else Color.Gray.copy(alpha = 0.3f)
                                )
                                .width(if (selected) 24.dp else 8.dp)
                                .height(8.dp)
                        )
                    }
                }
            }

            // Botón de acción
            val isLastPage = pagerState.currentPage == PAGES.size - 1
            Button(
                onClick = {
                    if (isLastPage) {
                        navController.navigate("dashboard") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 32.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LogoGreen)
            ) {
                Text(
                    text = if (isLastPage) "¡Empezar!" else "Siguiente",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    isLastPage: Boolean,
    importState: OnboardingImportState,
    onImportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icono en círculo de color
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(page.accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = page.icon,
                contentDescription = null,
                tint = page.accentColor,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(Modifier.height(40.dp))

        Text(
            text = page.title,
            fontFamily = LoraFont,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = page.subtitle,
            fontFamily = InterFont,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        // Solo en la última página: botón de importar Goodreads
        if (isLastPage) {
            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Importar desde Goodreads",
                        fontFamily = LoraFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Exporta tu biblioteca en Goodreads → Mi perfil → Importar y exportar → Exportar biblioteca (CSV). Luego selecciona el archivo aquí.",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))

                    when (val s = importState) {
                        is OnboardingImportState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = LogoGreen
                                )
                                Text(
                                    "Importando libros...",
                                    fontFamily = InterFont,
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        else -> {
                            OutlinedButton(
                                onClick = onImportClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = LogoGreen
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, LogoGreen
                                )
                            ) {
                                Icon(
                                    Icons.Outlined.FileOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Seleccionar CSV",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun coroutineScope() = rememberCoroutineScope()


