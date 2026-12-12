package com.example.js_incorporation

import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.model.Usuario
import com.example.js_incorporation.model.esAdmin
import com.example.js_incorporation.model.puedeGestionarInventario
import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.viewmodels.aUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioTest {

    private fun usuario(rol: Rol) = Usuario("12345678-5", "Ana Soto", "ana@kaiju.cl", rol)

    private fun respuesta(rol: String) = UsuarioKaijuResponse(
        id = 1,
        rut = "12345678-5",
        nombreCompleto = "Ana Soto",
        email = "ana@kaiju.cl",
        rol = rol
    )

    @Test
    fun existenLosCuatroRolesRequeridos() {
        assertEquals(
            setOf(Rol.ADMIN, Rol.BODEGA, Rol.SUPERVISOR, Rol.AUDITOR),
            Rol.entries.toSet()
        )
    }

    @Test
    fun lasEtiquetasDeRolSonLasEsperadas() {
        assertEquals("Admin", Rol.ADMIN.etiqueta)
        assertEquals("Bodega", Rol.BODEGA.etiqueta)
        assertEquals("Supervisor", Rol.SUPERVISOR.etiqueta)
        assertEquals("Auditor", Rol.AUDITOR.etiqueta)
    }

    @Test
    fun elAdminEsAdmin() {
        assertTrue(usuario(Rol.ADMIN).esAdmin)
    }

    @Test
    fun otrosRolesNoSonAdmin() {
        assertFalse(usuario(Rol.BODEGA).esAdmin)
        assertFalse(usuario(Rol.SUPERVISOR).esAdmin)
        assertFalse(usuario(Rol.AUDITOR).esAdmin)
    }

    @Test
    fun permisosDeInventarioSegunRol() {
        assertTrue(usuario(Rol.ADMIN).puedeGestionarInventario)
        assertTrue(usuario(Rol.BODEGA).puedeGestionarInventario)
        assertTrue(usuario(Rol.SUPERVISOR).puedeGestionarInventario)
        assertFalse(usuario(Rol.AUDITOR).puedeGestionarInventario)
    }

    @Test
    fun sinUsuarioNoEsAdmin() {
        val sinSesion: Usuario? = null
        assertFalse(sinSesion.esAdmin)
    }

    @Test
    fun laRespuestaDelServidorSeConvierteAUsuario() {
        val usuario = respuesta("SUPERVISOR").aUsuario()

        assertEquals("12345678-5", usuario.rut)
        assertEquals("Ana Soto", usuario.nombreCompleto)
        assertEquals("ana@kaiju.cl", usuario.email)
        assertEquals(Rol.SUPERVISOR, usuario.rol)
    }

    @Test
    fun unRolDesconocidoDelServidorSeTrataComoBodega() {
        assertEquals(Rol.BODEGA, respuesta("VENTAS").aUsuario().rol)
    }
}