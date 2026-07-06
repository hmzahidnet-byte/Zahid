package com.mohona.erp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mohona.erp.data.MockRepository
import com.mohona.erp.nav.Dest
import com.mohona.erp.nav.MohonaNavGraph
import com.mohona.erp.nav.bottomNavItems
import com.mohona.erp.theme.ElectricCyan
import com.mohona.erp.theme.MohonaErpTheme
import com.mohona.erp.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MohonaErpTheme {
                MohonaApp()
            }
        }
    }
}

private val destIcons = mapOf(
    Dest.Dashboard.route to Icons.Filled.Dashboard,
    Dest.Sales.route to Icons.Filled.PointOfSale,
    Dest.Crm.route to Icons.Filled.Map,
    Dest.Hrm.route to Icons.Filled.Groups,
    Dest.Billing.route to Icons.Filled.ReceiptLong,
    Dest.Production.route to Icons.Filled.Factory,
    Dest.Boardroom.route to Icons.Filled.Insights, // "Master Advisory" boardroom slot
)

@Composable
fun MohonaApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Dest.Dashboard.route
    val activeCompanyId by MockRepository.activeCompanyId.collectAsState()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        Row {
                            Text(MockRepository.companies.first { it.id == activeCompanyId }.name)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            MockRepository.companies.forEach { c ->
                                DropdownMenuItem(text = { Text(c.name) }, onClick = {
                                    MockRepository.switchCompany(c.id)
                                    expanded = false
                                })
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0A0E17)) {
                bottomNavItems.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) navController.navigate(dest.route) {
                                popUpTo(Dest.Dashboard.route)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(destIcons[dest.route]!!, contentDescription = dest.label) },
                        label = { Text(dest.label, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = ElectricCyan.copy(alpha = 0.15f),
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            MohonaNavGraph(navController = navController)
        }
    }
}
