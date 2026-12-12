package com.example.ironcorefitness

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class UbicanosFragment : Fragment() {

    private val latitud = -12.0906
    private val longitud = -77.0226

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ubicanos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapaFragment = childFragmentManager
            .findFragmentById(R.id.mapaUbicanos) as SupportMapFragment

        mapaFragment.getMapAsync { googleMap ->
            val sedeIronCore = LatLng(latitud, longitud)

            googleMap.addMarker(
                MarkerOptions()
                    .position(sedeIronCore)
                    .title("IronCore Fitness - Sede Principal")
                    .snippet("Av. Javier Prado Este 1450, Lima")
            )

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sedeIronCore, 15f))
            googleMap.uiSettings.isZoomControlsEnabled = true
        }

        val btnComoLlegar = view.findViewById<Button>(R.id.btnComoLlegar)
        btnComoLlegar.setOnClickListener {
            val uriRuta = Uri.parse("google.navigation:q=$latitud,$longitud")
            val intentMaps = Intent(Intent.ACTION_VIEW, uriRuta).apply {
                setPackage("com.google.android.apps.maps")
            }

            if (intentMaps.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(intentMaps)
            } else {
                val uriWeb = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitud,$longitud")
                startActivity(Intent(Intent.ACTION_VIEW, uriWeb))
            }
        }
    }
}