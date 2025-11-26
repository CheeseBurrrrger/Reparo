package com.example.reparo.data.repository

import android.content.Context
import android.net.Uri
import com.example.reparo.domain.model.Manual
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import kotlin.text.insert

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val supabase: SupabaseClient
) {
    val currentUser get() = firebaseAuth.currentUser

    suspend fun signIn(email: String, password: String): Result<Unit> = try {
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
        createSupabaseUserIfNeeded("")
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun signUp(email: String, password: String, username:String): Result<Unit> = try {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        createSupabaseUserIfNeeded(username)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun signOut() = firebaseAuth.signOut()
    fun whoIam(){

    }
    private suspend fun createSupabaseUserIfNeeded(
        username: String? = null
    ) {
        val user = firebaseAuth.currentUser ?: return

        supabase.from("users").upsert(
            buildJsonObject {
                put("firebase_uid", user.uid)
                put("email", user.email ?: "")
                val finalUsername = when {
                    !username.isNullOrBlank() -> username
                    !user.displayName.isNullOrBlank() -> user.displayName
                    else -> user.email?.split("@")?.first() ?: "User"
                }
                put("username", finalUsername)
            }
        ) {
            onConflict = "firebase_uid";
            ignoreDuplicates = true
        }
    }


    suspend fun insertManual(
        carBrand: String,
        coreSystem: String,
        unitName: String,
        category: String,
        pdfUrl: String,
        userEmail: String
    ): Result<Manual> {
        return withContext(Dispatchers.IO) {
            try {
                val manual = Manual(
                    carBrand = carBrand,
                    coreSystem = coreSystem,
                    unitName = unitName,
                    category = category,
                    pdfUrl = pdfUrl,
                    uploadedBy = userEmail
                )

                val response = supabase.from("manual")
                    .insert(manual)
                    .decodeSingle<Manual>()

                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    suspend fun uploadManualPDF(
        uri: Uri,
        fileName: String,
        context: Context
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes == null) {
                    return@withContext Result.failure(Exception("Failed to read file"))
                }

                // Generate unique filename
                val timestamp = System.currentTimeMillis()
                val uniqueFileName = "${timestamp}_$fileName"

                // Upload to Supabase Storage
                val response = supabase.storage
                    .from("manual")
                    .upload(uniqueFileName, bytes)

                val publicUrl = supabase.storage
                    .from("manual")
                    .publicUrl(uniqueFileName)

                Result.success(publicUrl)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}