package com.example.js_incorporation.model

enum class Rol(val etiqueta: String) {
    BODEGA("Bodega"),
    ADMIN("Admin"),
    SUPERVISOR("Supervisor"),
    AUDITOR("Auditor")
}

data class Usuario(
    val rut: String,
    val nombreCompleto: String,
    val email: String,
    val rol: Rol
)

val Usuario?.esAdmin: Boolean
    get() = this?.rol == Rol.ADMIN

val Usuario?.puedeGestionarInventario: Boolean
    get() = this?.rol == Rol.ADMIN || this?.rol == Rol.BODEGA || this?.rol == Rol.SUPERVISOR