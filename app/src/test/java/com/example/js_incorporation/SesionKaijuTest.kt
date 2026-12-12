package com.example.js_incorporation

import com.example.js_incorporation.repository.SesionKaiju
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesionKaijuTest {

    @After
    fun limpiar() {
        SesionKaiju.cerrar()
    }

    @Test
    fun iniciarGuardaElToken() {
        SesionKaiju.iniciar("abc123")
        assertEquals("abc123", SesionKaiju.token)
    }

    @Test
    fun cerrarBorraElToken() {
        SesionKaiju.iniciar("abc123")
        SesionKaiju.cerrar()
        assertNull(SesionKaiju.token)
    }

    @Test
    fun expirarBorraElToken() {
        SesionKaiju.iniciar("abc123")
        SesionKaiju.expirar()
        assertNull(SesionKaiju.token)
    }

    @Test
    fun expirarSinSesionNoHaceNada() {
        SesionKaiju.expirar()
        assertNull(SesionKaiju.token)
    }

    @Test
    fun expirarAvisaQueLaSesionTermino() = runBlocking {
        SesionKaiju.iniciar("abc123")
        val aviso = async(start = CoroutineStart.UNDISPATCHED) {
            SesionKaiju.sesionExpirada.first()
        }

        SesionKaiju.expirar()

        withTimeout(1000) { aviso.await() }
        Unit
    }
}