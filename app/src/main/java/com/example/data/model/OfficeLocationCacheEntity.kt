package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "office_location_cache")
data class OfficeLocationCacheEntity(
    @PrimaryKey val id: Int = 1,
    val officeName: String = "Vervenest HQ",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val allowedRadiusMeters: Float = 50.0f,
    val lastKnownUserLatitude: Double = 12.9716,
    val lastKnownUserLongitude: Double = 77.5946,
    val lastKnownDistanceMeters: Float = 12.5f,
    val lastKnownInGeofence: Boolean = true,
    val lastAuthStatus: String = "SYNCED", // "PENDING", "SYNCED", "OFFLINE_PENDING", "FAILED"
    val timestamp: Long = System.currentTimeMillis()
)
