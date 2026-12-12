package com.example.ironcorefitness

data class Plan(
    val nombre: String,
    val precio: String,
    val descripcion: String,
    val etiqueta: String = ""
)