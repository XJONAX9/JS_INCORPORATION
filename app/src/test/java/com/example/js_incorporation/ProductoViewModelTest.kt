package com.example.js_incorporation

import android.app.Application
import com.example.js_incorporation.model.MovimientoDto
import com.example.js_incorporation.model.Producto
import com.example.js_incorporation.network.MovimientoApi
import com.example.js_incorporation.network.ProductoApi
import com.example.js_incorporation.network.RetrofitClient
import com.example.js_incorporation.viewmodels.ProductoViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var application: Application
    private lateinit var productoApiMock: ProductoApi
    private lateinit var movimientoApiMock: MovimientoApi
    private lateinit var viewModel: ProductoViewModel

    @Before
    fun setup() {
        application = mockk(relaxed = true)
        every { application.applicationContext } returns null

        productoApiMock = mockk(relaxed = true)
        movimientoApiMock = mockk(relaxed = true)

        mockkObject(RetrofitClient)
        every { RetrofitClient.productoApi } returns productoApiMock
        every { RetrofitClient.movimientoApi } returns movimientoApiMock

        coEvery { productoApiMock.obtenerProductos() } returns emptyList()
        viewModel = ProductoViewModel(application)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `cargarProductosDesdeApi actualiza la lista de productos`() = runTest {
        advanceUntilIdle()
        val productosFalsos = listOf(
            mockk<Producto>(relaxed = true) {
                every { codigo } returns "KAI-01"
                every { nombre } returns "Godzilla"
            },
            mockk<Producto>(relaxed = true) {
                every { codigo } returns "KAI-02"
                every { nombre } returns "Kong"
            }
        )
        coEvery { productoApiMock.obtenerProductos() } returns productosFalsos

        viewModel.cargarProductosDesdeApi()
        advanceUntilIdle()

        assertEquals(2, viewModel.productos.value.size)
        assertEquals("Godzilla", viewModel.productos.value[0].nombre)
    }

    @Test
    fun `cargarMovimientosDesdeApi actualiza la lista de movimientos`() = runTest {
        advanceUntilIdle()
        val movsFalsos = listOf(mockk<MovimientoDto>(relaxed = true))
        coEvery { movimientoApiMock.obtenerMovimientos() } returns movsFalsos

        viewModel.cargarMovimientosDesdeApi()
        advanceUntilIdle()

        assertEquals(1, viewModel.movimientosApi.value.size)
    }

    @Test
    fun `limpiar vacia las listas de productos y movimientos`() = runTest {
        advanceUntilIdle()
        coEvery { productoApiMock.obtenerProductos() } returns listOf(mockk(relaxed = true))
        viewModel.cargarProductosDesdeApi()
        advanceUntilIdle()

        viewModel.limpiar()

        assertTrue(viewModel.productos.value.isEmpty())
        assertTrue(viewModel.movimientosApi.value.isEmpty())
    }

    @Test
    fun `registrarProductoDesdeApi llama a API y recarga productos`() = runTest {
        advanceUntilIdle()
        val prod = Producto("KAI-03", "Mothra", "Figuras", 8, 2)
        coEvery { productoApiMock.obtenerProductos() } returns listOf(prod)

        viewModel.registrarProductoDesdeApi(prod)
        advanceUntilIdle()

        assertEquals(1, viewModel.productos.value.size)
        assertEquals("Mothra", viewModel.productos.value[0].nombre)
    }

    @Test
    fun `editarProductoDesdeApi actualiza y recarga productos`() = runTest {
        advanceUntilIdle()
        val prodEditado = Producto("KAI-01", "Godzilla Evo", "Figuras", 15, 3)
        coEvery { productoApiMock.obtenerProductos() } returns listOf(prodEditado)

        viewModel.editarProductoDesdeApi(prodEditado)
        advanceUntilIdle()

        assertEquals(1, viewModel.productos.value.size)
        assertEquals("Godzilla Evo", viewModel.productos.value[0].nombre)
    }

    @Test
    fun `eliminarProductoDesdeApi elimina y recarga lista vacia`() = runTest {
        advanceUntilIdle()
        coEvery { productoApiMock.obtenerProductos() } returns emptyList()

        viewModel.eliminarProductoDesdeApi("KAI-01")
        advanceUntilIdle()

        assertTrue(viewModel.productos.value.isEmpty())
    }

    @Test
    fun `registrarMovimientoDesdeApi usa polimorfismo y recarga listas`() = runTest {
        advanceUntilIdle()
        coEvery { movimientoApiMock.registrarMovimiento(any()) } returns mockk(relaxed = true)
        coEvery { movimientoApiMock.obtenerMovimientos() } returns listOf(mockk(relaxed = true))

        viewModel.registrarMovimientoDesdeApi("KAI-01", 5, esEntrada = true)
        viewModel.registrarMovimientoDesdeApi("KAI-01", 2, esEntrada = false)
        advanceUntilIdle()

        assertEquals(1, viewModel.movimientosApi.value.size)
    }

    @Test
    fun `cargarProductosDesdeApi maneja error de red sin romper el estado`() = runTest {
        advanceUntilIdle()
        val prodInicial = Producto("KAI-01", "Godzilla", "Figuras", 10, 2)
        coEvery { productoApiMock.obtenerProductos() } returns listOf(prodInicial)
        viewModel.cargarProductosDesdeApi()
        advanceUntilIdle()

        coEvery { productoApiMock.obtenerProductos() } throws RuntimeException("Sin conexión")
        viewModel.cargarProductosDesdeApi()
        advanceUntilIdle()

        assertEquals(1, viewModel.productos.value.size)
        assertEquals("Godzilla", viewModel.productos.value[0].nombre)
    }
}