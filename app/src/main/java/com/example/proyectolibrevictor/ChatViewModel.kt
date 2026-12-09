package com.example.proyectolibrevictor

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration

class ChatViewModel(
    private val repository: ComunidadRepository = ComunidadRepository()
) : ViewModel() {

    private var listenerConversaciones: ListenerRegistration? = null
    private var listenerMensajes: ListenerRegistration? = null

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _conversaciones = MutableLiveData<List<Conversacion>>(emptyList())
    val conversaciones: LiveData<List<Conversacion>> = _conversaciones

    private val _mensajes = MutableLiveData<List<Mensaje>>(emptyList())
    val mensajes: LiveData<List<Mensaje>> = _mensajes

    private val _mensajeEnviado = MutableLiveData(false)
    val mensajeEnviado: LiveData<Boolean> = _mensajeEnviado

    fun uidActual(): String = repository.uidActual().orEmpty()

    fun idConversacionCon(otroUid: String): String {
        val uid = uidActual()
        return if (uid.isNotBlank() && otroUid.isNotBlank()) {
            repository.idConversacionEntre(uid, otroUid)
        } else {
            ""
        }
    }

    fun iniciarEscuchaConversaciones() {
        if (listenerConversaciones != null) return
        _cargando.value = true
        _error.value = null

        listenerConversaciones = repository.escucharConversaciones { lista, err ->
            _cargando.value = false
            if (err != null) {
                _error.value = err
            } else {
                _conversaciones.value = lista
            }
        }
    }

    fun detenerEscuchaConversaciones() {
        listenerConversaciones?.remove()
        listenerConversaciones = null
    }

    fun iniciarEscuchaMensajes(otroUid: String) {
        val convId = idConversacionCon(otroUid)
        if (convId.isBlank() || listenerMensajes != null) return

        _cargando.value = true
        _error.value = null

        listenerMensajes = repository.escucharMensajes(convId) { lista, err ->
            _cargando.value = false
            if (err != null) {
                _error.value = err
            } else {
                _mensajes.value = lista
            }
        }
    }

    fun detenerEscuchaMensajes() {
        listenerMensajes?.remove()
        listenerMensajes = null
    }

    fun enviarMensaje(otroUid: String, texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) {
            _error.value = "Escribe un mensaje"
            return
        }

        _mensajeEnviado.value = false
        _error.value = null

        repository.enviarMensaje(otroUid, limpio) { ok, err ->
            if (ok) {
                _mensajeEnviado.value = true
            } else {
                _error.value = err ?: "Error al enviar el mensaje"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        detenerEscuchaConversaciones()
        detenerEscuchaMensajes()
    }
}