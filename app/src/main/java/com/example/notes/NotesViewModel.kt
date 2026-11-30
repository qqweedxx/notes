package com.example.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.noteDao()

    val notes: StateFlow<List<Note>> = dao.getAllNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        scheduleSync()
    }

    fun addNote(title: String, content: String, category: String) {
        viewModelScope.launch {
            val userId = Supabase.client.auth.currentUserOrNull()?.id

            val newNote = Note(
                title = title,
                content = content,
                category = category,
                userId = userId,
                updatedAt = getCurrentIsoTime(),
                isSynced = false
            )

            dao.saveNote(newNote)
            scheduleSync()
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            dao.markAsDeleted(noteId, getCurrentIsoTime())
            scheduleSync()
        }
    }

    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(getApplication())
            .enqueue(syncRequest)
    }

    fun getNotesAsJson(): String {
        return try {
            Json.encodeToString(notes.value)
        } catch (e: Exception) {
            "[]"
        }
    }
}