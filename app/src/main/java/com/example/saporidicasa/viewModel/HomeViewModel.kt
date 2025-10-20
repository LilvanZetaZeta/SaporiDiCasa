package com.example.saporidicasa.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saporidicasa.data.model.Comment
import com.example.saporidicasa.data.model.Recipe
import com.example.saporidicasa.data.repository.RecipeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.saporidicasa.data.api.FirebaseClient
import com.google.firebase.auth.FirebaseAuth

import kotlinx.coroutines.flow.map
import com.example.saporidicasa.data.repository.UserRepository
import com.example.saporidicasa.data.model.User

class HomeViewModel(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    private var currentUser: User? = null
    val userId: String?
        get() = FirebaseClient.auth.currentUser?.uid

    val favoriteRecipes: StateFlow<List<Recipe>> = recipes.map { it.filter { recipe -> recipe.isFavorite } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                loadInitialData(user.uid)
            } else {
                _recipes.value = emptyList()
                currentUser = null
            }
        }
    }

    private fun loadInitialData(userId: String) {
        viewModelScope.launch {
            currentUser = userRepository.getUser(userId)
            recipeRepository.getAllRecipesFlow(userId).collect { updatedRecipes ->
                _recipes.value = updatedRecipes
            }
        }
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun toggleFavorite(recipe: Recipe) {
        val userId = FirebaseClient.auth.currentUser?.uid ?: return

        val index = _recipes.value.indexOfFirst { it.id == recipe.id }
        if (index != -1) {
            val updatedRecipe = _recipes.value[index].copy(isFavorite = !recipe.isFavorite)
            _recipes.value = _recipes.value.toMutableList().apply { this[index] = updatedRecipe }
        }
        viewModelScope.launch {
            recipeRepository.toggleFavoriteStatus(userId, recipe.id, recipe.isFavorite)
        }
    }

    fun addComment(recipe: Recipe, commentText: String, rating: Int) {
        val author = currentUser ?: return

        val newComment = Comment(
            authorId = author.id,
            authorName = author.name,
            text = commentText,
            rating = rating
        )

        val index = _recipes.value.indexOfFirst { it.id == recipe.id }
        if (index != -1) {
            val updatedComments = (_recipes.value[index].comments ?: emptyList()) + newComment
            val updatedRecipe = _recipes.value[index].copy(comments = updatedComments)
            _recipes.value = _recipes.value.toMutableList().apply { this[index] = updatedRecipe }
        }

        viewModelScope.launch {
            recipeRepository.addCommentToRecipe(recipe, newComment)
        }
    }

    fun deleteComment(recipe: Recipe, comment: Comment) {
        val index = _recipes.value.indexOfFirst { it.id == recipe.id }
        if (index != -1) {
            val updatedComments = _recipes.value[index].comments?.filter { it.id != comment.id }
            val updatedRecipe = _recipes.value[index].copy(comments = updatedComments)
            _recipes.value = _recipes.value.toMutableList().apply { this[index] = updatedRecipe }
        }

        viewModelScope.launch {
            recipeRepository.deleteCommentFromRecipe(recipe.id, comment)
        }
    }

    val filteredRecipes = searchText
        .debounce(300)
        .combine(recipes) { text, recipeList ->
            if (text.isBlank()) recipeList else recipeList.filter { it.title.contains(text, ignoreCase = true) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
