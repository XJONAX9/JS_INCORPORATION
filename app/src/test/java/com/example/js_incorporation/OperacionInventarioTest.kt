package com.example.js_incorporation

import com.example.js_incorporation.model.EntradaInventario
import com.example.js_incorporation.model.MovimientoDto
import com.example.js_incorporation.model.OperacionInventario
import com.example.js_incorporation.model.Producto
import com.example.js_incorporation.model.ProductoExterno
import com.example.js_incorporation.model.SalidaInventario
import com.example.js_incorporation.viewmodels.Movimiento
import org.junit.Assert.assertEquals
import org.junit.Test

class OperacionInventarioTest {

    @Test
    fun polimorfismoOperacionInventarioRetornaTipoCorrecto() {
        val base = OperacionInventario("KAI-01", 5)
        val entrada: OperacionInventario = EntradaInventario("KAI-01", 10)
        val salida: OperacionInventario = SalidaInventario("KAI-02", 3)

        assertEquals("Operación de inventario", base.obtenerTipo())
        assertEquals("Entrada", entrada.obtenerTipo())
        assertEquals(10, entrada.cantidad)
        assertEquals("Salida", salida.obtenerTipo())
        assertEquals("KAI-02", salida.codigoProducto)
    }

    @Test
    fun modelosDeDatosGuardanSusPropiedades() {
        val prod = Producto("KAI-01", "Godzilla", "Figuras", 12, 3, "Admin", "admin@kaiju.cl")
        val movDto = MovimientoDto(1L, "ENTRADA", 5, "2026-12-13", "KAI-01", "admin@kaiju.cl")
        val mov = Movimiento("KAI-01", "Godzilla", "ENTRADA", 5, "2026-12-13", 17, 3)
        val ext = ProductoExterno(1, "Figura", 29.99, "coleccion", "https://img.test/a.png")

        assertEquals("Godzilla", prod.nombre)
        assertEquals("ENTRADA", movDto.tipoMovimiento)
        assertEquals(17, mov.stockResultante)
        assertEquals(29.99, ext.price, 0.01)
    }
}