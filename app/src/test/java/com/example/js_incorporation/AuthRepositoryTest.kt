package com.example.js_incorporation

import com.example.js_incorporation.network.ActualizarPerfilRequest
import com.example.js_incorporation.network.KaijuAuthApi
import com.example.js_incorporation.network.LoginKaijuRequest
import com.example.js_incorporation.network.LoginKaijuResponse
import com.example.js_incorporation.network.MensajeResponse
import com.example.js_incorporation.network.RecuperarPasswordRequest
import com.example.js_incorporation.network.RegistroKaijuRequest
import com.example.js_incorporation.network.SolicitarRecuperacionRequest
import com.example.js_incorporation.network.SolicitarRecuperacionResponse
import com.example.js_incorporation.network.UsuarioKaijuResponse
import com.example.js_incorporation.repository.AuthException
import com.example.js_incorporation.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private class ApiFalsa : KaijuAuthApi {
    var alLogin: (LoginKaijuRequest) -> LoginKaijuResponse = { throw IllegalStateException() }
    var alRegistrar: (RegistroKaijuRequest) -> UsuarioKaijuResponse = { throw IllegalStateException() }
    var alListar: () -> List<UsuarioKaijuResponse> = { emptyList() }
    var alEliminar: (Long) -> Unit = { }
    var alActualizarPerfil: (ActualizarPerfilRequest) -> UsuarioKaijuResponse = { throw IllegalStateException() }
    var alSolicitarRecuperacion: (SolicitarRecuperacionRequest) -> SolicitarRecuperacionResponse = { throw IllegalStateException() }
    var alRecuperarPassword: (RecuperarPasswordRequest) -> MensajeResponse = { throw IllegalStateException() }

    override suspend fun registrar(request: RegistroKaijuRequest) = alRegistrar(request)
    override suspend fun login(request: LoginKaijuRequest) = alLogin(request)
    override suspend fun listarUsuarios() = alListar()
    override suspend fun eliminarUsuario(id: Long) = alEliminar(id)
    override suspend fun actualizarPerfil(request: ActualizarPerfilRequest) = alActualizarPerfil(request)
    override suspend fun solicitarRecuperacion(request: SolicitarRecuperacionRequest) = alSolicitarRecuperacion(request)
    override suspend fun recuperarPassword(request: RecuperarPasswordRequest) = alRecuperarPassword(request)
}

class AuthRepositoryTest {

    private val api = ApiFalsa()
    private val repository = AuthRepository(api)

    private val usuario = UsuarioKaijuResponse(1, "12345678-5", "Ana Soto", "ana@kaiju.cl", "ADMIN")

    private fun http(codigo: Int, cuerpo: String = ""): HttpException =
        HttpException(
            Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType()))
        )

    @Test
    fun loginLimpiaElEmailAntesDeEnviarlo() = runBlocking {
        var enviado: LoginKaijuRequest? = null
        api.alLogin = {
            enviado = it
            LoginKaijuResponse("token", "Bearer", 3600, usuario)
        }

        val respuesta = repository.login("  ANA@Kaiju.CL ", "123456")

        assertEquals("ana@kaiju.cl", enviado?.email)
        assertEquals("123456", enviado?.password)
        assertEquals("token", respuesta.accessToken)
    }

    @Test
    fun loginConCredencialesMalasDiceEmailOContrasenaIncorrectos() {
        api.alLogin = { throw http(401) }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.login("ana@kaiju.cl", "mala") }
        }

        assertEquals("Email o contraseña incorrectos", error.message)
    }

    @Test
    fun sinConexionDiceQueNoSePudoConectar() {
        api.alLogin = { throw IOException("sin red") }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.login("ana@kaiju.cl", "123456") }
        }

        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", error.message)
    }

    @Test
    fun registrarLimpiaLosDatosYEnviaElRol() = runBlocking {
        var enviado: RegistroKaijuRequest? = null
        api.alRegistrar = {
            enviado = it
            usuario
        }

        repository.registrar("  Ana Soto ", " 12345678-5 ", " ANA@Kaiju.cl ", "123456", "BODEGA")

        assertEquals("Ana Soto", enviado?.nombreCompleto)
        assertEquals("12345678-5", enviado?.rut)
        assertEquals("ana@kaiju.cl", enviado?.email)
        assertEquals("BODEGA", enviado?.rol)
    }

    @Test
    fun registrarDuplicadoSinMensajeUsaElTextoPorDefecto() {
        api.alRegistrar = { throw http(409) }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", "ADMIN") }
        }

        assertEquals("El RUT o el email ya están registrados", error.message)
    }

    @Test
    fun usaElMensajeQueEnviaElServidor() {
        api.alRegistrar = { throw http(409, """{"mensaje":"Ya hay un admin registrado"}""") }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", "ADMIN") }
        }

        assertEquals("Ya hay un admin registrado", error.message)
    }

    @Test
    fun datosInvalidosSinMensajeDicenDatosInvalidos() {
        api.alRegistrar = { throw http(400) }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.registrar("Ana Soto", "12345678-5", "ana@kaiju.cl", "123456", "ADMIN") }
        }

        assertEquals("Datos inválidos", error.message)
    }

    @Test
    fun listarConSesionVencidaPideIniciarSesionDeNuevo() {
        api.alListar = { throw http(401) }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.listarUsuarios() }
        }

        assertEquals("Sesión no válida. Inicia sesión nuevamente", error.message)
    }

    @Test
    fun errorDelServidorIncluyeElCodigo() {
        api.alEliminar = { throw http(500) }

        val error = assertThrows(AuthException::class.java) {
            runBlocking { repository.eliminarUsuario(1) }
        }

        assertEquals("Error del servidor (500)", error.message)
    }

    @Test
    fun actualizarPerfilEnviaNombreLimpio() = runBlocking {
        var enviado: ActualizarPerfilRequest? = null
        api.alActualizarPerfil = {
            enviado = it
            usuario.copy(nombreCompleto = it.nombreCompleto)
        }

        val resp = repository.actualizarPerfil("  Ana Maria Soto  ")

        assertEquals("Ana Maria Soto", enviado?.nombreCompleto)
        assertEquals("Ana Maria Soto", resp.nombreCompleto)
    }

    @Test
    fun recuperarPasswordEnviaCodigoYEmailNormalizado() = runBlocking {
        var enviado: RecuperarPasswordRequest? = null
        api.alRecuperarPassword = {
            enviado = it
            MensajeResponse("Contraseña actualizada correctamente")
        }

        val msg = repository.recuperarPassword(" ANA@KAIJU.CL ", " 123456 ", "nueva123")

        assertEquals("ana@kaiju.cl", enviado?.email)
        assertEquals("123456", enviado?.codigo)
        assertEquals("nueva123", enviado?.nuevaPassword)
        assertEquals("Contraseña actualizada correctamente", msg)
    }

    @Test
    fun solicitarRecuperacionNormalizaEmailYRetornaCodigo() = runBlocking {
        var enviado: SolicitarRecuperacionRequest? = null
        api.alSolicitarRecuperacion = {
            enviado = it
            SolicitarRecuperacionResponse("Código generado", "123456")
        }

        val resp = repository.solicitarRecuperacion("  ANA@Kaiju.CL ")

        assertEquals("ana@kaiju.cl", enviado?.email)
        assertEquals("123456", resp.codigoDemo)
    }

    @Test
    fun eliminarUsuarioExitosoNoLanzaError() = runBlocking {
        var eliminadoId: Long? = null
        api.alEliminar = { eliminadoId = it }

        repository.eliminarUsuario(7L)

        assertEquals(7L, eliminadoId)
    }

    @Test
    fun listarUsuariosExitosoRetornaLista() = runBlocking {
        api.alListar = { listOf(usuario) }

        val lista = repository.listarUsuarios()

        assertEquals(1, lista.size)
        assertEquals("ana@kaiju.cl", lista[0].email)
    }
}