package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ErpDao {
    // Inventory Items
    @Query("SELECT * FROM inventory_items WHERE company = :company")
    fun getInventoryItems(company: String): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItem)

    @Update
    suspend fun updateInventoryItem(item: InventoryItem)

    @Query("SELECT * FROM inventory_items WHERE company = :company")
    suspend fun getInventoryItemsList(company: String): List<InventoryItem>

    // Dealer Orders
    @Query("SELECT * FROM dealer_orders WHERE company = :company ORDER BY timestamp DESC")
    fun getDealerOrders(company: String): Flow<List<DealerOrder>>

    @Query("SELECT * FROM dealer_orders WHERE company = :company ORDER BY timestamp DESC")
    suspend fun getDealerOrdersList(company: String): List<DealerOrder>

    @Query("SELECT * FROM dealer_orders WHERE isSynced = 0")
    suspend fun getUnsyncedOrders(): List<DealerOrder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDealerOrder(order: DealerOrder)

    @Update
    suspend fun updateDealerOrder(order: DealerOrder)

    @Query("UPDATE dealer_orders SET isSynced = 1 WHERE isSynced = 0")
    suspend fun markAllAsSynced()

    // Production Batches
    @Query("SELECT * FROM production_batches WHERE company = :company ORDER BY timestamp DESC")
    fun getProductionBatches(company: String): Flow<List<ProductionBatch>>

    @Query("SELECT * FROM production_batches WHERE company = :company ORDER BY timestamp DESC")
    suspend fun getProductionBatchesList(company: String): List<ProductionBatch>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductionBatch(batch: ProductionBatch)
}
