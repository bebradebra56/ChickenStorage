package com.chiking.storgasoft.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chiking.storgasoft.data.database.AppDatabase
import com.chiking.storgasoft.data.model.AppSettings
import com.chiking.storgasoft.data.model.CollectionEvent
import com.chiking.storgasoft.data.model.EggBatch
import com.chiking.storgasoft.data.model.StorageLocation
import com.chiking.storgasoft.data.repository.EggRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class EggViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = EggRepository(
        database.eggBatchDao(),
        database.collectionEventDao(),
        database.appSettingsDao()
    )
    
    // State flows
    val allBatches: StateFlow<List<EggBatch>> = repository.allBatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val totalRemainingEggs: StateFlow<Int> = repository.totalRemainingEggs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val collectedToday: StateFlow<Int> = getTodayCollected()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val allEvents: StateFlow<List<CollectionEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())
    
    // Computed states
    val expiringBatches: StateFlow<List<EggBatch>> = allBatches.map { batches ->
        batches.filter { it.daysUntilExpiration in 1..3 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val freshnessPercentage: StateFlow<Float> = allBatches.map { batches ->
        if (batches.isEmpty()) return@map 1f
        val totalEggs = batches.sumOf { it.remainingQuantity }
        if (totalEggs == 0) return@map 1f
        val freshEggs = batches.filter { it.daysUntilExpiration > 10 }
            .sumOf { it.remainingQuantity }
        freshEggs.toFloat() / totalEggs.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1f)
    
    // Functions
    fun addBatch(
        quantity: Int,
        averageWeight: Float,
        storageLocation: StorageLocation,
        storageDays: Int
    ) {
        viewModelScope.launch {
            val batch = EggBatch(
                collectionDate = System.currentTimeMillis(),
                quantity = quantity,
                averageWeight = averageWeight,
                storageLocation = storageLocation,
                storageDays = storageDays
            )
            repository.insertBatch(batch)
            
            // Add collection event
            val event = CollectionEvent(
                date = System.currentTimeMillis(),
                quantity = quantity
            )
            repository.insertEvent(event)
        }
    }
    
    fun updateBatch(batch: EggBatch) {
        viewModelScope.launch {
            repository.updateBatch(batch)
        }
    }
    
    fun deleteBatch(batch: EggBatch) {
        viewModelScope.launch {
            repository.deleteBatch(batch)
        }
    }
    
    fun markEggsUsed(batch: EggBatch, usedQuantity: Int) {
        viewModelScope.launch {
            val updatedBatch = batch.copy(
                usedQuantity = (batch.usedQuantity + usedQuantity).coerceAtMost(batch.quantity)
            )
            repository.updateBatch(updatedBatch)
        }
    }
    
    suspend fun getBatchById(id: Long): EggBatch? {
        return repository.getBatchById(id)
    }
    
    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(settings)
        }
    }
    
    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllBatches()
            repository.deleteAllEvents()
        }
    }
    
    // Statistics
    fun getWeeklyStatistics(): StateFlow<Map<String, Int>> = allEvents.map { events ->
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val weekAgo = calendar.timeInMillis
        
        events.filter { it.date >= weekAgo }
            .groupBy { event ->
                val cal = Calendar.getInstance()
                cal.timeInMillis = event.date
                "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}"
            }
            .mapValues { (_, events) -> events.sumOf { it.quantity } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    
    fun getStorageLocationStats(): StateFlow<Map<StorageLocation, Int>> = allBatches.map { batches ->
        batches.groupBy { it.storageLocation }
            .mapValues { (_, batches) -> batches.sumOf { it.remainingQuantity } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    
    private fun getTodayCollected(): Flow<Int> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val todayEnd = calendar.timeInMillis
        
        return repository.getCollectedToday(todayStart, todayEnd)
    }
}

