package com.foqos.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Main Room database for Foqos
 * Equivalent to iOS SwiftData container
 */
@Database(
    entities = [BlockedProfile::class, BlockedProfileSession::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FoqosDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun sessionDao(): SessionDao
    
    companion object {
        @Volatile
        private var INSTANCE: FoqosDatabase? = null
        
        fun getDatabase(context: Context): FoqosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FoqosDatabase::class.java,
                    "foqos_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
