package com.mohona.erp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Single in-memory source of truth for the whole app, standing in for a real
 * backend (Firebase / REST + Room cache). Every ViewModel reads/writes through
 * here so state stays consistent across modules exactly like a real repository
 * layer would. Swap the bodies of these functions for real network/DB calls
 * without touching any Composable.
 */
object MockRepository {

    // ---- Company / users ----
    val companies = listOf(Company("C-1", "Mohona Tea & Co."), Company("C-2", "Mohona Masala Ltd."))
    private val _activeCompanyId = MutableStateFlow(companies.first().id)
    val activeCompanyId: StateFlow<String> = _activeCompanyId.asStateFlow()
    fun switchCompany(id: String) = _activeCompanyId.update { id }

    val currentUser = AppUser("U-OWNER", "Owner Admin", UserRole.OWNER, "C-1", "Head Office")

    // ---- Sales chain ----
    private val _orders = MutableStateFlow(
        listOf(
            RetailOrder("ORD-101", "Green Valley Store", "SO-1", "Barisal", "Mohona Masala Tea x40 ctn", 48000.0),
            RetailOrder("ORD-102", "City Corner Shop", "SO-2", "Khulna", "Mohona Tea Classic x25 ctn", 31250.0, stage = OrderStage.ASM_VERIFIED),
            RetailOrder("ORD-103", "New Bazar Traders", "SO-1", "Barisal", "Mohona Masala Tea x60 ctn", 72000.0, stage = OrderStage.DEALER_ROUTED, routedDealerId = "D-1"),
        )
    )
    val orders: StateFlow<List<RetailOrder>> = _orders.asStateFlow()

    fun advanceOrder(id: String, next: OrderStage, dealerId: String? = null) {
        _orders.update { list ->
            list.map { if (it.id == id) it.copy(stage = next, routedDealerId = dealerId ?: it.routedDealerId) else it }
        }
    }

    fun logNewOrder(retailerName: String, items: String, amount: Double, zone: String) {
        _orders.update { list ->
            list + RetailOrder(
                id = "ORD-${100 + list.size + 1}",
                retailerName = retailerName,
                loggedBySoId = currentUser.id,
                zone = zone,
                items = items,
                amount = amount,
            )
        }
    }

    private val _dealers = MutableStateFlow(
        listOf(
            Dealer("D-1", "Barisal Central Dealer", "Barisal", dueBalance = 185000.0, salesLast90Days = 620000.0),
            Dealer("D-2", "Khulna Wholesale Hub", "Khulna", dueBalance = 42000.0, salesLast90Days = 410000.0),
            Dealer("D-3", "Rajshahi Distributors", "Rajshahi", dueBalance = 305000.0, salesLast90Days = 260000.0),
        )
    )
    val dealers: StateFlow<List<Dealer>> = _dealers.asStateFlow()

    fun riskBand(dealer: Dealer): RiskBand {
        val ratio = if (dealer.salesLast90Days == 0.0) 1.0 else dealer.dueBalance / dealer.salesLast90Days
        return when {
            ratio < 0.3 -> RiskBand.GREEN
            ratio < 0.6 -> RiskBand.YELLOW
            else -> RiskBand.RED
        }
    }
    fun isOrderLocked(dealerId: String): Boolean =
        _dealers.value.find { it.id == dealerId }?.let { riskBand(it) == RiskBand.RED } ?: false

    // ---- Geotagged CRM ----
    private val _routes = MutableStateFlow(
        listOf(
            FieldEmployeeRoute(
                "SO-1", "Sales Officer Rafiq", LocalDate.now(),
                listOf(
                    GpsPing(22.701, 90.353, LocalDateTime.now().minusHours(4)),
                    GpsPing(22.706, 90.360, LocalDateTime.now().minusHours(3)),
                    GpsPing(22.712, 90.368, LocalDateTime.now().minusHours(1)),
                )
            )
        )
    )
    val routes: StateFlow<List<FieldEmployeeRoute>> = _routes.asStateFlow()

    private val _campaigns = MutableStateFlow<List<EngagementCampaign>>(emptyList())
    val campaigns: StateFlow<List<EngagementCampaign>> = _campaigns.asStateFlow()
    fun broadcastCampaign(channel: CampaignChannel, message: String, zone: String) {
        _campaigns.update { it + EngagementCampaign("CMP-${it.size + 1}", channel, message, zone, sentCount = (40..200).random()) }
    }

    // ---- HRM & Payroll ----
    private val _payroll = MutableStateFlow(
        listOf(
            PayrollLine("SO-1", "Sales Officer Rafiq", basePay = 22000.0, targetAmount = 500000.0, achievedAmount = 460000.0, commissionRate = 0.015, unapprovedAbsenceDays = 1, dailyWage = 733.0),
            PayrollLine("SO-2", "Sales Officer Nadia", basePay = 22000.0, targetAmount = 500000.0, achievedAmount = 610000.0, commissionRate = 0.015, unapprovedAbsenceDays = 0, dailyWage = 733.0),
            PayrollLine("ASM-1", "Area Manager Kabir", basePay = 38000.0, targetAmount = 1500000.0, achievedAmount = 1290000.0, commissionRate = 0.01, unapprovedAbsenceDays = 2, dailyWage = 1266.0),
        )
    )
    val payroll: StateFlow<List<PayrollLine>> = _payroll.asStateFlow()

    // ---- Credit / billing / payments ----
    private val _invoices = MutableStateFlow(
        listOf(
            VoiceInvoice(
                "INV-VB-01", "D-1",
                mutableListOf(InvoiceLineItem("Mohona Masala Tea 1kg", 50.0, "kg", 420.0, 5.0)),
                previousDue = 185000.0,
            )
        )
    )
    val invoices: StateFlow<List<VoiceInvoice>> = _invoices.asStateFlow()
    fun updateInvoiceItem(invoiceId: String, index: Int, item: InvoiceLineItem) {
        _invoices.update { list ->
            list.map { inv ->
                if (inv.id == invoiceId) {
                    val items = inv.items.toMutableList().also { it[index] = item }
                    inv.copy(items = items)
                } else inv
            }
        }
    }

    private val _payments = MutableStateFlow(
        listOf(PaymentProof("PMT-1", "D-2", 60000.0, "TXN-88213-BKASH"))
    )
    val payments: StateFlow<List<PaymentProof>> = _payments.asStateFlow()
    fun setPaymentStatus(id: String, status: PaymentVerificationStatus) {
        _payments.update { list -> list.map { if (it.id == id) it.copy(status = status) else it } }
    }

    // ---- Production ----
    private val _lots = MutableStateFlow(
        listOf(
            RawMaterialLot("RM-1", "Raw Leaves", 500.0, 210.0, LocalDate.now().minusDays(3)),
            RawMaterialLot("RM-2", "Raw Leaves", 300.0, 225.0, LocalDate.now().minusDays(1)),
            RawMaterialLot("RM-3", "CMC Thickener", 80.0, 340.0, LocalDate.now().minusDays(2)),
        )
    )
    val lots: StateFlow<List<RawMaterialLot>> = _lots.asStateFlow()

    fun movingAverageCost(material: String): Double {
        val matching = _lots.value.filter { it.materialName == material }
        val totalQty = matching.sumOf { it.qtyKg }
        return if (totalQty == 0.0) 0.0 else matching.sumOf { it.qtyKg * it.costPerKg } / totalQty
    }

    private val _batches = MutableStateFlow(
        listOf(
            ProductionBatch("BATCH-77", "Spray Dryer 30kg", inputKg = 30.0, outputKg = 24.5),
            ProductionBatch("BATCH-78", "Drum Dryer 30kg", inputKg = 30.0, outputKg = 26.1, gatepassReceived = true),
        )
    )
    val batches: StateFlow<List<ProductionBatch>> = _batches.asStateFlow()
    fun receiveGatepass(batchId: String) {
        _batches.update { list -> list.map { if (it.id == batchId) it.copy(gatepassReceived = true) else it } }
    }

    // ---- BI / advisory ----
    val prescriptions = listOf(
        PrescriptionCard("P-1", "Barisal margin drop", "Discount stacking on Masala Tea is eroding margin 4pp week-over-week. Recommend capping dealer discount at 6% until due balances clear.", RiskBand.RED),
        PrescriptionCard("P-2", "Khulna momentum", "Mohona Masala Tea is outselling forecast by 18% in Khulna. Recommend shifting 200kg of buffer stock from Rajshahi warehouse.", RiskBand.GREEN),
        PrescriptionCard("P-3", "Attendance gap", "3 field officers show repeated GPS gaps during duty hours this week. Recommend a manual route audit before payroll close.", RiskBand.YELLOW),
    )

    private val _boardroomHistory = MutableStateFlow<List<BoardroomQuery>>(emptyList())
    val boardroomHistory: StateFlow<List<BoardroomQuery>> = _boardroomHistory.asStateFlow()

    /** Simulated Gemini BI response: pattern-matches the question against live mock data. Replace with a real Gemini function-calling call server-side. */
    fun askBoardroom(question: String): String {
        val q = question.lowercase()
        val answer = when {
            "profit" in q || "margin" in q ->
                "Barisal zone margin is down mainly due to dealer discounts averaging 9.2% against a 6% target, combined with a 14% rise in raw leaf cost this month."
            "boost" in q || "best" in q || "zone" in q ->
                "Mohona Masala Tea is growing fastest in Khulna zone (+18% vs forecast); recommend reallocating stock there and running a robocall promo."
            "absence" in q || "attendance" in q ->
                "3 field officers have unapproved GPS gaps this week, concentrated in Barisal zone during afternoon shifts."
            else ->
                "Based on current production, credit-risk, and attendance data, no critical anomalies outside the flagged prescription cards below."
        }
        _boardroomHistory.update { it + BoardroomQuery(question, answer) }
        return answer
    }
}
