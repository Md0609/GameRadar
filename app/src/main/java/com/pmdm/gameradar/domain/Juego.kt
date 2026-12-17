package com.pmdm.gameradar.domain

data class Juego(
    val id: Int,
    val titulo: String,
    val imagenUrl: String,
    val resumen: String,
    val genero: String,
    val plataforma: String,
    val anio: Int?
)
