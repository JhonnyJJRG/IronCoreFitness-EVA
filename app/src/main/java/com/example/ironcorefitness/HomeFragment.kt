package com.example.ironcorefitness

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnVerPlanes = view.findViewById<Button>(R.id.btnInicioPlanes)
        val btnUbicanos = view.findViewById<Button>(R.id.btnInicioUbicanos)

        btnVerPlanes.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(PlanesFragment())
        }

        btnUbicanos.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(UbicanosFragment())
        }
    }
}