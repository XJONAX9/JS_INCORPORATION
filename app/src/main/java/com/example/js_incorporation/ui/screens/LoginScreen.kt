package com.example.js_incorporation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.js_incorporation.ui.utils.validarEmail
import com.example.js_incorporation.ui.utils.validarPassword
import com.example.js_incorporation.viewmodels.LoginViewModel
import com.example.js_incorporation.viewmodels.MainViewModel
import com.example.js_incorporation.viewmodels.ResultadoLogin

private val AzulOscuro = Color(0xFF101A30)
private val AzulTarjeta = Color(0xFF1D2A42)
private val Blanco = Color(0xFFF4F6FA)

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onLoginClick: () -> Unit,
    onRegistrarseClick: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var intentoEnviar by rememberSaveable { mutableStateOf(false) }

    var mostrarRecuperar by rememberSaveable { mutableStateOf(false) }
    var mensajeRecuperacion by rememberSaveable { mutableStateOf("") }
    var esErrorRecuperacion by rememberSaveable { mutableStateOf(false) }

    val isLoading by loginViewModel.isLoading.collectAsState()
    val resultado by loginViewModel.resultado.collectAsState()

    val errorFormato = if (intentoEnviar) validarEmail(correo) ?: validarPassword(contrasena) else null
    val errorServidor = (resultado as? ResultadoLogin.Error)?.mensaje
    val errorLogin = errorFormato ?: errorServidor ?: ""

    LaunchedEffect(resultado) {
        val r = resultado
        if (r is ResultadoLogin.Exito) {
            viewModel.iniciarSesion(r.usuario)
            loginViewModel.limpiarResultado()
            onLoginClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AzulOscuro)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AzulTarjeta)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Iniciar Sesión",
                    color = Blanco,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it.trim() },
                    label = { Text("Correo") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = "Correo", tint = Blanco)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Blanco,
                        unfocusedTextColor = Blanco,
                        focusedLabelColor = Blanco,
                        unfocusedLabelColor = Blanco
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = "Contraseña", tint = Blanco)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                tint = Blanco
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Blanco,
                        unfocusedTextColor = Blanco,
                        focusedLabelColor = Blanco,
                        unfocusedLabelColor = Blanco
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        intentoEnviar = true
                        val formatoValido =
                            validarEmail(correo) == null && validarPassword(contrasena) == null
                        if (formatoValido) {
                            loginViewModel.iniciarSesion(correo, contrasena)
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Ingresar")
                    }
                }

                if (errorLogin.isNotEmpty()) {
                    Text(
                        text = errorLogin,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                TextButton(
                    onClick = { onRegistrarseClick() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "¿No tienes cuenta? Registrarse", color = Blanco)
                }

                TextButton(
                    onClick = {
                        mensajeRecuperacion = ""
                        mostrarRecuperar = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        color = Color(0xFF90CAF9)
                    )
                }

                if (mensajeRecuperacion.isNotEmpty()) {
                    Text(
                        text = mensajeRecuperacion,
                        color = if (esErrorRecuperacion) Color.Red else Color(0xFF81C784),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }
            }
        }
    }

    if (mostrarRecuperar) {
        RecuperarPasswordDialog(
            loginViewModel = loginViewModel,
            onDismiss = { mostrarRecuperar = false },
            onExitoFinal = { msg ->
                mostrarRecuperar = false
                esErrorRecuperacion = false
                mensajeRecuperacion = msg
            }
        )
    }
}

@Composable
fun RecuperarPasswordDialog(
    loginViewModel: LoginViewModel,
    onDismiss: () -> Unit,
    onExitoFinal: (String) -> Unit
) {
    var paso by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var codigoDemoInfo by remember { mutableStateOf<String?>(null) }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (paso == 1) "Recuperar Contraseña (Paso 1/2)" else "Verificar Código (Paso 2/2)")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (paso == 1) {
                    Text(
                        text = "Ingresa tu correo registrado para generar un código de verificación de 6 dígitos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMsg = null },
                        label = { Text("Correo registrado") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                } else {
                    Text(
                        text = "Ingresa el código de 6 dígitos enviado a $email y tu nueva contraseña.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    codigoDemoInfo?.let { demo ->
                        Text(
                            text = "Código de prueba generado: $demo",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = codigo,
                        onValueChange = {
                            if (it.length <= 6) codigo = it.filter { c -> c.isDigit() }
                            errorMsg = null
                        },
                        label = { Text("Código de 6 dígitos") },
                        leadingIcon = { Icon(Icons.Default.Pin, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = nuevaPassword,
                        onValueChange = { nuevaPassword = it; errorMsg = null },
                        label = { Text("Nueva contraseña (mín. 6)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmarPassword,
                        onValueChange = { confirmarPassword = it; errorMsg = null },
                        label = { Text("Confirmar contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }

                errorMsg?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !cargando,
                onClick = {
                    if (paso == 1) {
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                            errorMsg = "Ingresa un correo electrónico válido"
                            return@Button
                        }
                        cargando = true
                        loginViewModel.solicitarCodigoRecuperacion(email.trim()) { ok, msg, demo ->
                            cargando = false
                            if (ok) {
                                codigoDemoInfo = demo
                                if (demo != null) codigo = demo
                                errorMsg = null
                                paso = 2
                            } else {
                                errorMsg = msg
                            }
                        }
                    } else {
                        when {
                            codigo.length != 6 ->
                                errorMsg = "El código debe tener exactamente 6 dígitos"
                            nuevaPassword.length < 6 ->
                                errorMsg = "La contraseña debe tener al menos 6 caracteres"
                            nuevaPassword != confirmarPassword ->
                                errorMsg = "Las contraseñas no coinciden"
                            else -> {
                                cargando = true
                                loginViewModel.confirmarRecuperacionPassword(
                                    email.trim(),
                                    codigo,
                                    nuevaPassword
                                ) { ok, msg ->
                                    cargando = false
                                    if (ok) {
                                        onExitoFinal(msg)
                                    } else {
                                        errorMsg = msg
                                    }
                                }
                            }
                        }
                    }
                }
            ) {
                Text(if (paso == 1) "Enviar código" else "Restablecer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}