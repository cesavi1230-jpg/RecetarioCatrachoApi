package com.ucenm.recetariocatrachoapp.network.api

import com.ucenm.recetariocatrachoapp.model.Categoria
import com.ucenm.recetariocatrachoapp.model.Receta
import com.ucenm.recetariocatrachoapp.network.dto.UploadResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/recetas")
    suspend fun getRecetas(): Response<List<Receta>>

    @GET("api/recetas/{id}")
    suspend fun getRecetaById(@Path("id") id: String): Response<Receta>

    @POST("api/recetas")
    suspend fun crearReceta(@Body receta: Receta): Response<Receta>

    @PUT("api/recetas/{id}")
    suspend fun actualizarReceta(@Path("id") id: String, @Body receta: Receta): Response<Receta>

    @DELETE("api/recetas/{id}")
    suspend fun eliminarReceta(@Path("id") id: String): Response<Unit>

    @GET("api/categorias")
    suspend fun getCategorias(): Response<List<Categoria>>

    @Multipart
    @POST("api/recetas/upload-imagen")
    suspend fun subirImagen(@Part imagen: MultipartBody.Part): Response<UploadResponse>

    @Multipart
    @POST("api/recetas/upload-video")
    suspend fun subirVideo(@Part video: MultipartBody.Part): Response<UploadResponse>

    @DELETE("api/recetas/archivo")
    suspend fun eliminarArchivo(@Query("url") fileUrl: String): Response<Unit>
}
