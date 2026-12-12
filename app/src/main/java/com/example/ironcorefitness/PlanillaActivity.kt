package com.example.ironcorefitness

import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ironcorefitness.databinding.ActivityPlanillaBinding

class PlanillaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlanillaBinding
    private var horasExtras = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlanillaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.sbHorasExtras.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                horasExtras = progress
                binding.tvHorasExtras.text = "Horas Extras Personalizadas: $horasExtras hrs (S/ 30 c/u)"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.btnCalcular.setOnClickListener {
            val nombre = binding.etNombreEntrenador.text.toString().trim()

            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingresa el nombre del entrenador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var categoria = "Instructor"
            val sueldoBase = when (binding.rgCategoria.checkedRadioButtonId) {
                R.id.rbInstructor -> {
                    categoria = "Instructor"
                    1500.0
                }
                R.id.rbCoach -> {
                    categoria = "Coach"
                    2200.0
                }
                R.id.rbHeadCoach -> {
                    categoria = "Head Coach"
                    3000.0
                }
                else -> 1500.0
            }

            val bonos = if (binding.swTurnoNoche.isChecked) 150.0 else 0.0
            val pagoExtras = horasExtras * 30.0
            val salarioTotal = sueldoBase + bonos + pagoExtras

            val intent = Intent(this, ResultadoActivity::class.java).apply {
                putExtra("EXTRA_NOMBRE", nombre)
                putExtra("EXTRA_CATEGORIA", categoria)
                putExtra("EXTRA_BASE", sueldoBase)
                putExtra("EXTRA_BONOS", bonos)
                putExtra("EXTRA_EXTRAS", pagoExtras)
                putExtra("EXTRA_TOTAL", salarioTotal)
            }
            startActivity(intent)
        }

        binding.btnVolverMenu.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}