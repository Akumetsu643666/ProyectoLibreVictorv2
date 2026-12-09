package com.example.proyectolibrevictor

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FeedActivity : AppCompatActivity() {

    private val viewModel: FeedViewModel by viewModels()
    private lateinit var adapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        val btnNuevaPublicacion = findViewById<Button>(R.id.btnNuevaPublicacion)
        val progressFeed = findViewById<ProgressBar>(R.id.progressFeed)
        val rvFeed = findViewById<RecyclerView>(R.id.rvFeed)

        adapter = PostAdapter(
            posts = emptyList(),
            uidActual = viewModel.uidActual(),
            onBorrarClick = { post ->
                AlertDialog.Builder(this)
                    .setTitle("Borrar publicación")
                    .setMessage("¿Seguro que quieres borrar esta publicación?")
                    .setPositiveButton("Borrar") { _, _ ->
                        viewModel.borrarPublicacion(post.id)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        rvFeed.layoutManager = LinearLayoutManager(this)
        rvFeed.adapter = adapter

        btnNuevaPublicacion.setOnClickListener {
            startActivity(Intent(this, CrearPostActivity::class.java))
        }

        viewModel.publicaciones.observe(this) { lista ->
            adapter.actualizarLista(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            progressFeed.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.iniciarEscuchaFeed()
    }

    override fun onStop() {
        super.onStop()
        viewModel.detenerEscuchaFeed()
    }
}