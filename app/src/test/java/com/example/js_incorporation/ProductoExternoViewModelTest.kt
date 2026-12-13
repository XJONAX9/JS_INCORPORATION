package com.example.js_incorporation

import com.example.js_incorporation.model.ProductoExterno
import com.example.js_incorporation.network.FakeStoreApi
import com.example.js_incorporation.network.RetrofitClient
import com.example.js_incorporation.viewmodels.ProductoExternoViewModel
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoExternoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeStoreApiMock: FakeStoreApi

    @Before
    fun setup() {
        fakeStoreApiMock = mockk(relaxed = true)
        mockkObject(RetrofitClient)
        every { RetrofitClient.fakeStoreApi } returns fakeStoreApiMock
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `cargarProductos llena el catalogo externo desde FakeStoreApi`() = runTest {
        val items = listOf(
            ProductoExterno(1, "Mochila Táctica", 49.99, "equipamiento", "https://img.test/1.png"),
            ProductoExterno(2, "Chaqueta Kaiju", 89.50, "ropa", "https://img.test/2.png")
        )
        coEvery { fakeStoreApiMock.obtenerProductos() } returns items

        val viewModel = ProductoExternoViewModel()
        advanceUntilIdle()

        assertEquals(2, viewModel.productos.value.size)
        assertEquals("Mochila Táctica", viewModel.productos.value[0].title)
    }
}