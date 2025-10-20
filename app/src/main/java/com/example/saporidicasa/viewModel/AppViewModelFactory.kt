package com.example.saporidicasa.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.saporidicasa.data.api.ApiClient
import com.example.saporidicasa.data.repository.RecipeRepository
import com.example.saporidicasa.data.repository.UserRepository

class AppViewModelFactory : ViewModelProvider.Factory {

    private val recipeRepository by lazy { RecipeRepository(ApiClient.apiService) }
    private val userRepository by lazy { UserRepository() }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            // --- ESTA ES LA LÍNEA CORREGIDA ---
            // Ahora se pasa también el userRepository al constructor del HomeViewModel.
            return HomeViewModel(recipeRepository, userRepository) as T
        }
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            return UserViewModel(userRepository, recipeRepository) as T
        }
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel() as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}