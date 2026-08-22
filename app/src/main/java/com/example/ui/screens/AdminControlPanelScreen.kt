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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AuditLogEntry
import com.example.data.model.Permission
import com.example.data.model.PipeProduct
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlPanelScreen(
    viewModel: KarmakarViewModel
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val canManageProducts = viewModel.hasPermission(Permission.MANAGE_PRODUCTS)
    val canManageStock = viewModel.hasPermission(Permission.MANAGE_STOCK)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    // Dialog States
    var productToEditPrice by remember { mutableStateOf<PipeProduct?>(null) }
    var productToEditStock by remember { mutableStateOf<PipeProduct?>(null) }
    var showBatchPriceDialog by remember { mutableStateOf(false) }
    var showStockTransferDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Brand Header
            item {
                KarmakarBrandHeader()
            }

            // Header
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ADMIN EXECUTIVE CONTROL PANEL",
                                color = FlameOrange,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Pricing & Multi-Hub Inventory Control",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(FlameOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = FlameOrange)
                        }
                    }
                    Text(
                        text = "Instant price updates, batch adjustments, and cross-branch stock distribution",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Summary Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = "Catalog Valuation",
                        value = CurrencyUtils.formatCompactInr(totalValuation),
                        subtitle = "${products.size} Active SKUs",
                        accentColor = FactoryEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = "Raw Resin Index",
                        value = "₹ 98.50 / kg",
                        subtitle = "HDPE PE-100 Reliance",
                        accentColor = PrecisionCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showBatchPriceDialog = true },
                        modifier = Modifier.weight(1f).testTag("batch_price_adjust_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PriceChange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batch Price Adjust", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showStockTransferDialog = true },
                        modifier = Modifier.weight(1f).testTag("inter_branch_transfer_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hub Stock Transfer", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Search and Filter
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search SKU to edit price or stock (e.g. 110mm, HDPE)...", color = Slate400, fontSize = 12.5.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FlameOrange) },
                    modifier = Modifier.fillMaxWidth().testTag("admin_search_sku_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate800,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) FlameOrange else Slate900)
                                .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(16.dp))
                                .clickable { selectedCategoryFilter = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.White else Slate400,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Product Cards for Admin Adjustment
            items(filteredProducts) { product ->
                AdminProductControlCard(
                    product = product,
                    onQuickPriceEdit = { productToEditPrice = product },
                    onQuickStockEdit = { productToEditStock = product },
                    onDirectPriceStep = { delta ->
                        val newPrice = (product.pricePerMeter + delta).coerceAtLeast(5.0)
                        viewModel.updateProductPrice(product.id, newPrice)
                        Toast.makeText(context, "Price updated to ₹ $newPrice/m", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Recent Audit Log Feed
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
                            Text("Recent Price & Stock Modifications", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("${auditLogs.size} Events", color = Slate400, fontSize = 11.sp)
                    }

                    Divider(color = Slate800, thickness = 1.dp)

                    auditLogs.take(5).forEach { log ->
                        AdminAuditLogRow(log)
                    }
                }
            }
        }
    }

    // Dialogs
    productToEditPrice?.let { p ->
        EditPriceDialog(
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
        EditStockDialog(
            product = p,
            onDismiss = { productToEditStock = null },
            onSave = { kharagpur, kolkata, durgapur, siliguri ->
                viewModel.updateProductStock(p.id, kharagpur, kolkata, durgapur, siliguri)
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
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, color = Slate400, fontSize = 11.sp)
            Text(value, color = accentColor, fontSize = 18.sp, fontWeight = FontWeight.Black)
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
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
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
                Text("Quick Price Adjustment:", color = Slate400, fontSize = 11.sp)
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
                        Text("Custom Price", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                    Text("Kharagpur: ${product.stockKharagpurMain}", color = Color.White, fontSize = 10.5.sp)
                    Text("Kolkata: ${product.stockKolkataHub}", color = Color.White, fontSize = 10.5.sp)
                    Text("Durgapur: ${product.stockDurgapurWarehouse}", color = Color.White, fontSize = 10.5.sp)
                    Text("Siliguri: ${product.stockSiliguriDepot}", color = Color.White, fontSize = 10.5.sp)
                }

                Divider(color = Slate800, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))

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
                        Text("Adjust Hub Stock", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
            Text(log.details, color = Color.White, fontSize = 11.sp)
            Text("${log.actorName} • $dateStr", color = Slate400, fontSize = 9.5.sp)
        }
        StatusBadge(status = if (log.severity == "CRITICAL") "CRITICAL" else "OPTIMAL")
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
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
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
                    fontSize = 11.5.sp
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

                // Preset Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-5.0, -2.0, 3.0, 5.0, 10.0).forEach { p ->
                        OutlinedButton(
                            onClick = { percentageDelta = p },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text(if (p > 0) "+$p%" else "$p%", fontSize = 10.5.sp, color = if (p > 0) FactoryEmerald else DangerCrimson)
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
                        onClick = { onApply(selectedCat, percentageDelta) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply to Catalog", fontWeight = FontWeight.Bold)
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
    val branches = listOf("Kharagpur Main Extrusion Plant", "Kolkata North Distribution Hub", "Durgapur Industrial Warehouse", "Siliguri & North-East Depot")
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    var fromBranch by remember { mutableStateOf(branches[0]) }
    var toBranch by remember { mutableStateOf(branches[1]) }
    var quantityInput by remember { mutableStateOf("50") }

    var prodExpanded by remember { mutableStateOf(false) }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Inter-Hub Stock Transfer",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                // Product selector
                ExposedDropdownMenuBox(
                    expanded = prodExpanded,
                    onExpandedChange = { prodExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedProduct?.name ?: "Select SKU",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Pipe Product") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = prodExpanded) },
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
                        expanded = prodExpanded,
                        onDismissRequest = { prodExpanded = false }
                    ) {
                        products.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} (Total: ${p.totalStock} pcs)") },
                                onClick = {
                                    selectedProduct = p
                                    prodExpanded = false
                                }
                            )
                        }
                    }
                }

                // From Branch
                ExposedDropdownMenuBox(
                    expanded = fromExpanded,
                    onExpandedChange = { fromExpanded = it }
                ) {
                    OutlinedTextField(
                        value = fromBranch.substringBefore(" "),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("From Hub") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fromExpanded) },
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
                        expanded = fromExpanded,
                        onDismissRequest = { fromExpanded = false }
                    ) {
                        branches.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b) },
                                onClick = {
                                    fromBranch = b
                                    fromExpanded = false
                                }
                            )
                        }
                    }
                }

                // To Branch
                ExposedDropdownMenuBox(
                    expanded = toExpanded,
                    onExpandedChange = { toExpanded = it }
                ) {
                    OutlinedTextField(
                        value = toBranch.substringBefore(" "),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("To Destination Hub") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toExpanded) },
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
                        expanded = toExpanded,
                        onDismissRequest = { toExpanded = false }
                    ) {
                        branches.filter { it != fromBranch }.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b) },
                                onClick = {
                                    toBranch = b
                                    toExpanded = false
                                }
                            )
                        }
                    }
                }

                // Quantity
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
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
                            val qty = quantityInput.toIntOrNull() ?: 0
                            val prod = selectedProduct
                            if (prod != null && qty > 0) {
                                onTransfer(prod.id, fromBranch, toBranch, qty)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Transfer Stock", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
