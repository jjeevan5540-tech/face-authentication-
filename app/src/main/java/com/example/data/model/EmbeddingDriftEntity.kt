package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "embedding_drifts")
data class EmbeddingDriftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val employeeName: String,
    val driftPercentage: Float,
    val alertLevel: String, // "OK", "WARN", "ALERT_RE_ENROLL_REQUIRED"
    val timestamp: Long = System.currentTimeMillis()
)
