package com.example.ironcorefitness

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EjerciciosAdapter(
    private var listaEjercicios: List<Ejercicio>
) : RecyclerView.Adapter<EjerciciosAdapter.EjercicioViewHolder>() {

    class EjercicioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreEjercicio)
        val tvCategoria: TextView = view.findViewById(R.id.tvCategoriaEjercicio)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcionEjercicio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(view)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        val ejercicio = listaEjercicios[position]
        holder.tvNombre.text = ejercicio.nombre
        holder.tvCategoria.text = ejercicio.categoria.uppercase()
        holder.tvDescripcion.text = ejercicio.descripcion

        holder.itemView.setOnClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("${ejercicio.nombre} (${ejercicio.categoria})")
                .setMessage(ejercicio.descripcion)
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }

    override fun getItemCount(): Int = listaEjercicios.size

    fun actualizarLista(nuevaLista: List<Ejercicio>) {
        listaEjercicios = nuevaLista
        notifyDataSetChanged()
    }
}