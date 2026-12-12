package com.example.ironcorefitness

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class EjerciciosFragment : Fragment() {

    private lateinit var adapter: EjerciciosAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var botonesFiltro: List<Button>
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ejercicios, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressBar = view.findViewById(R.id.progressEjercicios)
        val rvEjercicios = view.findViewById<RecyclerView>(R.id.rvEjercicios)
        rvEjercicios.layoutManager = LinearLayoutManager(requireContext())

        adapter = EjerciciosAdapter(emptyList())
        rvEjercicios.adapter = adapter

        val btnPecho = view.findViewById<Button>(R.id.btnPecho)
        val btnEspalda = view.findViewById<Button>(R.id.btnEspalda)
        val btnPiernas = view.findViewById<Button>(R.id.btnPiernas)
        val btnBrazos = view.findViewById<Button>(R.id.btnBrazos)
        val btnHombros = view.findViewById<Button>(R.id.btnHombros)
        val btnAbdomen = view.findViewById<Button>(R.id.btnAbdomen)

        botonesFiltro = listOf(btnPecho, btnEspalda, btnPiernas, btnBrazos, btnHombros, btnAbdomen)

        // IDs oficiales de categorías en wger API v2
        btnPecho.setOnClickListener { seleccionarFiltro(btnPecho, 11, "Pecho") }
        btnEspalda.setOnClickListener { seleccionarFiltro(btnEspalda, 12, "Espalda") }
        btnPiernas.setOnClickListener { seleccionarFiltro(btnPiernas, 9, "Piernas") }
        btnBrazos.setOnClickListener { seleccionarFiltro(btnBrazos, 8, "Brazos") }
        btnHombros.setOnClickListener { seleccionarFiltro(btnHombros, 13, "Hombros") }
        btnAbdomen.setOnClickListener { seleccionarFiltro(btnAbdomen, 10, "Abdomen") }

        // Carga inicial: Pecho
        seleccionarFiltro(btnPecho, 11, "Pecho")
    }

    private fun seleccionarFiltro(botonActivo: Button, categoriaId: Int, nombreCategoria: String) {
        val rojo = ContextCompat.getColor(requireContext(), R.color.iron_red)
        val gris = ContextCompat.getColor(requireContext(), R.color.iron_dark_gray)

        botonesFiltro.forEach { btn ->
            btn.backgroundTintList = ColorStateList.valueOf(if (btn == botonActivo) rojo else gris)
        }

        cargarEjerciciosDesdeApi(categoriaId, nombreCategoria)
    }

    private fun cargarEjerciciosDesdeApi(categoriaId: Int, nombreCategoria: String) {
        progressBar.visibility = View.VISIBLE
        adapter.actualizarLista(emptyList())

        executor.execute {
            try {
                val url = URL("https://wger.de/api/v2/exerciseinfo/?category=$categoriaId&limit=25")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val respuesta = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(respuesta)
                    val results = json.getJSONArray("results")

                    val listaTemporal = mutableListOf<Ejercicio>()

                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)
                        val translations = item.getJSONArray("translations")

                        var nombre = ""
                        var descripcion = ""

                        // 1. Buscamos primero traducción en Español (language == 4)
                        for (j in 0 until translations.length()) {
                            val t = translations.getJSONObject(j)
                            if (t.optInt("language") == 4 && t.optString("name").isNotBlank()) {
                                nombre = t.optString("name").trim()
                                descripcion = limpiarHtml(t.optString("description"))
                                break
                            }
                        }

                        // 2. Si no hay en español, usamos Inglés (language == 2) como respaldo
                        if (nombre.isEmpty()) {
                            for (j in 0 until translations.length()) {
                                val t = translations.getJSONObject(j)
                                if (t.optInt("language") == 2 && t.optString("name").isNotBlank()) {
                                    nombre = t.optString("name").trim()
                                    descripcion = limpiarHtml(t.optString("description"))
                                    break
                                }
                            }
                        }

                        if (nombre.isNotEmpty()) {
                            if (descripcion.isEmpty()) {
                                descripcion = "Ejercicio recomendado para trabajar $nombreCategoria. Consulta con tu entrenador de IronCore para ajustar la técnica y el peso."
                            }
                            listaTemporal.add(Ejercicio(nombre, descripcion, nombreCategoria))
                        }
                    }

                    activity?.runOnUiThread {
                        if (!isAdded) return@runOnUiThread
                        progressBar.visibility = View.GONE
                        adapter.actualizarLista(listaTemporal)
                    }
                } else {
                    mostrarError("No se pudo conectar con la API (código ${connection.responseCode})")
                }
                connection.disconnect()
            } catch (e: Exception) {
                mostrarError("Error de red: verifica tu conexión a internet")
            }
        }
    }

    private fun limpiarHtml(textoHtml: String): String {
        return Html.fromHtml(textoHtml, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .replace("\n\n", "\n")
            .trim()
    }

    private fun mostrarError(mensaje: String) {
        activity?.runOnUiThread {
            if (!isAdded) return@runOnUiThread
            progressBar.visibility = View.GONE
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
        }
    }
}