package com.example.proyectolibrevictor

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class MiPerfilActivity : AppCompatActivity() {

    private val viewModel: PerfilViewModel by viewModels()
    private var fotoActualUrl: String = ""

    private lateinit var etNombrePerfil: EditText
    private lateinit var etDescripcionPerfil: EditText

    private val selectorImagen = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewModel.subirYActualizarFotoPerfil(
                context = this,
                uri = uri,
                nombreActual = etNombrePerfil.text.toString(),
                descripcionActual = etDescripcionPerfil.text.toString()
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mi_perfil)

        val ivFotoPerfil = findViewById<ImageView>(R.id.ivFotoPerfil)
        val btnCambiarFoto = findViewById<Button>(R.id.btnCambiarFoto)
        etNombrePerfil = findViewById(R.id.etNombrePerfil)
        etDescripcionPerfil = findViewById(R.id.etDescripcionPerfil)
        val btnGuardarPerfil = findViewById<Button>(R.id.btnGuardarPerfil)
        val progressPerfil = findViewById<ProgressBar>(R.id.progressPerfil)

        btnCambiarFoto.setOnClickListener {
            selectorImagen.launch("image/*")
        }

        viewModel.perfil.observe(this) { perfil ->
            if (perfil != null) {
                etNombrePerfil.setText(perfil.nombre)
                etDescripcionPerfil.setText(perfil.descripcion)
                fotoActualUrl = perfil.fotoUrl

                if (perfil.fotoUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(perfil.fotoUrl)
                        .placeholder(R.mipmap.ic_launcher)
                        .into(ivFotoPerfil)
                } else {
                    ivFotoPerfil.setImageResource(R.mipmap.ic_launcher)
                }
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressPerfil.visibility = if (cargando) View.VISIBLE else View.GONE
            btnGuardarPerfil.isEnabled = !cargando
            btnCambiarFoto.isEnabled = !cargando
        }

        viewModel.error.observe(this) { mensajeError ->
            if (!mensajeError.isNullOrBlank()) {
                Toast.makeText(this, mensajeError, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.guardadoOk.observe(this) { guardado ->
            if (guardado) {
                Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show()
            }
        }

        btnGuardarPerfil.setOnClickListener {
            viewModel.guardarPerfil(
                nombre = etNombrePerfil.text.toString(),
                descripcion = etDescripcionPerfil.text.toString(),
                fotoUrlActual = fotoActualUrl
            )
        }

        viewModel.cargarPerfil()
    }
}