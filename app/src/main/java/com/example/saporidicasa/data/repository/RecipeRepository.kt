package com.example.saporidicasa.data.repository

import android.util.Log
import com.example.saporidicasa.data.model.Comment
import com.example.saporidicasa.data.model.Recipe
import com.example.saporidicasa.data.api.ApiService
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.example.saporidicasa.data.api.FirebaseClient
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.combine
import com.google.firebase.firestore.SetOptions

class RecipeRepository(private val apiService: ApiService) {
    private var apiRecipesCache = mutableListOf<Recipe>()
    private val recipesCollection = FirebaseClient.db.collection("recipes")
    private val usersCollection = FirebaseClient.db.collection("users")

    suspend fun getAllRecipesFlow(userId: String): Flow<List<Recipe>> {
        val apiRecipesFlow = flow {
            if (apiRecipesCache.isEmpty()) {
                try {
                    apiRecipesCache.addAll(apiService.getRandomRecipes().recipes.map { it.toRecipe() })
                } catch (e: Exception) {
                    Log.e("RecipeRepository", "Error fetching from API: ${e.message}")
                }
            }
            emit(apiRecipesCache)
        }

        // Este flujo ahora escucha TODAS nuestras recetas en Firestore (de usuario y "espejo")
        val firestoreRecipesFlow = recipesCollection.snapshots()
            .map { snapshot -> snapshot.toObjects(Recipe::class.java) }

        val favoritesFlow = usersCollection.document(userId).snapshots().map { snapshot ->
            snapshot.get("favoriteRecipeIds") as? List<String> ?: emptyList()
        }

        // La lógica de combine ahora es más inteligente para evitar duplicados
        return combine(apiRecipesFlow, firestoreRecipesFlow, favoritesFlow) { apiRecipes, firestoreRecipes, favoriteIds ->
            val firestoreRecipeIds = firestoreRecipes.map { it.id }
            // Filtra las recetas de la API para excluir las que ya tienen un documento en Firestore
            val uniqueApiRecipes = apiRecipes.filter { it.id !in firestoreRecipeIds }

            val allRecipes = firestoreRecipes + uniqueApiRecipes
            allRecipes.forEach { it.isFavorite = it.id in favoriteIds }
            // Se priorizan las recetas con comentarios o creadas por usuarios
            allRecipes.sortedByDescending { it.isUserRecipe || !it.comments.isNullOrEmpty() }
        }
    }

    suspend fun addCommentToRecipe(recipe: Recipe, comment: Comment) {
        val recipeRef = recipesCollection.document(recipe.id)
        val doc = recipeRef.get().await()

        if (doc.exists()) {
            recipeRef.update("comments", FieldValue.arrayUnion(comment)).await()
        } else {
            val recipeWithComment = recipe.copy(comments = listOf(comment), isUserRecipe = false) // Marcarla como que no es de usuario, pero sí tiene datos nuestros
            recipeRef.set(recipeWithComment).await()
        }
    }

    // --- NUEVA FUNCIÓN AÑADIDA ---
    suspend fun deleteCommentFromRecipe(recipeId: String, comment: Comment) {
        recipesCollection.document(recipeId).update("comments", FieldValue.arrayRemove(comment)).await()
    }

    private suspend fun getUserFavoriteIds(userId: String): List<String> {
        return try {
            val userDoc = usersCollection.document(userId).get().await()
            userDoc.get("favoriteRecipeIds") as? List<String> ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun toggleFavoriteStatus(userId: String, recipeId: String, isCurrentlyFavorite: Boolean) {
        val userDocRef = usersCollection.document(userId)
        val updateAction = if (isCurrentlyFavorite) FieldValue.arrayRemove(recipeId) else FieldValue.arrayUnion(recipeId)
        userDocRef.set(mapOf("favoriteRecipeIds" to updateAction), SetOptions.merge()).await()
    }

    suspend fun addRecipe(recipe: Recipe) {
        recipesCollection.add(recipe).await()
    }

    suspend fun updateRecipe(updatedRecipe: Recipe) {
        recipesCollection.document(updatedRecipe.id).set(updatedRecipe).await()
    }

    suspend fun deleteRecipe(recipeId: String) {
        recipesCollection.document(recipeId).delete().await()
    }

    fun getRecipesByAuthorFlow(authorId: String): Flow<List<Recipe>> {
        return recipesCollection
            .whereEqualTo("authorId", authorId)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(Recipe::class.java) }
    }
}