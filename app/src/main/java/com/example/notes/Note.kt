package com.example.notes

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Serializable
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val content: String = "",
    val category: String = "Личное",

    @SerialName("updated_at") val updatedAt: String = getCurrentIsoTime(),

    @SerialName("is_deleted") val isDeleted: Boolean = false,

    @kotlinx.serialization.Transient
    val isSynced: Boolean = false
)

fun getCurrentIsoTime(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date())
}