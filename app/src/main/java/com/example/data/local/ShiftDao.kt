package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ShiftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts")
    fun getAllShiftsFlow(): Flow<List<ShiftEntity>>

    @Query("SELECT * FROM shifts WHERE shiftId = :shiftId LIMIT 1")
    suspend fun getShiftById(shiftId: String): ShiftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateShift(shift: ShiftEntity)

    @Query("DELETE FROM shifts WHERE shiftId = :shiftId")
    suspend fun deleteShift(shiftId: String)
}
