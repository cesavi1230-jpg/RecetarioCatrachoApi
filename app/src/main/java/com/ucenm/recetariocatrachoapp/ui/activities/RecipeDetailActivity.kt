package com.ucenm.recetariocatrachoapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bumptech.glide.Glide
import com.ucenm.recetariocatrachoapp.R
import com.ucenm.recetariocatrachoapp.network.toAbsoluteUrl
import com.ucenm.recetariocatrachoapp.repository.RecipeRepository
import com.ucenm.recetariocatrachoapp.tts.RecipeTtsManager
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var repository: RecipeRepository
    private lateinit var ttsManager: RecipeTtsManager
    private var exoPlayer: ExoPlayer? = null

    private var recipeId: String? = null
    private var recipeName: String = ""
    private var recipeCategory: String = ""
    private var recipeDifficulty: String = ""
    private var recipeTime: Int = 0
    private var recipeServings: Int = 0
    private var recipeIngredients: List<String> = emptyList()
    private var recipeSteps: List<String> = emptyList()
    private var recipeImage: String? = null
    private var recipeVideo: String? = null

    private lateinit var ivDetailImage: ImageView
    private lateinit var playerView: PlayerView
    private lateinit var tvDetailName: TextView
    private lateinit var tvDetailCategory: TextView
    private lateinit var tvDetailDifficulty: TextView
    private lateinit var tvDetailTime: TextView
    private lateinit var tvDetailServings: TextView
    private lateinit var tvDetailIngredients: TextView
    private lateinit var tvDetailSteps: TextView
    private lateinit var btnTtsRead: Button
    private lateinit var btnTtsStop: Button
    private lateinit var btnEdit: Button
    private lateinit var btnDelete: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recipe_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scrollDetail)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = RecipeRepository()
        ttsManager = RecipeTtsManager(this)

        initViews()
        extractIntentData()
        displayData()
        setupListeners()
    }

    private fun initViews() {
        ivDetailImage = findViewById(R.id.ivDetailImage)
        playerView = findViewById(R.id.playerView)
        tvDetailName = findViewById(R.id.tvDetailName)
        tvDetailCategory = findViewById(R.id.tvDetailCategory)
        tvDetailDifficulty = findViewById(R.id.tvDetailDifficulty)
        tvDetailTime = findViewById(R.id.tvDetailTime)
        tvDetailServings = findViewById(R.id.tvDetailServings)
        tvDetailIngredients = findViewById(R.id.tvDetailIngredients)
        tvDetailSteps = findViewById(R.id.tvDetailSteps)
        btnTtsRead = findViewById(R.id.btnTtsRead)
        btnTtsStop = findViewById(R.id.btnTtsStop)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)
    }

    private fun extractIntentData() {
        intent?.let {
            recipeId = it.getStringExtra("RECETA_ID")
            recipeName = it.getStringExtra("RECETA_NOMBRE") ?: ""
            recipeCategory = it.getStringExtra("RECETA_CATEGORIA") ?: ""
            recipeDifficulty = it.getStringExtra("RECETA_DIFICULTAD") ?: ""
            recipeTime = it.getIntExtra("RECETA_TIEMPO", 0)
            recipeServings = it.getIntExtra("RECETA_PORCIONES", 0)
            recipeIngredients = it.getStringArrayListExtra("RECETA_INGREDIENTES") ?: emptyList()
            recipeSteps = it.getStringArrayListExtra("RECETA_PASOS") ?: emptyList()
            recipeImage = it.getStringExtra("RECETA_IMAGEN")
            recipeVideo = it.getStringExtra("RECETA_VIDEO")
        }
    }

    private fun displayData() {
        tvDetailName.text = recipeName
        tvDetailCategory.text = "Categoría: $recipeCategory"
        tvDetailDifficulty.text = "Dificultad: $recipeDifficulty"
        tvDetailTime.text = "⏱ Tiempo: $recipeTime min"
        tvDetailServings.text = "🍽 Porciones: $recipeServings"

        tvDetailIngredients.text = recipeIngredients.joinToString(separator = "\n") { "• $it" }
        tvDetailSteps.text = recipeSteps.mapIndexed { index, step -> "${index + 1}. $step" }.joinToString(separator = "\n\n")

        Glide.with(this)
            .load(recipeImage.toAbsoluteUrl())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .centerCrop()
            .into(ivDetailImage)

        val absoluteVideoUrl = recipeVideo.toAbsoluteUrl()
        if (!absoluteVideoUrl.isNullOrBlank()) {
            playerView.visibility = View.VISIBLE
            exoPlayer = ExoPlayer.Builder(this).build().apply {
                playerView.player = this
                val mediaItem = MediaItem.fromUri(absoluteVideoUrl)
                setMediaItem(mediaItem)
                prepare()
            }
        } else {
            playerView.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        btnTtsRead.setOnClickListener {
            ttsManager.readRecipe(recipeName, recipeIngredients, recipeSteps)
        }

        btnTtsStop.setOnClickListener {
            ttsManager.stop()
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, RecipeFormActivity::class.java).apply {
                putExtra("IS_EDIT", true)
                putExtra("RECETA_ID", recipeId)
                putExtra("RECETA_NOMBRE", recipeName)
                putExtra("RECETA_CATEGORIA", recipeCategory)
                putExtra("RECETA_DIFICULTAD", recipeDifficulty)
                putExtra("RECETA_TIEMPO", recipeTime)
                putExtra("RECETA_PORCIONES", recipeServings)
                putStringArrayListExtra("RECETA_INGREDIENTES", ArrayList(recipeIngredients))
                putStringArrayListExtra("RECETA_PASOS", ArrayList(recipeSteps))
                putExtra("RECETA_IMAGEN", recipeImage)
                putExtra("RECETA_VIDEO", recipeVideo)
            }
            startActivity(intent)
            finish()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Eliminar Receta")
                .setMessage("¿Estás seguro de que deseas eliminar esta receta?")
                .setPositiveButton("Eliminar") { _, _ ->
                    eliminarReceta()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun eliminarReceta() {
        if (recipeId.isNullOrBlank()) {
            Toast.makeText(this, "ID de receta inválido", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = repository.eliminarReceta(recipeId!!)
            if (result.isSuccess) {
                Toast.makeText(this@RecipeDetailActivity, "Receta eliminada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@RecipeDetailActivity, "Error al eliminar: ${result.exceptionOrNull()?.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        exoPlayer?.pause()
        ttsManager.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
        ttsManager.shutdown()
    }
}
