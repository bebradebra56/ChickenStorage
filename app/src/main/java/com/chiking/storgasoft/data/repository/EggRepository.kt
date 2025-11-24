package com.chiking.storgasoft.data.repository

import com.chiking.storgasoft.data.dao.AppSettingsDao
import com.chiking.storgasoft.data.dao.CollectionEventDao
import com.chiking.storgasoft.data.dao.EggBatchDao
import com.chiking.storgasoft.data.model.AppSettings
import com.chiking.storgasoft.data.model.CollectionEvent
import com.chiking.storgasoft.data.model.EggBatch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EggRepository(
    private val eggBatchDao: EggBatchDao,
    private val collectionEventDao: CollectionEventDao,
    private val appSettingsDao: AppSettingsDao
) {
    // Egg Batches
    val allBatches: Flow<List<EggBatch>> = eggBatchDao.getAllBatches()
    val totalRemainingEggs: Flow<Int> = eggBatchDao.getTotalRemainingEggs().map { it ?: 0 }
    
    fun getCollectedToday(todayStart: Long, todayEnd: Long): Flow<Int> {
        return eggBatchDao.getCollectedToday(todayStart, todayEnd).map { it ?: 0 }
    }
    
    suspend fun getBatchById(id: Long): EggBatch? {
        return eggBatchDao.getBatchById(id)
    }
    
    suspend fun insertBatch(batch: EggBatch): Long {
        return eggBatchDao.insertBatch(batch)
    }
    
    suspend fun updateBatch(batch: EggBatch) {
        eggBatchDao.updateBatch(batch)
    }
    
    suspend fun deleteBatch(batch: EggBatch) {
        eggBatchDao.deleteBatch(batch)
    }
    
    suspend fun deleteAllBatches() {
        eggBatchDao.deleteAllBatches()
    }
    
    // Collection Events
    val allEvents: Flow<List<CollectionEvent>> = collectionEventDao.getAllEvents()
    
    fun getEventsByDateRange(startDate: Long, endDate: Long): Flow<List<CollectionEvent>> {
        return collectionEventDao.getEventsByDateRange(startDate, endDate)
    }
    
    suspend fun insertEvent(event: CollectionEvent) {
        collectionEventDao.insertEvent(event)
    }
    
    suspend fun deleteEvent(event: CollectionEvent) {
        collectionEventDao.deleteEvent(event)
    }
    
    suspend fun deleteAllEvents() {
        collectionEventDao.deleteAllEvents()
    }
    
    // Settings
    val settings: Flow<AppSettings> = appSettingsDao.getSettings().map { 
        it ?: AppSettings()
    }
    
    suspend fun updateSettings(settings: AppSettings) {
        appSettingsDao.insertSettings(settings)
    }
}

