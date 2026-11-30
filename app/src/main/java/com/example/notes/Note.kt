package com.example.notes

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val content: String = "",
    val category: String = "Личное",
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("is_deleted") val isDeleted: Boolean = false
)