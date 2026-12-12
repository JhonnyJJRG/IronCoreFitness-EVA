package com.example.ironcorefitness

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore

class ContactosFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_contactos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val nombres = view.findViewById<EditText>(R.id.txtNombres)
        val edad = view.findViewById<EditText>(R.id.txtEdad)
        val celular = view.findViewById<EditText>(R.id.txtCelular)
        val correo = view.findViewById<EditText>(R.id.txtCorreo)

        val enviar = view.findViewById<Button>(R.id.cmdEnviar)
        val limpiar = view.findViewById<Button>(R.id.cmdLimpiar)

        val db = FirebaseFirestore.getInstance()
        val contexto = requireContext().applicationContext

        enviar.setOnClickListener {
            val nombreTexto = nombres.text.toString().trim()
            val edadNumero = edad.text.toString().toIntOrNull()
            val celularTexto = celular.text.toString().trim()
            val correoTexto = correo.text.toString().trim()

            if (nombreTexto.isEmpty() || edadNumero == null
                || edadNumero < 0 || celularTexto.isEmpty() || correoTexto.isEmpty()
            ) {
                Toast.makeText(
                    contexto,
                    "Completa correctamente los campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val datos = hashMapOf(
                "nombres" to nombreTexto,
                "edad" to edadNumero,
                "celular" to celularTexto,
                "correo" to correoTexto
            )

            enviar.isEnabled = false

            db.collection("personas")
                .add(datos)
                .addOnSuccessListener {
                    Toast.makeText(
                        contexto,
                        "Datos guardados correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    nombres.text.clear()
                    edad.text.clear()
                    celular.text.clear()
                    correo.text.clear()
                    nombres.requestFocus()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(
                        contexto,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnCompleteListener {
                    enviar.isEnabled = true
                }
        }

        limpiar.setOnClickListener {
            nombres.text.clear()
            edad.text.clear()
            celular.text.clear()
            correo.text.clear()
            nombres.requestFocus()
        }
    }
}