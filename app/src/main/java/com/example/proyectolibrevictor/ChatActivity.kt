package com.example.proyectolibrevictor

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatActivity : AppCompatActivity() {

    private val viewModel: ChatViewModel by viewModels()
    private lateinit var adapter: MensajeAdapter
    private lateinit var rvMensajes: RecyclerView
    private lateinit var etMensaje: EditText

    private var otroUid: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        otroUid = intent.getStringExtra("otroUid").orEmpty()
        val otroNombre = intent.getStringExtra("otroNombre").orEmpty().ifBlank { "Chat" }

        if (otroUid.isBlank()) {
            Toast.makeText(this, "Conversación no válida", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tvChatTitulo = findViewById<TextView>(R.id.tvChatTitulo)
        val progressChat = findViewById<ProgressBar>(R.id.progressChat)
        rvMensajes = findViewById(R.id.rvMensajes)
        etMensaje = findViewById(R.id.etMensaje)
        val btnEnviarMensaje = findViewById<Button>(R.id.btnEnviarMensaje)

        tvChatTitulo.text = otroNombre

        adapter = MensajeAdapter(emptyList(), viewModel.uidActual())
        rvMensajes.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMensajes.adapter = adapter

        btnEnviarMensaje.setOnClickListener {
            viewModel.enviarMensaje(otroUid, etMensaje.text.toString())
        }

        viewModel.mensajes.observe(this) { lista ->
            adapter.actualizarLista(lista)
            if (lista.isNotEmpty()) {
                rvMensajes.scrollToPosition(lista.size - 1)
            }
        }

        viewModel.mensajeEnviado.observe(this) { enviado ->
            if (enviado) {
                etMensaje.setText("")
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressChat.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.iniciarEscuchaMensajes(otroUid)
    }

    override fun onStop() {
        super.onStop()
        viewModel.detenerEscuchaMensajes()
    }
}