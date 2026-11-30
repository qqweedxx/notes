package com.example.notes

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getDatabase(applicationContext)
            val dao = db.noteDao()

            val unsyncedNotes = dao.getUnsyncedNotes()

            for (note in unsyncedNotes) {
                if (note.isDeleted) {
                    Supabase.client.from("notes").delete { filter { eq("id", note.id) } }
                } else {
                    Supabase.client.from("notes").upsert(note)
                }
                dao.markAsSynced(note.id)
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}