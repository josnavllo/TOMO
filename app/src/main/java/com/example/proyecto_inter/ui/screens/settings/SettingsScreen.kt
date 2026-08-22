package com.example.proyecto_inter.ui.screens.settings
import androidx.compose.foundation.layout.*
import com.example.proyecto_inter.ui.screens.auth.LoraFont
import com.example.proyecto_inter.ui.screens.auth.InterFont
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.proyecto_inter.ui.screens.onboarding.OnboardingViewModel
import com.example.proyecto_inter.ui.screens.onboarding.OnboardingImportState
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import android.net.Uri
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val twitterConnected by viewModel.twitterConnected.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()

    val context = LocalContext.current
    val importState by onboardingViewModel.importState.collectAsState()
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onboardingViewModel.importGoodreadsCSV(context, uri)
        }
    }
    
    LaunchedEffect(importState) {
        when (val state = importState) {
            is OnboardingImportState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                onboardingViewModel.resetImport()
            }
            is OnboardingImportState.Success -> {
                Toast.makeText(context, "✅ ${state.count} libros importados de Goodreads", Toast.LENGTH_LONG).show()
                onboardingViewModel.resetImport()
            }
            else -> {}
        }
    }

    if (importState is OnboardingImportState.Loading) {
        val state = importState as OnboardingImportState.Loading
        AlertDialog(
            onDismissRequest = { /* No cancelable */ },
            title = { Text("Importando...", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Importando libros desde Goodreads", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    if (state.total > 0) {
                        LinearProgressIndicator(
                            progress = { state.current.toFloat() / state.total.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("${state.current} / ${state.total}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {},
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showPasswordResetDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Ajustes",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- SECCIÓN: SEGURIDAD ---
            SettingsSectionTitle("SEGURIDAD")
            SettingsCard {
                SettingsItemClickable(
                    title = "Restablecer contraseña",
                    subtitle = "Recibirás un correo electrónico",
                    icon = Icons.Outlined.LockReset,
                    onClick = { showPasswordResetDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: PREFERENCIAS ---
            SettingsSectionTitle("PREFERENCIAS")
            SettingsCard {
                SettingsItemToggle(
                    title = "Modo Oscuro",
                    icon = Icons.Outlined.Palette,
                    checked = isDarkMode,
                    onCheckedChange = { viewModel.setDarkMode(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsItemToggle(
                    title = "Notificaciones Push",
                    icon = Icons.Outlined.Notifications,
                    checked = notificationsEnabled,
                    onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: BIBLIOTECA ---
            SettingsSectionTitle("BIBLIOTECA")
            SettingsCard {
                SettingsItemClickable(
                    title = "Importar de Goodreads",
                    subtitle = "Importa tu historial de libros (CSV)",
                    icon = Icons.Outlined.ImportExport,
                    onClick = { importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv", "*/*")) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: CONEXIONES ---
            SettingsSectionTitle("CONEXIONES")
            SettingsCard {
                SettingsItemToggle(
                    title = "Conectar con X (Twitter)",
                    subtitle = "Publicar actividad en X",
                    icon = Icons.Outlined.Share,
                    checked = twitterConnected,
                    onCheckedChange = { viewModel.setTwitterConnected(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: SOPORTE ---
            SettingsSectionTitle("SOPORTE")
            SettingsCard {
                SettingsItemClickable(
                    title = "Enviar sugerencias",
                    subtitle = "Ayúdanos a mejorar Tomo",
                    icon = Icons.Outlined.Feedback,
                    onClick = { navController.navigate("suggestions") }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsItemClickable(
                    title = "Acerca de Tomo",
                    icon = Icons.Outlined.Info,
                    onClick = { showAboutDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- FOOTER (Versión y Logout) ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "v1.0.0",
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                // BOTÓN CERRAR SESIÓN
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = "Cerrar sesión",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BOTÓN ELIMINAR CUENTA
                var showDeleteConfirm by remember { mutableStateOf(false) }
                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = "Eliminar cuenta",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }

                if (showDeleteConfirm) {
                    AlertDialog(
                        onDismissRequest = { showDeleteConfirm = false },
                        title = { Text("Eliminar cuenta", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                        text = { Text("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        confirmButton = {
                            TextButton(onClick = {
                                showDeleteConfirm = false
                                val user = FirebaseAuth.getInstance().currentUser
                                user?.delete()?.addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                    } else {
                                        Toast.makeText(context, "Error al eliminar la cuenta. Inicia sesión de nuevo e inténtalo.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteConfirm = false }) {
                                Text("Cancelar", color = Color.Gray)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "\"De los diversos instrumentos del hombre, el más asombroso es, sin duda, el libro.\"\n- Jorge Luis Borges",
                    fontFamily = LoraFont,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showPasswordResetDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordResetDialog = false },
            title = { Text("Restablecer contraseña", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("¿Deseas recibir un correo para cambiar tu contraseña? Se enviará a la dirección de tu cuenta actual.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.sendPasswordResetEmail()
                    showPasswordResetDialog = false
                }) {
                    Text("Enviar correo", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordResetDialog = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Acerca de Tomo", fontFamily = LoraFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = { 
                Column {
                    Text("Versión 1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Desarrollado para la clase de Proyecto Intermodular. Creado con Jetpack Compose y Firebase.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun SettingsItemClickable(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SettingsItemToggle(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.secondary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.LightGray
            )
        )
    }
}




