package com.chiking.storgasoft.data.database

import androidx.room.TypeConverter
import com.chiking.storgasoft.data.model.StorageLocation
import com.chiking.storgasoft.data.model.ThemeMode

class Converters {
    @TypeConverter
    fun fromStorageLocation(value: StorageLocation): String {
        return value.name
    }
    
    @TypeConverter
    fun toStorageLocation(value: String): StorageLocation {
        return StorageLocation.valueOf(value)
    }
    
    @TypeConverter
    fun fromThemeMode(value: ThemeMode): String {
        return value.name
    }
    
    @TypeConverter
    fun toThemeMode(value: String): ThemeMode {
        return ThemeMode.valueOf(value)
    }
}

