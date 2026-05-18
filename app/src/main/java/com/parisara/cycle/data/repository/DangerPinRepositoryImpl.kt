package com.parisara.cycle.data.repository

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.auth.FirebaseAuth
import com.parisara.cycle.domain.model.DangerPin
import com.parisara.cycle.domain.model.HazardType
import com.parisara.cycle.domain.repository.DangerPinRepository
import com.parisara.cycle.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Singleton
class DangerPinRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) : DangerPinRepository {

    override fun observeDangerPins(city: String?): Flow<List<DangerPin>> = callbackFlow {
        val ref = database.getReference(Constants.FIREBASE_DANGER_PINS)

        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val pins = mutableListOf<DangerPin>()

                for (citySnapshot in snapshot.children) {
                    for (pinSnapshot in citySnapshot.children) {
                        val lat = pinSnapshot.child("lat").getValue(Double::class.java) ?: 0.0
                        val lng = pinSnapshot.child("lng").getValue(Double::class.java) ?: 0.0
                        val typeStr = pinSnapshot.child("type").getValue(String::class.java) ?: "POTHOLE"
                        val description = pinSnapshot.child("description").getValue(String::class.java) ?: ""
                        val timestamp = pinSnapshot.child("timestamp").getValue(Long::class.java) ?: 0L
                        val reportedBy = pinSnapshot.child("reportedBy").getValue(String::class.java) ?: ""

                        val type = try {
                            HazardType.valueOf(typeStr)
                        } catch (e: Exception) {
                            HazardType.POTHOLE
                        }

                        val age = System.currentTimeMillis() - timestamp
                        if (age < 86400000L) {
                            pins.add(DangerPin(
                                id = pinSnapshot.key ?: UUID.randomUUID().toString(),
                                lat = lat,
                                lng = lng,
                                type = type,
                                description = description,
                                timestamp = timestamp,
                                reportedBy = reportedBy
                            ))
                        }
                    }
                }
                trySend(pins)
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                trySend(emptyList())
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun reportDangerPin(
        lat: Double,
        lng: Double,
        type: HazardType,
        description: String
    ): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: "anonymous"
            val pinId = UUID.randomUUID().toString()
            val pinData = mapOf(
                "lat" to lat,
                "lng" to lng,
                "type" to type.name,
                "description" to description,
                "timestamp" to System.currentTimeMillis(),
                "reportedBy" to userId
            )

            val cityKey = getCityFromCoordinates(lat, lng)
            database.getReference("${Constants.FIREBASE_DANGER_PINS}/$cityKey/$pinId")
                .setValue(pinData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDangerPinsForArea(lat: Double, lng: Double, radiusKm: Double): List<DangerPin> {
        return emptyList()
    }

    private fun getCityFromCoordinates(lat: Double, lng: Double): String {
        val latZone = (lat / 1.0).toInt()
        val lngZone = (lng / 1.0).toInt()
        return "zone_${latZone}_${lngZone}"
    }
}