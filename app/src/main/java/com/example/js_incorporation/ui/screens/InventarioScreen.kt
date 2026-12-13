package com.example.js_incorporation.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.js_incorporation.model.Producto
import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.model.esAdmin
import com.example.js_incorporation.navigation.Screen
import com.example.js_incorporation.viewmodels.EstadoViewModel
import com.example.js_incorporation.viewmodels.MainViewModel
import com.example.js_incorporation.viewmodels.ProductoViewModel

private val AzulOscuro = Color(0xFF101A30)
private val AzulTarjeta = Color(0xFF1D2A42)
private val Blanco = Color(0xFFF4F6FA)

private fun vibrarConfirmacion(context: Context, duracionMs: Long = 120L) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(duracionMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(duracionMs)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun InventarioScreen(
    viewModel: MainViewModel,
    productoViewModel: ProductoViewModel,
    estadoViewModel: EstadoViewModel,
    alRegistrar: () -> Unit
) {
    val productos by productoViewModel.productos.collectAsState()
    val usuario by viewModel.usuarioActual.collectAsState()
    val esAdmin = usuario.esAdmin
    val puedeCrearOEditar = usuario?.rol == Rol.ADMIN || usuario?.rol == Rol.BODEGA
    val puedeRegistrarMovimiento = usuario?.rol == Rol.ADMIN || usuario?.rol == Rol.BODEGA || usuario?.rol == Rol.SUPERVISOR
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        productoViewModel.cargarProductosDesdeApi()
    }

    val modoEspecialOriginal by estadoViewModel.activo.collectAsState()
    val modoEspecial = modoEspecialOriginal == true

    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }
    var productoAEditar by remember { mutableStateOf<Producto?>(null) }
    var nombreEditar by remember { mutableStateOf("") }
    var categoriaEditar by remember { mutableStateOf("") }
    var stockEditar by remember { mutableStateOf("") }
    var minimoEditar by remember { mutableStateOf("") }
    var mensajeEditar by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AzulOscuro)
            .padding(16.dp)
    ) {
        Text(
            text = "Kaiju Inventario",
            color = Blanco,
            fontSize = 25.sp,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Productos registrados: ${productos.size} • Rol: ${usuario?.rol?.name ?: ""}",
            color = Color.LightGray,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (puedeCrearOEditar) {
                Button(
                    onClick = alRegistrar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar producto")
                }
            }

            if (puedeRegistrarMovimiento) {
                Button(
                    onClick = { viewModel.navigateTo(Screen.Movimientos) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Movimientos de inventario")
                }
            }

            Button(
                onClick = { viewModel.navigateTo(Screen.HistorialMovimientos) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Historial de movimientos")
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(productos) { producto ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AzulTarjeta)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = producto.nombre,
                            color = Blanco,
                            fontSize = 18.sp
                        )

                        Text(
                            text = "${producto.codigo} · ${producto.categoria}",
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Stock: ${producto.stock}",
                                color = Blanco
                            )

                            Text(
                                text = when {
                                    producto.stock <= producto.stockMinimo && modoEspecial ->
                                        "⚠ ¡STOCK BAJO!"
                                    producto.stock <= producto.stockMinimo ->
                                        "Stock bajo"
                                    else -> "Disponible"
                                },
                                color = when {
                                    producto.stock <= producto.stockMinimo && modoEspecial ->
                                        Color(0xFFFF5252)
                                    producto.stock <= producto.stockMinimo ->
                                        Color(0xFFFF8A80)
                                    else -> Color(0xFF81C784)
                                },
                                fontWeight = if (producto.stock <= producto.stockMinimo && modoEspecial) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        }

                        Text(
                            text = "Stock mínimo: ${producto.stockMinimo}",
                            color = Color.LightGray
                        )

                        if (esAdmin) {
                            Text(
                                text = "Agregado por: ${producto.creadoPor ?: "Sin registro"}",
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )
                        }

                        if (puedeCrearOEditar || esAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (puedeCrearOEditar) {
                                    Button(
                                        onClick = {
                                            productoAEditar = producto
                                            nombreEditar = producto.nombre
                                            categoriaEditar = producto.categoria
                                            stockEditar = producto.stock.toString()
                                            minimoEditar = producto.stockMinimo.toString()
                                            mensajeEditar = ""
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Editar")
                                    }
                                }

                                if (esAdmin) {
                                    Button(
                                        onClick = { productoAEliminar = producto },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Eliminar", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = { viewModel.navigateTo(Screen.Home) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Volver al inicio", color = Blanco)
        }
    }

    if (productoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = {
                Text("¿Estás seguro de que quieres eliminar ${productoAEliminar?.nombre}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        productoAEliminar?.let { producto ->
                            vibrarConfirmacion(context, 150L)
                            productoViewModel.eliminarProductoDesdeApi(producto.codigo)
                        }
                        productoAEliminar = null
                    }
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (productoAEditar != null) {
        AlertDialog(
            onDismissRequest = { productoAEditar = null },
            title = { Text("Editar producto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Código: ${productoAEditar?.codigo}")

                    OutlinedTextField(
                        value = nombreEditar,
                        onValueChange = { nombreEditar = it },
                        label = { Text("Nombre") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = categoriaEditar,
                        onValueChange = { categoriaEditar = it },
                        label = { Text("Categoría") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = stockEditar,
                        onValueChange = { stockEditar = it },
                        label = { Text("Stock disponible") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = minimoEditar,
                        onValueChange = { minimoEditar = it },
                        label = { Text("Stock mínimo") },
                        singleLine = true
                    )

                    if (mensajeEditar.isNotEmpty()) {
                        Text(text = mensajeEditar, color = Color(0xFFD32F2F))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val stock = stockEditar.toIntOrNull()
                        val minimo = minimoEditar.toIntOrNull()

                        when {
                            nombreEditar.isBlank() || categoriaEditar.isBlank() ->
                                mensajeEditar = "Completa todos los campos."
                            stock == null || minimo == null ->
                                mensajeEditar = "Ingresa cantidades válidas."
                            stock < 0 || minimo < 0 ->
                                mensajeEditar = "Las cantidades no pueden ser negativas."
                            else -> {
                                productoAEditar?.let { producto ->
                                    vibrarConfirmacion(context, 80L)
                                    productoViewModel.editarProductoDesdeApi(
                                        Producto(
                                            codigo = producto.codigo,
                                            nombre = nombreEditar.trim(),
                                            categoria = categoriaEditar.trim(),
                                            stock = stock,
                                            stockMinimo = minimo
                                        )
                                    )
                                }
                                productoAEditar = null
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}