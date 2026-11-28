package com.ucenm.recetariocatrachoapp.network.dto

import com.google.gson.annotations.SerializedName

data class RecipeDto(
    @SerializedName("id") val id: String?,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("categoriaId") val categoriaId: String,
    @SerializedName("dificultad") val dificultad: String,
    @SerializedName("tiempoPreparacionMin") val tiempoPreparacionMin: Int,
    @SerializedName("porciones") val porciones: Int,
    @SerializedName("ingredientes") val ingredientes: List<String>,
    @SerializedName("pasos") val pasos: List<String>,
    @SerializedName("imagenUrl") val imagenUrl: String?,
    @SerializedName("videoUrl") val videoUrl: String?
)

data class CategoriaDto(
    @SerializedName("id") val id: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("imagenUrl") val imagenUrl: String?
)

data class UploadResponse(
    @SerializedName("url") val url: String,
    @SerializedName("mensaje") val mensaje: String?
)
