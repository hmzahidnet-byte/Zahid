package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ErpRepository(private val erpDao: ErpDao) {

    fun getInventoryItems(company: String): Flow<List<InventoryItem>> = erpDao.getInventoryItems(company)
    fun getDealerOrders(company: String): Flow<List<DealerOrder>> = erpDao.getDealerOrders(company)
    fun getProductionBatches(company: String): Flow<List<ProductionBatch>> = erpDao.getProductionBatches(company)

    suspend fun insertDealerOrder(order: DealerOrder) = withContext(Dispatchers.IO) {
        erpDao.insertDealerOrder(order)
    }

    suspend fun insertProductionBatch(batch: ProductionBatch) = withContext(Dispatchers.IO) {
        erpDao.insertProductionBatch(batch)
    }

    suspend fun updateInventoryItem(item: InventoryItem) = withContext(Dispatchers.IO) {
        erpDao.updateInventoryItem(item)
    }

    suspend fun getUnsyncedOrders(): List<DealerOrder> = withContext(Dispatchers.IO) {
        erpDao.getUnsyncedOrders()
    }

    suspend fun markAllAsSynced() = withContext(Dispatchers.IO) {
        erpDao.markAllAsSynced()
    }

    suspend fun getInventoryItemsList(company: String): List<InventoryItem> = withContext(Dispatchers.IO) {
        erpDao.getInventoryItemsList(company)
    }

    suspend fun getDealerOrdersList(company: String): List<DealerOrder> = withContext(Dispatchers.IO) {
        erpDao.getDealerOrdersList(company)
    }

    suspend fun getProductionBatchesList(company: String): List<ProductionBatch> = withContext(Dispatchers.IO) {
        erpDao.getProductionBatchesList(company)
    }

    // Seeding method to make sure there's data immediately
    suspend fun seedDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val teaItems = erpDao.getInventoryItemsList("mohona_tea")
        if (teaItems.isEmpty()) {
            // Seed inventory
            erpDao.insertInventoryItem(InventoryItem(company = "mohona_tea", itemName = "প্রিমিয়াম ব্লেন্ড চা পাতা", stockAmount = 1200f, unit = "কেজি", status = "পর্যাপ্ত", reorderLevel = 200f))
            erpDao.insertInventoryItem(InventoryItem(company = "mohona_tea", itemName = "CMC ফুড থিকনার", stockAmount = 12f, unit = "কেজি", status = "স্টক কম (Reorder)", reorderLevel = 15f))
            erpDao.insertInventoryItem(InventoryItem(company = "mohona_tea", itemName = "প্যাকেজিং ফয়েল (Mohona Masala)", stockAmount = 4500f, unit = "পিস", status = "পর্যাপ্ত", reorderLevel = 1000f))

            erpDao.insertInventoryItem(InventoryItem(company = "mohona_consortium", itemName = "রড (দেশী ৫-স্টার)", stockAmount = 5500f, unit = "কেজি", status = "পর্যাপ্ত", reorderLevel = 1000f))
            erpDao.insertInventoryItem(InventoryItem(company = "mohona_consortium", itemName = "পোর্টল্যান্ড সিমেন্ট", stockAmount = 85f, unit = "ব্যাগ", status = "স্টক কম (Reorder)", reorderLevel = 100f))
            erpDao.insertInventoryItem(InventoryItem(company = "mohona_consortium", itemName = "কনস্ট্রাকশন কেমিক্যালস", stockAmount = 150f, unit = "লিটার", status = "পর্যাপ্ত", reorderLevel = 50f))

            // Seed production batches
            erpDao.insertProductionBatch(ProductionBatch(company = "mohona_tea", batchId = "BATCH-TEA-30KG-992", dryerType = "Industrial Spray Dryer", productName = "Mohona Instant Milk Tea", quantity = 30f, costing = 4500f))
            erpDao.insertProductionBatch(ProductionBatch(company = "mohona_tea", batchId = "BATCH-TEA-30KG-991", dryerType = "Drum Dryer", productName = "Mohona Masala Tea", quantity = 30f, costing = 4200f))

            erpDao.insertProductionBatch(ProductionBatch(company = "mohona_consortium", batchId = "BATCH-CON-500KG-101", dryerType = "Industrial Spray Dryer", productName = "Special Silica Blend", quantity = 500f, costing = 15000f))
            erpDao.insertProductionBatch(ProductionBatch(company = "mohona_consortium", batchId = "BATCH-CON-300KG-102", dryerType = "Drum Dryer", productName = "Admixture-Grade Latex", quantity = 300f, costing = 9000f))

            // Seed initial dealer orders
            erpDao.insertDealerOrder(DealerOrder(company = "mohona_tea", dealerName = "বরিশাল হোলসেল এজেন্সি", productName = "Mohona Instant Milk Tea", quantity = 150f, photoUri = null, timestamp = System.currentTimeMillis() - 3600000, isSynced = true))
            erpDao.insertDealerOrder(DealerOrder(company = "mohona_tea", dealerName = "মেসার্স রহমান ট্রেডার্স", productName = "Mohona Premium Blend Tea", quantity = 250f, photoUri = null, timestamp = System.currentTimeMillis() - 86400000, isSynced = true))

            erpDao.insertDealerOrder(DealerOrder(company = "mohona_consortium", dealerName = "যশোর বিল্ডার্স সাপ্লাই", productName = "Portland Cement", quantity = 500f, photoUri = null, timestamp = System.currentTimeMillis() - 7200000, isSynced = true))
            erpDao.insertDealerOrder(DealerOrder(company = "mohona_consortium", dealerName = "ঢাকা ডেভেলপমেন্ট সিন্ডিকেট", productName = "High Tensile Rods", quantity = 2000f, photoUri = null, timestamp = System.currentTimeMillis() - 172800000, isSynced = true))
        }
    }
}
