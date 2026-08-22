package com.example.proyecto_inter.ui.screens.auth
import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.proyecto_inter.R
import com.example.proyecto_inter.ui.theme.*
import com.example.proyecto_inter.BuildConfig
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException

// --- DEFINICIÓN DE FUENTES (compartidas con el resto de la app) ---
val LoraFont = FontFamily(
    Font(R.font.lora_regular, FontWeight.Normal),
    Font(R.font.lora_semibold, FontWeight.SemiBold),
    Font(R.font.lora_italic, FontWeight.Normal, FontStyle.Italic)
)

val InterFont = FontFamily(
    Font(R.font.inter_variable, FontWeight.Normal),
    Font(R.font.inter_variable, FontWeight.Medium),
    Font(R.font.inter_variable, FontWeight.SemiBold),
    Font(R.font.inter_variable, FontWeight.Bold)
)

// Web Client ID leído desde BuildConfig (definido en local.properties, nunca en el código fuente)
private val GOOGLE_WEB_CLIENT_ID = BuildConfig.GOOGLE_WEB_CLIENT_ID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Lanzador para Google Sign-In
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)
                account.idToken?.let { viewModel.signInWithGoogle(it) }
                    ?: Toast.makeText(context, "Error: no se obtuvo token de Google", Toast.LENGTH_SHORT).show()
            } catch (e: ApiException) {
                Toast.makeText(context, "Error Google Sign-In: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Reaccionar al estado de autenticación
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> {
                if (state.isNewUser) {
                    navController.navigate("onboarding") {
                        popUpTo("login") { inclusive = true }
                    }
                } else {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    val isLoading = uiState is AuthUiState.Loading

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // --- LOGO & BRAND ---
            val isDark = MaterialTheme.colorScheme.background == DarkBackground
            Image(
                painter = painterResource(id = if (isDark) R.drawable.mi_logo_dark else R.drawable.mi_logo),
                contentDescription = "Logo Tomo",
                modifier = Modifier.size(140.dp)
            )
            Text(
                text = "Tomo",
                fontFamily = LoraFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 40.sp,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(24.dp))

            // --- TÍTULO DINÁMICO ---
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, fontFamily = LoraFont)) {
                        append(if (isRegisterMode) "Crea tu\ncuenta, " else "Bienvenido de\nnuevo, ")
                    }
                    withStyle(SpanStyle(color = LogoGreen, fontStyle = FontStyle.Italic, fontSize = 34.sp, fontFamily = LoraFont)) {
                        append("Lector.")
                    }
                },
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isRegisterMode) "Empieza tu viaje literario." else "Continúa tu viaje literario donde lo dejaste.",
                fontFamily = LoraFont,
                fontSize = 15.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(36.dp))

            // --- CAMPO NOMBRE (solo en registro) ---
            AnimatedVisibility(visible = isRegisterMode, enter = fadeIn(), exit = fadeOut()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("NOMBRE", color = Color.Gray, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = displayName, onValueChange = { displayName = it },
                        placeholder = { Text("Tu nombre", color = Color.LightGray, fontFamily = InterFont) },
                        leadingIcon = { Icon(Icons.Outlined.Person, null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary, unfocusedIndicatorColor = Color(0xFFE0E0E0), cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        textStyle = LocalTextStyle.current.copy(fontFamily = InterFont),
                        singleLine = true
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            // --- CAMPO EMAIL ---
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("CORREO ELECTRÓNICO", color = Color.Gray, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    placeholder = { Text("tu@email.com", color = Color.LightGray, fontFamily = InterFont) },
                    leadingIcon = { Icon(Icons.Outlined.Email, null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary, unfocusedIndicatorColor = Color(0xFFE0E0E0), cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    textStyle = LocalTextStyle.current.copy(fontFamily = InterFont),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(16.dp))

            // --- CAMPO CONTRASEÑA ---
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("CONTRASEÑA", color = Color.Gray, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, fontFamily = InterFont, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    placeholder = { Text("Mínimo 6 caracteres", color = Color.LightGray, fontFamily = InterFont) },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary, unfocusedIndicatorColor = Color(0xFFE0E0E0), cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    textStyle = LocalTextStyle.current.copy(fontFamily = InterFont),
                    singleLine = true
                )
            }

            if (!isRegisterMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { }, contentPadding = PaddingValues(0.dp)) {
                        Text("¿Olvidaste tu contraseña?", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontFamily = InterFont)
                    }
                }
            } else {
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(8.dp))

            // --- BOTÓN PRINCIPAL ---
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (isRegisterMode) {
                        viewModel.signUp(email.trim(), password, displayName.trim())
                    } else {
                        viewModel.signIn(email.trim(), password)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.surface, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isRegisterMode) "Crear cuenta" else "Iniciar sesión",
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = InterFont
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // --- DIVISOR ---
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0E0E0))
                Text("  O continúa con  ", color = Color.Gray, fontSize = 12.sp, fontFamily = InterFont)
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0E0E0))
            }

            Spacer(Modifier.height(20.dp))

            // --- GOOGLE SIGN-IN ---
            OutlinedButton(
                onClick = {
                    val client = viewModel.getGoogleSignInClient(context, GOOGLE_WEB_CLIENT_ID)
                    googleSignInLauncher.launch(client.signInIntent)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.google_icon),
                        contentDescription = "Google",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Continuar con Google", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontFamily = InterFont)
                }
            }

            Spacer(Modifier.height(32.dp))

            // --- SWITCH ENTRE LOGIN Y REGISTRO ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRegisterMode) "¿Ya tienes cuenta? " else "¿No tienes cuenta? ",
                    color = Color.Gray, fontSize = 14.sp, fontFamily = InterFont
                )
                TextButton(onClick = { isRegisterMode = !isRegisterMode; viewModel.resetState() }, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = if (isRegisterMode) "Inicia sesión" else "Regístrate",
                        color = TextGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = InterFont
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}


