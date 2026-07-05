package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DealerOrder
import com.example.data.InventoryItem
import com.example.data.ProductionBatch
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ErpApp(viewModel: ErpViewModel) {
    val activeCompany by viewModel.activeCompany.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val currentSales by viewModel.currentSalesAchieved.collectAsStateWithLifecycle()
    val offlineCount by viewModel.offlineOrdersCount.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var currentTab by remember { mutableStateOf("dashboard") }

    // Adaptive design using BoxWithConstraints
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        val isWideScreen = maxWidth > 600.dp

        if (isWideScreen) {
            // Tablet / Desktop Landscape View: Sidebar layout
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarNavigation(
                    activeCompany = activeCompany,
                    onCompanyChange = { viewModel.activeCompany.value = it },
                    currentTab = currentTab,
                    onTabChange = { currentTab = it },
                    activeRole = activeRole,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                )
                VerticalDivider(color = BorderColor, thickness = 1.dp)
                MainContentArea(
                    viewModel = viewModel,
                    currentTab = currentTab,
                    onTabChange = { currentTab = it },
                    isOnline = isOnline,
                    activeRole = activeRole,
                    onRoleChange = { viewModel.activeRole.value = it },
                    offlineCount = offlineCount,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            // Phone Portrait View: Top-Bar with Company Selector & Bottom Navigation Bar
            Scaffold(
                topBar = {
                    TopAppBarMobile(
                        activeCompany = activeCompany,
                        onCompanyChange = { viewModel.activeCompany.value = it },
                        isOnline = isOnline,
                        onToggleOnline = { viewModel.toggleOnline() },
                        activeRole = activeRole,
                        onRoleChange = { viewModel.activeRole.value = it }
                    )
                },
                bottomBar = {
                    BottomNavigationBarMobile(
                        currentTab = currentTab,
                        onTabChange = { currentTab = it },
                        activeRole = activeRole
                    )
                },
                containerColor = BgMain
            ) { innerPadding ->
                MainContentArea(
                    viewModel = viewModel,
                    currentTab = currentTab,
                    onTabChange = { currentTab = it },
                    isOnline = isOnline,
                    activeRole = activeRole,
                    onRoleChange = { viewModel.activeRole.value = it },
                    offlineCount = offlineCount,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun TopAppBarMobile(
    activeCompany: String,
    onCompanyChange: (String) -> Unit,
    isOnline: Boolean,
    onToggleOnline: () -> Unit,
    activeRole: String,
    onRoleChange: (String) -> Unit
) {
    Surface(
        color = BgCard,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = BorderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f
                )
            }
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mohona SaaS ERP",
                    color = Accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Online/Offline status badge button
                StatusBadge(
                    isOnline = isOnline,
                    onClick = onToggleOnline,
                    modifier = Modifier.testTag("online_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Company Selector dropdown
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }
                    Surface(
                        color = BgMain,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeCompany == "mohona_tea") "Mohona Tea & Co." else "Mohona Consortium",
                                color = TextMain,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextMuted)
                        }
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(BgCard)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Mohona Tea & Co.", color = TextMain) },
                            onClick = {
                                onCompanyChange("mohona_tea")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Mohona Consortium", color = TextMain) },
                            onClick = {
                                onCompanyChange("mohona_consortium")
                                expanded = false
                            }
                        )
                    }
                }

                // Role Selector dropdown
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }
                    Surface(
                        color = BgMain,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (activeRole) {
                                    "Owner" -> "Owner (মালিক)"
                                    "Manager" -> "Manager"
                                    "Accounts" -> "Accounts"
                                    else -> "Factory Staff"
                                },
                                color = TextMain,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextMuted)
                        }
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(BgCard)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Owner (মালিক)", color = TextMain) },
                            onClick = {
                                onRoleChange("Owner")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Manager", color = TextMain) },
                            onClick = {
                                onRoleChange("Manager")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Accounts", color = TextMain) },
                            onClick = {
                                onRoleChange("Accounts")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Factory Staff", color = TextMain) },
                            onClick = {
                                onRoleChange("Factory")
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SidebarNavigation(
    activeCompany: String,
    onCompanyChange: (String) -> Unit,
    currentTab: String,
    onTabChange: (String) -> Unit,
    activeRole: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF090D16),
        modifier = modifier.drawBehind {
            drawLine(
                color = BorderColor,
                start = Offset(size.width, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Mohona SaaS ERP",
                color = Accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderColor)
            Spacer(modifier = Modifier.height(16.dp))

            Text("কোম্পানি নির্বাচন", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            // Company Selector Dropdown inside Sidebar
            var expandedCompany by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = BgCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedCompany = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeCompany == "mohona_tea") "Mohona Tea & Co." else "Mohona Consortium",
                            color = TextMain,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextMuted)
                    }
                }
                DropdownMenu(
                    expanded = expandedCompany,
                    onDismissRequest = { expandedCompany = false },
                    modifier = Modifier
                        .background(BgCard)
                        .fillMaxWidth(0.8f)
                ) {
                    DropdownMenuItem(
                        text = { Text("Mohona Tea & Co.", color = TextMain) },
                        onClick = {
                            onCompanyChange("mohona_tea")
                            expandedCompany = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Mohona Consortium", color = TextMain) },
                        onClick = {
                            onCompanyChange("mohona_consortium")
                            expandedCompany = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("মডিউল সমূহ", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Tab Buttons
            val tabs = listOf(
                NavigationTabItem("dashboard", "📊 ড্যাশবোর্ড", Icons.Default.Assessment),
                NavigationTabItem("dealers", "🤝 ডিলার ও ক্লায়েন্ট", Icons.Default.Handshake),
                NavigationTabItem("inventory", "📦 ইনভেন্টরি ও স্টক", Icons.Default.Inventory),
                NavigationTabItem("production", "🏭 ফ্যাক্টরি প্রোডাকশন", Icons.Default.Factory),
                NavigationTabItem("marketing", "📍 মার্কেটিং ট্র্যাকিং", Icons.Default.Place),
                NavigationTabItem("ai-assistant", "🤖 জেমিনি এআই", Icons.Default.AutoAwesome)
            )

            tabs.forEach { tab ->
                val isAccessible = isTabAccessible(tab.id, activeRole)
                val isActive = currentTab == tab.id

                Surface(
                    color = if (isActive) BgCard else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    border = if (isActive) BorderStroke(1.dp, Accent.copy(alpha = 0.5f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(enabled = isAccessible) { onTabChange(tab.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (isActive) Accent else if (isAccessible) TextMuted else TextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = tab.title,
                            color = if (isActive) Accent else if (isAccessible) TextMain else TextMain.copy(alpha = 0.3f),
                            fontSize = 14.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                        if (!isAccessible) {
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = ErrorRed, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBarMobile(
    currentTab: String,
    onTabChange: (String) -> Unit,
    activeRole: String
) {
    NavigationBar(
        containerColor = Color(0xFF090D16),
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        val tabs = listOf(
            NavigationTabItem("dashboard", "ড্যাশবোর্ড", Icons.Default.Assessment),
            NavigationTabItem("dealers", "ডিলার", Icons.Default.Handshake),
            NavigationTabItem("inventory", "ইনভেন্টরি", Icons.Default.Inventory),
            NavigationTabItem("production", "প্রোডাকশন", Icons.Default.Factory),
            NavigationTabItem("marketing", "মার্কেটিং", Icons.Default.Place),
            NavigationTabItem("ai-assistant", "জেমিনি", Icons.Default.AutoAwesome)
        )

        tabs.forEach { tab ->
            val isAccessible = isTabAccessible(tab.id, activeRole)
            val isActive = currentTab == tab.id

            NavigationBarItem(
                selected = isActive,
                onClick = { if (isAccessible) onTabChange(tab.id) },
                icon = {
                    Box {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (isActive) Accent else if (isAccessible) TextMuted else TextMuted.copy(alpha = 0.3f)
                        )
                        if (!isAccessible) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = ErrorRed,
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 10.sp,
                        color = if (isActive) Accent else if (isAccessible) TextMain else TextMain.copy(alpha = 0.3f)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = BgCard
                ),
                enabled = isAccessible
            )
        }
    }
}

@Composable
fun StatusBadge(
    isOnline: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isOnline) SuccessGreen.copy(alpha = 0.15f) else ErrorRed.copy(alpha = 0.15f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (isOnline) SuccessGreen.copy(alpha = 0.4f) else ErrorRed.copy(alpha = 0.4f)),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) SuccessGreen else ErrorRed)
            )
            Text(
                text = if (isOnline) "ক্লাউড সিঙ্কড (অনলাইন)" else "অফলাইন মোড",
                color = if (isOnline) SuccessGreen else ErrorRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MainContentArea(
    viewModel: ErpViewModel,
    currentTab: String,
    onTabChange: (String) -> Unit,
    isOnline: Boolean,
    activeRole: String,
    onRoleChange: (String) -> Unit,
    offlineCount: Int,
    modifier: Modifier = Modifier
) {
    val activeCompany by viewModel.activeCompany.collectAsStateWithLifecycle()
    val inventory by viewModel.inventoryItems.collectAsStateWithLifecycle()
    val orders by viewModel.dealerOrders.collectAsStateWithLifecycle()
    val batches by viewModel.productionBatches.collectAsStateWithLifecycle()
    val currentSales by viewModel.currentSalesAchieved.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .background(BgMain)
            .padding(16.dp)
    ) {
        // Desktop Header Bar (hidden in mobile landscape sidebar layout, but visible here)
        // Let's make sure we only show a desktop style header if we have a sidebar.
        // We can do it by checking if we have wide screen or just displaying a clean dynamic header always.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = when (currentTab) {
                        "dashboard" -> "সিস্টেম ড্যাশবোর্ড"
                        "dealers" -> "ডিলার ও ক্লায়েন্ট পোর্টাল"
                        "inventory" -> "ইনভেন্টরি ও কাঁচামাল"
                        "production" -> "ফ্যাক্টরি ও প্রোডাকশন"
                        "marketing" -> "মার্কেটিং ট্র্যাকিং"
                        "ai-assistant" -> "🤖 জেমিনি এআই অ্যাসিস্ট্যান্ট"
                        else -> "ERP কন্ট্রোল প্যানেল"
                    },
                    color = TextMain,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (activeCompany == "mohona_tea") "Mohona Tea & Co. • ERP Core" else "Mohona Consortium • Central System",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }

            // Right actions for desktop (or wide screens)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp)
            ) {
                // Wide-screen Only Actions
                StatusBadge(isOnline = isOnline, onClick = { viewModel.toggleOnline() })

                // Inline Role Switcher inside Content Header
                Box {
                    var expanded by remember { mutableStateOf(false) }
                    Button(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BgCard),
                        border = BorderStroke(1.dp, BorderColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "রোল: $activeRole",
                                color = TextMain,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                        }
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(BgCard)
                    ) {
                        listOf("Owner", "Manager", "Accounts", "Factory").forEach { role ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (role) {
                                            "Owner" -> "Owner (মালিক)"
                                            "Manager" -> "Manager"
                                            "Accounts" -> "Accounts"
                                            else -> "Factory Staff"
                                        },
                                        color = TextMain
                                    )
                                },
                                onClick = {
                                    onRoleChange(role)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = BorderColor)
        Spacer(modifier = Modifier.height(16.dp))

        // RBAC Tab Restriction View
        if (!isTabAccessible(currentTab, activeRole)) {
            AccessDeniedView(activeRole)
        } else {
            // Animated Visibility for smooth module transition
            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    "dashboard" -> DashboardView(
                        viewModel = viewModel,
                        activeCompany = activeCompany,
                        inventory = inventory,
                        orders = orders,
                        currentSales = currentSales,
                        offlineCount = offlineCount
                    )
                    "dealers" -> DealersPortalView(
                        viewModel = viewModel,
                        activeCompany = activeCompany,
                        orders = orders,
                        isOnline = isOnline
                    )
                    "inventory" -> InventoryView(
                        viewModel = viewModel,
                        inventory = inventory
                    )
                    "production" -> ProductionView(
                        viewModel = viewModel,
                        batches = batches,
                        activeCompany = activeCompany
                    )
                    "marketing" -> MarketingTrackingView(
                        viewModel = viewModel
                    )
                    "ai-assistant" -> GeminiAssistantView(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardView(
    viewModel: ErpViewModel,
    activeCompany: String,
    inventory: List<InventoryItem>,
    orders: List<DealerOrder>,
    currentSales: Float,
    offlineCount: Int
) {
    val targetSales = if (activeCompany == "mohona_tea") 5000f else 50000f
    val progress = (currentSales / targetSales).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // KPI Grid Cards
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "মাসিক সেলস টার্গেট (বরিশাল)",
                        value = if (activeCompany == "mohona_tea") "৫,০০০ কেজি" else "৫০,০০০ কেজি",
                        icon = Icons.Default.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "চলতি সেলস অর্জন",
                        value = "${currentSales.toInt()} কেজি",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        progress = progress,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "মোট একটিভ ডিলার",
                        value = "৪২ জন",
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "অফলাইন পেন্ডিং ডাটা",
                        value = "$offlineCount টি",
                        icon = Icons.Default.CloudQueue,
                        isWarning = offlineCount > 0,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Real-time notifications and overdue alerts
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "রিয়েল-টাইম নোটিফিকেশন ও বকেয়া অ্যালার্ট",
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated alerts
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🔔 অ্যালার্ট: ডিলার 'মেসার্স রহমান ট্রেডার্স'-এর বকেয়া মেয়াদ পার হয়েছে।",
                            color = WarningOrange,
                            fontSize = 13.sp
                        )
                    }

                    // Dynamic Stock Alerts based on actual database values!
                    val lowStockItems = inventory.filter { it.stockAmount <= it.reorderLevel }
                    if (lowStockItems.isNotEmpty()) {
                        lowStockItems.forEach { item ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "⚠️ স্টক অ্যালার্ট: ফ্যাক্টরিতে ${item.itemName} এর স্টক ${item.stockAmount.toInt()} ${item.unit} এ নেমেছে (রিঅর্ডার লেভেল: ${item.reorderLevel.toInt()} ${item.unit})।",
                                    color = ErrorRed,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✅ সকল কাঁচামালের স্টক পর্যাপ্ত পরিমাণে আছে।",
                                color = SuccessGreen,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick Sync Actions when offline data exists
        if (offlineCount > 0) {
            item {
                Button(
                    onClick = { viewModel.syncOfflineData() },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null)
                        Text("ম্যানুয়াল ক্লাউড সিঙ্ক করুন ($offlineCount টি পেন্ডিং)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Recent Activity Checklist
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "সাম্প্রতিক অর্ডারের ওভারভিউ",
                        color = TextMain,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (orders.isEmpty()) {
                        Text("কোন অর্ডার রেকর্ড করা নেই।", color = TextMuted, fontSize = 13.sp)
                    } else {
                        orders.take(5).forEach { order ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(order.dealerName, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${order.productName} • ${order.quantity.toInt()} কেজি", color = TextMuted, fontSize = 11.sp)
                                }

                                Surface(
                                    color = if (order.isSynced) SuccessGreen.copy(alpha = 0.1f) else ErrorRed.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (order.isSynced) "সিঙ্কড" else "অফলাইন সেভ",
                                        color = if (order.isSynced) SuccessGreen else ErrorRed,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    progress: Float? = null,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BgCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isWarning) ErrorRed.copy(alpha = 0.5f) else BorderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isWarning) ErrorRed else Accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = if (isWarning) ErrorRed else TextMain,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            if (progress != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = Accent,
                    trackColor = BorderColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "অগ্রগতি: ${(progress * 100).toInt()}%",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun DealersPortalView(
    viewModel: ErpViewModel,
    activeCompany: String,
    orders: List<DealerOrder>,
    isOnline: Boolean
) {
    var dealerName by remember { mutableStateOf("") }
    var qtyString by remember { mutableStateOf("") }

    // Dropdown list based on company
    val products = if (activeCompany == "mohona_tea") {
        listOf("Mohona Instant Milk Tea", "Mohona Premium Blend Tea", "Mohona Masala Tea")
    } else {
        listOf("High Tensile Rods", "Portland Cement", "Special Silica Blend")
    }
    var selectedProduct by remember(activeCompany) { mutableStateOf(products.first()) }
    var attachedPhotoPath by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "নতুন ডিলার অর্ডার এন্ট্রি পোর্টাল",
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Dealer Name Input
                    Text("ডিলারের নাম", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = dealerName,
                        onValueChange = { dealerName = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            focusedContainerColor = BgMain,
                            unfocusedContainerColor = BgMain
                        ),
                        placeholder = { Text("যেমন: বরিশাল হোলসেল এজেন্সি", color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dealer_name_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Product Selector
                    Text("অর্ডার আইটেম", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    var prodExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = BgMain,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { prodExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedProduct, color = TextMain, fontSize = 15.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                        }
                        DropdownMenu(
                            expanded = prodExpanded,
                            onDismissRequest = { prodExpanded = false },
                            modifier = Modifier.background(BgCard)
                        ) {
                            products.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text(prod, color = TextMain) },
                                    onClick = {
                                        selectedProduct = prod
                                        prodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quantity Input
                    Text("পরিমাণ (কেজি / ইউনিট)", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = qtyString,
                        onValueChange = { qtyString = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            focusedContainerColor = BgMain,
                            unfocusedContainerColor = BgMain
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("যেমন: ১৫০", color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quantity_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Photo Uploader
                    Text("সংযুক্ত ছবি (অর্ডার কপি/টাকা জমার রশিদ)", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = BgMain,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                attachedPhotoPath = "RECEIPT_${System.currentTimeMillis()}.PNG"
                                Toast
                                    .makeText(context, "রসিদের ছবি সংযুক্ত করা হয়েছে!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            .padding(vertical = 16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (attachedPhotoPath == null) Icons.Default.AddAPhoto else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (attachedPhotoPath == null) Accent else SuccessGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = attachedPhotoPath ?: "টাকা জমার রশিদ / অর্ডার কপির ছবি সংযুক্ত করুন",
                                color = if (attachedPhotoPath == null) TextMuted else SuccessGreen,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            val qty = qtyString.toFloatOrNull()
                            if (dealerName.isBlank() || qty == null || qty <= 0) {
                                Toast.makeText(context, "অনুগ্রহ করে সঠিক তথ্য দিন!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addDealerOrder(dealerName, selectedProduct, qty, attachedPhotoPath)
                                Toast.makeText(
                                    context,
                                    if (isOnline) "অর্ডার সরাসরি ক্লাউডে সাবমিট হয়েছে!" else "অফলাইন মেমোরিতে অর্ডার সেভ হয়েছে!",
                                    Toast.LENGTH_LONG
                                ).show()

                                // Reset form fields
                                dealerName = ""
                                qtyString = ""
                                attachedPhotoPath = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Accent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_order_button")
                    ) {
                        Text("অর্ডার সাবমিট করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // List of past orders
        item {
            Text("সাম্প্রতিক অর্ডারের তালিকা", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        if (orders.isEmpty()) {
            item {
                Surface(
                    color = BgCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "কোন অর্ডার নেই। নতুন অর্ডার দিতে ফর্মটি ব্যবহার করুন।",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(orders) { order ->
                OrderCard(order = order)
            }
        }
    }
}

@Composable
fun OrderCard(order: DealerOrder) {
    val df = SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault())
    val dateString = df.format(Date(order.timestamp))

    Surface(
        color = BgCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.dealerName,
                        color = TextMain,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = if (order.isSynced) SuccessGreen.copy(alpha = 0.15f) else WarningOrange.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (order.isSynced) "সিঙ্কড" else "অফলাইন",
                            color = if (order.isSynced) SuccessGreen else WarningOrange,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${order.productName} — ${order.quantity.toInt()} কেজি",
                    color = TextMuted,
                    fontSize = 13.sp
                )
                Text(
                    text = "সময়: $dateString",
                    color = TextMuted.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            }

            // Mock Attachment indicator
            if (order.photoUri != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(BorderColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Attachment,
                        contentDescription = "Attachment",
                        tint = Accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InventoryView(
    viewModel: ErpViewModel,
    inventory: List<InventoryItem>
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "কাঁচামাল ও গডাউন স্টক রেজিস্টার",
                color = TextMain,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (inventory.isEmpty()) {
            item {
                Text("কোনো ইনভেন্টরি ডাটা পাওয়া যায়নি।", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            items(inventory) { item ->
                InventoryItemCard(
                    item = item,
                    onAdjustStock = { adjustment ->
                        viewModel.adjustInventoryStock(item, adjustment)
                    }
                )
            }
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    onAdjustStock: (Float) -> Unit
) {
    val isLowStock = item.stockAmount <= item.reorderLevel

    Surface(
        color = BgCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (isLowStock) ErrorRed.copy(alpha = 0.5f) else BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.itemName,
                    color = TextMain,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "স্টক: ${item.stockAmount.toInt()} ${item.unit}",
                        color = if (isLowStock) ErrorRed else SuccessGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• রিঅর্ডার লেভেল: ${item.reorderLevel.toInt()} ${item.unit}",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Adjust stock buttons for demo interactivity!
                IconButton(
                    onClick = { onAdjustStock(-10f) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(BorderColor, CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Deduct Stock", tint = TextMain, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = { onAdjustStock(10f) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(BorderColor, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Stock", tint = TextMain, modifier = Modifier.size(16.dp))
                }

                // Status Badge
                Surface(
                    color = if (isLowStock) ErrorRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isLowStock) "স্টক কম" else "পর্যাপ্ত",
                        color = if (isLowStock) ErrorRed else SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductionView(
    viewModel: ErpViewModel,
    batches: List<ProductionBatch>,
    activeCompany: String
) {
    val products = if (activeCompany == "mohona_tea") {
        listOf("Mohona Instant Milk Tea", "Mohona Premium Blend Tea", "Mohona Masala Tea")
    } else {
        listOf("High Tensile Rods", "Portland Cement", "Special Silica Blend")
    }

    var selectedProd by remember(activeCompany) { mutableStateOf(products.first()) }
    var selectedDryer by remember { mutableStateOf("Industrial Spray Dryer") }
    var outputQtyString by remember { mutableStateOf("30") }

    val nextBatchSerial = 993 + batches.size
    val batchId = if (activeCompany == "mohona_tea") "BATCH-TEA-30KG-$nextBatchSerial" else "BATCH-CON-500KG-$nextBatchSerial"

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ফ্যাক্টরি রেসিপি ও ৩০ কেজি ব্যাচ ট্র্যাকিং (Spray/Drum Dryer)",
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ইন্ডাস্ট্রিয়াল ড্রায়ার প্ল্যান্ট কন্ট্রোল প্যানেল ডাটা এন্ট্রি:",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Batch ID Display
                    Text("ব্যাচ আইডি", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = batchId,
                        onValueChange = {},
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = Accent,
                            disabledBorderColor = BorderColor,
                            disabledContainerColor = BgMain
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dryer Type Selector
                    Text("ড্রায়ার টাইপ", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    var dryerExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = BgMain,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dryerExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedDryer, color = TextMain, fontSize = 15.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                        }
                        DropdownMenu(
                            expanded = dryerExpanded,
                            onDismissRequest = { dryerExpanded = false },
                            modifier = Modifier.background(BgCard)
                        ) {
                            listOf("Industrial Spray Dryer", "Drum Dryer").forEach { dryer ->
                                DropdownMenuItem(
                                    text = { Text(dryer, color = TextMain) },
                                    onClick = {
                                        selectedDryer = dryer
                                        dryerExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Product Selector
                    Text("উৎপাদিত পণ্য", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    var prodExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = BgMain,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { prodExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedProd, color = TextMain, fontSize = 15.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                        }
                        DropdownMenu(
                            expanded = prodExpanded,
                            onDismissRequest = { prodExpanded = false },
                            modifier = Modifier.background(BgCard)
                        ) {
                            products.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text(prod, color = TextMain) },
                                    onClick = {
                                        selectedProd = prod
                                        prodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Output Quantity
                    Text("উৎপাদিত পরিমাণ (কেজি)", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = outputQtyString,
                        onValueChange = { outputQtyString = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            focusedContainerColor = BgMain,
                            unfocusedContainerColor = BgMain
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Submit Batch Button
                    Button(
                        onClick = {
                            val qty = outputQtyString.toFloatOrNull()
                            if (qty == null || qty <= 0) {
                                Toast.makeText(context, "সঠিক পরিমাণ প্রদান করুন!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addProductionBatch(batchId, selectedDryer, selectedProd, qty)
                                Toast.makeText(context, "নতুন ব্যাচ লক এবং স্টক বৃদ্ধি সাকসেসফুল!", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Accent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("ব্যাচ লক ও কস্টিং জেনারেট করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // List of past batches
        item {
            Text("রেকর্ডকৃত ব্যাচ ডায়েরি", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        if (batches.isEmpty()) {
            item {
                Surface(
                    color = BgCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "কোন ব্যাচ ডেটা নেই।",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(batches) { batch ->
                BatchCard(batch = batch)
            }
        }
    }
}

@Composable
fun BatchCard(batch: ProductionBatch) {
    Surface(
        color = BgCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = batch.batchId,
                    color = Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${batch.productName} — ${batch.quantity.toInt()} কেজি",
                    color = TextMain,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "ড্রায়ার টাইপ: ${batch.dryerType}",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "উৎপাদন খরচ",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "৳ ${batch.costing.toInt()}",
                    color = SuccessGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MarketingTrackingView(viewModel: ErpViewModel) {
    val gpsDisplay by viewModel.gpsDisplay.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "মাঠ পর্যায়ের মার্কেটিং অফিসার ট্র্যাকিং (GPS Simulated)",
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "অফিসারদের লাইভ লোকেশন ও ভিজিট ট্র্যাকিং ডাটাবেজ:",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // GPS Button
                    Button(
                        onClick = { viewModel.checkInGPS() },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color.White)
                            Text("📍 জিপিএস চেক-ইন (Check-In)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (gpsDisplay.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = BgMain,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = gpsDisplay,
                                    color = Accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "স্থিতি: চেক-ইন ভেরিফাইড (অনলাইন ক্লাউড ডাটাবেজ রেজিস্টার্ড)। অফিসার আইডি: MO-BRS-712",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Checklist table of marketing officers
        item {
            Text("মার্কেটিং অফিসার ও রুট ট্র্যাকিং তালিকা", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OfficerRow(name = "সাঈদ আহমেদ", region = "বরিশাল সদর", time = "১০:১৫ AM", status = "চেকড-ইন")
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 8.dp))
                    OfficerRow(name = "রাসেল কবীর", region = "পটুয়াখালী জোন", time = "০৯:৪৫ AM", status = "চেকড-ইন")
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 8.dp))
                    OfficerRow(name = "জাকির হোসেন", region = "ভোলা সাব-স্টেশন", time = "১১:০০ AM", status = "চেকড-ইন")
                }
            }
        }
    }
}

@Composable
fun OfficerRow(name: String, region: String, time: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(name, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("অঞ্চল: $region • সময়: $time", color = TextMuted, fontSize = 12.sp)
        }
        Surface(
            color = SuccessGreen.copy(alpha = 0.15f),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = status,
                color = SuccessGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun GeminiAssistantView(viewModel: ErpViewModel) {
    val prompt by viewModel.aiPrompt.collectAsStateWithLifecycle()
    val aiResponseState by viewModel.aiResponse.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val suggestedQuestions = listOf(
        "আমার CMC ফুড থিকনারের বর্তমান স্টক লেভেল কেমন এবং কবে নাগাদ রিঅর্ডার করতে হবে?",
        "বরিশাল জোনের সেলস পারফরমেন্স কেমন এবং আগামী মাসের প্রক্ষেপণ কি হতে পারে?",
        "৩০ কেজি স্প্রে ড্রায়ারের উৎপাদন কস্টিং বিশ্লেষণ করে একটি কার্যকরি বিজনেস স্ট্র্যাটেজি দাও।"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                color = DarkIndigo,
                border = BorderStroke(1.dp, LightIndigo),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini",
                            tint = Accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "🤖 Gemini AI Core Business Analytics",
                            color = TextMain,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "জেমিনি এআই আপনার ইআরপির ইনভেন্টরি, ডিলার বকেয়া এবং ৩০কেজি স্প্রে ড্রায়ার প্রোডাকশনের ডাটা লাইভ অ্যানালাইসিস করতে সক্ষম। বাংলায় যেকোনো স্ট্র্যাটেজিক প্রশ্ন করুন:",
                        color = TextMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Text Input Prompt
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { viewModel.aiPrompt.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("gemini_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LightIndigo,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            focusedContainerColor = BgMain,
                            unfocusedContainerColor = BgMain
                        ),
                        placeholder = { Text("বাংলায় প্রশ্ন লিখুন...", color = TextMuted) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Suggested Questions Quick Click
                    Text(
                        "কুইক সাজেশন:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    suggestedQuestions.forEach { sug ->
                        Surface(
                            color = BgMain,
                            border = BorderStroke(1.dp, BorderColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.aiPrompt.value = sug }
                        ) {
                            Text(
                                text = sug,
                                color = Accent,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Run Button
                    Button(
                        onClick = { viewModel.askGemini() },
                        colors = ButtonDefaults.buttonColors(containerColor = LightIndigo),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gemini_ask_button"),
                        enabled = aiResponseState !is AiState.Loading
                    ) {
                        Text(
                            text = if (aiResponseState is AiState.Loading) "এআই এনালাইসিস চলছে..." else "এআই ডাটা অ্যানালাইসিস রান করুন",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // AI Result Container
                    when (val state = aiResponseState) {
                        is AiState.Loading -> {
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(
                                color = BgMain,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        "🤖 জেমিনি এআই আপনার কোম্পানির ডাটাবেজ অ্যানালাইসিস করছে, অনুগ্রহ করে অপেক্ষা করুন...",
                                        color = TextMain,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        is AiState.Success -> {
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(
                                color = BgMain,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, LightIndigo),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "📊 জেমিনি বিজনেস অ্যানালিটিক্স রিপোর্ট",
                                            color = Accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        IconButton(
                                            onClick = { viewModel.clearResponse() },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = state.response,
                                        color = TextMain,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }

                        is AiState.Error -> {
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(
                                color = ErrorRed.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ErrorRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.message,
                                    color = ErrorRed,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        AiState.Idle -> { /* Do nothing */ }
                    }
                }
            }
        }
    }
}

@Composable
fun AccessDeniedView(role: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "সংরক্ষিত মডিউল",
                color = TextMain,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "আপনার কারেন্ট রোল ($role)-এর জন্য এই মডিউলটি দেখার অনুমতি নেই। কারেন্ট রোল পরিবর্তন করতে উপরের রোল সিলেক্টর ব্যবহার করুন।",
                color = TextMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Helper to check role permissions
fun isTabAccessible(tabId: String, role: String): Boolean {
    return when (role) {
        "Owner" -> true
        "Manager" -> true // Managers can view all
        "Accounts" -> {
            // Accounts can view Dashboard, Dealers, Inventory, AI Assistant
            tabId in listOf("dashboard", "dealers", "inventory", "ai-assistant")
        }
        "Factory" -> {
            // Factory Staff can view Dashboard, Inventory, Production
            tabId in listOf("dashboard", "inventory", "production")
        }
        else -> true
    }
}

data class NavigationTabItem(
    val id: String,
    val title: String,
    val icon: ImageVector
)
