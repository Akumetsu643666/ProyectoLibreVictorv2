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

class ConversacionesActivity : AppCompatActivity() {

    private val viewModel: ChatViewModel by viewModels()
    private lateinit var adapter: ConversacionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversaciones)

        val progressConversaciones = findViewById<ProgressBar>(R.id.progressConversaciones)
        val rvConversaciones = findViewById<RecyclerView>(R.id.rvConversaciones)

        adapter = ConversacionAdapter(emptyList()) { conv ->
            if (conv.otroUsuarioUid.isNotBlank()) {
                val intent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("otroUid", conv.otroUsuarioUid)
                    putExtra("otroNombre", conv.otroUsuarioNombre)
                }
                startActivity(intent)
            }
        }

        rvConversaciones.layoutManager = LinearLayoutManager(this)
        rvConversaciones.adapter = adapter

        viewModel.conversaciones.observe(this) { lista ->
            adapter.actualizarLista(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            progressConversaciones.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.iniciarEscuchaConversaciones()
    }

    override fun onStop() {
        super.onStop()
        viewModel.detenerEscuchaConversaciones()
    }
}