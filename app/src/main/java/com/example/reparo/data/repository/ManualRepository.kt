package com.example.reparo.data.repository

import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.reparo.domain.model.Manual
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ManualRepository @Inject constructor(
    private val supabase: SupabaseClient,
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun uploadManual(
        uri: Uri,
        fileName: String,
        carBrand: String,
        coreSystem: String,
        unitName: String,
        category: String,
        context: Context
    ): Result<Manual> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "=== Starting Manual Upload ===")
            Log.d(TAG, "URI: $uri")
            Log.d(TAG, "FileName: $fileName")
            Log.d(TAG, "CarBrand: $carBrand")
            Log.d(TAG, "CoreSystem: $coreSystem")
            Log.d(TAG, "UnitName: $unitName")
            Log.d(TAG, "Category: $category")

            // 1. Read file bytes
            Log.d(TAG, "Step 1: Reading file bytes...")
            val inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                Log.e(TAG, "Failed to open input stream")
                return@withContext Result.failure(Exception("Failed to open input stream"))
            }
            val bytes = inputStream.readBytes()
            inputStream?.close()
            Log.d(TAG, "File read successfully. Size: ${bytes?.size} bytes")
            if (bytes?.isEmpty() == true) {
                Log.e(TAG, "File is empty")
                return@withContext Result.failure(Exception("File is empty"))
            }

//             unique filename
            val timestamp = System.currentTimeMillis()
            val sanitizedFileName = fileName.replace(" ", "_")
            val uniqueFileName = "${timestamp}_$sanitizedFileName"
            Log.d(TAG, "Step 2: Generated unique filename: $uniqueFileName")

            Log.d(TAG, "Step 3: Uploading to Supabase Storage bucket 'manual'...")
            try {
                val uploadResponse = supabase.storage
                    .from("manual")
                    .upload(uniqueFileName, bytes)
                Log.d(TAG, "Upload successful! Response: $uploadResponse")
            } catch (e: Exception) {
                Log.e(TAG, "Storage upload failed", e)
                Log.e(TAG, "Error message: ${e.message}")
                Log.e(TAG, "Error stacktrace: ${e.stackTraceToString()}")
                return@withContext Result.failure(Exception("Storage upload failed: ${e.message}", e))
            }

            Log.d(TAG, "Step 4: Getting public URL...")

            val publicUrl = try {
                supabase.storage
                    .from("manual")
                    .publicUrl(uniqueFileName)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get public URL", e)
                return@withContext Result.failure(Exception("Failed to get public URL: ${e.message}", e))
            }
            Log.d(TAG, "Public URL obtained: $publicUrl")

            Log.d(TAG, "Step 5: Getting current user email...")
            val userEmail = firebaseAuth.currentUser?.email
            if (userEmail == null) {
                Log.e(TAG, "User not authenticated - Firebase user is null")
                return@withContext Result.failure(Exception("User not authenticated"))
            }
            Log.d(TAG, "User email: $userEmail")
            Log.d(TAG, "Step 6: Inserting manual record to database...")
            val manual = Manual(
                carBrand = carBrand,
                coreSystem = coreSystem,
                unitName = unitName,
                category = category,
                pdfUrl = publicUrl,
                uploadedBy = userEmail
            )
            Log.d(TAG, "Manual object created: $manual")

            val response = try {
                supabase.from("manual")
                    .insert(manual)
                    .decodeSingle<Manual>()
            } catch (e: Exception) {
                Log.e(TAG, "Database insert failed", e)
                Log.e(TAG, "Error message: ${e.message}")
                Log.e(TAG, "Error stacktrace: ${e.stackTraceToString()}")
                return@withContext Result.failure(Exception("Database insert failed: ${e.message}", e))
            }

            Log.d(TAG, "=== Upload Complete! ===")
            Log.d(TAG, "Response: $response")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "=== Upload Failed with Unexpected Error ===", e)
            Log.e(TAG, "Error message: ${e.message}")
            Log.e(TAG, "Error stacktrace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }

    suspend fun getManuals(limit: Int? = null): Result<List<Manual>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching manuals from database...")

            val manuals = supabase.from("manual")
                .select()
                .decodeList<Manual>()

            val result = if (limit != null) {
                manuals.take(limit)
            } else {
                manuals
            }

            Log.d(TAG, "Fetched ${result.size} manuals")
            Result.success(result)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch manuals", e)
            Result.failure(e)
        }
    }

    suspend fun getManualById(id: Long): Result<Manual> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching manual with id: $id")

            val manual = supabase.from("manual")
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<Manual>()

            Log.d(TAG, "Manual fetched: $manual")
            Result.success(manual)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch manual", e)
            Result.failure(e)
        }
    }

    suspend fun getRecentManuals(limit: Int = 10): Result<List<Manual>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching recent manuals...")

            val manuals = supabase.from("manual")
                .select()
                .decodeList<Manual>()
                .take(limit)

            Log.d(TAG, "Fetched ${manuals.size} recent manuals")
            Result.success(manuals)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch recent manuals", e)
            Result.failure(e)
        }
    }
    suspend fun getManualsByEmail(email: String): Result<List<Manual>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Fetching manuals uploaded by: $email")

                val manuals = supabase.from("manual")
                    .select {
                        filter {
                            eq("uploaded_by", email)
                        }
                    }
                    .decodeList<Manual>()

                Log.d(TAG, "Fetched ${manuals.size} manuals for $email")
                Result.success(manuals)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch manuals by email", e)
                Result.failure(e)
            }
        }
    suspend fun updateManual(
        id: Long,
        unitName: String,
        category: String
    ): Result<Manual> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Updating manual with id: $id")

            val updatedManual = supabase.from("manual")
                .update({
                    set("unit_name", unitName)
                    set("category", category)
                }) {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<Manual>()

            Log.d(TAG, "Manual updated successfully")
            Result.success(updatedManual)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update manual", e)
            Result.failure(e)
        }
    }

    suspend fun deleteManual(id: Long, pdfUrl: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Deleting manual with id: $id")

            // 1. Delete file from storage
            val fileName = pdfUrl.substringAfterLast("/")
            try {
                supabase.storage
                    .from("manual")
                    .delete(fileName)
                Log.d(TAG, "File deleted from storage: $fileName")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete file from storage", e)
            }

            // 2. Delete record from database
            supabase.from("manual")
                .delete {
                    filter {
                        eq("id", id)
                    }
                }

            Log.d(TAG, "Manual deleted successfully")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete manual", e)
            Result.failure(e)
        }
    }
}