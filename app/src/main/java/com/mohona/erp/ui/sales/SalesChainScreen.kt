package com.mohona.erp.ui.sales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mohona.erp.core.*
import com.mohona.erp.data.MockRepository
import com.mohona.erp.data.OrderStage
import com.mohona.erp.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Draft state for the new-order dual-control form: fields the AI agent can pre-fill, human can overwrite. */
data class NewOrderDraft(
    val retailerName: DualControlValue<String> = DualControlValue(""),
    val items: DualControlValue<String> = DualControlValue(""),
    val amount: DualControlValue<String> = DualControlValue(""),
)

class SalesChainViewModel : ViewModel() {
    private val _draft = MutableStateFlow(NewOrderDraft())
    val draft: StateFlow<NewOrderDraft> = _draft.asStateFlow()

    private val _lastAgentAction = MutableStateFlow<String?>(
        "Pre-filled order for \"Green Valley Store\" from field SO voice note."
    )
    val lastAgentAction: StateFlow<String?> = _lastAgentAction.asStateFlow()

    fun updateRetailer(v: String) = _draft.update { it.copy(retailerName = DualControlValue(v, FieldSource.HUMAN)) }
    fun updateItems(v: String) = _draft.update { it.copy(items = DualControlValue(v, FieldSource.HUMAN)) }
    fun updateAmount(v: String) = _draft.update { it.copy(amount = DualControlValue(v, FieldSource.HUMAN)) }

    fun submitOrder(zone: String) {
        val d = _draft.value
        if (d.retailerName.value.isBlank()) return
        MockRepository.logNewOrder(d.retailerName.value, d.items.value, d.amount.value.toDoubleOrNull() ?: 0.0, zone)
        _draft.value = NewOrderDraft()
        _lastAgentAction.value = null
    }
}

@Composable
fun SalesChainScreen(vm: SalesChainViewModel = viewModel()) {
    val orders by MockRepository.orders.collectAsState()
    val dealers by MockRepository.dealers.collectAsState()
    val draft by vm.draft.collectAsState()
    val lastAgentAction by vm.lastAgentAction.collectAsState()
    var tab by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Sales Chain", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        TabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = ElectricCyan) {
            listOf("SO Order Entry", "ASM Verify", "Bulk Dealer").forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        Spacer(Modifier.height(12.dp))

        when (tab) {
            0 -> SoOrderEntryTab(vm, draft, lastAgentAction)
            1 -> AsmVerifyTab(orders, dealers)
            2 -> BulkDealerTab(dealers)
        }
    }
}

@Composable
private fun SoOrderEntryTab(vm: SalesChainViewModel, draft: NewOrderDraft, lastAgentAction: String?) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { AgentActivityBanner(lastAgentAction) { } }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Log new retail order", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                DualControlTextField("Retailer name", draft.retailerName, vm::updateRetailer)
                Spacer(Modifier.height(10.dp))
                DualControlTextField("Items", draft.items, vm::updateItems)
                Spacer(Modifier.height(10.dp))
                DualControlTextField("Amount (৳)", draft.amount, vm::updateAmount)
                Spacer(Modifier.height(14.dp))
                ManualSubmitBar("Submit Order → notifies Area Manager") { vm.submitOrder("Barisal") }
            }
        }
    }
}

@Composable
private fun AsmVerifyTab(orders: List<com.mohona.erp.data.RetailOrder>, dealers: List<com.mohona.erp.data.Dealer>) {
    val pending = orders.filter { it.stage == OrderStage.SO_LOGGED }
    val routed = orders.filter { it.stage != OrderStage.SO_LOGGED }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Awaiting verification (${pending.size})", style = MaterialTheme.typography.titleMedium) }
        items(pending) { order ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("${order.retailerName} · ${order.zone}", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(order.items, style = MaterialTheme.typography.bodyMedium)
                Text("৳${"%,.0f".format(order.amount)}", color = ElectricCyan, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val nearestDealer = dealers.firstOrNull { it.zone == order.zone } ?: dealers.first()
                    Button(
                        onClick = { MockRepository.advanceOrder(order.id, OrderStage.DEALER_ROUTED, nearestDealer.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) { Text("Verify → route to ${nearestDealer.name}") }
                    OutlinedButton(onClick = { MockRepository.advanceOrder(order.id, OrderStage.REJECTED) }) {
                        Text("Reject", color = DangerRed)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)); Text("In pipeline / fulfilled", style = MaterialTheme.typography.titleMedium) }
        items(routed) { order ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("${order.retailerName}", color = TextPrimary)
                    Text(order.stage.name, color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
                }
                if (order.stage == OrderStage.DEALER_ROUTED) {
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = { MockRepository.advanceOrder(order.id, OrderStage.FULFILLED) }) {
                        Text("Mark fulfilled → Owner panel")
                    }
                }
            }
        }
    }
}

@Composable
private fun BulkDealerTab(dealers: List<com.mohona.erp.data.Dealer>) {
    var dealerId by remember { mutableStateOf(dealers.first().id) }
    var items by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Bulk procurement request (Area Manager → Warehouse)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                DualControlDropdown(
                    "Dealer",
                    DualControlValue(dealers.first { it.id == dealerId }.name, FieldSource.HUMAN),
                    dealers.map { it.name },
                    onManualSelect = { name -> dealerId = dealers.first { it.name == name }.id }
                )
                Spacer(Modifier.height(10.dp))
                DualControlTextField("Items requested", DualControlValue(items, FieldSource.HUMAN), { items = it })
                Spacer(Modifier.height(14.dp))
                ManualSubmitBar("Submit to warehouse") { items = "" }
            }
        }
    }
}
