package com.example.saporidicasa.data.model

import java.util.UUID


data class Comment(
    val id: String = UUID.randomUUID().toString(),
    // --- CAMPOS ACTUALIZADOS ---
    val authorId: String = "",    // ID del usuario de Firebase que escribió el comentario
    val authorName: String = "",  // Nombre del usuario que se mostrará
    val text: String = "",
    val rating: Int = 0
)