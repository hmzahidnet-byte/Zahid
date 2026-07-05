package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ErpViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ErpRepository(database.erpDao())
    private val geminiService = GeminiService()

    // Active Company & User Role (RBAC)
    val activeCompany = MutableStateFlow("mohona_tea")
    val activeRole = MutableStateFlow("Owner")

    // Online/Offline status
    val isOnline = MutableStateFlow(true)

    // GPS marketing check-in display
    val gpsDisplay = MutableStateFlow("")

    // Gemini AI states
    val aiPrompt = MutableStateFlow("আমার CMC থিকনারের বর্তমান স্টক লেভেল এবং বরিশাল জোনের সেলস ডাটা বিশ্লেষণ করে একটি বিজনেস রিপোর্ট দাও।")
    val aiResponse = MutableStateFlow<AiState>(AiState.Idle)

    init {
        viewModelScope.launch {
            // Seed initial data on startup
            repository.seedDatabaseIfNeeded()
        }
    }

    // Reactive inventory, orders, and batches lists based on active company
    @OptIn(ExperimentalCoroutinesApi::class)
    val inventoryItems: StateFlow<List<InventoryItem>> = activeCompany
        .flatMapLatest { company -> repository.getInventoryItems(company) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dealerOrders: StateFlow<List<DealerOrder>> = activeCompany
        .flatMapLatest { company -> repository.getDealerOrders(company) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val productionBatches: StateFlow<List<ProductionBatch>> = activeCompany
        .flatMapLatest { company -> repository.getProductionBatches(company) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined sales achievements (sum of quantities from all synced orders + seeded base value)
    val currentSalesAchieved: StateFlow<Float> = dealerOrders
        .map { orders ->
            val orderTotal = orders.sumOf { it.quantity.toDouble() }.toFloat()
            // Base value to reflect 3,800 kg or similar
            if (activeCompany.value == "mohona_tea") {
                3400f + orderTotal
            } else {
                12000f + orderTotal
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3800f)

    // Offline pending orders count
    val offlineOrdersCount: StateFlow<Int> = dealerOrders
        .map { list -> list.count { !it.isSynced } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Add a new order
    fun addDealerOrder(dealerName: String, productName: String, quantity: Float, photoUri: String?) {
        viewModelScope.launch {
            val order = DealerOrder(
                company = activeCompany.value,
                dealerName = dealerName,
                productName = productName,
                quantity = quantity,
                photoUri = photoUri,
                isSynced = isOnline.value
            )
            repository.insertDealerOrder(order)

            // Deduct inventory items as part of ERP simulation
            val currentInventory = repository.getInventoryItemsList(activeCompany.value)
            val matchedItem = currentInventory.find { it.itemName.contains(productName, ignoreCase = true) || productName.contains(it.itemName, ignoreCase = true) }
            if (matchedItem != null) {
                val newStock = (matchedItem.stockAmount - quantity).coerceAtLeast(0f)
                val status = if (newStock <= matchedItem.reorderLevel) "স্টক কম (Reorder)" else "পর্যাপ্ত"
                repository.updateInventoryItem(matchedItem.copy(stockAmount = newStock, status = status))
            }
        }
    }

    // Add a new production batch
    fun addProductionBatch(batchId: String, dryerType: String, productName: String, quantity: Float) {
        viewModelScope.launch {
            val costing = quantity * when (activeCompany.value) {
                "mohona_tea" -> 150f
                else -> 30f
            }
            val batch = ProductionBatch(
                company = activeCompany.value,
                batchId = batchId,
                dryerType = dryerType,
                productName = productName,
                quantity = quantity,
                costing = costing
            )
            repository.insertProductionBatch(batch)

            // Add back to inventory stock as part of ERP simulation
            val currentInventory = repository.getInventoryItemsList(activeCompany.value)
            val matchedItem = currentInventory.find { it.itemName.contains(productName, ignoreCase = true) || productName.contains(it.itemName, ignoreCase = true) }
            if (matchedItem != null) {
                val newStock = matchedItem.stockAmount + quantity
                val status = if (newStock <= matchedItem.reorderLevel) "স্টক কম (Reorder)" else "পর্যাপ্ত"
                repository.updateInventoryItem(matchedItem.copy(stockAmount = newStock, status = status))
            } else {
                // If it doesn't exist, create it in inventory
                repository.updateInventoryItem(
                    InventoryItem(
                        company = activeCompany.value,
                        itemName = productName,
                        stockAmount = quantity,
                        unit = "কেজি",
                        status = "পর্যাপ্ত",
                        reorderLevel = 15f
                    )
                )
            }
        }
    }

    // Trigger manual GPS marketing check-in
    fun adjustInventoryStock(item: InventoryItem, adjustment: Float) {
        viewModelScope.launch {
            val newStock = (item.stockAmount + adjustment).coerceAtLeast(0f)
            val status = if (newStock <= item.reorderLevel) "স্টক কম (Reorder)" else "পর্যাপ্ত"
            repository.updateInventoryItem(item.copy(stockAmount = newStock, status = status))
        }
    }

    fun checkInGPS() {
        gpsDisplay.value = "📍 জিপিএস ডাটা ট্র্যাকিং সাকসেসফেল: বরিশাল কোট বিল্ডিং এরিয়া (Lat: 22.7010, Long: 90.3535)"
    }

    // Toggle Online/Offline state and synchronize pending data when transitioning to Online
    fun toggleOnline() {
        isOnline.value = !isOnline.value
        if (isOnline.value) {
            syncOfflineData()
        }
    }

    fun syncOfflineData() {
        viewModelScope.launch {
            val unsynced = repository.getUnsyncedOrders()
            if (unsynced.isNotEmpty()) {
                repository.markAllAsSynced()
            }
        }
    }

    // Trigger Gemini AI Analytics
    fun askGemini() {
        val prompt = aiPrompt.value
        if (prompt.isBlank()) return

        aiResponse.value = AiState.Loading

        viewModelScope.launch {
            try {
                // Construct real-time live data matrix
                val inventoryList = repository.getInventoryItemsList(activeCompany.value)
                val ordersList = repository.getDealerOrdersList(activeCompany.value)
                val batchesList = repository.getProductionBatchesList(activeCompany.value)

                val inventoryString = inventoryList.joinToString { "${it.itemName}: ${it.stockAmount} ${it.unit} (${it.status})" }
                val ordersString = ordersList.take(5).joinToString { "${it.dealerName} ordered ${it.quantity}kg of ${it.productName}" }
                val batchesString = batchesList.take(5).joinToString { "Batch ${it.batchId} (${it.dryerType}): ${it.quantity}kg of ${it.productName}" }

                val matrixData = """
                    {
                        "company": "${activeCompany.value}",
                        "sales_achieved": "${currentSalesAchieved.value} kg",
                        "active_dealers": "42",
                        "inventory": [$inventoryString],
                        "recent_orders": [$ordersString],
                        "recent_batches": [$batchesString],
                        "sync_status": "${if (isOnline.value) "Online" else "Offline"}"
                    }
                """.trimIndent()

                val result = geminiService.analyzeBusinessData(prompt, matrixData)
                aiResponse.value = AiState.Success(result)
            } catch (e: Exception) {
                aiResponse.value = AiState.Error("এনালাইসিস রান করতে ত্রুটি হয়েছে: ${e.localizedMessage}")
            }
        }
    }

    fun clearResponse() {
        aiResponse.value = AiState.Idle
    }
}

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val response: String) : AiState
    data class Error(val message: String) : AiState
}
