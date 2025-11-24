package com.chiking.storgasoft.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 1,
    val notificationsEnabled: Boolean = true,
    val collectionReminderEnabled: Boolean = true,
    val expirationReminderEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val goldenEggStreak: Int = 0,
    val lastCollectionDate: Long = 0
)

enum class ThemeMode {
    LIGHT,
    DARK,
    FARM
}

