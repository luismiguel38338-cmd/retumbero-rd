package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.EmailPasswordAuth
import com.example.auth.FirebaseConfig
import com.example.auth.GoogleSignIn
import com.example.ui.components.RetumbonLogo
import com.example.ui.components.RetumbonPrimaryButton
import com.example.ui.components.RetumbonSecondaryButton
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

private enum class AccountBusyAction { GOOGLE, CREATE, SIGN_IN }

/**
 * Paso CUENTA del primer inicio (v1.3.1): Bienvenida animada → Términos →
 * **Cuenta** → Configuración Inicial → Biblioteca.
 *
 * Estados:
 * - Con sesión ya iniciada: muestra la cuenta y un «Continuar» que avanza.
 * - Sin sesión y con Firebase configurado: botón oficial de Google, bloque de
 *   correo/contraseña (Crear cuenta / Ya tengo cuenta — Entrar) con errores
 *   honestos en español bajo el formulario, y progreso con botones
 *   deshabilitados mientras dura cualquier inicio de sesión.
 * - Sin Firebase configurado: se ocultan las opciones de cuenta y solo queda
 *   «Continuar sin cuenta».
 * - «Continuar sin cuenta» siempre visible: nadie queda atrapado por no tener
 *   servicios de Google o conexión. Cualquier éxito (Google o correo) o el
 *   botón sin cuenta llaman a [onAccountStepComplete] y avanzan.
 */
@Composable
fun AccountOnboardingScreen(
    onAccountStepComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val firebaseConfigured = remember(context) { FirebaseConfig.isConfigured(context) }
    val firebaseAuth = remember(firebaseConfigured) {
        if (firebaseConfigured) runCatching { FirebaseAuth.getInstance() }.getOrNull() else null
    }
    val accountOptionsAvailable = firebaseConfigured && firebaseAuth != null

    var currentUser by remember(firebaseAuth) { mutableStateOf<FirebaseUser?>(firebaseAuth?.currentUser) }
    var busyAction by remember { mutableStateOf<AccountBusyAction?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    DisposableEffect(firebaseAuth) {
        val listener = firebaseAuth?.let { auth ->
            FirebaseAuth.AuthStateListener { updated -> currentUser = updated.currentUser }
        }
        if (firebaseAuth != null && listener != null) firebaseAuth.addAuthStateListener(listener)
        onDispose {
            if (firebaseAuth != null && listener != null) firebaseAuth.removeAuthStateListener(listener)
        }
    }

    val busy = busyAction != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("account_onboarding_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RetumbonLogo(size = 84.dp)

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Tu cuenta",
                color = Color.White,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Entra para guardar tu perfil. La app funciona también sin cuenta.",
                color = colors.textSecondary,
                fontSize = 13.5.sp,
            )

            Spacer(modifier = Modifier.height(24.dp))

            val signedInUser = currentUser
            if (accountOptionsAvailable && signedInUser != null) {
                // Ya hay sesión (p. ej. entró antes desde Ajustes): solo continuar.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = colors.accentBright,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = signedInUser.displayName?.takeIf { it.isNotBlank() } ?: "Cuenta iniciada",
                            color = colors.textPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = signedInUser.email ?: "Sin correo visible",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                RetumbonPrimaryButton(
                    text = "Continuar",
                    onClick = onAccountStepComplete,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "account_onboarding_continue_button",
                )
                Spacer(modifier = Modifier.height(6.dp))
                RetumbonSecondaryButton(
                    text = "Cerrar sesión",
                    onClick = {
                        firebaseAuth?.signOut()
                        currentUser = null
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "account_onboarding_sign_out_button",
                )
            } else if (accountOptionsAvailable) {
                // Botón oficial de Google (pastilla blanca con la «G» de colores)
                Button(
                    onClick = {
                        if (!busy) {
                            busyAction = AccountBusyAction.GOOGLE
                            errorText = null
                            scope.launch {
                                val result = GoogleSignIn.signIn(context)
                                busyAction = null
                                result
                                    .onSuccess { user ->
                                        currentUser = user
                                        onAccountStepComplete()
                                    }
                                    .onFailure { error -> errorText = error.message }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("account_google_button"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1F1F1F),
                        disabledContainerColor = Color(0xFFE7E7E7),
                        disabledContentColor = Color(0xFF73737A),
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_google_g),
                        contentDescription = "Google",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continuar con Google",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                    Text(
                        text = "  o con tu correo  ",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                }

                Spacer(modifier = Modifier.height(14.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    cursorColor = colors.accentBright,
                    focusedLabelColor = colors.accentBright,
                    unfocusedLabelColor = colors.textSecondary,
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_email_field"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    enabled = !busy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_password_field"),
                )

                if (!errorText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚠️ $errorText",
                        color = Color(0xFFFF8A80),
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_auth_error"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                RetumbonPrimaryButton(
                    text = "Crear cuenta",
                    onClick = {
                        if (!busy) {
                            busyAction = AccountBusyAction.CREATE
                            errorText = null
                            scope.launch {
                                val result = EmailPasswordAuth.createAccount(email, password)
                                busyAction = null
                                result
                                    .onSuccess { user ->
                                        currentUser = user
                                        onAccountStepComplete()
                                    }
                                    .onFailure { error -> errorText = error.message }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "account_create_button",
                )
                Spacer(modifier = Modifier.height(10.dp))
                RetumbonSecondaryButton(
                    text = "Ya tengo cuenta — Entrar",
                    onClick = {
                        if (!busy) {
                            busyAction = AccountBusyAction.SIGN_IN
                            errorText = null
                            scope.launch {
                                val result = EmailPasswordAuth.signIn(email, password)
                                busyAction = null
                                result
                                    .onSuccess { user ->
                                        currentUser = user
                                        onAccountStepComplete()
                                    }
                                    .onFailure { error -> errorText = error.message }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "account_sign_in_button",
                )

                if (busy) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = colors.accentBright,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (busyAction) {
                                AccountBusyAction.GOOGLE -> "Iniciando sesión con Google…"
                                AccountBusyAction.CREATE -> "Creando tu cuenta…"
                                AccountBusyAction.SIGN_IN -> "Entrando a tu cuenta…"
                                null -> "Un momento…"
                            },
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                Text(
                    text = "El inicio de sesión no está disponible en esta compilación. " +
                        "Puedes seguir sin cuenta: la app funciona igual.",
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Salvavidas anti-bloqueo: sin servicios de Google ni internet, nadie queda atrapado.
            TextButton(
                onClick = onAccountStepComplete,
                enabled = !busy,
                modifier = Modifier.testTag("account_skip_button"),
            ) {
                Text(
                    text = "Continuar sin cuenta",
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                )
            }
        }
    }
}
