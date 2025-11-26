package com.example.reparo.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reparo.data.repository.AuthRepository
import com.example.reparo.domain.model.User
import androidx.compose.runtime.State
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val supabase: SupabaseClient
) : ViewModel() {

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState
    private val _currentSupabaseUser = MutableStateFlow<User?>(null)
    val currentSupabaseUser: StateFlow<User?> = _currentSupabaseUser.asStateFlow()
    init {
        checkAuth()
    }
    fun getCurrentUserEmail(): String? {
        return Firebase.auth.currentUser?.email
    }
    fun whoIam(){
        val uid = Firebase.auth.currentUser?.uid ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val user = supabase.from("users")
                    .select { filter { eq("firebase_uid", uid) } }
                    .decodeSingleOrNull<User>()
                withContext(Dispatchers.Main) {
                    _currentSupabaseUser.value = user
                }
            } catch (e: Exception) { /* silent */ }
        }    }
    fun checkAuth() {
        _authState.value = if (authRepository.currentUser == null)
            AuthState.Unauthenticated else AuthState.Authenticated
    }

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = authRepository.signIn(email, password)
            _authState.value = result.fold(
                onSuccess = { AuthState.Authenticated },
                onFailure = { AuthState.Error(it.message ?: "Login failed") }
            )
        }
    }

    fun signup(email: String, password: String, username:String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = authRepository.signUp(email, password,username)
            _authState.value = result.fold(
                onSuccess = { AuthState.Authenticated },
                onFailure = { AuthState.Error(it.message ?: "Signup failed") }
            )
        }
    }

    fun signout() {
        authRepository.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}

sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}