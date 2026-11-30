package com.example.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class NotesViewModel : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadNotes()
    }

    fun loadNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = Supabase.client.auth.currentUserOrNull()?.id

                val fetchedNotes = Supabase.client.from("notes")
                    .select {
                        filter {
                            eq("user_id", userId ?: "")
                            eq("is_deleted", false)
                        }
                    }
                    .decodeList<Note>()

                _notes.value = fetchedNotes
            } catch (e: Exception) {
                println("Ошибка загрузки: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addNote(title: String, content: String, category: String) {
        viewModelScope.launch {
            try {
                val userId = Supabase.client.auth.currentUserOrNull()?.id

                val newNote = Note(
                    title = title,
                    content = content,
                    category = category,
                    userId = userId
                )

                Supabase.client.from("notes").insert(newNote)
                loadNotes()
            } catch (e: Exception) {
                println("Ошибка добавления: ${e.message}")
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            try {
                // Удаляем заметку из Supabase по её ID
                Supabase.client.from("notes").delete {
                    filter {
                        eq("id", noteId)
                    }
                }
                loadNotes() // Обновляем список
            } catch (e: Exception) {
                println("Ошибка удаления: ${e.message}")
            }
        }
    }

    fun getNotesAsJson(): String {
        return try {
            Json.encodeToString(_notes.value)
        } catch (e: Exception) {
            "[]"
        }
    }
}