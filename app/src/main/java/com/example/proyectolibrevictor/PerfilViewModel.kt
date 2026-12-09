package com.example.proyectolibrevictor

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PerfilViewModel(
    private val repository: ComunidadRepository = ComunidadRepository()
) : ViewModel() {

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _perfil = MutableLiveData<UsuarioPerfil?>(null)
    val perfil: LiveData<UsuarioPerfil?> = _perfil

    private val _usuarios = MutableLiveData<List<UsuarioPerfil>>(emptyList())
    val usuarios: LiveData<List<UsuarioPerfil>> = _usuarios

    private val _guardadoOk = MutableLiveData(false)
    val guardadoOk: LiveData<Boolean> = _guardadoOk

    fun cargarPerfil(uid: String? = repository.uidActual()) {
        if (uid.isNullOrBlank()) {
            _error.value = "No hay usuario disponible"
            return
        }
        _cargando.value = true
        _error.value = null
        repository.obtenerPerfil(uid) { resultado, err ->
            _cargando.value = false
            if (err != null) {
                _error.value = err
            } else {
                _perfil.value = resultado
            }
        }
    }

    fun guardarPerfil(
        nombre: String,
        descripcion: String,
        fotoUrlActual: String = _perfil.value?.fotoUrl.orEmpty()
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            _error.value = "El nombre no puede estar vacío"
            return
        }
        _cargando.value = true
        _error.value = null
        _guardadoOk.value = false
        repository.actualizarPerfilPropio(nombreLimpio, descripcion.trim(), fotoUrlActual) { ok, err ->
            _cargando.value = false
            if (ok) {
                _guardadoOk.value = true
                cargarPerfil()
            } else {
                _error.value = err ?: "No se pudo guardar"
            }
        }
    }

    fun subirYActualizarFotoPerfil(
        context: Context,
        uri: Uri,
        nombreActual: String,
        descripcionActual: String
    ) {
        _cargando.value = true
        _error.value = null
        _guardadoOk.value = false

        repository.subirImagenCloudinary(context, uri) { url, err ->
            if (url == null) {
                _cargando.value = false
                _error.value = err ?: "Error al subir la foto"
                return@subirImagenCloudinary
            }

            val nombreAguardar = nombreActual.trim().ifBlank {
                _perfil.value?.nombre?.ifBlank { "Usuario" } ?: "Usuario"
            }
            repository.actualizarPerfilPropio(nombreAguardar, descripcionActual.trim(), url) { ok, errFirestore ->
                _cargando.value = false
                if (ok) {
                    _guardadoOk.value = true
                    cargarPerfil()
                } else {
                    _error.value = errFirestore ?: "No se pudo guardar la foto en el perfil"
                }
            }
        }
    }

    fun cargarUsuarios() {
        _cargando.value = true
        _error.value = null
        repository.listarUsuarios { lista, err ->
            _cargando.value = false
            if (err != null) {
                _error.value = err
            } else {
                _usuarios.value = lista
            }
        }
    }
}