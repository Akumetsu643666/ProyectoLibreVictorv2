package com.example.proyectolibrevictor

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class PerfilUsuarioActivity : AppCompatActivity() {

    private val viewModel: PerfilViewModel by viewModels()
    private var nombreUsuarioCargado: String = "Chat"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_usuario)

        val uidOtro = intent.getStringExtra("uid").orEmpty()
        if (uidOtro.isBlank()) {
            Toast.makeText(this, "Usuario no válido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val ivOtroFoto = findViewById<ImageView>(R.id.ivOtroFoto)
        val tvOtroNombre = findViewById<TextView>(R.id.tvOtroNombre)
        val tvOtroDescripcion = findViewById<TextView>(R.id.tvOtroDescripcion)
        val btnEnviarMensaje = findViewById<Button>(R.id.btnEnviarMensaje)
        val progressOtroPerfil = findViewById<ProgressBar>(R.id.progressOtroPerfil)

        viewModel.perfil.observe(this) { perfil ->
            if (perfil != null) {
                val nombreMostrar = perfil.nombre.ifBlank { "Usuario sin nombre" }
                nombreUsuarioCargado = nombreMostrar
                tvOtroNombre.text = nombreMostrar
                tvOtroDescripcion.text = perfil.descripcion.ifBlank { "Sin descripción" }

                if (perfil.fotoUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(perfil.fotoUrl)
                        .placeholder(R.mipmap.ic_launcher)
                        .into(ivOtroFoto)
                } else {
                    ivOtroFoto.setImageResource(R.mipmap.ic_launcher)
                }
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressOtroPerfil.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }

        btnEnviarMensaje.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("otroUid", uidOtro)
                putExtra("otroNombre", nombreUsuarioCargado)
            }
            startActivity(intent)
        }

        viewModel.cargarPerfil(uidOtro)
    }
}