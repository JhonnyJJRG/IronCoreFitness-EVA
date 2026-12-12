package com.example.ironcorefitness

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PlanesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_planes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvPlanes = view.findViewById<RecyclerView>(R.id.rvPlanes)
        rvPlanes.layoutManager = LinearLayoutManager(requireContext())

        val planes = listOf(
            Plan(
                nombre = "Pase Diario",
                precio = "S/ 25.00",
                descripcion = "• Acceso completo por 1 día\n• Zona de peso libre, máquinas y cardio\n• Uso de lockers y duchas"
            ),
            Plan(
                nombre = "Plan Básico",
                precio = "S/ 99.00 / mes",
                descripcion = "• Acceso ilimitado en horario regular\n• Evaluación física inicial\n• Acceso a zona de musculación y cardio"
            ),
            Plan(
                nombre = "Plan Hipertrofia Pro",
                precio = "S/ 149.00 / mes",
                descripcion = "• Acceso ilimitado todos los días\n• Rutina personalizada según tu objetivo\n• Clases grupales incluidas (Funcional, Spinning)\n• Seguimiento mensual de progreso",
                etiqueta = "MÁS POPULAR"
            ),
            Plan(
                nombre = "Plan VIP + Personal Trainer",
                precio = "S/ 249.00 / mes",
                descripcion = "• Todo lo incluido en el Plan Pro\n• 12 sesiones con entrenador personal\n• Guía nutricional orientada a resultados\n• Congelamiento de membresía hasta 15 días",
                etiqueta = "PREMIUM"
            )
        )

        val adapter = PlanesAdapter(planes) { planSeleccionado ->
            mostrarConfirmacion(planSeleccionado)
        }

        rvPlanes.adapter = adapter
    }

    private fun mostrarConfirmacion(plan: Plan) {
        AlertDialog.Builder(requireContext())
            .setTitle("Solicitar ${plan.nombre}")
            .setMessage("¿Deseas enviar tu solicitud para el ${plan.nombre} (${plan.precio})? Un asesor de IronCore Fitness se comunicará contigo.")
            .setPositiveButton("Sí, solicitar") { _, _ ->
                registrarSolicitudEnFirestore(plan)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun registrarSolicitudEnFirestore(plan: Plan) {
        val correoUsuario = FirebaseAuth.getInstance().currentUser?.email ?: "Invitado"
        val db = FirebaseFirestore.getInstance()

        val solicitud = hashMapOf(
            "correo" to correoUsuario,
            "plan" to plan.nombre,
            "precio" to plan.precio,
            "estado" to "Pendiente"
        )

        db.collection("solicitudes_planes")
            .add(solicitud)
            .addOnSuccessListener {
                Toast.makeText(
                    requireContext(),
                    "¡Solicitud enviada para ${plan.nombre}!",
                    Toast.LENGTH_LONG
                ).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    requireContext(),
                    "Error al enviar: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}