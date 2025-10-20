package com.example.saporidicasa.data.api

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

// Objeto singleton para acceder a las instancias de Firebase de forma centralizada.
object FirebaseClient {
    // Instancia para la autenticación de usuarios.
    val auth: FirebaseAuth by lazy {
        Firebase.auth
    }

    // Instancia para la base de datos Firestore.
    val db: FirebaseFirestore by lazy {
        Firebase.firestore
    }
}