package com.example.proyectolibrevictor

import com.google.firebase.Timestamp

data class Conversacion(
    val id: String = "",
    val participantes: List<String> = emptyList(),
    val ultimoMensaje: String = "",
    val fechaUltimoMensaje: Timestamp? = null,
    val otroUsuarioUid: String = "",
    val otroUsuarioNombre: String = "",
    val otroUsuarioFotoUrl: String = ""
)