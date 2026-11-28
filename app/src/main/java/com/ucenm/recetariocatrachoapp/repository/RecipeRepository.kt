package com.ucenm.recetariocatrachoapp.repository

import com.ucenm.recetariocatrachoapp.BuildConfig
import com.ucenm.recetariocatrachoapp.model.Categoria
import com.ucenm.recetariocatrachoapp.model.Receta
import com.ucenm.recetariocatrachoapp.network.ApiClient
import com.ucenm.recetariocatrachoapp.network.api.ApiService
import okhttp3.MultipartBody
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class RecipeRepository(
    private val apiService: ApiService = ApiClient.apiService
) {

    suspend fun obtenerRecetas(): Result<List<Receta>> {
        return safeApiCall { apiService.getRecetas() }
    }

    suspend fun obtenerRecetaPorId(id: String): Result<Receta> {
        return safeApiCall { apiService.getRecetaById(id) }
    }

    suspend fun crearReceta(receta: Receta): Result<Receta> {
        return safeApiCall { apiService.crearReceta(receta) }
    }

    suspend fun actualizarReceta(id: String, receta: Receta): Result<Receta> {
        return safeApiCall { apiService.actualizarReceta(id, receta) }
    }

    suspend fun eliminarReceta(id: String): Result<Unit> {
        return safeApiCall { apiService.eliminarReceta(id) }
    }

    suspend fun obtenerCategorias(): Result<List<Categoria>> {
        return safeApiCall { apiService.getCategorias() }
    }

    suspend fun subirImagen(imagen: MultipartBody.Part): Result<String> {
        val result = safeApiCall { apiService.subirImagen(imagen) }
        return result.map { it.url }
    }

    suspend fun subirVideo(video: MultipartBody.Part): Result<String> {
        val result = safeApiCall { apiService.subirVideo(video) }
        return result.map { it.url }
    }

    suspend fun eliminarArchivo(url: String): Result<Unit> {
        return safeApiCall { apiService.eliminarArchivo(url) }
    }

    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null || response.code() == 204) {
                    @Suppress("UNCHECKED_CAST")
                    Result.success(body ?: (Unit as T))
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor (${BuildConfig.API_BASE_URL})"))
                }
            } else {
                val errorMsg = response.errorBody()?.string()?.ifBlank { null } ?: response.message()
                Result.failure(Exception("Error HTTP ${response.code()} en ${BuildConfig.API_BASE_URL}: $errorMsg"))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("No se pudo conectar al servidor en ${BuildConfig.API_BASE_URL}. Verifique que el servicio esté encendido y el puerto abierto."))
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Tiempo de espera agotado (Timeout) al conectar con ${BuildConfig.API_BASE_URL}."))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("No se pudo resolver el host en ${BuildConfig.API_BASE_URL}. Verifique su conexión de red."))
        } catch (e: IOException) {
            Result.failure(Exception("Error de red con ${BuildConfig.API_BASE_URL}: ${e.localizedMessage}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado: ${e.localizedMessage}"))
        }
    }
}
