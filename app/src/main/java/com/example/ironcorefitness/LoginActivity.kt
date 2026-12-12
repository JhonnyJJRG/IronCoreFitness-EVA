package com.example.ironcorefitness

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            val ventana = Intent(this, MainActivity::class.java)
            startActivity(ventana)
            finish()
            return
        }

        val correo = findViewById<EditText>(R.id.txtCorreo)
        val password = findViewById<EditText>(R.id.txtPassword)
        val ingresar = findViewById<Button>(R.id.cmdIngresar)
        val registrar = findViewById<TextView>(R.id.txtRegistrarte)

        registrar.setOnClickListener {
            val ventana = Intent(this, RegistroActivity::class.java)
            startActivity(ventana)
        }

        ingresar.setOnClickListener {
            val email = correo.text.toString().trim()
            val clave = password.text.toString().trim()

            if (email.isEmpty()) {
                correo.error = "Ingrese su correo"
                correo.requestFocus()
                return@setOnClickListener
            }

            if (clave.isEmpty()) {
                password.error = "Ingrese su contraseña"
                password.requestFocus()
                return@setOnClickListener
            }

            if (email.equals("admin@ironcore.com", ignoreCase = true) && clave == "123456") {
                Toast.makeText(
                    this,
                    "Bienvenido Administrador",
                    Toast.LENGTH_SHORT
                ).show()
                val ventanaAdmin = Intent(this, PlanillaActivity::class.java)
                startActivity(ventanaAdmin)
                finish()
                return@setOnClickListener
            }

            ingresar.isEnabled = false

            auth.signInWithEmailAndPassword(email, clave)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Bienvenido a IronCore Fitness",
                            Toast.LENGTH_SHORT
                        ).show()

                        val ventana = Intent(this, MainActivity::class.java)
                        startActivity(ventana)
                        finish()
                    } else {
                        ingresar.isEnabled = true
                        Toast.makeText(
                            this,
                            "Correo o contraseña incorrecto",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }
    }
}