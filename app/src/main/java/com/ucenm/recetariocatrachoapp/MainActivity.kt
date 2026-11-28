package com.ucenm.recetariocatrachoapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ucenm.recetariocatrachoapp.model.Categoria
import com.ucenm.recetariocatrachoapp.model.Receta
import com.ucenm.recetariocatrachoapp.repository.RecipeRepository
import com.ucenm.recetariocatrachoapp.ui.activities.RecipeDetailActivity
import com.ucenm.recetariocatrachoapp.ui.activities.RecipeFormActivity
import com.ucenm.recetariocatrachoapp.ui.adapters.RecipeAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var repository: RecipeRepository
    private lateinit var recipeAdapter: RecipeAdapter
    private var allRecipes: List<Receta> = emptyList()
    private var categories: List<Categoria> = emptyList()

    private lateinit var etSearch: EditText
    private lateinit var spinnerCategoryFilter: Spinner
    private lateinit var recyclerViewRecipes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var btnRetry: Button
    private lateinit var fabAddRecipe: FloatingActionButton

    private var selectedCategoryFilter: String = "Todas"
    private var searchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = RecipeRepository()
        initViews()
        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        cargarDatos()
    }

    private fun initViews() {
        etSearch = findViewById(R.id.etSearch)
        spinnerCategoryFilter = findViewById(R.id.spinnerCategoryFilter)
        recyclerViewRecipes = findViewById(R.id.recyclerViewRecipes)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnRetry = findViewById(R.id.btnRetry)
        fabAddRecipe = findViewById(R.id.fabAddRecipe)
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(emptyList()) { receta ->
            val intent = Intent(this, RecipeDetailActivity::class.java).apply {
                putExtra("RECETA_ID", receta.id)
                putExtra("RECETA_NOMBRE", receta.nombre)
                putExtra("RECETA_CATEGORIA", receta.categoriaId)
                putExtra("RECETA_DIFICULTAD", receta.dificultad)
                putExtra("RECETA_TIEMPO", receta.tiempoPreparacionMin)
                putExtra("RECETA_PORCIONES", receta.porciones)
                putStringArrayListExtra("RECETA_INGREDIENTES", ArrayList(receta.ingredientes))
                putStringArrayListExtra("RECETA_PASOS", ArrayList(receta.pasos))
                putExtra("RECETA_IMAGEN", receta.imagenUrl)
                putExtra("RECETA_VIDEO", receta.videoUrl)
            }
            startActivity(intent)
        }
        recyclerViewRecipes.layoutManager = LinearLayoutManager(this)
        recyclerViewRecipes.adapter = recipeAdapter
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                filtrarRecetas()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnRetry.setOnClickListener {
            cargarDatos()
        }

        fabAddRecipe.setOnClickListener {
            val intent = Intent(this, RecipeFormActivity::class.java)
            startActivity(intent)
        }
    }

    private fun cargarDatos() {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE
        btnRetry.visibility = View.GONE

        lifecycleScope.launch {
            val catResult = repository.obtenerCategorias()
            if (catResult.isSuccess) {
                categories = catResult.getOrDefault(emptyList())
            } else {
                categories = emptyList()
            }
            setupCategorySpinner()

            val recResult = repository.obtenerRecetas()
            progressBar.visibility = View.GONE
            if (recResult.isSuccess) {
                allRecipes = recResult.getOrDefault(emptyList())
                btnRetry.visibility = View.GONE
                filtrarRecetas()
            } else {
                val errorMsg = recResult.exceptionOrNull()?.localizedMessage ?: "Error de conexión con el servidor (${BuildConfig.API_BASE_URL})"
                Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                tvEmpty.visibility = View.VISIBLE
                tvEmpty.text = errorMsg
                btnRetry.visibility = View.VISIBLE
                allRecipes = emptyList()
                recipeAdapter.updateList(emptyList())
            }
        }
    }

    private fun setupCategorySpinner() {
        val categoryNames = mutableListOf("Todas")
        categoryNames.addAll(categories.map { it.nombre })
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoryFilter.adapter = adapter
        spinnerCategoryFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategoryFilter = categoryNames[position]
                filtrarRecetas()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filtrarRecetas() {
        val filtradas = allRecipes.filter { receta ->
            val matchCategory = selectedCategoryFilter == "Todas" || receta.categoriaId == selectedCategoryFilter
            val matchSearch = searchQuery.isEmpty() || receta.nombre.contains(searchQuery, ignoreCase = true) ||
                    receta.ingredientes.any { it.contains(searchQuery, ignoreCase = true) }
            matchCategory && matchSearch
        }

        recipeAdapter.updateList(filtradas)
        if (filtradas.isEmpty()) {
            if (tvEmpty.visibility != View.VISIBLE && btnRetry.visibility != View.VISIBLE) {
                tvEmpty.visibility = View.VISIBLE
                tvEmpty.text = "No se encontraron recetas"
            }
        } else {
            tvEmpty.visibility = View.GONE
            btnRetry.visibility = View.GONE
        }
    }
}
