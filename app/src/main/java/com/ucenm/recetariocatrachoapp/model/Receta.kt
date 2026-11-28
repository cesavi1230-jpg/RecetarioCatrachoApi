package com.ucenm.recetariocatrachoapp.model

data class Receta(
    val id: String? = null,
    val nombre: String,
    val categoriaId: String,
    val dificultad: String, // "Fácil", "Media", "Difícil"
    val tiempoPreparacionMin: Int,
    val porciones: Int,
    val ingredientes: List<String>,
    val pasos: List<String>,
    val imagenUrl: String? = null,
    val videoUrl: String? = null
)
