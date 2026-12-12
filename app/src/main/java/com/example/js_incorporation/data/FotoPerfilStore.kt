package com.example.js_incorporation.data

import java.io.File
import java.io.InputStream

class FotoPerfilStore(private val directorio: File) {

    fun archivo(rut: String): File {
        val clave = clave(rut)
        require(clave.isNotEmpty()) { "RUT inválido" }
        return File(directorio, "perfil_$clave.jpg")
    }

    fun obtener(rut: String): File? =
        if (clave(rut).isEmpty()) null else archivo(rut).takeIf { it.isFile }

    fun guardar(rut: String, contenido: InputStream): File {
        val destino = archivo(rut)
        directorio.mkdirs()
        val temporal = File(directorio, "${destino.name}.tmp")
        temporal.outputStream().use { salida -> contenido.copyTo(salida) }
        if (!temporal.renameTo(destino)) {
            temporal.copyTo(destino, overwrite = true)
            temporal.delete()
        }
        return destino
    }

    fun eliminar(rut: String): Boolean = obtener(rut)?.delete() ?: false

    private fun clave(rut: String): String =
        rut.filter { it.isDigit() || it.equals('K', ignoreCase = true) }.uppercase()
}