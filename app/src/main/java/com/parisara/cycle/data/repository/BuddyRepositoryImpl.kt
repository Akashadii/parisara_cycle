package com.parisara.cycle.data.repository

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.parisara.cycle.domain.model.BuddyLocation
import com.parisara.cycle.domain.repository.BuddyRepository
import com.parisara.cycle.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuddyRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : BuddyRepository {

    override fun observeBuddies(): Flow<List<BuddyLocation>> = callbackFlow {
        val userId = auth.currentUser?.uid ?: "anonymous"

        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val buddies = mutableListOf<BuddyLocation>()
                val now = System.currentTimeMillis()

                for (child in snapshot.children) {
                    if (child.key == userId) continue

                    val lat = child.child("lat").getValue(Double::class.java) ?: 0.0
                    val lng = child.child("lng").getValue(Double::class.java) ?: 0.0
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    val displayName = child.child("displayName").getValue(String::class.java) ?: "Cyclist Nearby"

                    if (now - timestamp < Constants.BUDDY_STALE_THRESHOLD && lat != 0.0 && lng != 0.0) {
                        buddies.add(BuddyLocation(
                            userId = child.key ?: "",
                            lat = lat,
                            lng = lng,
                            timestamp = timestamp,
                            displayName = displayName
                        ))
                    }
                }
                trySend(buddies)
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                trySend(emptyList())
            }
        }

        database.getReference(Constants.FIREBASE_BUDDY_SESSIONS)
            .addValueEventListener(listener)

        awaitClose {
            database.getReference(Constants.FIREBASE_BUDDY_SESSIONS)
                .removeEventListener(listener)
        }
    }

    override suspend fun startSharing(location: LatLng, displayName: String) {
        val userId = auth.currentUser?.uid ?: return
        val buddyRef = database.getReference("${Constants.FIREBASE_BUDDY_SESSIONS}/$userId")
        val data = mapOf(
            "lat" to location.latitude,
            "lng" to location.longitude,
            "timestamp" to System.currentTimeMillis(),
            "displayName" to displayName
        )
        buddyRef.setValue(data).await()
    }

    override suspend fun updateLocation(location: LatLng) {
        val userId = auth.currentUser?.uid ?: return
        val buddyRef = database.getReference("${Constants.FIREBASE_BUDDY_SESSIONS}/$userId")
        val updates = mapOf(
            "lat" to location.latitude,
            "lng" to location.longitude,
            "timestamp" to System.currentTimeMillis()
        )
        buddyRef.updateChildren(updates).await()
    }

    override suspend fun stopSharing() {
        val userId = auth.currentUser?.uid ?: return
        database.getReference("${Constants.FIREBASE_BUDDY_SESSIONS}/$userId")
            .removeValue()
            .await()
    }
}