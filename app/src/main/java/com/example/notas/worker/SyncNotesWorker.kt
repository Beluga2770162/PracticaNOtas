package com.example.notas.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.notas.data.local.NoteDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SyncNotesWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val firestore = FirebaseFirestore.getInstance()
        val dao = NoteDatabase.getDatabase(applicationContext).noteDao()


        val unsyncedNotes = dao.getUnsyncedNotes()

        return try {
            for (note in unsyncedNotes) {

                firestore.collection("notes").document(note.id).set(note).await()


                note.isSynced = true
                dao.update(note)
            }

            Result.success()
        } catch (e: Exception) {

            Result.retry()
        }
    }
}
