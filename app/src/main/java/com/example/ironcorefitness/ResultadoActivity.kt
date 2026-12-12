package com.example.ironcorefitness

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ironcorefitness.databinding.ActivityResultadoBinding

class ResultadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nombre = intent.getStringExtra("EXTRA_NOMBRE") ?: ""
        val categoria = intent.getStringExtra("EXTRA_CATEGORIA") ?: ""
        val sueldoBase = intent.getDoubleExtra("EXTRA_BASE", 0.0)
        val bonos = intent.getDoubleExtra("EXTRA_BONOS", 0.0)
        val pagoExtras = intent.getDoubleExtra("EXTRA_EXTRAS", 0.0)
        val total = intent.getDoubleExtra("EXTRA_TOTAL", 0.0)

        binding.tvDetalleBoleta.text =
            "Entrenador: $nombre\n" +
                    "Categoría: $categoria\n" +
                    "Sueldo Base: S/ $sueldoBase\n" +
                    "Bonos: S/ $bonos\n" +
                    "Pago Extras: S/ $pagoExtras\n" +
                    "TOTAL NETO: S/ $total"

        binding.btnNuevoCalculo.setOnClickListener {
            finish()
        }
    }
}