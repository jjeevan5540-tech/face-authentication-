package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey val employeeCode: String,
    val fullName: String,
    val department: String,
    val designation: String,
    val email: String,
    val faceVectorJson: String = "",
    val photoBase64: String = "",
    val registeredDate: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE",
    val shiftId: String = "SHIFT_MORNING",
    val lastEmbeddingUpdateTime: Long = System.currentTimeMillis(),
    val embeddingDriftHistory: String = "0.01,0.02",
    val fcmToken: String = ""
)
