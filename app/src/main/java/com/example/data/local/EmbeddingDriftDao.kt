package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.EmbeddingDriftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmbeddingDriftDao {
    @Query("SELECT * FROM embedding_drifts ORDER BY timestamp DESC")
    fun getAllDriftsFlow(): Flow<List<EmbeddingDriftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriftRecord(drift: EmbeddingDriftEntity)

    @Query("SELECT * FROM embedding_drifts WHERE alertLevel != 'OK' ORDER BY timestamp DESC")
    fun getAlertsFlow(): Flow<List<EmbeddingDriftEntity>>
}
