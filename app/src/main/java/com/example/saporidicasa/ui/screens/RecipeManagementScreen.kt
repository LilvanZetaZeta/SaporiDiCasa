package com.example.saporidicasa.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.saporidicasa.data.model.Recipe
import com.example.saporidicasa.viewModel.UserViewModel

@Composable
fun AddEditRecipeScreen(
    userViewModel: UserViewModel,
    navController: NavController,
    userId: String? = null,
    existingRecipe: Recipe? = null
) {
    var title by remember { mutableStateOf(existingRecipe?.title ?: "") }
    var summary by remember { mutableStateOf(existingRecipe?.summary ?: "") }
    var instructions by remember { mutableStateOf(existingRecipe?.instructions ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    val isEditing = existingRecipe != null
    val screenTitle = if (isEditing) "Editar Receta" else "Añadir Receta"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // No hay cambios en la UI, solo en la lógica del botón.
        Text(screenTitle, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            val imageToShow = imageUri?.toString() ?: existingRecipe?.image
            if (imageToShow != null && !imageToShow.contains("placehold.co")) {
                Image(
                    painter = rememberAsyncImagePainter(model = imageToShow),
                    contentDescription = "Imagen de la receta",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text("Haz clic para seleccionar una imagen", textAlign = TextAlign.Center)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = summary,
            onValueChange = { summary = it },
            label = { Text("Resumen") },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = instructions,
            onValueChange = { instructions = it },
            label = { Text("Instrucciones") },
            modifier = Modifier.fillMaxWidth().height(200.dp)
        )

        errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        // --- LÓGICA DEL BOTÓN CORREGIDA ---
        Button(
            onClick = {
                // 1. Validamos los datos aquí para poder mostrar el mensaje de error.
                if (title.isBlank() || summary.isBlank() || instructions.isBlank()) {
                    errorMessage = "Todos los campos son obligatorios."
                } else {
                    // 2. Si los datos son válidos, llamamos a la función del ViewModel.
                    if (isEditing) {
                        val updatedRecipe = existingRecipe!!.copy(
                            title = title,
                            summary = summary,
                            instructions = instructions
                        )
                        userViewModel.updateRecipe(updatedRecipe, imageUri)
                    } else {
                        userViewModel.addRecipe(title, summary, instructions, userId!!, imageUri)
                    }
                    // 3. Navegamos hacia atrás incondicionalmente, ya que la operación se ejecuta en segundo plano.
                    navController.popBackStack()
                }
            },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text(if (isEditing) "Guardar Cambios" else "Crear Receta")
        }
    }
}