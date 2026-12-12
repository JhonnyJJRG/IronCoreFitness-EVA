package com.example.ironcorefitness

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.example.ironcorefitness.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.btnMenuDerecha.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.END)
        }

        binding.navigationView.setNavigationItemSelectedListener(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.END)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.END)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            binding.navigationView.setCheckedItem(R.id.nav_home)
        }

        cargarDatosUsuarioEnMenu()
    }

    private fun cargarDatosUsuarioEnMenu() {
        val headerView = binding.navigationView.getHeaderView(0)
        val tvNombre = headerView.findViewById<TextView>(R.id.tvNombreHeader)
        val tvCorreo = headerView.findViewById<TextView>(R.id.tvCorreoHeader)

        val usuarioActual = FirebaseAuth.getInstance().currentUser
        if (usuarioActual != null) {
            tvCorreo.text = usuarioActual.email ?: ""

            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuarioActual.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val nombres = doc.getString("nombres") ?: ""
                        val apellidos = doc.getString("apellidos") ?: ""
                        val nombreCompleto = "$nombres $apellidos".trim()
                        if (nombreCompleto.isNotEmpty()) {
                            tvNombre.text = nombreCompleto
                        }
                    }
                }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> replaceFragment(HomeFragment())
            R.id.nav_nosotros -> replaceFragment(NosotrosFragment())
            R.id.nav_planes -> replaceFragment(PlanesFragment())
            R.id.nav_ejercicios -> replaceFragment(EjerciciosFragment())
            R.id.nav_contactos -> replaceFragment(ContactosFragment())
            R.id.nav_ubicanos -> replaceFragment(UbicanosFragment())
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
                val ventana = Intent(this, LoginActivity::class.java)
                startActivity(ventana)
                finish()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.END)
        return true
    }

    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}