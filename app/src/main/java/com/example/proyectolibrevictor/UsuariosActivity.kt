package com.example.proyectolibrevictor

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class UsuariosActivity : AppCompatActivity() {

    private val viewModel: PerfilViewModel by viewModels()
    private lateinit var adapter: UsuarioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_usuarios)

        val progressUsuarios = findViewById<ProgressBar>(R.id.progressUsuarios)
        val rvUsuarios = findViewById<RecyclerView>(R.id.rvUsuarios)

        adapter = UsuarioAdapter(emptyList()) { usuario ->
            val intent = Intent(this, PerfilUsuarioActivity::class.java).apply {
                putExtra("uid", usuario.uid)
            }
            startActivity(intent)
        }

        rvUsuarios.layoutManager = LinearLayoutManager(this)
        rvUsuarios.adapter = adapter

        viewModel.usuarios.observe(this) { lista ->
            adapter.actualizarLista(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            progressUsuarios.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.cargarUsuarios()
    }
}