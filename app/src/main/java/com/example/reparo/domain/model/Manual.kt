package com.example.reparo.domain.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Manual(
    val id: Long? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("car_brand") val carBrand: String,
    @SerialName("core_system") val coreSystem: String,
    @SerialName("unit_name") val unitName: String,
    val category: String,
    @SerialName("pdf_url") val pdfUrl: String,
    @SerialName("uploaded_by") val uploadedBy: String
)
