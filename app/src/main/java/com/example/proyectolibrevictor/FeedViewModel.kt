package com.example.proyectolibrevictor

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration

class FeedViewModel(
    private val repository: ComunidadRepository = ComunidadRepository()
) : ViewModel() {

    private var listenerFeed: ListenerRegistration? = null

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _publicaciones = MutableLiveData<List<Publicacion>>(emptyList())
    val publicaciones: LiveData<List<Publicacion>> = _publicaciones

    private val _publicacionCreada = MutableLiveData(false)
    val publicacionCreada: LiveData<Boolean> = _publicacionCreada

    fun uidActual(): String = repository.uidActual().orEmpty()

    fun iniciarEscuchaFeed(limite: Long = 50) {
        if (listenerFeed != null) return
        _cargando.value = true
        _error.value = null

        listenerFeed = repository.escucharFeed(limite) { lista, err ->
            _cargando.value = false
            if (err != null) {
                _error.value = err
            } else {
                _publicaciones.value = lista
            }
        }
    }

    fun detenerEscuchaFeed() {
        listenerFeed?.remove()
        listenerFeed = null
    }

    fun crearPublicacion(
        texto: String,
        imagenUri: Uri? = null,
        context: Context? = null,
        juegoTitulo: String = "",
        juegoPlataforma: String = ""
    ) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) {
            _error.value = "El texto no puede estar vacío"
            return
        }

        _cargando.value = true
        _error.value = null
        _publicacionCreada.value = false

        if (imagenUri != null && context != null) {
            repository.subirImagenCloudinary(context, imagenUri) { url, err ->
                if (url == null) {
                    _cargando.value = false
                    _error.value = err ?: "No se pudo subir la imagen"
                    return@subirImagenCloudinary
                }
                guardarPostEnRepo(limpio, url, juegoTitulo, juegoPlataforma)
            }
        } else {
            guardarPostEnRepo(limpio, "", juegoTitulo, juegoPlataforma)
        }
    }

    private fun guardarPostEnRepo(
        texto: String,
        imagenUrl: String,
        juegoTitulo: String,
        juegoPlataforma: String
    ) {
        repository.crearPublicacion(texto, imagenUrl, juegoTitulo, juegoPlataforma) { ok, err ->
            _cargando.value = false
            if (ok) {
                _publicacionCreada.value = true
            } else {
                _error.value = err ?: "Error al crear la publicación"
            }
        }
    }

    fun borrarPublicacion(postId: String) {
        _cargando.value = true
        _error.value = null
        repository.borrarPublicacion(postId) { ok, err ->
            _cargando.value = false
            if (!ok) {
                _error.value = err ?: "No se pudo borrar la publicación"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        detenerEscuchaFeed()
    }
}