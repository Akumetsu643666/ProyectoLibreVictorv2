package com.example.proyectolibrevictor

import com.google.firebase.Timestamp

data class Publicacion(
    val id: String = "",
    val autorUid: String = "",
    val autorNombre: String = "",
    val texto: String = "",
    val imagenUrl: String = "",
    val juegoTitulo: String = "",
    val juegoPlataforma: String = "",
    val fecha: Timestamp? = null
)