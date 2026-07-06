package com.mohona.erp.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohona.erp.core.GlassCard
import com.mohona.erp.data.MockRepository
import com.mohona.erp.data.OrderStage
import com.mohona.erp.nav.Dest
import com.mohona.erp.theme.*

@Composable
fun OwnerDashboardScreen(onNavigate: (String) -> Unit) {
    val orders by MockRepository.orders.collectAsState()
    val dealers by MockRepository.dealers.collectAsState()
    val payroll by MockRepository.payroll.collectAsState()

    val totalPipeline = orders.sumOf { it.amount }
    val fulfilled = orders.count { it.stage == OrderStage.FULFILLED }
    val totalDue = dealers.sumOf { it.dueBalance }
    val netPayroll = payroll.sumOf { it.netPayable }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Owner Command Center", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text("Cross-company snapshot · ${MockRepository.currentUser.name}", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Order pipeline", "৳${"%,.0f".format(totalPipeline)}", ElectricCyan, Modifier.weight(1f))
                KpiTile("Orders fulfilled", "$fulfilled/${orders.size}", SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Dealer dues", "৳${"%,.0f".format(totalDue)}", WarningAmber, Modifier.weight(1f))
                KpiTile("Net payroll (mo.)", "৳${"%,.0f".format(netPayroll)}", DeepIndigo, Modifier.weight(1f))
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Today's prescription feed", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                MockRepository.prescriptions.take(2).forEach { p ->
                    Text("• ${p.title}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(p.body, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                }
                TextButton(onClick = { onNavigate(Dest.Boardroom.route) }) { Text("Open Boardroom →", color = ElectricCyan) }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Recent orders in the sales chain", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                orders.take(3).forEach { o ->
                    Text("${o.retailerName} · ${o.stage.name} · ৳${"%,.0f".format(o.amount)}", style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = { onNavigate(Dest.Sales.route) }) { Text("Open Sales Chain →", color = ElectricCyan) }
            }
        }
    }
}

@Composable
private fun KpiTile(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    GlassCard(borderColor = accent.copy(alpha = 0.5f), modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = accent)
    }
}
