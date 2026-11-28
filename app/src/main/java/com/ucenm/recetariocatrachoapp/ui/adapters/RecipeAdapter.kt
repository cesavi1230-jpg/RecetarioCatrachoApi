package com.ucenm.recetariocatrachoapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ucenm.recetariocatrachoapp.R
import com.ucenm.recetariocatrachoapp.model.Receta
import com.ucenm.recetariocatrachoapp.network.toAbsoluteUrl

class RecipeAdapter(
    private var recetas: List<Receta>,
    private val onItemClick: (Receta) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivRecipeImage: ImageView = view.findViewById(R.id.ivRecipeImage)
        val tvRecipeName: TextView = view.findViewById(R.id.tvRecipeName)
        val tvRecipeCategory: TextView = view.findViewById(R.id.tvRecipeCategory)
        val tvRecipeDifficulty: TextView = view.findViewById(R.id.tvRecipeDifficulty)
        val tvRecipeTime: TextView = view.findViewById(R.id.tvRecipeTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val receta = recetas[position]
        holder.tvRecipeName.text = receta.nombre
        holder.tvRecipeCategory.text = "Categoría: ${receta.categoriaId}"
        holder.tvRecipeDifficulty.text = "Dificultad: ${receta.dificultad}"
        holder.tvRecipeTime.text = "⏱ ${receta.tiempoPreparacionMin} min"

        Glide.with(holder.itemView.context)
            .load(receta.imagenUrl.toAbsoluteUrl())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .centerCrop()
            .into(holder.ivRecipeImage)

        holder.itemView.setOnClickListener { onItemClick(receta) }
    }

    override fun getItemCount(): Int = recetas.size

    fun updateList(nuevaLista: List<Receta>) {
        recetas = nuevaLista
        notifyDataSetChanged()
    }
}
