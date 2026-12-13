package com.example.js_incorporation

import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.network.LoginKaijuResponse
import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import com.example.js_incorporation.repository.SesionKaiju
import com.example.js_incorporation.viewmodels.LoginViewModel
import com.example.js_incorporation.viewmodels.ResultadoLogin
import com.example.js_incorporation.viewmodels.aUsuario
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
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

    private lateinit var repositoryMock: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        repositoryMock = mockk(relaxed = true)
        viewModel = LoginViewModel(repositoryMock)
    }

    @After
    fun tearDown() {
        SesionKaiju.cerrar()
    }

    @Test
    fun `iniciarSesion exitoso guarda token y emite ResultadoLogin Exito`() = runTest {
        val usuarioResp = UsuarioKaijuResponse(1L, "12345678-5", "Admin Kaiju", "admin@kaiju.cl", "ADMIN")
        coEvery { repositoryMock.login("admin@kaiju.cl", "123456") } returns
                LoginKaijuResponse("jwt-token-ok", "Bearer", 3600L, usuarioResp)

        viewModel.iniciarSesion("admin@kaiju.cl", "123456")
        advanceUntilIdle()

        assertEquals("jwt-token-ok", SesionKaiju.token)
        assertTrue(viewModel.resultado.value is ResultadoLogin.Exito)
        assertEquals(Rol.ADMIN, (viewModel.resultado.value as ResultadoLogin.Exito).usuario.rol)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `iniciarSesion con AuthException emite ResultadoLogin Error`() = runTest {
        coEvery { repositoryMock.login(any(), any()) } throws AuthException("Credenciales inválidas")

        viewModel.iniciarSesion("bad@kaiju.cl", "0000")
        advanceUntilIdle()

        assertTrue(viewModel.resultado.value is ResultadoLogin.Error)
        assertEquals("Credenciales inválidas", (viewModel.resultado.value as ResultadoLogin.Error).mensaje)
    }

    @Test
    fun `iniciarSesion con error de red emite mensaje generico`() = runTest {
        coEvery { repositoryMock.login(any(), any()) } throws RuntimeException("Timeout")

        viewModel.iniciarSesion("bad@kaiju.cl", "0000")
        advanceUntilIdle()

        assertEquals("No se pudo iniciar sesión", (viewModel.resultado.value as ResultadoLogin.Error).mensaje)
    }

    @Test
    fun `solicitarCodigoRecuperacion cubre exito AuthException y error de red`() = runTest {
        coEvery { repositoryMock.solicitarRecuperacion("admin@kaiju.cl") } returns mockk(relaxed = true) {
            every { mensaje } returns "Código enviado"
            every { codigoDemo } returns "654321"
        }

        var okResult = false
        var msgResult = ""
        var codeResult: String? = null
        viewModel.solicitarCodigoRecuperacion("admin@kaiju.cl") { ok, msg, code ->
            okResult = ok
            msgResult = msg
            codeResult = code
        }
        advanceUntilIdle()

        assertTrue(okResult)
        assertEquals("Código enviado", msgResult)
        assertEquals("654321", codeResult)

        coEvery { repositoryMock.solicitarRecuperacion("err@kaiju.cl") } throws AuthException("Correo inválido")
        viewModel.solicitarCodigoRecuperacion("err@kaiju.cl") { ok, msg, code ->
            okResult = ok
            msgResult = msg
            codeResult = code
        }
        advanceUntilIdle()

        assertFalse(okResult)
        assertEquals("Correo inválido", msgResult)
        assertNull(codeResult)

        coEvery { repositoryMock.solicitarRecuperacion("net@kaiju.cl") } throws RuntimeException("Sin red")
        viewModel.solicitarCodigoRecuperacion("net@kaiju.cl") { ok, msg, _ ->
            okResult = ok
            msgResult = msg
        }
        advanceUntilIdle()

        assertFalse(okResult)
        assertEquals("Error de conexión con el servidor", msgResult)
    }

    @Test
    fun `confirmarRecuperacionPassword cubre exito AuthException y error de red`() = runTest {
        coEvery { repositoryMock.recuperarPassword("admin@kaiju.cl", "654321", "Nueva123") } returns "Clave actualizada"

        var okResult = false
        var msgResult = ""
        viewModel.confirmarRecuperacionPassword("admin@kaiju.cl", "654321", "Nueva123") { ok, msg ->
            okResult = ok
            msgResult = msg
        }
        advanceUntilIdle()

        assertTrue(okResult)
        assertEquals("Clave actualizada. Ya puedes iniciar sesión.", msgResult)

        coEvery { repositoryMock.recuperarPassword(any(), eq("000000"), any()) } throws AuthException("Código expirado")
        viewModel.confirmarRecuperacionPassword("admin@kaiju.cl", "000000", "Nueva123") { ok, msg ->
            okResult = ok
            msgResult = msg
        }
        advanceUntilIdle()

        assertFalse(okResult)
        assertEquals("Código expirado", msgResult)

        coEvery { repositoryMock.recuperarPassword(any(), eq("999999"), any()) } throws RuntimeException("Offline")
        viewModel.confirmarRecuperacionPassword("admin@kaiju.cl", "999999", "Nueva123") { ok, msg ->
            okResult = ok
            msgResult = msg
        }
        advanceUntilIdle()

        assertFalse(okResult)
        assertEquals("Error de conexión con el servidor", msgResult)
    }

    @Test
    fun `limpiarResultado y mapeo aUsuario con rol desconocido funcionan correctamente`() {
        val dtoRolInvalido = UsuarioKaijuResponse(2L, "11111111-1", "Test", "t@kaiju.cl", "DESCONOCIDO")
        assertEquals(Rol.BODEGA, dtoRolInvalido.aUsuario().rol)

        viewModel.limpiarResultado()
        assertNull(viewModel.resultado.value)
    }
}