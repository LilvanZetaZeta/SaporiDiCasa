package com.example.saporidicasa.data.model

import com.google.firebase.firestore.DocumentId


data class Recipe(
    @DocumentId val id: String = "",
    val title: String = "",
    val image: String = "",
    val summary: String? = null,
    val instructions: String? = null,
    // Firestore no maneja bien los tipos anidados complejos de la API, por lo que lo omitimos en el modelo guardado.
    // val extendedIngredients: List<Ingredient>? = null,
    val isUserRecipe: Boolean = false,
    val authorId: String? = null,
    var isFavorite: Boolean = false,
    val comments: List<Comment>? = null
)