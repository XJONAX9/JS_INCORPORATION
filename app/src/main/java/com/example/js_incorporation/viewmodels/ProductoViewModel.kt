package com.example.js_incorporation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.js_incorporation.data.AppDatabase
import com.example.js_incorporation.model.EntradaInventario
import com.example.js_incorporation.model.MovimientoDto
import com.example.js_incorporation.model.OperacionInventario
import com.example.js_incorporation.model.Producto
import com.example.js_incorporation.model.SalidaInventario
import com.example.js_incorporation.network.MovimientoRequest
import com.example.js_incorporation.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductoViewModel(application: Application) : AndroidViewModel(application) {
    private val db: AppDatabase? = if (application.applicationContext != null) {
        runCatching {
            Room.databaseBuilder(
                application,
                AppDatabase::class.java,
                "kaiju_inventario.db"
            ).fallbackToDestructiveMigration(false).build()
        }.getOrNull()
    } else {
        null
    }

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos = _productos.asStateFlow()

    private val _movimientosApi = MutableStateFlow<List<MovimientoDto>>(emptyList())
    val movimientosApi = _movimientosApi.asStateFlow()

    init {
        cargarProductosDesdeApi()
    }

    fun limpiar() {
        _productos.value = emptyList()
        _movimientosApi.value = emptyList()
    }

    fun cargarProductosDesdeApi() {
        viewModelScope.launch {
            try {
                val productosApi = RetrofitClient.productoApi.obtenerProductos()
                _productos.value = productosApi

                db?.productoDao()?.let { dao ->
                    dao.eliminarTodos()
                    productosApi.forEach { dao.insertar(it) }
                }
            } catch (e: Exception) {
                val locales = runCatching { db?.productoDao()?.obtenerTodos() }.getOrNull()
                if (!locales.isNullOrEmpty()) {
                    _productos.value = locales
                }
            }
        }
    }

    fun cargarMovimientosDesdeApi() {
        viewModelScope.launch {
            try {
                val movimientos = RetrofitClient.movimientoApi.obtenerMovimientos()
                _movimientosApi.value = movimientos
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun registrarProductoDesdeApi(producto: Producto) {
        viewModelScope.launch {
            try {
                RetrofitClient.productoApi.registrarProducto(producto)
                runCatching { db?.productoDao()?.insertar(producto) }
                cargarProductosDesdeApi()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun eliminarProductoDesdeApi(codigo: String) {
        viewModelScope.launch {
            try {
                RetrofitClient.productoApi.eliminarProducto(codigo)
                cargarProductosDesdeApi()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun editarProductoDesdeApi(productoActualizado: Producto) {
        viewModelScope.launch {
            try {
                RetrofitClient.productoApi.editarProducto(
                    productoActualizado.codigo,
                    productoActualizado
                )
                runCatching { db?.productoDao()?.insertar(productoActualizado) }
                cargarProductosDesdeApi()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun registrarMovimientoDesdeApi(
        codigoProducto: String,
        cantidad: Int,
        esEntrada: Boolean
    ) {
        viewModelScope.launch {
            try {
                val operacion: OperacionInventario = if (esEntrada) {
                    EntradaInventario(codigoProducto, cantidad)
                } else {
                    SalidaInventario(codigoProducto, cantidad)
                }

                val movimiento = MovimientoRequest(
                    tipoMovimiento = operacion.obtenerTipo().uppercase(),
                    cantidad = operacion.cantidad,
                    fecha = java.time.LocalDate.now().toString(),
                    codigoProducto = operacion.codigoProducto
                )
                RetrofitClient.movimientoApi.registrarMovimiento(movimiento)

                cargarProductosDesdeApi()
                cargarMovimientosDesdeApi()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}