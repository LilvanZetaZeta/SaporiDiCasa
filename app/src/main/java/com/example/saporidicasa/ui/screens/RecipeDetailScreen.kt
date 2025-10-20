package com.example.saporidicasa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.saporidicasa.viewModel.HomeViewModel
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Delete

@Composable
fun RecipeDetailScreen(
    recipeId: String,
    navController: NavController,
    homeViewModel: HomeViewModel
) {
    // Observa la lista completa de recetas para reaccionar a los cambios.
    val recipes by homeViewModel.recipes.collectAsState()

    // Busca la receta actual en la lista. Se recalcula si la lista cambia (ej: al marcar favorito).
    val recipe = remember(recipes, recipeId) {
        recipes.find { it.id == recipeId }
    }

    var userComment by remember { mutableStateOf("") }
    var userRating by remember { mutableStateOf(0) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muestra un indicador de carga mientras la receta se está buscando en la lista.
    if (recipe == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val message = if (recipe.isFavorite) "Receta eliminada de favoritos" else "Receta guardada en favoritos"
                    scope.launch {
                        homeViewModel.toggleFavorite(recipe)
                        snackbarHostState.showSnackbar(message)
                    }
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Marcar como favorito",
                    tint = if (recipe.isFavorite) Color.Red else MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            AsyncImage(
                model = recipe.image,
                contentDescription = recipe.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(recipe.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Resumen", style = MaterialTheme.typography.titleLarge)
            Text(
                text = recipe.summary?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString() } ?: "No hay resumen disponible.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Instrucciones", style = MaterialTheme.typography.titleLarge)
            Text(
                text = recipe.instructions?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString() } ?: "No hay instrucciones disponibles.",
                style = MaterialTheme.typography.bodyMedium
            )

            Divider(modifier = Modifier.padding(vertical = 24.dp))
            Text("Calificaciones y Comentarios", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Deja tu opinión", fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { userRating = star }) {
                                Icon(Icons.Filled.Star, contentDescription = "Estrella $star", tint = if (star <= userRating) Color(0xFFFFD700) else Color.Gray)
                            }
                        }
                    }
                    OutlinedTextField(value = userComment, onValueChange = { userComment = it }, label = { Text("Escribe un comentario...") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (userComment.isBlank() || userRating == 0) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Por favor, escribe un comentario y selecciona una calificación.")
                                }
                            } else {
                                homeViewModel.addComment(recipe, userComment, userRating)
                                userComment = ""
                                userRating = 0
                                scope.launch {
                                    snackbarHostState.showSnackbar("Comentario añadido con éxito.")
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
                    ) { Text("Publicar") }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (recipe.comments.isNullOrEmpty()) {
                Text("Todavía no hay comentarios. ¡Sé el primero!")
            } else {
                recipe.comments.forEach { comment ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comment.authorName, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    (1..comment.rating).forEach {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(comment.text)
                            }
                            if (comment.authorId == homeViewModel.userId) {
                                IconButton(onClick = {
                                    scope.launch {
                                        homeViewModel.deleteComment(recipe, comment)
                                        snackbarHostState.showSnackbar("Comentario eliminado.")
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar comentario", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}