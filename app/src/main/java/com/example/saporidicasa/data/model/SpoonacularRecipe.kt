package com.example.saporidicasa.data.model

data class SpoonacularRecipe(
    val id: Int,
    val title: String,
    val image: String,
    val summary: String?,
    val instructions: String?,
    val extendedIngredients: List<Ingredient>?,
) {
    // --- FUNCIÓN DE CONVERSIÓN ---
    // Esta es la función clave que transforma una receta de la API en una receta de nuestra app.
    fun toRecipe(): Recipe = Recipe(
        id = this.id.toString(), // Convertimos el ID numérico de la API a String
        title = this.title,
        image = this.image,
        summary = this.summary,
        instructions = this.instructions
    )
}