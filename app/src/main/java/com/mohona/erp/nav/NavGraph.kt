package com.mohona.erp.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mohona.erp.ui.advisory.BoardroomScreen
import com.mohona.erp.ui.billing.CreditAndBillingScreen
import com.mohona.erp.ui.crm.GeoCrmScreen
import com.mohona.erp.ui.dashboard.OwnerDashboardScreen
import com.mohona.erp.ui.hrm.PayrollScreen
import com.mohona.erp.ui.production.ProductionScreen
import com.mohona.erp.ui.sales.SalesChainScreen

sealed class Dest(val route: String, val label: String) {
    data object Dashboard : Dest("dashboard", "Dashboard")
    data object Sales : Dest("sales", "Sales Chain")
    data object Crm : Dest("crm", "Geo CRM")
    data object Hrm : Dest("hrm", "HRM & Payroll")
    data object Billing : Dest("billing", "Credit & Billing")
    data object Production : Dest("production", "Production")
    data object Boardroom : Dest("boardroom", "Boardroom")
}

val bottomNavItems = listOf(Dest.Dashboard, Dest.Sales, Dest.Crm, Dest.Hrm, Dest.Billing, Dest.Production, Dest.Boardroom)

@Composable
fun MohonaNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Dest.Dashboard.route) {
        composable(Dest.Dashboard.route) { OwnerDashboardScreen(onNavigate = { navController.navigate(it) }) }
        composable(Dest.Sales.route) { SalesChainScreen() }
        composable(Dest.Crm.route) { GeoCrmScreen() }
        composable(Dest.Hrm.route) { PayrollScreen() }
        composable(Dest.Billing.route) { CreditAndBillingScreen() }
        composable(Dest.Production.route) { ProductionScreen() }
        composable(Dest.Boardroom.route) { BoardroomScreen() }
    }
}
