package com.example.saporidicasa.viewModel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saporidicasa.data.model.Recipe
import com.example.saporidicasa.data.model.User
import com.example.saporidicasa.data.repository.RecipeRepository
import com.example.saporidicasa.data.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow

class UserViewModel(
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    // StateFlow para contener los datos del usuario específico que se está viendo.
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    // Expone un flujo de todos los usuarios (útil si en el futuro se quiere mostrar una lista).
    val users: StateFlow<List<User>> = userRepository.getUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Carga y observa los datos de un usuario específico en tiempo real.
    fun loadUser(userId: String) {
        viewModelScope.launch {
            userRepository.getUserFlow(userId).collect { user ->
                _user.value = user
            }
        }
    }

    // Obtiene las recetas de un autor específico en tiempo real.
    fun getRecipesByAuthor(authorId: String) = recipeRepository.getRecipesByAuthorFlow(authorId)

    fun updateUser(user: User) {
        // Validación para asegurar que los campos no estén vacíos.
        if (user.name.isBlank()) return
        viewModelScope.launch {
            userRepository.updateUser(user)
        }
    }

    fun addRecipe(title: String, summary: String, instructions: String, authorId: String, imageUri: Uri?) {
        if (title.isBlank() || summary.isBlank() || instructions.isBlank()) return
        viewModelScope.launch {
            val imagePath = imageUri?.toString() ?: "https://placehold.co/600x400/orange/white?text=Receta\\npropia"
            val newRecipe = Recipe(
                title = title,
                image = imagePath,
                summary = summary,
                instructions = instructions,
                isUserRecipe = true,
                authorId = authorId,
                comments = emptyList()
            )
            recipeRepository.addRecipe(newRecipe)
        }
    }

    fun updateRecipe(recipe: Recipe, newImageUri: Uri?) {
        if (recipe.title.isBlank() || recipe.summary.isNullOrBlank() || recipe.instructions.isNullOrBlank()) return
        viewModelScope.launch {
            val updatedRecipe = if (newImageUri != null) {
                recipe.copy(image = newImageUri.toString())
            } else {
                recipe
            }
            recipeRepository.updateRecipe(updatedRecipe)
        }
    }

    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
        }
    }
}