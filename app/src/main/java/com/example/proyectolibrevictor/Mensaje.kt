package com.example.proyectolibrevictor

import com.google.firebase.Timestamp

data class Mensaje(
    val id: String = "",
    val remitenteUid: String = "",
    val texto: String = "",
    val fecha: Timestamp? = null
)