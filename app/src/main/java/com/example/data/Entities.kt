package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val company: String, // "mohona_tea" or "mohona_consortium"
    val itemName: String,
    val stockAmount: Float,
    val unit: String,
    val status: String,
    val reorderLevel: Float
) : Serializable

@Entity(tableName = "dealer_orders")
data class DealerOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val company: String,
    val dealerName: String,
    val productName: String,
    val quantity: Float,
    val photoUri: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
) : Serializable

@Entity(tableName = "production_batches")
data class ProductionBatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val company: String,
    val batchId: String,
    val dryerType: String,
    val productName: String,
    val quantity: Float,
    val costing: Float,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
