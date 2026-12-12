package com.example.js_incorporation

import com.example.js_incorporation.data.FotoPerfilStore
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FotoPerfilStoreTest {
    @get:Rule
    val carpeta = TemporaryFolder()

    private lateinit var directorio: File
    private lateinit var store: FotoPerfilStore

    @Before
    fun preparar() {
        directorio = File(carpeta.root, "fotos_perfil")
        store = FotoPerfilStore(directorio)
    }

    @Test
    fun sinFotoGuardadaDevuelveNull() {
        assertNull(store.obtener("12.345.678-5"))
    }

    @Test
    fun guardaYRecuperaLaFotoDelUsuario() {
        val bytes = byteArrayOf(1, 2, 3, 4)
        store.guardar("12.345.678-5", bytes.inputStream())

        val archivo = store.obtener("12.345.678-5")

        assertTrue(archivo != null)
        assertArrayEquals(bytes, archivo!!.readBytes())
    }

    @Test
    fun cadaUsuarioTieneSuPropiaFoto() {
        store.guardar("12.345.678-5", byteArrayOf(1).inputStream())
        store.guardar("9.876.543-2", byteArrayOf(2).inputStream())

        assertArrayEquals(byteArrayOf(1), store.obtener("12.345.678-5")!!.readBytes())
        assertArrayEquals(byteArrayOf(2), store.obtener("9.876.543-2")!!.readBytes())
        assertNotEquals(store.archivo("12.345.678-5"), store.archivo("9.876.543-2"))
    }

    @Test
    fun elMismoRutConDistintoFormatoUsaElMismoArchivo() {
        assertEquals(store.archivo("12.345.678-5"), store.archivo("12345678-5"))
        assertEquals(store.archivo("1.234.567-k"), store.archivo("1234567-K"))
    }

    @Test
    fun guardarDeNuevoReemplazaLaFotoAnterior() {
        store.guardar("12.345.678-5", byteArrayOf(1, 1).inputStream())
        store.guardar("12.345.678-5", byteArrayOf(9).inputStream())

        assertArrayEquals(byteArrayOf(9), store.obtener("12.345.678-5")!!.readBytes())
        assertEquals(1, directorio.listFiles()!!.size)
    }

    @Test
    fun eliminarBorraSoloLaFotoDeEseUsuario() {
        store.guardar("12.345.678-5", byteArrayOf(1).inputStream())
        store.guardar("9.876.543-2", byteArrayOf(2).inputStream())

        assertTrue(store.eliminar("12.345.678-5"))

        assertNull(store.obtener("12.345.678-5"))
        assertTrue(store.obtener("9.876.543-2") != null)
        assertFalse(store.eliminar("12.345.678-5"))
    }

    @Test
    fun unRutVacioNoTieneFotoYNoSePuedeGuardar() {
        assertNull(store.obtener(""))
        assertThrows(IllegalArgumentException::class.java) {
            store.guardar("", byteArrayOf(1).inputStream())
        }
    }
}