package com.example.js_incorporation

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import com.example.js_incorporation.viewmodels.PerfilViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var application: Application
    private lateinit var contentResolver: ContentResolver
    private lateinit var viewModel: PerfilViewModel

    @Before
    fun setup() {
        application = mockk(relaxed = true)
        contentResolver = mockk(relaxed = true)
        every { application.filesDir } returns tempFolder.root
        every { application.contentResolver } returns contentResolver

        mockkStatic(Uri::class)
        every { Uri.fromFile(any()) } answers {
            val file = firstArg<File>()
            mockk<Uri>(relaxed = true) {
                every { path } returns file.absolutePath
            }
        }

        viewModel = PerfilViewModel(application)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `cargarFoto con rut nulo o inexistente deja imagenUri en null`() {
        viewModel.cargarFoto(null)
        assertNull(viewModel.imagenUri.value)

        viewModel.cargarFoto("99999999-9")
        assertNull(viewModel.imagenUri.value)
    }

    @Test
    fun `guardarFoto con rut o uri nulo no hace nada`() = runTest {
        viewModel.guardarFoto(null, mockk(relaxed = true))
        viewModel.guardarFoto("12345678-5", null)
        advanceUntilIdle()

        assertNull(viewModel.imagenUri.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `guardarFoto exitosa guarda archivo y actualiza imagenUri`() = runBlocking {
        val uriOrigen = mockk<Uri>(relaxed = true)
        every { contentResolver.openInputStream(uriOrigen) } returns ByteArrayInputStream("imagen-bytes".toByteArray())

        viewModel.guardarFoto("12345678-5", uriOrigen)
        repeat(20) {
            mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()
            if (viewModel.imagenUri.value != null) return@repeat
            delay(50)
        }

        assertNull(viewModel.error.value)
        assertNotNull(viewModel.imagenUri.value)
    }

    @Test
    fun `guardarFoto cuando falla lectura establece mensaje de error`() = runBlocking {
        val uriOrigen = mockk<Uri>(relaxed = true)
        every { contentResolver.openInputStream(uriOrigen) } throws RuntimeException("Error IO")

        viewModel.guardarFoto("12345678-5", uriOrigen)
        repeat(20) {
            mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()
            if (viewModel.error.value != null) return@repeat
            delay(50)
        }

        assertEquals("No se pudo guardar la foto", viewModel.error.value)
    }
}