package com.ucenm.recetariocatrachoapp.ui.activities

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.ucenm.recetariocatrachoapp.R
import com.ucenm.recetariocatrachoapp.model.Categoria
import com.ucenm.recetariocatrachoapp.model.Receta
import com.ucenm.recetariocatrachoapp.repository.RecipeRepository
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class RecipeFormActivity : AppCompatActivity() {

    private lateinit var repository: RecipeRepository

    private lateinit var etName: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerDifficulty: Spinner
    private lateinit var etTime: EditText
    private lateinit var etServings: EditText
    private lateinit var etIngredients: EditText
    private lateinit var etSteps: EditText
    private lateinit var btnSelectImage: Button
    private lateinit var btnSelectVideo: Button
    private lateinit var tvMediaStatus: TextView
    private lateinit var btnSave: Button

    private var isEditMode = false
    private var recipeId: String? = null
    private var existingImageUrl: String? = null
    private var existingVideoUrl: String? = null

    private var selectedImageUri: Uri? = null
    private var selectedVideoUri: Uri? = null

    private var categories: List<Categoria> = emptyList()
    private val difficulties = listOf("Fácil", "Media", "Difícil")

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            updateMediaStatus()
        }
    }

    private val videoPickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedVideoUri = uri
            updateMediaStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recipe_form)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scrollForm)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = RecipeRepository()
        initViews()
        setupSpinners()
        extractIntentData()
        setupListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty)
        etTime = findViewById(R.id.etTime)
        etServings = findViewById(R.id.etServings)
        etIngredients = findViewById(R.id.etIngredients)
        etSteps = findViewById(R.id.etSteps)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnSelectVideo = findViewById(R.id.btnSelectVideo)
        tvMediaStatus = findViewById(R.id.tvMediaStatus)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun setupSpinners() {
        val diffAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, difficulties)
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDifficulty.adapter = diffAdapter

        lifecycleScope.launch {
            val result = repository.obtenerCategorias()
            if (result.isSuccess) {
                categories = result.getOrDefault(emptyList())
                val catNames = categories.map { it.nombre }
                val catAdapter = ArrayAdapter(this@RecipeFormActivity, android.R.layout.simple_spinner_item, catNames)
                catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerCategory.adapter = catAdapter
            }
        }
    }

    private fun extractIntentData() {
        isEditMode = intent.getBooleanExtra("IS_EDIT", false)
        if (isEditMode) {
            recipeId = intent.getStringExtra("RECETA_ID")
            val name = intent.getStringExtra("RECETA_NOMBRE") ?: ""
            val time = intent.getIntExtra("RECETA_TIEMPO", 0)
            val servings = intent.getIntExtra("RECETA_PORCIONES", 0)
            val ingredients = intent.getStringArrayListExtra("RECETA_INGREDIENTES") ?: emptyList()
            val steps = intent.getStringArrayListExtra("RECETA_PASOS") ?: emptyList()
            existingImageUrl = intent.getStringExtra("RECETA_IMAGEN")
            existingVideoUrl = intent.getStringExtra("RECETA_VIDEO")

            etName.setText(name)
            etTime.setText(time.toString())
            etServings.setText(servings.toString())
            etIngredients.setText(ingredients.joinToString(separator = "\n"))
            etSteps.setText(steps.joinToString(separator = "\n"))

            btnSave.text = "Actualizar Receta"
            updateMediaStatus()
        }
    }

    private fun setupListeners() {
        btnSelectImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        btnSelectVideo.setOnClickListener {
            videoPickerLauncher.launch("video/*")
        }

        btnSave.setOnClickListener {
            guardarReceta()
        }
    }

    private fun updateMediaStatus() {
        val imgText = if (selectedImageUri != null) "Imagen seleccionada" else if (!existingImageUrl.isNullOrBlank()) "Imagen existente" else "Sin imagen"
        val vidText = if (selectedVideoUri != null) "Video seleccionado" else if (!existingVideoUrl.isNullOrBlank()) "Video existente" else "Sin video"
        tvMediaStatus.text = "$imgText | $vidText"
    }

    private fun guardarReceta() {
        val nombre = etName.text.toString().trim()
        val tiempoStr = etTime.text.toString().trim()
        val porcionesStr = etServings.text.toString().trim()
        val ingredientesRaw = etIngredients.text.toString().trim()
        val pasosRaw = etSteps.text.toString().trim()

        if (nombre.isEmpty() || tiempoStr.isEmpty() || porcionesStr.isEmpty() || ingredientesRaw.isEmpty() || pasosRaw.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val categoriaId = if (categories.isNotEmpty() && spinnerCategory.selectedItemPosition >= 0) {
            categories[spinnerCategory.selectedItemPosition].nombre
        } else {
            "General"
        }
        val dificultad = spinnerDifficulty.selectedItem.toString()
        val tiempo = tiempoStr.toIntOrNull() ?: 10
        val porciones = porcionesStr.toIntOrNull() ?: 2
        val ingredientes = ingredientesRaw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val pasos = pasosRaw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

        btnSave.isEnabled = false
        Toast.makeText(this, "Guardando receta y subiendo archivos...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            var imageUrl = existingImageUrl
            var videoUrl = existingVideoUrl

            if (selectedImageUri != null) {
                val part = uriToMultipartPart(selectedImageUri!!, "imagen")
                if (part != null) {
                    val imgResult = repository.subirImagen(part)
                    if (imgResult.isSuccess) {
                        imageUrl = imgResult.getOrNull()
                    }
                }
            }

            if (selectedVideoUri != null) {
                val part = uriToMultipartPart(selectedVideoUri!!, "video")
                if (part != null) {
                    val vidResult = repository.subirVideo(part)
                    if (vidResult.isSuccess) {
                        videoUrl = vidResult.getOrNull()
                    }
                }
            }

            val receta = Receta(
                id = recipeId,
                nombre = nombre,
                categoriaId = categoriaId,
                dificultad = dificultad,
                tiempoPreparacionMin = tiempo,
                porciones = porciones,
                ingredientes = ingredientes,
                pasos = pasos,
                imagenUrl = imageUrl,
                videoUrl = videoUrl
            )

            val result = if (isEditMode && !recipeId.isNullOrBlank()) {
                repository.actualizarReceta(recipeId!!, receta)
            } else {
                repository.crearReceta(receta)
            }

            btnSave.isEnabled = true
            if (result.isSuccess) {
                Toast.makeText(this@RecipeFormActivity, "Receta guardada exitosamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@RecipeFormActivity, "Error al guardar: ${result.exceptionOrNull()?.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun uriToMultipartPart(uri: Uri, partName: String): MultipartBody.Part? {
        try {
            val contentResolver = contentResolver
            val mimeType = contentResolver.getType(uri) ?: if (partName == "imagen") "image/*" else "video/*"
            val fileName = getFileName(uri) ?: "upload_file"
            val file = File(cacheDir, fileName)

            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
            return MultipartBody.Part.createFormData(partName, file.name, requestBody)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        if (name == null) {
            name = uri.path?.let { path ->
                val cut = path.lastIndexOf('/')
                if (cut != -1) path.substring(cut + 1) else path
            }
        }
        return name
    }
}
