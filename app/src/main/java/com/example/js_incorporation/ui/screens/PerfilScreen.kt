package com.example.js_incorporation.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.js_incorporation.components.ImagenInteligente
import com.example.js_incorporation.navigation.Screen
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import com.example.js_incorporation.viewmodels.MainViewModel
import com.example.js_incorporation.viewmodels.PerfilViewModel
import kotlinx.coroutines.launch
import java.io.File

private val AzulOscuro = Color(0xFF101A30)
private val AzulTarjeta = Color(0xFF1D2A42)
private val Blanco = Color(0xFFF4F6FA)

@Composable
fun PerfilScreen(
    viewModel: MainViewModel,
    perfilViewModel: PerfilViewModel = viewModel(),
    onCerrarSesion: () -> Unit
) {
    val imagenUri by perfilViewModel.imagenUri.collectAsState()
    val usuario by viewModel.usuarioActual.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    val error by perfilViewModel.error.collectAsState()

    var mostrarEditarNombre by remember { mutableStateOf(false) }
    var nuevoNombre by remember { mutableStateOf("") }
    var guardandoPerfil by remember { mutableStateOf(false) }
    var mensajePerfil by remember { mutableStateOf("") }
    var errorEditarNombre by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(usuario?.rut) {
        perfilViewModel.cargarFoto(usuario?.rut)
    }

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            perfilViewModel.guardarFoto(usuario?.rut, uri)
        }
    }

    val archivoFoto = remember {
        File(context.cacheDir, "foto_perfil.jpg")
    }

    val uriCamara = remember {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivoFoto
        )
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { guardada ->
        if (guardada) {
            perfilViewModel.guardarFoto(usuario?.rut, uriCamara)
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            camaraLauncher.launch(uriCamara)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(Screen.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = true,
                    onClick = { viewModel.navigateTo(Screen.Perfil) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(AzulOscuro)
                .padding(innerPadding)
                .padding(20.dp),
        ) {
            Text(
                text = "Mi perfil",
                fontSize = 28.sp,
                color = Blanco
            )

            Text(
                text = "Kaiju Inventario",
                fontSize = 16.sp,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AzulTarjeta)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ImagenInteligente(imagenUri = imagenUri)

                    Text(
                        text = "Foto y datos de perfil",
                        color = Blanco,
                        fontSize = 20.sp
                    )

                    Text(
                        text = "Nombre: ${usuario?.nombreCompleto ?: ""}",
                        color = Blanco
                    )
                    Text(
                        text = "Correo: ${usuario?.email ?: ""}",
                        color = Blanco
                    )
                    Text(
                        text = "RUT: ${usuario?.rut ?: ""}",
                        color = Blanco
                    )
                    Text(
                        text = "Rol: ${usuario?.rol?.etiqueta ?: ""}",
                        color = Color(0xFF90CAF9)
                    )

                    if (mensajePerfil.isNotEmpty()) {
                        Text(
                            text = mensajePerfil,
                            color = Color(0xFF81C784),
                            fontSize = 14.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            nuevoNombre = usuario?.nombreCompleto ?: ""
                            errorEditarNombre = null
                            mostrarEditarNombre = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Blanco)
                        Text("  Editar nombre", color = Blanco)
                    }

                    Text(
                        text = "Selecciona una imagen o toma una fotografía.",
                        color = Blanco
                    )
                    error?.let {
                        Text(
                            text = it,
                            color = Color(0xFFFF8A80)
                        )
                    }

                    Button(
                        onClick = { galeriaLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Seleccionar desde galería")
                    }

                    Button(
                        onClick = {
                            val permisoConcedido =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED

                            if (permisoConcedido) {
                                camaraLauncher.launch(uriCamara)
                            } else {
                                permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tomar fotografía")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.navigateTo(Screen.Inventario) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ir al inventario")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onCerrarSesion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text(text = "Cerrar sesión", color = Color.White)
            }
        }
    }

    if (mostrarEditarNombre) {
        AlertDialog(
            onDismissRequest = { if (!guardandoPerfil) mostrarEditarNombre = false },
            title = { Text("Editar nombre completo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nuevoNombre,
                        onValueChange = {
                            nuevoNombre = it
                            errorEditarNombre = null
                        },
                        label = { Text("Nombre completo") },
                        singleLine = true
                    )
                    errorEditarNombre?.let {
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
                    enabled = !guardandoPerfil,
                    onClick = {
                        if (nuevoNombre.trim().length < 3) {
                            errorEditarNombre = "Ingresa un nombre de al menos 3 caracteres"
                            return@Button
                        }
                        guardandoPerfil = true
                        scope.launch {
                            try {
                                val actualizado = authRepository.actualizarPerfil(nuevoNombre.trim())
                                viewModel.actualizarNombreUsuario(actualizado.nombreCompleto)
                                mensajePerfil = "Nombre actualizado correctamente"
                                mostrarEditarNombre = false
                            } catch (e: AuthException) {
                                errorEditarNombre = e.message ?: "No se pudo actualizar"
                            } catch (e: Exception) {
                                errorEditarNombre = "Error de conexión"
                            } finally {
                                guardandoPerfil = false
                            }
                        }
                    }
                ) {
                    Text(if (guardandoPerfil) "Guardando..." else "Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardandoPerfil,
                    onClick = { mostrarEditarNombre = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}