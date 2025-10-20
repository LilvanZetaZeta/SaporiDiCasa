package com.example.saporidicasa.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saporidicasa.data.model.User
import com.example.saporidicasa.data.api.FirebaseClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuthException

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseClient.auth
    private val db = FirebaseClient.db

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val user = auth.currentUser
        if (user != null) {
            _authState.value = AuthState.Authenticated
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                authResult.user?.uid?.let { uid ->
                    val newUser = User(id = uid, name = name, email = email, bio = "")
                    db.collection("users").document(uid).set(newUser).await()
                }
                auth.signOut()
                _authState.value = AuthState.RegistrationSuccess
            } catch (e: Exception) {
                // Se llama a la nueva función para obtener el mensaje en español
                _authState.value = AuthState.Error(getSpanishErrorMessage(e))
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _authState.value = AuthState.Authenticated
            } catch (e: Exception) {
                // Se llama a la nueva función para obtener el mensaje en español
                _authState.value = AuthState.Error(getSpanishErrorMessage(e))
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    fun resetAuthState() {
        if (_authState.value is AuthState.RegistrationSuccess || _authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }

    // --- NUEVA FUNCIÓN DE TRADUCCIÓN DE ERRORES ---
    private fun getSpanishErrorMessage(e: Exception): String {
        return if (e is FirebaseAuthException) {
            when (e.errorCode) {
                "ERROR_INVALID_EMAIL" -> "El formato del correo electrónico no es válido."
                "ERROR_WEAK_PASSWORD" -> "La contraseña debe tener al menos 6 caracteres."
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Este correo electrónico ya está en uso."
                "ERROR_USER_NOT_FOUND" -> "No se encontró un usuario con este correo electrónico."
                "ERROR_WRONG_PASSWORD" -> "La contraseña es incorrecta."
                "ERROR_INVALID_CREDENTIAL" -> "Las credenciales proporcionadas no son válidas."
                else -> "Ocurrió un error inesperado. Por favor, inténtalo de nuevo."
            }
        } else {
            e.message ?: "Ocurrió un error desconocido."
        }
    }
}

sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object RegistrationSuccess : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}
