package com.example.reparo.domain.model
import kotlinx.serialization.Serializable
@Serializable
data class User(
    val id: Long,
    val created_at: String? = null,
    val email: String,
    val username: String? = null,
    val download: Short? = null,
    val upload: Short? = null,
    val firebase_uid: String
)