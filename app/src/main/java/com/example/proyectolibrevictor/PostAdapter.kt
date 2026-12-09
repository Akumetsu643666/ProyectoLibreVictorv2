package com.example.proyectolibrevictor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Locale

class PostAdapter(
    private var posts: List<Publicacion>,
    private val uidActual: String,
    private val onBorrarClick: (Publicacion) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAutor: TextView = view.findViewById(R.id.tvPostAutor)
        val tvFecha: TextView = view.findViewById(R.id.tvPostFecha)
        val tvTexto: TextView = view.findViewById(R.id.tvPostTexto)
        val tvJuegoAdjunto: TextView = view.findViewById(R.id.tvPostJuegoAdjunto)
        val ivImagen: ImageView = view.findViewById(R.id.ivPostImagen)
        val btnBorrar: Button = view.findViewById(R.id.btnBorrarPost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.tvAutor.text = post.autorNombre.ifBlank { "Usuario" }
        holder.tvTexto.text = post.texto

        val fechaDate = post.fecha?.toDate()
        holder.tvFecha.text = if (fechaDate != null) formatoFecha.format(fechaDate) else "Publicando..."

        if (post.juegoTitulo.isNotBlank()) {
            holder.tvJuegoAdjunto.visibility = View.VISIBLE
            holder.tvJuegoAdjunto.text = if (post.juegoPlataforma.isNotBlank()) {
                "Juego: ${post.juegoTitulo} (${post.juegoPlataforma})"
            } else {
                "Juego: ${post.juegoTitulo}"
            }
        } else {
            holder.tvJuegoAdjunto.visibility = View.GONE
            holder.tvJuegoAdjunto.text = ""
        }

        if (post.imagenUrl.isNotBlank()) {
            holder.ivImagen.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(post.imagenUrl)
                .placeholder(R.mipmap.ic_launcher)
                .into(holder.ivImagen)
        } else {
            holder.ivImagen.visibility = View.GONE
            holder.ivImagen.setImageDrawable(null)
        }

        if (post.autorUid == uidActual && uidActual.isNotBlank()) {
            holder.btnBorrar.visibility = View.VISIBLE
            holder.btnBorrar.setOnClickListener { onBorrarClick(post) }
        } else {
            holder.btnBorrar.visibility = View.GONE
            holder.btnBorrar.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = posts.size

    fun actualizarLista(nuevaLista: List<Publicacion>) {
        posts = nuevaLista
        notifyDataSetChanged()
    }
}