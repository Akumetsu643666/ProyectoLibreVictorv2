package com.example.proyectolibrevictor

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class CrearPostActivity : AppCompatActivity() {

    private data class OpcionJuego(
        val titulo: String,
        val plataforma: String
    ) {
        fun etiqueta(): String = if (plataforma.isNotBlank()) "$titulo ($plataforma)" else titulo
    }

    private val viewModel: FeedViewModel by viewModels()
    private var imagenSeleccionadaUri: Uri? = null
    private var juegoSeleccionado: OpcionJuego? = null

    private lateinit var ivPreviewPost: ImageView
    private lateinit var tvJuegoSeleccionado: TextView

    private val selectorImagen = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imagenSeleccionadaUri = uri
            ivPreviewPost.visibility = View.VISIBLE
            Glide.with(this)
                .load(uri)
                .into(ivPreviewPost)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_post)

        val etTextoPost = findViewById<EditText>(R.id.etTextoPost)
        val btnSeleccionarImagenPost = findViewById<Button>(R.id.btnSeleccionarImagenPost)
        ivPreviewPost = findViewById(R.id.ivPreviewPost)
        val btnAdjuntarJuego = findViewById<Button>(R.id.btnAdjuntarJuego)
        tvJuegoSeleccionado = findViewById(R.id.tvJuegoSeleccionado)
        val btnPublicarPost = findViewById<Button>(R.id.btnPublicarPost)
        val progressCrearPost = findViewById<ProgressBar>(R.id.progressCrearPost)

        btnSeleccionarImagenPost.setOnClickListener {
            selectorImagen.launch("image/*")
        }

        btnAdjuntarJuego.setOnClickListener {
            mostrarDialogoSeleccionJuego()
        }

        viewModel.cargando.observe(this) { cargando ->
            progressCrearPost.visibility = if (cargando) View.VISIBLE else View.GONE
            btnPublicarPost.isEnabled = !cargando
            btnSeleccionarImagenPost.isEnabled = !cargando
            btnAdjuntarJuego.isEnabled = !cargando
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.publicacionCreada.observe(this) { creada ->
            if (creada) {
                Toast.makeText(this, "Publicación creada", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnPublicarPost.setOnClickListener {
            viewModel.crearPublicacion(
                texto = etTextoPost.text.toString(),
                imagenUri = imagenSeleccionadaUri,
                context = this,
                juegoTitulo = juegoSeleccionado?.titulo.orEmpty(),
                juegoPlataforma = juegoSeleccionado?.plataforma.orEmpty()
            )
        }
    }

    private fun mostrarDialogoSeleccionJuego() {
        val opciones = obtenerJuegosDisponibles()
        if (opciones.isEmpty()) {
            Toast.makeText(this, "No hay juegos disponibles para adjuntar", Toast.LENGTH_SHORT).show()
            return
        }

        val etiquetas = opciones.map { it.etiqueta() }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Selecciona un juego")
            .setItems(etiquetas) { _, which ->
                juegoSeleccionado = opciones[which]
                tvJuegoSeleccionado.visibility = View.VISIBLE
                tvJuegoSeleccionado.text = "Juego adjunto: ${opciones[which].etiqueta()}"
            }
            .setNeutralButton("Quitar juego") { _, _ ->
                juegoSeleccionado = null
                tvJuegoSeleccionado.visibility = View.GONE
                tvJuegoSeleccionado.text = ""
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun obtenerJuegosDisponibles(): List<OpcionJuego> {
        return try {
            val repoClass = Class.forName("com.example.proyectolibrevictor.GameRepository")
            val cargarMethod = repoClass.methods.firstOrNull {
                it.name == "cargarDesdeAlmacenamiento" && it.parameterTypes.size == 1
            }
            cargarMethod?.invoke(null, this)

            val listaField = repoClass.kotlin.members.firstOrNull { it.name == "juegos" }
            val rawLista = listaField?.call(GameRepository) as? List<*> ?: emptyList<Any>()

            rawLista.mapNotNull { item ->
                if (item == null) return@mapNotNull null
                val titulo = leerPropiedadString(item, listOf("titulo", "nombre", "name"))
                val plataforma = leerPropiedadString(item, listOf("plataforma", "platform", "consola"))
                if (titulo.isNotBlank()) OpcionJuego(titulo, plataforma) else null
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun leerPropiedadString(obj: Any, candidatos: List<String>): String {
        for (nombre in candidatos) {
            try {
                val prop = obj::class.members.firstOrNull { it.name == nombre }
                val valor = prop?.call(obj)?.toString().orEmpty()
                if (valor.isNotBlank()) return valor
            } catch (_: Exception) {
            }
        }
        return ""
    }
}