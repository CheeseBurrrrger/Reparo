package com.example.reparo.data.repository

import com.example.reparo.domain.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val supabase: SupabaseClient
){
    suspend fun getCurrentUser(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val firebaseUid = Firebase.auth.currentUser?.uid
                ?: return@withContext Result.failure(Exception("Not logged in"))

            val user = supabase.from("users")
                .select {
                    filter { eq("firebase_uid", firebaseUid) }
                }
                .decodeSingle<User>()

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}