package com.example.proyectolibrevictor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        GameRepository.cargarDesdeAlmacenamiento(this)

        val btnIrAgregar = findViewById<Button>(R.id.btnIrAgregar)
        val btnIrListado = findViewById<Button>(R.id.btnIrListado)
        val btnIrModificar = findViewById<Button>(R.id.btnIrModificar)
        val btnIrOnline = findViewById<Button>(R.id.btnIrOnline)
        val btnIrMiPerfil = findViewById<Button>(R.id.btnIrMiPerfil)
        val btnIrUsuarios = findViewById<Button>(R.id.btnIrUsuarios)
        val btnIrFeed = findViewById<Button>(R.id.btnIrFeed)
        val btnIrMensajes = findViewById<Button>(R.id.btnIrMensajes)

        btnIrAgregar.setOnClickListener {
            val intent = Intent(this, AddGameActivity::class.java)
            startActivity(intent)
        }

        btnIrListado.setOnClickListener {
            val intent = Intent(this, ListActivity::class.java)
            startActivity(intent)
        }

        btnIrModificar.setOnClickListener {
            val intent = Intent(this, ModifyListActivity::class.java)
            startActivity(intent)
        }

        btnIrOnline.setOnClickListener {
            startActivity(Intent(this, OnlineGamesActivity::class.java))
        }

        btnIrMiPerfil.setOnClickListener {
            startActivity(Intent(this, MiPerfilActivity::class.java))
        }

        btnIrUsuarios.setOnClickListener {
            startActivity(Intent(this, UsuariosActivity::class.java))
        }

        btnIrFeed.setOnClickListener {
            startActivity(Intent(this, FeedActivity::class.java))
        }

        btnIrMensajes.setOnClickListener {
            startActivity(Intent(this, ConversacionesActivity::class.java))
        }
    }
}