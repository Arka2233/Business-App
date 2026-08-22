package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AuditLogEntry
import com.example.data.model.EnterpriseBankingDetails
import com.example.data.model.PipeProduct
import com.example.data.model.SupplyAlert
import com.example.ui.components.KarmakarBrandHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PrecisionCyan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.KarmakarViewModel
import com.example.utils.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AdminSubTab(val label: String, val icon: ImageVector) {
    PRICING_STOCK("SKUs & Stock", Icons.Default.Inventory),
    SUPPLY_CHAIN("Supply Alerts & IoT", Icons.Default.Warning),
    BANKING_PAYMENT("Banking & Treasury", Icons.Default.AccountBalance),
    WEB_PORTAL("Official Website", Icons.Default.Language),
    AUDIT_LOGS("Audit Trail", Icons.Default.History)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlPanelScreen(
    viewModel: KarmakarViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val products by viewModel.products.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val bankingDetails by viewModel.enterpriseBankingDetails.collectAsState()
    val supplyAlerts by viewModel.supplyAlerts.collectAsState()

    var adminSubTab by remember { mutableStateOf(AdminSubTab.PRICING_STOCK) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    // Dialog control states
    var productToEditPrice by remember { mutableStateOf<PipeProduct?>(null) }
    var productToEditStock by remember { mutableStateOf<PipeProduct?>(null) }
    var showBatchPriceDialog by remember { mutableStateOf(false) }
    var showStockTransferDialog by remember { mutableStateOf(false) }
    var showEditBankingDialog by remember { mutableStateOf(false) }
    var showWebsiteShowcase by remember { mutableStateOf(false) }
    var showSimulateAlertDialog by remember { mutableStateOf(false) }

    // Penny Drop dialog state
    var showPennyDropDialog by remember { mutableStateOf(false) }
    var pennyDropIsFuture by remember { mutableStateOf(false) }
    var pennyDropAcNum by remember { mutableStateOf("") }
    var pennyDropIfsc by remember { mutableStateOf("") }
    var pennyDropBank by remember { mutableStateOf("") }

    val categories = listOf("All", "CPVC Plumbing", "HDPE Industrial", "UPVC SWR Drainage", "PPR Industrial", "Corrugated Drainage", "Galvanized Steel")

    val filteredProducts = products.filter { p ->
        val catMatch = selectedCategoryFilter == "All" || p.category.contains(selectedCategoryFilter, ignoreCase = true)
        val searchMatch = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.sku.contains(searchQuery, ignoreCase = true) ||
                "${p.diameterMm}mm".contains(searchQuery, ignoreCase = true)
        catMatch && searchMatch
    }

    val totalValuation = products.sumOf { it.totalStock * it.standardLengthMeters * it.pricePerMeter }

    Scaffold(
        containerColor = Slate950
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Brand Header
            item {
                KarmakarBrandHeader()
            }

            // Screen Title & Executive Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ADMIN EXECUTIVE CONTROL PANEL",
                                color = FlameOrange,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Enterprise Master Administration",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(FlameOrange.copy(alpha = 0.15f))
                                .border(1.dp, FlameOrange.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(22.dp))
                        }
                    }
                    Text(
                        text = "Instant catalog pricing, automated supply chain alerts, and corporate treasury banking rails",
                        color = Slate400,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            // Sub-Navigation Tab Bar
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminSubTab.values()) { tab ->
                        val isSelected = adminSubTab == tab
                        val alertCount = if (tab == AdminSubTab.SUPPLY_CHAIN) supplyAlerts.size else 0
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) FlameOrange else Slate900)
                                .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(10.dp))
                                .clickable { adminSubTab = tab }
                                .padding(vertical = 9.dp, horizontal = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Slate950 else Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = tab.label,
                                    color = if (isSelected) Slate950 else Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                if (alertCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSelected) Slate950 else DangerCrimson)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "$alertCount",
                                            color = if (isSelected) FlameOrange else Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Content according to AdminSubTab
            when (adminSubTab) {
                AdminSubTab.PRICING_STOCK -> {
                    // Summary Metrics Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminMetricCard(
                                title = "Catalog SKUs",
                                value = "${products.size}",
                                subtitle = "Active Profiles",
                                accentColor = FlameOrange,
                                modifier = Modifier.weight(1f)
                            )
                            AdminMetricCard(
                                title = "Total System Stock",
                                value = "${products.sumOf { it.totalStock }} pcs",
                                subtitle = "Across 4 Hubs",
                                accentColor = FactoryEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            AdminMetricCard(
                                title = "Inventory Valuation",
                                value = CurrencyUtils.formatCompactInr(totalValuation),
                                subtitle = "Standard Lengths",
                                accentColor = PrecisionCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Action Controls Bar
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showBatchPriceDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("batch_price_btn")
                            ) {
                                Icon(Icons.Default.PriceChange, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Batch Price Adjust", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showStockTransferDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("stock_transfer_btn")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Inter-Hub Transfer", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    // Search & Category Filter
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search catalog SKU, pipe type, or diameter (e.g. 110mm)...", color = Slate400, fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = FlameOrange,
                                    unfocusedBorderColor = Slate800,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    val isSelected = selectedCategoryFilter == cat
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) Slate800 else Slate900)
                                            .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(8.dp))
                                            .clickable { selectedCategoryFilter = cat }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = cat,
                                            color = if (isSelected) FlameOrange else Slate400,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Product Cards
                    items(filteredProducts) { product ->
                        AdminProductControlCard(
                            product = product,
                            onQuickPriceEdit = { productToEditPrice = product },
                            onQuickStockEdit = { productToEditStock = product },
                            onDirectPriceStep = { delta ->
                                val newPrice = (product.pricePerMeter + delta).coerceAtLeast(10.0)
                                viewModel.updateProductPrice(product.id, newPrice)
                                Toast.makeText(context, "Price updated to ₹$newPrice/m", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                AdminSubTab.SUPPLY_CHAIN -> {
                    item {
                        AdminSupplyChainAlertsSection(
                            alerts = supplyAlerts,
                            onResolveAlert = { alertId ->
                                viewModel.resolveSupplyAlert(alertId)
                                Toast.makeText(context, "Alert resolved and logged in audit trail", Toast.LENGTH_SHORT).show()
                            },
                            onDispatchSiloRefill = { alertId, silo, tonnage ->
                                viewModel.dispatchSiloRefill(alertId, silo, tonnage)
                                Toast.makeText(context, "Dispatched +${tonnage}T polymer compound refill to $silo", Toast.LENGTH_LONG).show()
                            },
                            onScheduleMaintenance = { alertId, equip ->
                                viewModel.scheduleMaintenanceShift(alertId, equip)
                                Toast.makeText(context, "Maintenance crew scheduled for $equip", Toast.LENGTH_LONG).show()
                            },
                            onSimulateAlertClick = { showSimulateAlertDialog = true }
                        )
                    }
                }

                AdminSubTab.BANKING_PAYMENT -> {
                    item {
                        AdminBankingSection(
                            bankingDetails = bankingDetails,
                            onEditClicked = { showEditBankingDialog = true },
                            onSwitchFutureAccount = {
                                viewModel.applyScheduledFutureBanking()
                                Toast.makeText(context, "Primary settlement transitioned to scheduled account!", Toast.LENGTH_LONG).show()
                            },
                            onTestPennyDrop = { isFuture, acNum, ifsc, bank ->
                                pennyDropIsFuture = isFuture
                                pennyDropAcNum = acNum
                                pennyDropIfsc = ifsc
                                pennyDropBank = bank
                                showPennyDropDialog = true
                            }
                        )
                    }
                }

                AdminSubTab.WEB_PORTAL -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(FlameOrange.copy(alpha = 0.4f), Slate800)))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Language, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(24.dp))
                                        Column {
                                            Text("OFFICIAL B2B WEB PORTAL", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("www.karmakarenterprise.com", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    StatusBadge(status = "OPTIMAL")
                                }

                                Text(
                                    text = "All catalog prices, inventory levels across Kharagpur & Kolkata depots, and treasury banking settlement accounts sync directly to your live enterprise customer portal.",
                                    color = Slate400,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )

                                Button(
                                    onClick = { showWebsiteShowcase = true },
                                    modifier = Modifier.fillMaxWidth().testTag("launch_website_showcase_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = Slate950, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Interactive Website Showcase", color = Slate950, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                AdminSubTab.AUDIT_LOGS -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Slate900)
                                .border(1.dp, Slate800, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(18.dp))
                                    Text("Full System Audit Log Feed", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("${auditLogs.size} Total Events", color = Slate400, fontSize = 11.5.sp)
                            }

                            HorizontalDivider(color = Slate800)

                            auditLogs.forEach { log ->
                                AdminAuditLogRow(log)
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    productToEditPrice?.let { p ->
        AdminEditPriceDialog(
            product = p,
            onDismiss = { productToEditPrice = null },
            onSave = { newPrice ->
                viewModel.updateProductPrice(p.id, newPrice)
                productToEditPrice = null
                Toast.makeText(context, "Price updated for ${p.name}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    productToEditStock?.let { p ->
        AdminEditStockDialog(
            product = p,
            onDismiss = { productToEditStock = null },
            onSave = { kgp, kol, dgp, slg ->
                viewModel.updateProductStock(p.id, kgp, kol, dgp, slg)
                productToEditStock = null
                Toast.makeText(context, "Stock levels updated for ${p.name}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showBatchPriceDialog) {
        BatchPriceAdjustmentDialog(
            categories = categories,
            onDismiss = { showBatchPriceDialog = false },
            onApply = { category, delta ->
                viewModel.applyBatchPriceAdjustment(category, delta)
                showBatchPriceDialog = false
                Toast.makeText(context, "Applied $delta% adjustment across $category", Toast.LENGTH_LONG).show()
            }
        )
    }

    if (showStockTransferDialog) {
        StockTransferDialog(
            products = products,
            onDismiss = { showStockTransferDialog = false },
            onTransfer = { productId, fromBranch, toBranch, qty ->
                viewModel.transferStockBetweenBranches(productId, fromBranch, toBranch, qty)
                showStockTransferDialog = false
                Toast.makeText(context, "Transferred $qty pcs successfully", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showEditBankingDialog) {
        EditBankingDetailsDialog(
            currentDetails = bankingDetails,
            onDismiss = { showEditBankingDialog = false },
            onSave = { updatedDetails ->
                viewModel.updateEnterpriseBanking(updatedDetails)
                showEditBankingDialog = false
                Toast.makeText(context, "Enterprise Banking Details updated successfully!", Toast.LENGTH_LONG).show()
            }
        )
    }

    if (showPennyDropDialog) {
        PennyDropVerificationDialog(
            isFutureAccount = pennyDropIsFuture,
            bankName = pennyDropBank,
            accountNumber = pennyDropAcNum,
            ifscCode = pennyDropIfsc,
            onDismiss = { showPennyDropDialog = false },
            onVerifyConfirmed = {
                viewModel.executePennyDropVerification(
                    isFutureAccount = pennyDropIsFuture,
                    accountNumber = pennyDropAcNum,
                    ifscCode = pennyDropIfsc,
                    bankName = pennyDropBank
                ) { _, utr, _ ->
                    Toast.makeText(context, "Penny Drop Verified! UTR: $utr", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (showWebsiteShowcase) {
        WebsiteShowcaseDialog(
            products = products,
            bankingDetails = bankingDetails,
            onDismiss = { showWebsiteShowcase = false }
        )
    }

    if (showSimulateAlertDialog) {
        SimulateAnomalyAlertDialog(
            onDismiss = { showSimulateAlertDialog = false },
            onSimulate = { title, desc, sev, line ->
                viewModel.createSimulationAlert(title, desc, sev, line)
                showSimulateAlertDialog = false
                Toast.makeText(context, "Simulated anomaly alert triggered!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// -------------------------------------------------------------
// REDESIGNED SUPPLY CHAIN ALERTS LAYOUT & TYPOGRAPHY
// -------------------------------------------------------------
@Composable
fun AdminSupplyChainAlertsSection(
    alerts: List<SupplyAlert>,
    onResolveAlert: (String) -> Unit,
    onDispatchSiloRefill: (String, String, Double) -> Unit,
    onScheduleMaintenance: (String, String) -> Unit,
    onSimulateAlertClick: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }

    val criticalCount = alerts.count { it.severity == "CRITICAL" }
    val warningCount = alerts.count { it.severity == "WARNING" }
    val infoCount = alerts.count { it.severity == "INFO" }

    val filteredAlerts = when (selectedFilter) {
        "Critical" -> alerts.filter { it.severity == "CRITICAL" }
        "Warnings" -> alerts.filter { it.severity == "WARNING" }
        "Silos" -> alerts.filter { it.affectedLineOrSilo.contains("Silo", ignoreCase = true) }
        "Machine Lines" -> alerts.filter { it.affectedLineOrSilo.contains("Line", ignoreCase = true) }
        else -> alerts
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Telemetry Overview Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(
                    listOf(
                        if (criticalCount > 0) DangerCrimson.copy(alpha = 0.5f) else PrecisionCyan.copy(alpha = 0.4f),
                        Slate800
                    )
                )
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (criticalCount > 0) DangerCrimson.copy(alpha = 0.2f) else FactoryEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = null,
                                tint = if (criticalCount > 0) DangerCrimson else FactoryEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "AUTOMATED IOT & SILO TELEMETRY",
                                color = FlameOrange,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Plant Real-Time Diagnostics",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Simulation Trigger Button
                    OutlinedButton(
                        onClick = onSimulateAlertClick,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("simulate_alert_btn")
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simulate", color = PrecisionCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = Slate800)

                // Metric Counters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlertSummaryBadge(
                        label = "Critical",
                        count = criticalCount,
                        color = DangerCrimson,
                        modifier = Modifier.weight(1f)
                    )
                    AlertSummaryBadge(
                        label = "Warnings",
                        count = warningCount,
                        color = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    AlertSummaryBadge(
                        label = "Telemetry",
                        count = infoCount,
                        color = PrecisionCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live Silo Resin Status Indicators
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate950)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Raw Material Silo Fill Levels (Kharagpur Plant)",
                        color = Slate400,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    SiloLevelBar(name = "Silo #1 (HDPE PE-100 Reliance)", percent = 82, color = FactoryEmerald, tonnage = "9.8 T / 12 T")
                    SiloLevelBar(name = "Silo #2 (CPVC K-67 Suspension)", percent = 14, color = DangerCrimson, tonnage = "1.8 T / 12 T (LOW)")
                    SiloLevelBar(name = "Silo #3 (UPVC SWR Rigid Compound)", percent = 65, color = FactoryEmerald, tonnage = "7.8 T / 12 T")
                }
            }
        }

        // Filter Pills
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val filters = listOf("All", "Critical", "Warnings", "Silos", "Machine Lines")
            items(filters) { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) FlameOrange else Slate900)
                        .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(8.dp))
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) Slate950 else Slate400,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Alerts List
        if (filteredAlerts.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(36.dp))
                    Text("All Supply Chain & Telemetry Systems Optimal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("No unresolved alerts for the selected filter.", color = Slate400, fontSize = 12.sp)
                }
            }
        } else {
            filteredAlerts.forEach { alert ->
                RedesignedSupplyAlertCard(
                    alert = alert,
                    onResolve = { onResolveAlert(alert.id) },
                    onDispatchRefill = { silo, tonnage -> onDispatchSiloRefill(alert.id, silo, tonnage) },
                    onScheduleMaintenance = { equip -> onScheduleMaintenance(alert.id, equip) }
                )
            }
        }
    }
}

@Composable
fun AlertSummaryBadge(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "$count", color = color, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Text(text = label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SiloLevelBar(name: String, percent: Int, color: Color, tonnage: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(text = tonnage, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = Slate800
        )
    }
}

@Composable
fun RedesignedSupplyAlertCard(
    alert: SupplyAlert,
    onResolve: () -> Unit,
    onDispatchRefill: (String, Double) -> Unit,
    onScheduleMaintenance: (String) -> Unit
) {
    val (severityColor, bgGradientStart, icon) = when (alert.severity) {
        "CRITICAL" -> Triple(DangerCrimson, DangerCrimson.copy(alpha = 0.15f), Icons.Default.ErrorOutline)
        "WARNING" -> Triple(WarningAmber, WarningAmber.copy(alpha = 0.15f), Icons.Default.WarningAmber)
        else -> Triple(PrecisionCyan, PrecisionCyan.copy(alpha = 0.15f), Icons.Default.Info)
    }

    val isSiloAlert = alert.affectedLineOrSilo.contains("Silo", ignoreCase = true)
    val isMechanicalAlert = alert.affectedLineOrSilo.contains("Line", ignoreCase = true) || alert.title.contains("Blade", ignoreCase = true) || alert.title.contains("Cutter", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(severityColor.copy(alpha = 0.5f), Slate800)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(bgGradientStart, Color.Transparent)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Severity Pill, Affected Target Tag, Alert ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityColor.copy(alpha = 0.2f))
                            .border(1.dp, severityColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = severityColor, modifier = Modifier.size(12.dp))
                            Text(
                                text = alert.severity,
                                color = severityColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Slate800)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = alert.affectedLineOrSilo,
                            color = PrecisionCyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = alert.id,
                    color = Slate400,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // Alert Title - High Contrast and Legible
            Text(
                text = alert.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )

            // Alert Description - Clear readability with generous line height
            Text(
                text = alert.description,
                color = Slate400,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )

            HorizontalDivider(color = Slate800)

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSiloAlert) {
                    Button(
                        onClick = { onDispatchRefill(alert.affectedLineOrSilo, 5.0) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Slate950, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dispatch +5T Refill", color = Slate950, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (isMechanicalAlert) {
                    Button(
                        onClick = { onScheduleMaintenance(alert.affectedLineOrSilo) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = Slate950, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Schedule Crew", color = Slate950, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onResolve,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = FactoryEmerald),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Resolve & Clear", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulateAnomalyAlertDialog(
    onDismiss: () -> Unit,
    onSimulate: (String, String, String, String) -> Unit
) {
    val presets = listOf(
        Triple("Raw Resin Silo #2 Threshold Low", "CPVC K-67 Suspension blend down to 14% (1.8 Tons). Automated supplier purchase order suggested.", "CRITICAL" to "Silo #2 (CPVC)"),
        Triple("Extruder Barrel #3 Melt Temp Spike", "Extruder Barrel 3 zone 4 heating element reached 204.5°C (+8.5°C above SDR standard limit).", "CRITICAL" to "Extrusion Line #3"),
        Triple("Line #1 Planetary Cutter Blade Wear", "Vibration sensor detected 18% micro-eccentricity on rotary carbide blade. Scheduled replacement needed.", "WARNING" to "Extrusion Line #1"),
        Triple("Vacuum Tank #2 Water Pressure Low", "Spray nozzle manifold flow rate reduced to 1.4 Bar. Pump filter backwash required.", "WARNING" to "Extrusion Line #2"),
        Triple("Silo #1 Refill Delivery Inbound", "Kaneka Bulk Polymer carrier WB-33-E-1092 entered industrial security gate for weighbridge.", "INFO" to "Silo #1 (HDPE)")
    )

    var selectedPresetIndex by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(20.dp))
                        Text("Simulate IoT Sensor Anomaly", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Trigger real-time telemetry events to test automated replenishment pipelines and maintenance scheduling.",
                    color = Slate400,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEachIndexed { index, preset ->
                        val isSel = selectedPresetIndex == index
                        val (sev, line) = preset.third
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Slate800 else Slate850)
                                .border(1.dp, if (isSel) FlameOrange else Slate800, RoundedCornerShape(8.dp))
                                .clickable { selectedPresetIndex = index }
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(preset.first, color = if (isSel) Color.White else Slate400, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    Text(sev, color = if (sev == "CRITICAL") DangerCrimson else if (sev == "WARNING") WarningAmber else PrecisionCyan, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                                Text("Target: $line", color = Slate400, fontSize = 10.5.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val chosen = presets[selectedPresetIndex]
                            onSimulate(chosen.first, chosen.second, chosen.third.first, chosen.third.second)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Fire Simulated Anomaly", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// EXISTING & ENHANCED BANKING / PRODUCT / AUDIT COMPONENTS
// -------------------------------------------------------------
@Composable
fun AdminMetricCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, color = Slate400, fontSize = 11.sp)
            Text(value, color = accentColor, fontSize = 17.sp, fontWeight = FontWeight.Black)
            Text(subtitle, color = Slate400, fontSize = 10.sp)
        }
    }
}

@Composable
fun AdminProductControlCard(
    product: PipeProduct,
    onQuickPriceEdit: () -> Unit,
    onQuickStockEdit: () -> Unit,
    onDirectPriceStep: (Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("SKU: ${product.sku} • Ø${product.diameterMm}mm • ${product.pressureClass}", color = Slate400, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(FlameOrange.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("₹ ${product.pricePerMeter}/m", color = FlameOrange, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
            }

            // Quick Direct Price Stepper Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Slate850)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Quick Price Step:", color = Slate400, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onDirectPriceStep(-5.0) },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("-₹5", fontSize = 11.sp, color = DangerCrimson, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onDirectPriceStep(5.0) },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("+₹5", fontSize = 11.sp, color = FactoryEmerald, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onQuickPriceEdit,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Multi-Hub Stock Breakdown
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Slate950)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kgp: ${product.stockKharagpurMain}", color = Color.White, fontSize = 10.5.sp)
                    Text("Kol: ${product.stockKolkataHub}", color = Color.White, fontSize = 10.5.sp)
                    Text("Dgp: ${product.stockDurgapurWarehouse}", color = Color.White, fontSize = 10.5.sp)
                    Text("Slg: ${product.stockSiliguriDepot}", color = Color.White, fontSize = 10.5.sp)
                }

                HorizontalDivider(color = Slate800, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total System Stock: ${product.totalStock} pcs",
                        color = if (product.totalStock < 100) WarningAmber else FactoryEmerald,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = onQuickStockEdit,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Adjust Stock", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAuditLogRow(log: AuditLogEntry) {
    val dateStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(log.timestamp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(log.details, color = Color.White, fontSize = 11.5.sp)
            Text("${log.actorName} • $dateStr", color = Slate400, fontSize = 10.sp)
        }
        StatusBadge(status = if (log.severity == "CRITICAL") "CRITICAL" else "OPTIMAL")
    }
}

@Composable
fun AdminBankingSection(
    bankingDetails: EnterpriseBankingDetails,
    onEditClicked: () -> Unit,
    onSwitchFutureAccount: () -> Unit,
    onTestPennyDrop: (Boolean, String, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Active Primary Settlement Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(24.dp))
                        Column {
                            Text("ACTIVE SETTLEMENT TREASURY", color = FactoryEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(bankingDetails.primaryBankName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = onEditClicked,
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = Slate800)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BankingDetailRow("Beneficiary Name", bankingDetails.primaryAccountHolder)
                    BankingDetailRow("Account Number", bankingDetails.primaryAccountNumber)
                    BankingDetailRow("IFSC Code", bankingDetails.primaryIfscCode)
                    BankingDetailRow("Branch", bankingDetails.primaryBranchName)
                    BankingDetailRow("Enterprise UPI VPA", bankingDetails.upiId)
                    BankingDetailRow("Corporate GSTIN", bankingDetails.gstin)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate950)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(16.dp))
                        Text("Penny Drop Verified (₹1.00 NPCI)", color = FactoryEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onTestPennyDrop(false, bankingDetails.primaryAccountNumber, bankingDetails.primaryIfscCode, bankingDetails.primaryBankName)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Re-Verify", fontSize = 10.5.sp, color = PrecisionCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Scheduled Future Settlement Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(FlameOrange.copy(alpha = 0.3f), Slate800)))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Autorenew, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(22.dp))
                        Column {
                            Text("SCHEDULED FUTURE SETTLEMENT ACCOUNT", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(bankingDetails.futureBankName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BankingDetailRow("Future A/C Number", bankingDetails.futureAccountNumber)
                    BankingDetailRow("Future IFSC Code", bankingDetails.futureIfscCode)
                    BankingDetailRow("Branch", bankingDetails.futureBranchName)
                    BankingDetailRow("Scheduled Cutover Date", bankingDetails.futureScheduledCutoverDate)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onTestPennyDrop(true, bankingDetails.futureAccountNumber, bankingDetails.futureIfscCode, bankingDetails.futureBankName)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Penny Drop", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onSwitchFutureAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Switch Account Now", color = Slate950, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BankingDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Slate400, fontSize = 11.5.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchPriceAdjustmentDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onApply: (String, Double) -> Unit
) {
    var selectedCat by remember { mutableStateOf("All") }
    var percentageDelta by remember { mutableDoubleStateOf(5.0) }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Batch Catalog Price Adjustment",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Apply uniform percentage inflation or discount adjustment across target pipe catalog SKUs.",
                    color = Slate400,
                    fontSize = 12.sp
                )

                // Category Selector
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCat,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    selectedCat = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Delta percentage slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Percentage Delta:", color = Slate400, fontSize = 12.sp)
                        Text(
                            text = if (percentageDelta >= 0) "+${String.format(Locale.getDefault(), "%.1f", percentageDelta)}%" else "${String.format(Locale.getDefault(), "%.1f", percentageDelta)}%",
                            color = if (percentageDelta >= 0) FactoryEmerald else DangerCrimson,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Slider(
                        value = percentageDelta.toFloat(),
                        onValueChange = { percentageDelta = it.toDouble() },
                        valueRange = -20f..30f,
                        steps = 50,
                        colors = SliderDefaults.colors(
                            thumbColor = FlameOrange,
                            activeTrackColor = FlameOrange
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onApply(selectedCat, percentageDelta) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply Price Delta", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockTransferDialog(
    products: List<PipeProduct>,
    onDismiss: () -> Unit,
    onTransfer: (String, String, String, Int) -> Unit
) {
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    val branches = listOf("Kharagpur Plant", "Kolkata Hub", "Durgapur Warehouse", "Siliguri Depot")
    var fromBranch by remember { mutableStateOf("Kharagpur Plant") }
    var toBranch by remember { mutableStateOf("Kolkata Hub") }
    var quantityText by remember { mutableStateOf("50") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Inter-Branch Inventory Stock Transfer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                selectedProduct?.let { p ->
                    Text("Transferring: ${p.name}", color = PrecisionCyan, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Transfer Quantity (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val qty = quantityText.toIntOrNull() ?: 10
                            selectedProduct?.let { p ->
                                onTransfer(p.id, fromBranch, toBranch, qty)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Execute Transfer", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEditPriceDialog(
    product: PipeProduct,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var priceText by remember { mutableStateOf(product.pricePerMeter.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Catalog Unit Price", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(product.name, color = FlameOrange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price per Meter (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val newP = priceText.toDoubleOrNull() ?: product.pricePerMeter
                            onSave(newP)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Price", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEditStockDialog(
    product: PipeProduct,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    var kgpText by remember { mutableStateOf(product.stockKharagpurMain.toString()) }
    var kolText by remember { mutableStateOf(product.stockKolkataHub.toString()) }
    var dgpText by remember { mutableStateOf(product.stockDurgapurWarehouse.toString()) }
    var slgText by remember { mutableStateOf(product.stockSiliguriDepot.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Adjust Regional Hub Inventory", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(product.name, color = PrecisionCyan, fontSize = 12.5.sp)

                OutlinedTextField(
                    value = kgpText,
                    onValueChange = { kgpText = it },
                    label = { Text("Kharagpur Main Plant (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = kolText,
                    onValueChange = { kolText = it },
                    label = { Text("Kolkata North Hub (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = dgpText,
                    onValueChange = { dgpText = it },
                    label = { Text("Durgapur Warehouse (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = slgText,
                    onValueChange = { slgText = it },
                    label = { Text("Siliguri Depot (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val kgp = kgpText.toIntOrNull() ?: product.stockKharagpurMain
                            val kol = kolText.toIntOrNull() ?: product.stockKolkataHub
                            val dgp = dgpText.toIntOrNull() ?: product.stockDurgapurWarehouse
                            val slg = slgText.toIntOrNull() ?: product.stockSiliguriDepot
                            onSave(kgp, kol, dgp, slg)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Stock", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditBankingDetailsDialog(
    currentDetails: EnterpriseBankingDetails,
    onDismiss: () -> Unit,
    onSave: (EnterpriseBankingDetails) -> Unit
) {
    var bankName by remember { mutableStateOf(currentDetails.primaryBankName) }
    var acHolder by remember { mutableStateOf(currentDetails.primaryAccountHolder) }
    var acNum by remember { mutableStateOf(currentDetails.primaryAccountNumber) }
    var ifsc by remember { mutableStateOf(currentDetails.primaryIfscCode) }
    var branch by remember { mutableStateOf(currentDetails.primaryBranchName) }
    var upi by remember { mutableStateOf(currentDetails.upiId) }
    var gstin by remember { mutableStateOf(currentDetails.gstin) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Edit Corporate Settlement Details", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Primary Bank Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = acHolder,
                    onValueChange = { acHolder = it },
                    label = { Text("Account Holder / Beneficiary") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = acNum,
                    onValueChange = { acNum = it },
                    label = { Text("Current Account Number") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it },
                    label = { Text("IFSC Code") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = upi,
                    onValueChange = { upi = it },
                    label = { Text("Enterprise UPI VPA") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                currentDetails.copy(
                                    primaryBankName = bankName,
                                    primaryAccountHolder = acHolder,
                                    primaryAccountNumber = acNum,
                                    primaryIfscCode = ifsc,
                                    primaryBranchName = branch,
                                    upiId = upi,
                                    gstin = gstin
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Details", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PennyDropVerificationDialog(
    isFutureAccount: Boolean,
    bankName: String,
    accountNumber: String,
    ifscCode: String,
    onDismiss: () -> Unit,
    onVerifyConfirmed: () -> Unit
) {
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(24.dp))
                    Text("NPCI Penny Drop Verification (₹1.00)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "A live ₹1.00 IMPS penny test will be transferred to verify title match and automated settlement authorization for $bankName.",
                    color = Slate400,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate950)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Bank: $bankName", color = Color.White, fontSize = 11.5.sp)
                    Text("A/C: ****${accountNumber.takeLast(4)}", color = Color.White, fontSize = 11.5.sp)
                    Text("IFSC: $ifscCode", color = PrecisionCyan, fontSize = 11.5.sp)
                }

                if (isVerifying) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Transmitting ₹1.00 NPCI IMPS Rail...", color = FlameOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Close", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            isVerifying = true
                            onVerifyConfirmed()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Authorize ₹1.00 Test", fontWeight = FontWeight.Bold, color = Slate950)
                    }
                }
            }
        }
    }
}

@Composable
fun WebsiteShowcaseDialog(
    products: List<PipeProduct>,
    bankingDetails: EnterpriseBankingDetails,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            colors = CardDefaults.cardColors(containerColor = Slate950),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(FlameOrange))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(20.dp))
                        Text("karmakarenterprise.com (Live B2B Preview)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Slate400)
                    }
                }

                HorizontalDivider(color = Slate800)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate900)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("KARMAKAR ENTERPRISE PVT LTD", color = FlameOrange, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text("India's Premier HDPE, CPVC & UPVC Extrusion Manufacturer", color = Color.White, fontSize = 11.5.sp)
                    Text("Kharagpur Industrial Park, Paschim Medinipur, West Bengal - 721301", color = Slate400, fontSize = 10.5.sp)

                    HorizontalDivider(color = Slate800)

                    Text("LIVE B2B CATALOG & REAL-TIME PRICING", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    products.take(4).forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(p.name, color = Color.White, fontSize = 11.sp)
                            Text("₹${p.pricePerMeter}/m", color = FlameOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = Slate800)

                    Text("OFFICIAL SETTLEMENT BANKING", color = FactoryEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${bankingDetails.primaryBankName} • A/C: ${bankingDetails.primaryAccountNumber}", color = Slate400, fontSize = 10.5.sp)
                    Text("UPI: ${bankingDetails.upiId} • GST: ${bankingDetails.gstin}", color = Slate400, fontSize = 10.5.sp)
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Done Viewing Showcase", fontWeight = FontWeight.Bold, color = Slate950)
                }
            }
        }
    }
}
