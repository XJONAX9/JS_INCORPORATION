package com.example.js_incorporation

import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.model.Usuario
import com.example.js_incorporation.navigation.NavigationEvent
import com.example.js_incorporation.navigation.Screen
import com.example.js_incorporation.repository.SesionKaiju
import com.example.js_incorporation.viewmodels.MainViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        viewModel = MainViewModel()
    }

    @After
    fun tearDown() {
        SesionKaiju.cerrar()
    }

    @Test
    fun `iniciarSesion guarda el usuario actual`() {
        val usuario = Usuario("12345678-5", "Ana Soto", "ana@kaiju.cl", Rol.SUPERVISOR)

        viewModel.iniciarSesion(usuario)

        assertEquals("Ana Soto", viewModel.usuarioActual.value?.nombreCompleto)
        assertEquals(Rol.SUPERVISOR, viewModel.usuarioActual.value?.rol)
    }

    @Test
    fun `actualizarNombreUsuario actualiza el nombre del usuario actual`() {
        val usuario = Usuario("12345678-5", "Ana Soto", "ana@kaiju.cl", Rol.ADMIN)
        viewModel.iniciarSesion(usuario)

        viewModel.actualizarNombreUsuario("Ana Maria Soto")

        assertEquals("Ana Maria Soto", viewModel.usuarioActual.value?.nombreCompleto)
        assertEquals("12345678-5", viewModel.usuarioActual.value?.rut)
    }

    @Test
    fun `cerrarSesion limpia usuario y token`() {
        val usuario = Usuario("12345678-5", "Ana Soto", "ana@kaiju.cl", Rol.ADMIN)
        SesionKaiju.iniciar("token-jwt-123")
        viewModel.iniciarSesion(usuario)

        viewModel.cerrarSesion()

        assertNull(viewModel.usuarioActual.value)
        assertNull(SesionKaiju.token)
    }

    @Test
    fun `navigateTo emite evento NavigateTo`() = runTest {
        val evento = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.navigationEvents.first()
        }

        viewModel.navigateTo(Screen.Inventario)
        advanceUntilIdle()

        val recibido = evento.await()
        assertTrue(recibido is NavigationEvent.NavigateTo)
        assertEquals(Screen.Inventario, (recibido as NavigationEvent.NavigateTo).route)
    }

    @Test
    fun `navigateBack y navigateUp emiten sus eventos`() = runTest {
        val backEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.navigationEvents.first()
        }
        viewModel.navigateBack()
        advanceUntilIdle()
        assertEquals(NavigationEvent.PopBackStack, backEvent.await())

        val upEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.navigationEvents.first()
        }
        viewModel.navigateUp()
        advanceUntilIdle()
        assertEquals(NavigationEvent.NavigateUp, upEvent.await())
    }
}