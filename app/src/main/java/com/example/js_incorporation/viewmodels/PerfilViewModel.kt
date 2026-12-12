package com.example.js_incorporation.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.js_incorporation.data.FotoPerfilStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PerfilViewModel(application: Application) : AndroidViewModel(application) {
    private val store = FotoPerfilStore(File(application.filesDir, "fotos_perfil"))

    private val _imagenUri = MutableStateFlow<Uri?>(null)
    val imagenUri: StateFlow<Uri?> = _imagenUri.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarFoto(rut: String?) {
        _imagenUri.value = rut?.let { store.obtener(it) }?.let { Uri.fromFile(it) }
    }

    fun guardarFoto(rut: String?, origen: Uri?) {
        if (rut == null || origen == null) return
        viewModelScope.launch {
            val guardada = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver
                        .openInputStream(origen)
                        ?.use { store.guardar(rut, it) } != null
                }.getOrDefault(false)
            }
            if (guardada) {
                _error.value = null
                cargarFoto(rut)
            } else {
                _error.value = "No se pudo guardar la foto"
            }
        }
    }
}