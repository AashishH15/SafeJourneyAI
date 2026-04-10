package com.volkswagen.androidfrontend.database

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.Timestamp
import java.util.Date

class FirebaseListener {
    private val db = FirebaseFirestore.getInstance()
    private val listeners = mutableMapOf<String, ListenerRegistration>()

    fun listenToCollection(
        collectionName: String,
        onDataChanged: (Map<String, Any>) -> Unit
    ) {
        stopListeningTo(collectionName)

        val startListeningTime = Timestamp.now()
        Log.d("FirebaseListener", "Time: $startListeningTime Name: $collectionName")

        val listener = db.collection(collectionName)
            .whereGreaterThan("timestamp", startListeningTime.seconds)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirebaseListener", "Error: ${error.message}")
                    return@addSnapshotListener
                }

                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        Log.d("FirebaseListener", "Document added: ${change.document.id}")
                        val documentData = change.document.data
                        onDataChanged(documentData)
                    }
                }
            }

        listeners[collectionName] = listener
    }

    fun stopListeningTo(collectionName: String) {
        listeners[collectionName]?.remove()
        listeners.remove(collectionName)
    }

    fun stopAllListeners() {
        listeners.values.forEach { it.remove() }
        listeners.clear()
    }
}