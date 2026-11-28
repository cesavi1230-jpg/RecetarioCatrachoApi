package com.ucenm.recetariocatrachoapp.model

data class Categoria(
    val id: String,
    val nombre: String,
    val descripcion: String? = null,
    val imagenUrl: String? = null
)
