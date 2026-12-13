package com.example.js_incorporation

import android.app.Application
import com.example.js_incorporation.data.EstadoDataStore
import com.example.js_incorporation.network.ConfiguracionApi
import com.example.js_incorporation.network.ConfiguracionDto
import com.example.js_incorporation.network.RetrofitClient
import com.example.js_incorporation.viewmodels.EstadoViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class EstadoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var application: Application
    private lateinit var configApiMock: ConfiguracionApi

    @Before
    fun setup() {
        application = mockk(relaxed = true)
        configApiMock = mockk(relaxed = true)

        mockkConstructor(EstadoDataStore::class)
        every { anyConstructed<EstadoDataStore>().obtenerEstado() } returns flowOf(false)
        coEvery { anyConstructed<EstadoDataStore>().guardarEstado(any()) } returns Unit

        mockkObject(RetrofitClient)
        every { RetrofitClient.configuracionApi } returns configApiMock
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `recargar obtiene estado remoto desde API`() = runTest {
        coEvery { configApiMock.obtener() } returns ConfiguracionDto(true)

        val viewModel = EstadoViewModel(application)
        viewModel.recargar()
        advanceUntilIdle()

        assertEquals(true, viewModel.activo.value)
    }

    @Test
    fun `alternarEstado actualiza valor cuando servidor responde OK`() = runTest {
        coEvery { configApiMock.obtener() } returns ConfiguracionDto(false)
        coEvery { configApiMock.actualizar(ConfiguracionDto(true)) } returns ConfiguracionDto(true)

        val viewModel = EstadoViewModel(application)
        viewModel.recargar()
        advanceUntilIdle()

        viewModel.alternarEstado()
        advanceUntilIdle()

        assertEquals(true, viewModel.activo.value)
        assertFalse(viewModel.mostrarMensaje.value)
    }

    @Test
    fun `alternarEstado con 403 muestra error de permisos`() = runTest {
        coEvery { configApiMock.obtener() } returns ConfiguracionDto(false)
        coEvery { configApiMock.actualizar(any()) } throws HttpException(
            Response.error<Any>(403, "".toResponseBody("application/json".toMediaType()))
        )

        val viewModel = EstadoViewModel(application)
        viewModel.recargar()
        advanceUntilIdle()

        viewModel.alternarEstado()
        advanceUntilIdle()

        assertTrue(viewModel.error.value!!.contains("administrador"))
        viewModel.limpiarError()
        assertNull(viewModel.error.value)
    }
}