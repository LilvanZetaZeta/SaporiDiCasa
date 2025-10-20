package com.example.saporidicasa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.saporidicasa.ui.components.UserRecipeCard
import com.example.saporidicasa.ui.navigation.Screen
import com.example.saporidicasa.viewModel.UserViewModel
import kotlinx.coroutines.launch
import com.example.saporidicasa.viewModel.AuthViewModel
import androidx.compose.material.icons.automirrored.filled.ExitToApp

@Composable
fun UserDetailScreen(
    userId: String,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    navController: NavController
) {
    LaunchedEffect(userId) {
        userViewModel.loadUser(userId)
    }

    val user by userViewModel.user.collectAsState()
    val userRecipes by userViewModel.getRecipesByAuthor(userId).collectAsState(initial = emptyList())

    // --- NUEVO ESTADO PARA CONTROLAR EL MODO DE EDICIÓN ---
    var isEditing by remember { mutableStateOf(false) }

    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var bio by remember(user) { mutableStateOf(user?.bio ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    if (user == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Sección: Editar Perfil ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Editar Perfil", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isEditing // <-- Habilitado solo en modo de edición
                )
                OutlinedTextField(
                    value = user!!.email,
                    onValueChange = {},
                    label = { Text("Email") },
                    enabled = false, // <-- El email nunca es editable
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Biografía") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    enabled = isEditing // <-- Habilitado solo en modo de edición
                )

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- LÓGICA DE BOTONES CONTEXTUALES ---
                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                // Cancelar: revierte los cambios y sale del modo de edición
                                name = user!!.name
                                bio = user!!.bio
                                isEditing = false
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    errorMessage = "El nombre no puede estar vacío."
                                } else {
                                    val updatedUser = user!!.copy(name = name, bio = bio)
                                    scope.launch {
                                        userViewModel.updateUser(updatedUser)
                                        isEditing = false // Sale del modo de edición
                                        errorMessage = null
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Guardar")
                        }
                    }
                } else {
                    Button(onClick = { isEditing = true }) { // <-- Entra en modo de edición
                        Text("Editar Perfil")
                    }
                }
            }
        }

        // --- Sección: Mis Recetas ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Mis Recetas", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))

                if (userRecipes.isEmpty()) {
                    Text("Aún no has creado ninguna receta.")
                } else {
                    userRecipes.forEach { recipe ->
                        UserRecipeCard(
                            recipe = recipe,
                            onEdit = { navController.navigate(Screen.EditRecipe.createRoute(recipe.id)) },
                            onDelete = { scope.launch { userViewModel.deleteRecipe(recipe.id) } }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.navigate(Screen.AddRecipe.createRoute(userId)) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Añadir Nueva Receta")
                }
            }
        }

        // --- Sección: Cerrar Sesión ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { authViewModel.signOut() },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}
