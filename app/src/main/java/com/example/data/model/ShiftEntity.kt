package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey val shiftId: String,
    val shiftName: String,
    val startHour: Int, // e.g. 9 for 09:00
    val startMinute: Int = 0,
    val endHour: Int, // e.g. 17 for 17:00
    val endMinute: Int = 0,
    val lateAfterMinutes: Int = 15,
    val overtimeAfterMinutes: Int = 30,
    val activeDays: String = "MON,TUE,WED,THU,FRI"
)
