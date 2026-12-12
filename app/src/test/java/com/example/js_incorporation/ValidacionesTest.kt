package com.example.js_incorporation

import com.example.js_incorporation.ui.utils.validarConfirmacion
import com.example.js_incorporation.ui.utils.validarEmail
import com.example.js_incorporation.ui.utils.validarNombre
import com.example.js_incorporation.ui.utils.validarPassword
import com.example.js_incorporation.ui.utils.validarRut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun emailVacioEsObligatorio() {
        assertEquals("El email es obligatorio", validarEmail(""))
        assertEquals("El email es obligatorio", validarEmail("   "))
    }

    @Test
    fun passwordVaciaEsObligatoria() {
        assertEquals("La contraseña es obligatoria", validarPassword(""))
    }

    @Test
    fun passwordCortaEsInvalida() {
        assertEquals("Debe tener al menos 6 caracteres", validarPassword("12345"))
    }

    @Test
    fun passwordConSeisCaracteresEsValida() {
        assertNull(validarPassword("123456"))
    }

    @Test
    fun nombreVacioEsObligatorio() {
        assertEquals("El nombre es obligatorio", validarNombre(""))
    }

    @Test
    fun nombreSinApellidoEsInvalido() {
        assertEquals("Ingresa nombre y apellido", validarNombre("Juan"))
        assertEquals("Ingresa nombre y apellido", validarNombre("  Juan  "))
    }

    @Test
    fun nombreConApellidoEsValido() {
        assertNull(validarNombre("Juan Pérez"))
    }

    @Test
    fun confirmacionVaciaPideRepetir() {
        assertEquals("Repite la contraseña", validarConfirmacion("abcdef", ""))
    }

    @Test
    fun confirmacionDistintaNoCoincide() {
        assertEquals("Las contraseñas no coinciden", validarConfirmacion("abcdef", "abcdeg"))
    }

    @Test
    fun confirmacionIgualEsValida() {
        assertNull(validarConfirmacion("abcdef", "abcdef"))
    }

    @Test
    fun rutVacioEsObligatorio() {
        assertEquals("El RUT es obligatorio", validarRut(""))
        assertEquals("El RUT es obligatorio", validarRut("   "))
    }

    @Test
    fun rutConFormatoValidoSeAcepta() {
        assertNull(validarRut("12.345.678-5"))
        assertNull(validarRut("12345678-5"))
        assertNull(validarRut("1.234.567-K"))
        assertNull(validarRut("12.345.678-k"))
    }

    @Test
    fun rutAceptaCualquierDigitoVerificadorConFormatoValido() {
        assertNull(validarRut("12.345.678-0"))
        assertNull(validarRut("12.345.678-9"))
    }

    @Test
    fun rutConCuerpoMuyCortoOLargoEsInvalido() {
        val mensaje = "Formato inválido (ej: 12.345.678-5)"
        assertEquals(mensaje, validarRut("123456-7"))
        assertEquals(mensaje, validarRut("123.456.789-0"))
    }

    @Test
    fun rutConLetrasEnElCuerpoOEnElDigitoEsInvalido() {
        val mensaje = "Formato inválido (ej: 12.345.678-5)"
        assertEquals(mensaje, validarRut("12.34A.678-5"))
        assertEquals(mensaje, validarRut("12.345.678-X"))
    }
}