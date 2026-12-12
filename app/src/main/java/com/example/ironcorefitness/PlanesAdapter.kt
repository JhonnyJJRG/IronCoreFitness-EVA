package com.example.ironcorefitness

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlanesAdapter(
    private val listaPlanes: List<Plan>,
    private val onSolicitarClick: (Plan) -> Unit
) : RecyclerView.Adapter<PlanesAdapter.PlanViewHolder>() {

    class PlanViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombrePlan)
        val tvEtiqueta: TextView = view.findViewById(R.id.tvEtiquetaPlan)
        val tvPrecio: TextView = view.findViewById(R.id.tvPrecioPlan)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcionPlan)
        val btnSolicitar: Button = view.findViewById(R.id.btnSolicitarPlan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plan, parent, false)
        return PlanViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlanViewHolder, position: Int) {
        val plan = listaPlanes[position]
        holder.tvNombre.text = plan.nombre
        holder.tvPrecio.text = plan.precio
        holder.tvDescripcion.text = plan.descripcion

        if (plan.etiqueta.isNotEmpty()) {
            holder.tvEtiqueta.text = plan.etiqueta
            holder.tvEtiqueta.visibility = View.VISIBLE
        } else {
            holder.tvEtiqueta.visibility = View.GONE
        }

        holder.btnSolicitar.setOnClickListener {
            onSolicitarClick(plan)
        }
    }

    override fun getItemCount(): Int = listaPlanes.size
}