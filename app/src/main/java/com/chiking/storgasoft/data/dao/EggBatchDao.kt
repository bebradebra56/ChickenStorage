package com.chiking.storgasoft.data.dao

import androidx.room.*
import com.chiking.storgasoft.data.model.EggBatch
import kotlinx.coroutines.flow.Flow

@Dao
interface EggBatchDao {
    @Query("SELECT * FROM egg_batches ORDER BY collectionDate DESC")
    fun getAllBatches(): Flow<List<EggBatch>>
    
    @Query("SELECT * FROM egg_batches WHERE id = :batchId")
    suspend fun getBatchById(batchId: Long): EggBatch?
    
    @Query("SELECT * FROM egg_batches WHERE collectionDate >= :startDate AND collectionDate <= :endDate")
    fun getBatchesByDateRange(startDate: Long, endDate: Long): Flow<List<EggBatch>>
    
    @Query("SELECT SUM(quantity - usedQuantity) FROM egg_batches WHERE quantity > usedQuantity")
    fun getTotalRemainingEggs(): Flow<Int?>
    
    @Query("SELECT SUM(quantity) FROM egg_batches WHERE collectionDate >= :todayStart AND collectionDate < :todayEnd")
    fun getCollectedToday(todayStart: Long, todayEnd: Long): Flow<Int?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: EggBatch): Long
    
    @Update
    suspend fun updateBatch(batch: EggBatch)
    
    @Delete
    suspend fun deleteBatch(batch: EggBatch)
    
    @Query("DELETE FROM egg_batches")
    suspend fun deleteAllBatches()
}

