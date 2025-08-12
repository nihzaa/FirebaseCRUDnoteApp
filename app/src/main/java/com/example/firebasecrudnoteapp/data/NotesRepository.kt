package com.example.firebasecrudnoteapp.data

import com.example.firebasecrudnoteapp.model.Note
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotesRepository {
    private val db = FirebaseFirestore.getInstance()
    private val col = db.collection("notes")

    // 1. Read: realtime list as Flow
    fun observeNotes() = callbackFlow<List<Note>> {
        val registration: ListenerRegistration = col
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val note = doc.toObject(Note::class.java)
                        note?.copy(id = doc.id)
                    } catch (e: Exception) { null }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    // 2. Create
    suspend fun addNote(note: Note): String {
        val docRef = col.document()
        val data = note.copy(id = docRef.id)
        docRef.set(data).await()
        return docRef.id
    }

    // 3. Update
    suspend fun updateNote(note: Note) {
        if (note.id.isBlank()) return
        col.document(note.id).set(note).await()
    }

    // 4. Delete
    suspend fun deleteNote(id: String) {
        if (id.isBlank()) return
        col.document(id).delete().await()
    }

    // Optional: get one note
    suspend fun getNoteById(id: String): Note? {
        val doc = col.document(id).get().await()
        return doc.toObject(Note::class.java)?.copy(id = doc.id)
    }
}