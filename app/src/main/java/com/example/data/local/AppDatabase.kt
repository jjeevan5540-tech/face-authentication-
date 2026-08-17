package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AttendanceEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.EmbeddingDriftEntity
import com.example.data.model.EmployeeEntity
import com.example.data.model.OfficeLocationCacheEntity
import com.example.data.model.ShiftEntity

@Database(
    entities = [
        EmployeeEntity::class,
        AttendanceEntity::class,
        OfficeLocationCacheEntity::class,
        ShiftEntity::class,
        EmbeddingDriftEntity::class,
        AuditLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun officeLocationCacheDao(): OfficeLocationCacheDao
    abstract fun shiftDao(): ShiftDao
    abstract fun embeddingDriftDao(): EmbeddingDriftDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vervenest_face_auth_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
