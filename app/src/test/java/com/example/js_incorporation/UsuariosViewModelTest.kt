package com.example.js_incorporation

import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import com.example.js_incorporation.viewmodels.UsuariosViewModel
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
class UsuariosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AuthRepository
    private lateinit var viewModel: UsuariosViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        viewModel = UsuariosViewModel(repository)
    }

    @Test
    fun `cargar llena la lista de usuarios`() = runTest {
        val lista = listOf(
            UsuarioKaijuResponse(1L, "12345678-5", "Ana Soto", "ana@kaiju.cl", "ADMIN"),
            UsuarioKaijuResponse(2L, "9876543-2", "Luis Diaz", "luis@kaiju.cl", "AUDITOR")
        )
        coEvery { repository.listarUsuarios() } returns lista

        viewModel.cargar()
        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertEquals(2, viewModel.usuarios.value.size)
        assertEquals("Luis Diaz", viewModel.usuarios.value[1].nombreCompleto)
    }

    @Test
    fun `cargar con error guarda mensaje`() = runTest {
        coEvery { repository.listarUsuarios() } throws AuthException("Sesión no válida")

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals("Sesión no válida", viewModel.mensaje.value)
    }

    @Test
    fun `eliminar otro usuario actualiza lista y muestra mensaje`() = runTest {
        coEvery { repository.eliminarUsuario(2L) } returns Unit
        coEvery { repository.listarUsuarios() } returns emptyList()

        viewModel.eliminar(id = 2L, esCuentaPropia = false) {}
        advanceUntilIdle()

        assertEquals("Usuario eliminado", viewModel.mensaje.value)
        viewModel.limpiarMensaje()
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun `eliminar cuenta propia ejecuta callback`() = runTest {
        coEvery { repository.eliminarUsuario(1L) } returns Unit
        var cerroSesion = false

        viewModel.eliminar(id = 1L, esCuentaPropia = true) {
            cerroSesion = true
        }
        advanceUntilIdle()

        assertTrue(cerroSesion)
    }
}