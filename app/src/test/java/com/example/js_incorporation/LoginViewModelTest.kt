package com.example.js_incorporation

import com.example.js_incorporation.network.LoginKaijuResponse
import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import com.example.js_incorporation.viewmodels.LoginViewModel
import com.example.js_incorporation.viewmodels.ResultadoLogin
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
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        authRepository = mockk(relaxed = true)
        viewModel = LoginViewModel(authRepository)
    }

    @Test
    fun `iniciarSesion exitoso actualiza resultado a Exito`() = runTest {
        val usuarioMock = UsuarioKaijuResponse(
            id = 1L,
            rut = "12345678-9",
            nombreCompleto = "Admin Kaiju",
            email = "admin@kaiju.cl",
            rol = "ADMIN"
        )
        val responseMock = LoginKaijuResponse(
            accessToken = "token-falso-123",
            tokenType = "Bearer",
            expiresIn = 3600L,
            usuario = usuarioMock
        )
        coEvery { authRepository.login("admin@kaiju.cl", "123456") } returns responseMock

        viewModel.iniciarSesion("admin@kaiju.cl", "123456")
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.resultado.value is ResultadoLogin.Exito)
        val exito = viewModel.resultado.value as ResultadoLogin.Exito
        assertEquals("admin@kaiju.cl", exito.usuario.email)
    }

    @Test
    fun `iniciarSesion con AuthException actualiza resultado a Error`() = runTest {
        coEvery { authRepository.login(any(), any()) } throws AuthException("Credenciales incorrectas")

        viewModel.iniciarSesion("error@kaiju.cl", "000000")
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.resultado.value is ResultadoLogin.Error)
        val error = viewModel.resultado.value as ResultadoLogin.Error
        assertEquals("Credenciales incorrectas", error.mensaje)
    }

    @Test
    fun `limpiarResultado deja el estado en null`() = runTest {
        coEvery { authRepository.login(any(), any()) } throws Exception("Fallo de red")

        viewModel.iniciarSesion("test@kaiju.cl", "123456")
        advanceUntilIdle()
        assertTrue(viewModel.resultado.value is ResultadoLogin.Error)

        viewModel.limpiarResultado()
        assertNull(viewModel.resultado.value)
    }
}