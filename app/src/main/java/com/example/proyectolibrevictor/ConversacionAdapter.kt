package com.example.proyectolibrevictor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Locale

class ConversacionAdapter(
    private var conversaciones: List<Conversacion>,
    private val onConversacionClick: (Conversacion) -> Unit
) : RecyclerView.Adapter<ConversacionAdapter.ConversacionViewHolder>() {

    private val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())

    class ConversacionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivConvFoto)
        val tvNombre: TextView = view.findViewById(R.id.tvConvNombre)
        val tvUltimoMensaje: TextView = view.findViewById(R.id.tvConvUltimoMensaje)
        val tvHora: TextView = view.findViewById(R.id.tvConvHora)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversacionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversacion, parent, false)
        return ConversacionViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversacionViewHolder, position: Int) {
        val conv = conversaciones[position]
        holder.tvNombre.text = conv.otroUsuarioNombre.ifBlank { "Usuario" }
        holder.tvUltimoMensaje.text = conv.ultimoMensaje.ifBlank { "Sin mensajes" }

        val date = conv.fechaUltimoMensaje?.toDate()
        holder.tvHora.text = if (date != null) formatoHora.format(date) else ""

        if (conv.otroUsuarioFotoUrl.isNotBlank()) {
            Glide.with(holder.itemView.context)
                .load(conv.otroUsuarioFotoUrl)
                .placeholder(R.mipmap.ic_launcher)
                .into(holder.ivFoto)
        } else {
            holder.ivFoto.setImageResource(R.mipmap.ic_launcher)
        }

        holder.itemView.setOnClickListener { onConversacionClick(conv) }
    }

    override fun getItemCount(): Int = conversaciones.size

    fun actualizarLista(nuevaLista: List<Conversacion>) {
        conversaciones = nuevaLista
        notifyDataSetChanged()
    }
}