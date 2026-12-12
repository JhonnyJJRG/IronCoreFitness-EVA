package com.example.ironcorefitness

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val txtNombres = findViewById<EditText>(R.id.txtNombres)
        val txtApellidos = findViewById<EditText>(R.id.txtApellidos)
        val txtEdad = findViewById<EditText>(R.id.txtEdad)
        val rgGenero = findViewById<RadioGroup>(R.id.rgGenero)
        val txtCorreo = findViewById<EditText>(R.id.txtCorreo)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val txtConfirmar = findViewById<EditText>(R.id.txtConfirmarPassword)
        val btnRegistrar = findViewById<Button>(R.id.cmdRegistrar)
        val txtVolver = findViewById<TextView>(R.id.txtVolver)

        btnRegistrar.setOnClickListener {
            val nombres = txtNombres.text.toString().trim()
            val apellidos = txtApellidos.text.toString().trim()
            val edadTexto = txtEdad.text.toString().trim()
            val edad = edadTexto.toIntOrNull()
            val genero = if (rgGenero.checkedRadioButtonId == R.id.rbHombre) "Hombre" else "Mujer"
            val email = txtCorreo.text.toString().trim()
            val clave = txtPassword.text.toString().trim()
            val confirmarClave = txtConfirmar.text.toString().trim()

            if (nombres.isEmpty()) {
                txtNombres.error = "Ingrese sus nombres"
                txtNombres.requestFocus()
                return@setOnClickListener
            }

            if (apellidos.isEmpty()) {
                txtApellidos.error = "Ingrese sus apellidos"
                txtApellidos.requestFocus()
                return@setOnClickListener
            }

            if (edad == null || edad <= 0) {
                txtEdad.error = "Ingrese una edad válida"
                txtEdad.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                txtCorreo.error = "Ingrese su correo"
                txtCorreo.requestFocus()
                return@setOnClickListener
            }

            if (clave.isEmpty()) {
                txtPassword.error = "Ingrese su contraseña"
                txtPassword.requestFocus()
                return@setOnClickListener
            }

            if (clave.length < 6) {
                txtPassword.error = "La contraseña debe tener al menos 6 caracteres"
                txtPassword.requestFocus()
                return@setOnClickListener
            }

            if (confirmarClave.isEmpty()) {
                txtConfirmar.error = "Confirme su contraseña"
                txtConfirmar.requestFocus()
                return@setOnClickListener
            }

            if (clave != confirmarClave) {
                txtConfirmar.error = "Las contraseñas no coinciden"
                txtConfirmar.requestFocus()
                return@setOnClickListener
            }

            btnRegistrar.isEnabled = false

            auth.createUserWithEmailAndPassword(email, clave)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        val usuario = hashMapOf(
                            "nombres" to nombres,
                            "apellidos" to apellidos,
                            "edad" to edad,
                            "genero" to genero,
                            "correo" to email
                        )

                        db.collection("usuarios").document(uid)
                            .set(usuario)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    this,
                                    "Usuario registrado correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            }
                            .addOnFailureListener {

                                Toast.makeText(
                                    this,
                                    "Usuario registrado en Auth",
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            }
                    } else {
                        btnRegistrar.isEnabled = true
                        Toast.makeText(
                            this,
                            "Error: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        txtVolver.setOnClickListener {
            finish()
        }
    }
}