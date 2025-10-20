package com.example.saporidicasa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
fun HomeScreen(
    homeViewModel: HomeViewModel,
    navController: NavController,
    isSearchVisible: Boolean
) {
    val filteredRecipes by homeViewModel.filteredRecipes.collectAsState()
    val searchText by homeViewModel.searchText.collectAsState()


    Column(modifier = Modifier.fillMaxSize()) {
        if (isSearchVisible) {
            OutlinedTextField(
                value = searchText,
                onValueChange = homeViewModel::onSearchTextChange,
                label = { Text("Buscar receta...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )
        }

        // Se usa filteredRecipes para la condición de carga.
        // Muestra un indicador de carga si la lista está vacía y no se está buscando nada.
        if (filteredRecipes.isEmpty() && searchText.isBlank()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredRecipes) { recipe ->
                    RecipeCard(recipe = recipe, onClick = {
                        navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                    })
                }
            }
        }
    }
}