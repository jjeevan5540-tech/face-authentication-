package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.OfficeLocationCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficeLocationCacheDao {
    @Query("SELECT * FROM office_location_cache WHERE id = 1 LIMIT 1")
    fun getCachedLocationFlow(): Flow<OfficeLocationCacheEntity?>

    @Query("SELECT * FROM office_location_cache WHERE id = 1 LIMIT 1")
    suspend fun getCachedLocation(): OfficeLocationCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCachedLocation(cache: OfficeLocationCacheEntity)

    @Query("UPDATE office_location_cache SET lastAuthStatus = :status WHERE id = 1")
    suspend fun updateAuthStatus(status: String)
}
