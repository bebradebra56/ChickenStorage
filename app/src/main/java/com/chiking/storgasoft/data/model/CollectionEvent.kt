package com.chiking.storgasoft.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collection_events")
data class CollectionEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long, // Timestamp
    val quantity: Int,
    val notes: String = ""
)

