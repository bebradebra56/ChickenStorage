package com.chiking.storgasoft.data.dao

import androidx.room.*
import com.chiking.storgasoft.data.model.CollectionEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionEventDao {
    @Query("SELECT * FROM collection_events ORDER BY date DESC")
    fun getAllEvents(): Flow<List<CollectionEvent>>
    
    @Query("SELECT * FROM collection_events WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getEventsByDateRange(startDate: Long, endDate: Long): Flow<List<CollectionEvent>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CollectionEvent)
    
    @Delete
    suspend fun deleteEvent(event: CollectionEvent)
    
    @Query("DELETE FROM collection_events")
    suspend fun deleteAllEvents()
}

