package com.example.notas.repository

import android.content.Context
import androidx.work.*
import com.example.notas.data.local.NoteDao
import com.example.notas.data.model.Note
import com.example.notas.worker.SyncNotesWorker
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class NoteRepository(
    private val noteDao: NoteDao,
    private val context: Context
) {
    private val firestore = FirebaseFirestore.getInstance()

    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun saveNote(note: Note) {
        note.isSynced = false
        noteDao.insert(note)

        try {
            firestore.collection("notes").document(note.id).set(note).await()
            note.isSynced = true
            noteDao.update(note)
        } catch (e: Exception) {
            scheduleSync()
        }
    }

    suspend fun deleteNote(note: Note) {
        noteDao.delete(note)
        try {
            firestore.collection("notes").document(note.id).delete().await()
        } catch (e: Exception) {
        }
    }

    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWork = OneTimeWorkRequestBuilder<SyncNotesWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "SyncNotesWork",
            ExistingWorkPolicy.REPLACE,
            syncWork
        )
    }
}
