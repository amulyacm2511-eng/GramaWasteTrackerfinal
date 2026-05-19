package com.gramawaste.tracker.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.gramawaste.tracker.model.Blackspot
import com.gramawaste.tracker.model.TractorLocation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WasteRepository {

    private val db      = FirebaseDatabase.getInstance().reference
    private val storage = FirebaseStorage.getInstance().reference

    // ── Live tractor location stream ──────────────────────────────────────────
    fun tractorLocationFlow(): Flow<TractorLocation> = callbackFlow {
        val ref = db.child("tractor/location")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val loc = snapshot.getValue(TractorLocation::class.java)
                if (loc != null) trySend(loc)
            }
            override fun onCancelled(error: DatabaseError) = Unit
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // ── All blackspot reports stream ──────────────────────────────────────────
    fun blackspotsFlow(): Flow<List<Blackspot>> = callbackFlow {
        val ref = db.child("blackspots")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull {
                    it.getValue(Blackspot::class.java)
                }
                trySend(list)
            }
            override fun onCancelled(error: DatabaseError) = Unit
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // ── Submit blackspot report ───────────────────────────────────────────────
    suspend fun submitBlackspot(
        blackspot: Blackspot,
        photoBytes: ByteArray?
    ): Result<Unit> = runCatching {
        val id = UUID.randomUUID().toString()
        var photoUrl = ""

        if (photoBytes != null) {
            val ref = storage.child("blackspots/$id.jpg")
            ref.putBytes(photoBytes).await()
            photoUrl = ref.downloadUrl.await().toString()
        }

        val finalBlackspot = blackspot.copy(id = id, photoUrl = photoUrl)
        db.child("blackspots/$id").setValue(finalBlackspot).await()
    }

    // ── Update tractor location (called by driver/admin app) ─────────────────
    suspend fun updateTractorLocation(loc: TractorLocation) {
        db.child("tractor/location").setValue(loc).await()
    }
}
