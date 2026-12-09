package com.example.proyectolibrevictor

import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class MensajeAdapter(
    private var mensajes: List<Mensaje>,
    private val uidActual: String
) : RecyclerView.Adapter<MensajeAdapter.MensajeViewHolder>() {

    private val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())

    class MensajeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: LinearLayout = view.findViewById(R.id.containerMensaje)
        val burbuja: LinearLayout = view.findViewById(R.id.burbujaMensaje)
        val tvTexto: TextView = view.findViewById(R.id.tvTextoMensaje)
        val tvHora: TextView = view.findViewById(R.id.tvHoraMensaje)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MensajeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mensaje, parent, false)
        return MensajeViewHolder(view)
    }

    override fun onBindViewHolder(holder: MensajeViewHolder, position: Int) {
        val msg = mensajes[position]
        holder.tvTexto.text = msg.texto

        val date = msg.fecha?.toDate()
        holder.tvHora.text = if (date != null) formatoHora.format(date) else "Enviando..."

        val esPropio = msg.remitenteUid == uidActual && uidActual.isNotBlank()
        holder.container.gravity = if (esPropio) Gravity.END else Gravity.START
        holder.burbuja.setBackgroundColor(
            if (esPropio) Color.parseColor("#D1E7DD") else Color.parseColor("#E9ECEF")
        )
    }

    override fun getItemCount(): Int = mensajes.size

    fun actualizarLista(nuevaLista: List<Mensaje>) {
        mensajes = nuevaLista
        notifyDataSetChanged()
    }
}