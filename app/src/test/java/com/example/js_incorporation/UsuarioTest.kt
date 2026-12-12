package com.example.js_incorporation

import com.example.js_incorporation.model.Rol
import com.example.js_incorporation.model.Usuario
import com.example.js_incorporation.model.esAdmin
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
    fun soloExistenLosRolesAdminYBodega() {
        assertEquals(setOf(Rol.ADMIN, Rol.BODEGA), Rol.entries.toSet())
    }

    @Test
    fun lasEtiquetasDeRolSonLasEsperadas() {
        assertEquals("Admin", Rol.ADMIN.etiqueta)
        assertEquals("Bodega", Rol.BODEGA.etiqueta)
    }

    @Test
    fun elAdminEsAdmin() {
        assertTrue(usuario(Rol.ADMIN).esAdmin)
    }

    @Test
    fun bodegaNoEsAdmin() {
        assertFalse(usuario(Rol.BODEGA).esAdmin)
    }

    @Test
    fun sinUsuarioNoEsAdmin() {
        val sinSesion: Usuario? = null
        assertFalse(sinSesion.esAdmin)
    }

    @Test
    fun laRespuestaDelServidorSeConvierteAUsuario() {
        val usuario = respuesta("ADMIN").aUsuario()

        assertEquals("12345678-5", usuario.rut)
        assertEquals("Ana Soto", usuario.nombreCompleto)
        assertEquals("ana@kaiju.cl", usuario.email)
        assertEquals(Rol.ADMIN, usuario.rol)
    }

    @Test
    fun unRolDesconocidoDelServidorSeTrataComoBodega() {
        assertEquals(Rol.BODEGA, respuesta("VENTAS").aUsuario().rol)
    }
}