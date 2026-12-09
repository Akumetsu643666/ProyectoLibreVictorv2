package com.example.proyectolibrevictor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class UsuarioAdapter(
    private var usuarios: List<UsuarioPerfil>,
    private val onUsuarioClick: (UsuarioPerfil) -> Unit
) : RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder>() {

    class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivItemFotoUsuario)
        val tvNombre: TextView = view.findViewById(R.id.tvItemNombreUsuario)
        val tvDescripcion: TextView = view.findViewById(R.id.tvItemDescripcionUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario, parent, false)
        return UsuarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]
        holder.tvNombre.text = usuario.nombre.ifBlank { "Usuario sin nombre" }
        holder.tvDescripcion.text = usuario.descripcion.ifBlank { "Sin descripción" }

        if (usuario.fotoUrl.isNotBlank()) {
            Glide.with(holder.itemView.context)
                .load(usuario.fotoUrl)
                .placeholder(R.mipmap.ic_launcher)
                .into(holder.ivFoto)
        } else {
            holder.ivFoto.setImageResource(R.mipmap.ic_launcher)
        }

        holder.itemView.setOnClickListener {
            onUsuarioClick(usuario)
        }
    }

    override fun getItemCount(): Int = usuarios.size

    fun actualizarLista(nuevaLista: List<UsuarioPerfil>) {
        usuarios = nuevaLista
        notifyDataSetChanged()
    }
}