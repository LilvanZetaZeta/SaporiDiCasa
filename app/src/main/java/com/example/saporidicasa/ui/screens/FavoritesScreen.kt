package com.example.saporidicasa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.saporidicasa.ui.components.RecipeCard
import com.example.saporidicasa.ui.navigation.Screen
import com.example.saporidicasa.viewModel.HomeViewModel

@Composable
fun FavoritesScreen(homeViewModel: HomeViewModel, navController: NavController) {
    val favoriteRecipes by homeViewModel.favoriteRecipes.collectAsState()

    if (favoriteRecipes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Aún no tienes recetas favoritas.")
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(favoriteRecipes) { recipe ->
                RecipeCard(recipe = recipe, onClick = {
                    navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                })
            }
        }
    }
}