package com.example.js_incorporation

import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import com.example.js_incorporation.viewmodels.RegistroViewModel
import com.example.js_incorporation.viewmodels.ResultadoRegistro
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AuthRepository
    private lateinit var viewModel: RegistroViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        viewModel = RegistroViewModel(repository)
    }

    @Test
    fun `registrar exitoso actualiza resultado a Exito`() = runTest {
        coEvery {
            repository.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", "SUPERVISOR")
        } returns UsuarioKaijuResponse(1L, "12345678-5", "Ana Soto", "ana@kaiju.cl", "SUPERVISOR")

        viewModel.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", Rol.SUPERVISOR)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.resultado.value is ResultadoRegistro.Exito)
    }

    @Test
    fun `registrar con AuthException actualiza resultado a Error`() = runTest {
        coEvery {
            repository.registrar(any(), any(), any(), any(), any())
        } throws AuthException("El RUT o el email ya están registrados")

        viewModel.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", Rol.BODEGA)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        val error = viewModel.resultado.value as ResultadoRegistro.Error
        assertEquals("El RUT o el email ya están registrados", error.mensaje)
    }

    @Test
    fun `registrar con excepcion generica usa mensaje por defecto`() = runTest {
        coEvery {
            repository.registrar(any(), any(), any(), any(), any())
        } throws RuntimeException("Error inesperado")

        viewModel.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", Rol.AUDITOR)
        advanceUntilIdle()

        val error = viewModel.resultado.value as ResultadoRegistro.Error
        assertEquals("No se pudo registrar", error.mensaje)
    }

    @Test
    fun `limpiarResultado deja el estado en null`() = runTest {
        coEvery {
            repository.registrar(any(), any(), any(), any(), any())
        } throws AuthException("Error")

        viewModel.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", Rol.ADMIN)
        advanceUntilIdle()
        viewModel.limpiarResultado()

        assertNull(viewModel.resultado.value)
    }
}