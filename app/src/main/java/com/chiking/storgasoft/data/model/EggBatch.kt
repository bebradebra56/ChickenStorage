package com.chiking.storgasoft.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "egg_batches")
data class EggBatch(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val collectionDate: Long, // Timestamp
    val quantity: Int,
    val averageWeight: Float = 0f,
    val storageLocation: StorageLocation,
    val storageDays: Int = 28,
    val usedQuantity: Int = 0
) {
    val remainingQuantity: Int
        get() = quantity - usedQuantity
    
    val daysUntilExpiration: Int
        get() {
            val currentTime = System.currentTimeMillis()
            val daysPassed = ((currentTime - collectionDate) / (1000 * 60 * 60 * 24)).toInt()
            return storageDays - daysPassed
        }
    
    val freshnessStatus: FreshnessStatus
        get() = when {
            daysUntilExpiration > 18 -> FreshnessStatus.FRESH
            daysUntilExpiration in 8..18 -> FreshnessStatus.MEDIUM
            daysUntilExpiration in 1..7 -> FreshnessStatus.EXPIRING_SOON
            else -> FreshnessStatus.EXPIRED
        }
}

enum class StorageLocation {
    REFRIGERATOR,
    BASKET,
    CELLAR
}

enum class FreshnessStatus {
    FRESH,
    MEDIUM,
    EXPIRING_SOON,
    EXPIRED
}

