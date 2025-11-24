package com.chiking.storgasoft.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.chiking.storgasoft.data.dao.AppSettingsDao
import com.chiking.storgasoft.data.dao.CollectionEventDao
import com.chiking.storgasoft.data.dao.EggBatchDao
import com.chiking.storgasoft.data.model.AppSettings
import com.chiking.storgasoft.data.model.CollectionEvent
import com.chiking.storgasoft.data.model.EggBatch

@Database(
    entities = [EggBatch::class, CollectionEvent::class, AppSettings::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eggBatchDao(): EggBatchDao
    abstract fun collectionEventDao(): CollectionEventDao
    abstract fun appSettingsDao(): AppSettingsDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "egg_storage_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

