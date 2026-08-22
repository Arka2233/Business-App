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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.example.data.model.CrossHubTransactionRecord
import com.example.data.model.EnterpriseBankingDetails
import com.example.data.model.FutureBankAccount
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SupplyAlert
import com.example.data.model.availableDemoUsers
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
    SALARY_CONTROL("Salary Payroll", Icons.Default.Paid),
    CROSS_HUB_SYNC("Cross-Hub Sync (5/5)", Icons.Default.SwapHoriz),
    BANKING_PAYMENT("Banking & Treasury", Icons.Default.AccountBalance),
    SUPPLY_CHAIN("Supply Alerts", Icons.Default.Warning),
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
    val futureBanks by viewModel.futureBankAccounts.collectAsState()
    val salarySlips by viewModel.salarySlips.collectAsState()
    val crossHubTransactions by viewModel.crossHubTransactions.collectAsState()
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
    var showAddFutureBankDialog by remember { mutableStateOf(false) }
    var showDisburseSalaryDialog by remember { mutableStateOf(false) }
    var selectedSalarySlipDetail by remember { mutableStateOf<SalarySlip?>(null) }
    var showPennyDropDialog by remember { mutableStateOf<Pair<Boolean, Triple<String, String, String>>?>(null) }
    var showSimulateAlertDialog by remember { mutableStateOf(false) }

    val categories = remember(products) {
        listOf("All") + products.map { it.category }.distinct()
    }

    val filteredProducts = remember(products, searchQuery, selectedCategoryFilter) {
        products.filter { p ->
            val matchesCategory = (selectedCategoryFilter == "All" || p.category.equals(selectedCategoryFilter, ignoreCase = true))
            val matchesSearch = searchQuery.isBlank() || p.name.contains(searchQuery, ignoreCase = true) || p.sku.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    val totalValuation = remember(products) {
        products.sumOf { it.totalStock * 6.0 * it.pricePerMeter }
    }

    Scaffold(
        containerColor = Slate950
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Screen Header with Quick Test Reseed
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ADMIN EXECUTIVE CONTROL PANEL",
                            color = FlameOrange,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Enterprise Administration",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Salary payroll, 5-Hub sync, future banking & catalog pricing",
                            color = Slate400,
                            fontSize = 11.5.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.reseedTestData {
                                Toast.makeText(context, "Test data synchronized!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_reseed_test_data_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Test Data", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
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
                                .padding(vertical = 8.dp, horizontal = 12.dp),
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

            // ---------------- TAB 1: PRICING & STOCK ----------------
            if (adminSubTab == AdminSubTab.PRICING_STOCK) {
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
                            subtitle = "Across 5 Hubs",
                            accentColor = FactoryEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            title = "Valuation",
                            value = CurrencyUtils.formatCompactInr(totalValuation),
                            subtitle = "Standard Lengths",
                            accentColor = PrecisionCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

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

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("admin_sku_search"),
                        placeholder = { Text("Search SKUs, pipe categories, outer diameters...", color = Slate400, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate800,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                items(filteredProducts) { prod ->
                    AdminProductPricingCard(
                        product = prod,
                        onQuickPriceEdit = { productToEditPrice = prod },
                        onQuickStockEdit = { productToEditStock = prod }
                    )
                }
            }

            // ---------------- TAB 2: SALARY & PAYROLL CONTROL (FULL ADMIN CONTROL) ----------------
            if (adminSubTab == AdminSubTab.SALARY_CONTROL) {
                item {
                    val totalPayroll = salarySlips.sumOf { it.netSalaryPayable }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(16.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Paid, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(24.dp))
                                    Column {
                                        Text("ADMIN SALARY & PAYROLL DISBURSEMENT DESK", color = FactoryEmerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        Text("Total Disbursed: ₹ ${String.format(Locale.getDefault(), "%,.0f", totalPayroll)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                                StatusBadge(status = "ACTIVE")
                            }

                            Text(
                                text = "Administrator has full control to disburse monthly salaries, generate custom payslips with UTR, adjust allowances, and mirror records across all 5 plants and hubs.",
                                color = Slate400,
                                fontSize = 11.5.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showDisburseSalaryDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("give_salary_single_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Disburse Salary", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.bulkDisbursePendingPayroll("August 2026") { count ->
                                            Toast.makeText(context, "Successfully disbursed payroll to $count employees across all hubs!", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("bulk_disburse_payroll_btn")
                                ) {
                                    Icon(Icons.Default.Autorenew, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Bulk Disburse (All Staff)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Disbursed Employee Salary Records (${salarySlips.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                if (salarySlips.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Slate900)) {
                            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No salary records generated yet", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Click 'Disburse Salary' or 'Bulk Disburse' above to pay staff.", color = Slate400, fontSize = 11.5.sp)
                            }
                        }
                    }
                } else {
                    items(salarySlips) { slip ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(slip.employeeName, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                        Text("${slip.designation} • ${slip.plantBranch}", color = Slate400, fontSize = 11.sp)
                                    }
                                    Text("₹ ${String.format(Locale.getDefault(), "%,.0f", slip.netSalaryPayable)}", color = FactoryEmerald, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Month: ${slip.monthYear} • UTR: ${slip.paymentUtr}", color = PrecisionCyan, fontSize = 10.5.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(
                                            onClick = {
                                                viewModel.exportSalarySlip(context, slip)
                                                Toast.makeText(context, "Exporting payslip PDF...", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteSalarySlip(slip.slipId)
                                                Toast.makeText(context, "Revoked slip ${slip.slipId}", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = DangerCrimson, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------------- TAB 3: CROSS-HUB DISTRIBUTED TRANSACTION SYNC (5/5 NODES) ----------------
            if (adminSubTab == AdminSubTab.CROSS_HUB_SYNC) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(16.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Hub, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(24.dp))
                                    Column {
                                        Text("5-HUB DISTRIBUTED REPLICATION LEDGER", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        Text("100% Replicated (5/5 Hubs)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                StatusBadge(status = "OPTIMAL")
                            }

                            Text(
                                text = "Every sales invoice, salary payout, and inter-plant stock movement is mirrored in real-time across all 5 production plants and distribution hubs.",
                                color = Slate400,
                                fontSize = 11.5.sp
                            )

                            // 5 Hub Chips Row
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                HubNodeStatusRow("1. Kharagpur Main Extrusion Plant", "Primary Production Node (Active)")
                                HubNodeStatusRow("2. Kolkata North Distribution Hub", "Commercial & Fleet Depot (In-Sync)")
                                HubNodeStatusRow("3. Basirhat Hub", "Assigned Logistics & Inward Depot (In-Sync)")
                                HubNodeStatusRow("4. Durgapur Central Hub", "Industrial Belt Warehouse (In-Sync)")
                                HubNodeStatusRow("5. Siliguri & North-East Depot", "Himalayan Corridor Dispatch (In-Sync)")
                            }

                            Button(
                                onClick = {
                                    viewModel.replicateAllTransactionsAcrossHubs()
                                    Toast.makeText(context, "Re-broadcasted 100% ledger copies to all 5 hubs!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("force_sync_all_hubs_btn")
                            ) {
                                Icon(Icons.Default.Autorenew, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Force Replicate All Node Ledgers (5/5)", color = Slate950, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                item {
                    Text("Distributed Transaction Ledgers (${crossHubTransactions.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                items(crossHubTransactions) { txn ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (txn.transactionType == "SALES_INVOICE") FactoryEmerald.copy(alpha = 0.2f) else FlameOrange.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(txn.transactionType, color = if (txn.transactionType == "SALES_INVOICE") FactoryEmerald else FlameOrange, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(txn.referenceCode, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("₹ ${String.format(Locale.getDefault(), "%,.0f", txn.amount)}", color = FactoryEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Text(txn.description, color = Slate400, fontSize = 11.sp)
                            Text("Origin: ${txn.originBranch} • ${txn.syncStatus}", color = PrecisionCyan, fontSize = 10.5.sp)
                            Text(txn.replicationHash.take(40) + "...", color = Slate400, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            // ---------------- TAB 4: BANKING & TREASURY (WITH ADD BANK OPTION FOR FUTURE BANK ADDING) ----------------
            if (adminSubTab == AdminSubTab.BANKING_PAYMENT) {
                item {
                    // Active Primary Bank Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(16.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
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
                                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(24.dp))
                                    Column {
                                        Text("ACTIVE PRIMARY TREASURY BANK", color = FactoryEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text(bankingDetails.primaryBankName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Button(
                                    onClick = { showEditBankingDialog = true },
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

                            BankingDetailRow("Beneficiary Name", bankingDetails.primaryAccountHolder)
                            BankingDetailRow("Account Number", bankingDetails.primaryAccountNumber)
                            BankingDetailRow("IFSC Code", bankingDetails.primaryIfscCode)
                            BankingDetailRow("Branch", bankingDetails.primaryBranchName)
                            BankingDetailRow("Enterprise UPI VPA", bankingDetails.upiId)
                            BankingDetailRow("Corporate GSTIN", bankingDetails.gstin)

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
                                        showPennyDropDialog = Pair(false, Triple(bankingDetails.primaryBankName, bankingDetails.primaryAccountNumber, bankingDetails.primaryIfscCode))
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
                }

                // Future Bank Accounts Section Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Future Corporate Bank Accounts (${futureBanks.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Manage and activate upcoming banking rails", color = Slate400, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { showAddFutureBankDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_future_bank_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Bank", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                items(futureBanks) { bank ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(14.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(if (bank.isPrimary) FactoryEmerald else Slate800))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(bank.bankName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("${bank.accountType} • Effective: ${bank.effectiveDate}", color = PrecisionCyan, fontSize = 11.sp)
                                }
                                if (bank.isPennyDropVerified) {
                                    StatusBadge(status = "VERIFIED")
                                } else {
                                    StatusBadge(status = "UNVERIFIED")
                                }
                            }

                            BankingDetailRow("A/C Number", bank.accountNumber)
                            BankingDetailRow("IFSC Code", bank.ifscCode)
                            BankingDetailRow("Branch & Purpose", "${bank.branchName} (${bank.purpose})")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!bank.isPennyDropVerified) {
                                    Button(
                                        onClick = {
                                            viewModel.verifyFutureBankPennyDrop(bank.id) { success, utr ->
                                                Toast.makeText(context, "Penny Drop Verified! UTR: $utr", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Verify ₹1.00", fontSize = 11.sp, color = PrecisionCyan, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.activateFutureBankAsPrimary(bank.id)
                                        Toast.makeText(context, "Switched ${bank.bankName} to Primary Treasury Bank!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (bank.isPrimary) FactoryEmerald else FlameOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Text(if (bank.isPrimary) "Active Primary" else "Activate as Primary", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate950)
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteFutureBankAccount(bank.id)
                                        Toast.makeText(context, "Removed future bank ${bank.bankName}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = DangerCrimson)
                                }
                            }
                        }
                    }
                }
            }

            // ---------------- TAB 5: SUPPLY CHAIN ALERTS ----------------
            if (adminSubTab == AdminSubTab.SUPPLY_CHAIN) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Telemetry Anomaly Alerts (${supplyAlerts.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showSimulateAlertDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simulate", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                items(supplyAlerts) { alert ->
                    RedesignedSupplyAlertCard(
                        alert = alert,
                        onResolve = { viewModel.resolveSupplyAlert(alert.id) },
                        onDispatchRefill = { silo, tons -> viewModel.dispatchSiloRefill(alert.id, silo, tons) },
                        onScheduleMaintenance = { eq -> viewModel.scheduleMaintenanceShift(alert.id, eq) }
                    )
                }
            }

            // ---------------- TAB 6: AUDIT TRAIL ----------------
            if (adminSubTab == AdminSubTab.AUDIT_LOGS) {
                item {
                    Text("Administrative Audit Trail (${auditLogs.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                items(auditLogs) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(10.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(log.actionType, color = FlameOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                StatusBadge(status = log.severity)
                            }
                            Text(log.details, color = Color.White, fontSize = 11.5.sp)
                            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(log.timestamp))
                            Text("${log.actorName} (${log.role}) • $dateStr", color = Slate400, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    // ---------------- DIALOGS ----------------

    // 1. Give / Disburse Salary Dialog
    if (showDisburseSalaryDialog) {
        val demoStaff = availableDemoUsers.filter { it.role != com.example.data.model.UserRole.CUSTOMER }
        var selectedStaffIndex by remember { mutableIntStateOf(0) }
        var monthYear by remember { mutableStateOf("August 2026") }
        var basicPayText by remember { mutableStateOf("45000") }
        var overtimeHoursText by remember { mutableStateOf("16") }
        var selectedBranch by remember { mutableStateOf("Basirhat Hub") }
        var paymentUtrText by remember { mutableStateOf("UTR-CORP-${(100000..999999).random()}") }

        val branches = listOf(
            "Basirhat Hub",
            "Kharagpur Main Extrusion Plant",
            "Kharagpur Bay #2",
            "Kolkata North Distribution Hub",
            "Durgapur Central Hub",
            "Siliguri & North-East Depot"
        )

        Dialog(onDismissRequest = { showDisburseSalaryDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
            ) {
                LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("Disburse Salary to Employee", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Full administrative payroll calculation and instant bank UTR generation", color = Slate400, fontSize = 11.5.sp)
                    }

                    item {
                        Text("Select Employee", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(demoStaff.size) { idx ->
                                val u = demoStaff[idx]
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedStaffIndex == idx) FlameOrange else Slate850)
                                        .clickable {
                                            selectedStaffIndex = idx
                                            selectedBranch = u.branch
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(u.fullName, color = if (selectedStaffIndex == idx) Slate950 else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    val chosenUser = demoStaff.getOrNull(selectedStaffIndex) ?: demoStaff.first()

                    item {
                        OutlinedTextField(
                            value = monthYear,
                            onValueChange = { monthYear = it },
                            label = { Text("Payroll Month & Year") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = basicPayText,
                                onValueChange = { basicPayText = it },
                                label = { Text("Basic Pay (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                            OutlinedTextField(
                                value = overtimeHoursText,
                                onValueChange = { overtimeHoursText = it },
                                label = { Text("OT Hours") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = selectedBranch,
                            onValueChange = { selectedBranch = it },
                            label = { Text("Plant / Logistic Branch") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = paymentUtrText,
                            onValueChange = { paymentUtrText = it },
                            label = { Text("Payment UTR / Ref Number") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    val base = basicPayText.toDoubleOrNull() ?: 45000.0
                    val otHrs = overtimeHoursText.toDoubleOrNull() ?: 16.0
                    val da = base * 0.20
                    val hra = base * 0.30
                    val otBonus = otHrs * 300.0
                    val pf = base * 0.12
                    val pt = 200.0
                    val net = (base + da + hra + otBonus) - (pf + pt)

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate950)
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Gross Earnings: ₹ ${String.format(Locale.getDefault(), "%,.0f", base + da + hra + otBonus)}", color = Slate400, fontSize = 11.sp)
                                Text("Total Deductions (PF+PT): ₹ ${String.format(Locale.getDefault(), "%,.0f", pf + pt)}", color = DangerCrimson, fontSize = 11.sp)
                                Text("Net Salary Payable: ₹ ${String.format(Locale.getDefault(), "%,.0f", net)}", color = FactoryEmerald, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(onClick = { showDisburseSalaryDialog = false }, shape = RoundedCornerShape(8.dp)) {
                                Text("Cancel", color = Slate400)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val slip = SalarySlip(
                                        slipId = "SLIP-${monthYear.replace(" ", "-")}-${chosenUser.id.takeLast(4)}",
                                        employeeId = chosenUser.id,
                                        employeeName = chosenUser.fullName,
                                        designation = chosenUser.role.displayName,
                                        department = "Manufacturing & Logistics Operations",
                                        monthYear = monthYear,
                                        workingDays = 26,
                                        overtimeHours = otHrs,
                                        basicPay = base,
                                        dearnessAllowance = da,
                                        hra = hra,
                                        overtimeBonus = otBonus,
                                        pfDeduction = pf,
                                        esiDeduction = 0.0,
                                        professionalTax = pt,
                                        netSalaryPayable = net,
                                        bankAccountMasked = "Disbursement Treasury - ****4910",
                                        paymentDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                                        slipStatus = "DISBURSED (Direct Deposit)",
                                        plantBranch = selectedBranch,
                                        paymentUtr = paymentUtrText,
                                        disbursedBy = currentUser?.fullName ?: "Admin (A. Karmakar)"
                                    )
                                    viewModel.disburseSalary(slip) {
                                        showDisburseSalaryDialog = false
                                        Toast.makeText(context, "Salary disbursed to ${chosenUser.fullName} (₹${net.toInt()})!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Disburse Salary", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Add Bank Option for Future Bank Adding Dialog
    if (showAddFutureBankDialog) {
        var bankName by remember { mutableStateOf("Bank of Baroda Corporate") }
        var accNum by remember { mutableStateOf("29010048920194") }
        var ifsc by remember { mutableStateOf("BARB0KOLKAT") }
        var branch by remember { mutableStateOf("Kolkata Main Branch") }
        var accType by remember { mutableStateOf("Corporate Current") }
        var upi by remember { mutableStateOf("karmakar.bob@barodampay") }
        var effectiveDate by remember { mutableStateOf("01 Nov 2026") }
        var purpose by remember { mutableStateOf("Basirhat Hub Expansion & Raw Resin LC") }

        Dialog(onDismissRequest = { showAddFutureBankDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
            ) {
                LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("Add Future Corporate Bank Account", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Configure new bank rail for future activation & automated treasury cutover", color = Slate400, fontSize = 11.5.sp)
                    }

                    item {
                        OutlinedTextField(
                            value = bankName,
                            onValueChange = { bankName = it },
                            label = { Text("Bank Name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = accNum,
                                onValueChange = { accNum = it },
                                label = { Text("Account Number") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                            OutlinedTextField(
                                value = ifsc,
                                onValueChange = { ifsc = it },
                                label = { Text("IFSC Code") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = branch,
                            onValueChange = { branch = it },
                            label = { Text("Branch Name & City") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = accType,
                                onValueChange = { accType = it },
                                label = { Text("Account Type") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                            OutlinedTextField(
                                value = effectiveDate,
                                onValueChange = { effectiveDate = it },
                                label = { Text("Effective Date") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = upi,
                            onValueChange = { upi = it },
                            label = { Text("UPI VPA") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = purpose,
                            onValueChange = { purpose = it },
                            label = { Text("Purpose & Operational Allocation") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700)
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(onClick = { showAddFutureBankDialog = false }, shape = RoundedCornerShape(8.dp)) {
                                Text("Cancel", color = Slate400)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val newBank = FutureBankAccount(
                                        id = "FBNK-${(1000..9999).random()}",
                                        bankName = bankName,
                                        accountNumber = accNum,
                                        ifscCode = ifsc,
                                        branchName = branch,
                                        accountType = accType,
                                        upiId = upi,
                                        effectiveDate = effectiveDate,
                                        isPennyDropVerified = false,
                                        verifiedBeneficiaryName = "KARMAKAR ENTERPRISE PVT LTD",
                                        verifiedUtr = "",
                                        purpose = purpose,
                                        isPrimary = false
                                    )
                                    viewModel.addFutureBankAccount(newBank)
                                    showAddFutureBankDialog = false
                                    Toast.makeText(context, "Added $bankName for future activation!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Save Future Bank", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Batch Price Dialog
    if (showBatchPriceDialog) {
        BatchPriceAdjustmentDialog(
            categories = categories,
            onDismiss = { showBatchPriceDialog = false },
            onApply = { cat, delta ->
                viewModel.applyBatchPriceAdjustment(cat, delta)
                showBatchPriceDialog = false
                Toast.makeText(context, "Applied $delta% price adjustment to $cat", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 4. Stock Transfer Dialog
    if (showStockTransferDialog) {
        StockTransferDialog(
            products = products,
            onDismiss = { showStockTransferDialog = false },
            onTransfer = { prodId, from, to, qty ->
                viewModel.transferStockBetweenHubs(prodId, from, to, qty)
                showStockTransferDialog = false
                Toast.makeText(context, "Transferred $qty pcs from $from to $to", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 5. Edit Price Dialog
    productToEditPrice?.let { prod ->
        AdminEditPriceDialog(
            product = prod,
            onDismiss = { productToEditPrice = null },
            onSave = { newPrice ->
                viewModel.updateProductPrice(prod.id, newPrice)
                productToEditPrice = null
                Toast.makeText(context, "Updated price of ${prod.name} to ₹$newPrice/m", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 6. Edit Stock Dialog
    productToEditStock?.let { prod ->
        AdminEditStockDialog(
            product = prod,
            onDismiss = { productToEditStock = null },
            onSave = { kgp, kol, bas, dgp, slg ->
                viewModel.updateProductHubStock(prod.id, kgp, kol, bas, dgp, slg)
                productToEditStock = null
                Toast.makeText(context, "Updated hub stock for ${prod.name}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 7. Edit Banking Dialog
    if (showEditBankingDialog) {
        EditBankingDetailsDialog(
            currentDetails = bankingDetails,
            onDismiss = { showEditBankingDialog = false },
            onSave = { updated ->
                viewModel.updateEnterpriseBanking(updated)
                showEditBankingDialog = false
                Toast.makeText(context, "Updated enterprise banking details", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 8. Penny Drop Dialog
    showPennyDropDialog?.let { (isFuture, info) ->
        PennyDropVerificationDialog(
            isFutureAccount = isFuture,
            bankName = info.first,
            accountNumber = info.second,
            ifscCode = info.third,
            onDismiss = { showPennyDropDialog = null },
            onVerifyConfirmed = {
                viewModel.executePennyDropVerification(isFuture, info.second, info.third, info.first) { _, utr, name ->
                    Toast.makeText(context, "NPCI Penny Drop Success! UTR: $utr • Match: $name", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    // 9. Simulate Alert Dialog
    if (showSimulateAlertDialog) {
        SimulateAnomalyAlertDialog(
            onDismiss = { showSimulateAlertDialog = false },
            onSimulate = { title, desc, sev, line ->
                viewModel.createSimulationAlert(title, desc, sev, line)
                showSimulateAlertDialog = false
            }
        )
    }
}

@Composable
fun HubNodeStatusRow(nodeName: String, statusText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Slate850)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(nodeName, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(14.dp))
            Text(statusText, color = FactoryEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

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
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Slate400, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(value, color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Text(subtitle, color = Slate400, fontSize = 9.sp)
        }
    }
}

@Composable
fun AdminProductPricingCard(
    product: PipeProduct,
    onQuickPriceEdit: () -> Unit,
    onQuickStockEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("SKU: ${product.sku} • ${product.category}", color = Slate400, fontSize = 11.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("₹${product.pricePerMeter}/m", color = FlameOrange, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    IconButton(onClick = onQuickPriceEdit, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Slate850)
                    .padding(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Kgp: ${product.stockKharagpurMain}", color = Color.White, fontSize = 10.sp)
                        Text("Kol: ${product.stockKolkataHub}", color = Color.White, fontSize = 10.sp)
                        Text("Bas: ${product.stockBasirhatHub}", color = PrecisionCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("Dgp: ${product.stockDurgapurWarehouse}", color = Color.White, fontSize = 10.sp)
                        Text("Slg: ${product.stockSiliguriDepot}", color = Color.White, fontSize = 10.sp)
                    }

                    HorizontalDivider(color = Slate800, thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total System Stock: ${product.totalStock} pcs",
                            color = if (product.totalStock < 100) WarningAmber else FactoryEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = onQuickStockEdit,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Adjust Stock", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RedesignedSupplyAlertCard(
    alert: SupplyAlert,
    onResolve: () -> Unit,
    onDispatchRefill: (String, Double) -> Unit,
    onScheduleMaintenance: (String) -> Unit
) {
    val severityColor = if (alert.severity == "CRITICAL") DangerCrimson else if (alert.severity == "WARNING") WarningAmber else PrecisionCyan

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(alert.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                StatusBadge(status = alert.severity)
            }
            Text(alert.description, color = Slate400, fontSize = 11.sp)
            Text("Target: ${alert.affectedLineOrSilo}", color = PrecisionCyan, fontSize = 10.5.sp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onResolve,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Resolve", color = FactoryEmerald, fontSize = 11.sp)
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
        Text(label, color = Slate400, fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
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
                Text("Batch Catalog Price Adjustment", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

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
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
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
                        colors = SliderDefaults.colors(thumbColor = FlameOrange, activeTrackColor = FlameOrange)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
    var fromBranch by remember { mutableStateOf("Kharagpur Plant") }
    var toBranch by remember { mutableStateOf("Basirhat Hub") }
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
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Edit Catalog Unit Price", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(product.name, color = FlameOrange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price per Meter (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
    onSave: (Int, Int, Int, Int, Int) -> Unit
) {
    var kgpText by remember { mutableStateOf(product.stockKharagpurMain.toString()) }
    var kolText by remember { mutableStateOf(product.stockKolkataHub.toString()) }
    var basText by remember { mutableStateOf(product.stockBasirhatHub.toString()) }
    var dgpText by remember { mutableStateOf(product.stockDurgapurWarehouse.toString()) }
    var slgText by remember { mutableStateOf(product.stockSiliguriDepot.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Adjust Regional Hub Stock", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(product.name, color = PrecisionCyan, fontSize = 12.sp)

                OutlinedTextField(
                    value = kgpText,
                    onValueChange = { kgpText = it },
                    label = { Text("Kharagpur Main Plant (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = kolText,
                    onValueChange = { kolText = it },
                    label = { Text("Kolkata North Hub (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = basText,
                    onValueChange = { basText = it },
                    label = { Text("Basirhat Hub (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = dgpText,
                    onValueChange = { dgpText = it },
                    label = { Text("Durgapur Warehouse (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = slgText,
                    onValueChange = { slgText = it },
                    label = { Text("Siliguri Depot (pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val kgp = kgpText.toIntOrNull() ?: product.stockKharagpurMain
                            val kol = kolText.toIntOrNull() ?: product.stockKolkataHub
                            val bas = basText.toIntOrNull() ?: product.stockBasirhatHub
                            val dgp = dgpText.toIntOrNull() ?: product.stockDurgapurWarehouse
                            val slg = slgText.toIntOrNull() ?: product.stockSiliguriDepot
                            onSave(kgp, kol, bas, dgp, slg)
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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Edit Primary Settlement Banking", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Primary Bank Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = acHolder,
                    onValueChange = { acHolder = it },
                    label = { Text("Account Holder / Beneficiary") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = acNum,
                    onValueChange = { acNum = it },
                    label = { Text("Current Account Number") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it },
                    label = { Text("IFSC Code") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                OutlinedTextField(
                    value = upi,
                    onValueChange = { upi = it },
                    label = { Text("Enterprise UPI VPA") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FlameOrange, unfocusedBorderColor = Slate700, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(24.dp))
                    Text("NPCI Penny Drop Verification (₹1.00)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "A live ₹1.00 IMPS penny test will verify beneficiary title match and automated settlement authorization for $bankName.",
                    color = Slate400,
                    fontSize = 12.sp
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

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Close", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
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
fun SimulateAnomalyAlertDialog(
    onDismiss: () -> Unit,
    onSimulate: (String, String, String, String) -> Unit
) {
    val presets = listOf(
        Triple("Raw Resin Silo #2 Threshold Low", "CPVC K-67 Suspension blend down to 14% (1.8 Tons). Automated supplier purchase order suggested.", "CRITICAL" to "Silo #2 (CPVC)"),
        Triple("Extruder Barrel #3 Melt Temp Spike", "Extruder Barrel 3 zone 4 heating element reached 204.5°C (+8.5°C above SDR standard limit).", "CRITICAL" to "Extrusion Line #3"),
        Triple("Line #1 Planetary Cutter Blade Wear", "Vibration sensor detected 18% micro-eccentricity on rotary carbide blade.", "WARNING" to "Extrusion Line #1")
    )
    var selectedPresetIndex by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Simulate Sensor Anomaly", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                presets.forEachIndexed { index, preset ->
                    val isSel = selectedPresetIndex == index
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) Slate800 else Slate850)
                            .clickable { selectedPresetIndex = index }
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(preset.first, color = if (isSel) Color.White else Slate400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Target: ${preset.third.second}", color = Slate400, fontSize = 10.sp)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
                        Text("Fire Alert", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
