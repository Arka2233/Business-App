package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Permission
import com.example.data.model.PipeProduct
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: KarmakarViewModel
) {
    val products by viewModel.products.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedBranch by viewModel.selectedBranch.collectAsState()
    val canManageProducts = viewModel.hasPermission(Permission.MANAGE_PRODUCTS)
    val canManageStock = viewModel.hasPermission(Permission.MANAGE_STOCK)

    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingPriceProduct by remember { mutableStateOf<PipeProduct?>(null) }
    var editingStockProduct by remember { mutableStateOf<PipeProduct?>(null) }

    val categories = listOf("All", "CPVC Plumbing", "HDPE Industrial", "UPVC SWR Drainage", "PPR Industrial", "Corrugated Drainage", "Galvanized Steel")
    val branches = listOf("All Branches", "Kharagpur Main Extrusion Plant", "Kolkata North Distribution Hub", "Basirhat Hub", "Durgapur Industrial Warehouse", "Siliguri & North-East Depot")

    val filteredProducts = products.filter { product ->
        val matchesCategory = (selectedCategory == "All") || product.category.contains(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.sku.contains(searchQuery, ignoreCase = true) ||
                product.category.contains(searchQuery, ignoreCase = true) ||
                "${product.diameterMm}mm".contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Scaffold(
        containerColor = Slate950,
        floatingActionButton = {
            if (canManageProducts) {
                FloatingActionButton(
                    onClick = { showAddProductDialog = true },
                    containerColor = FlameOrange,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_new_pipe_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add SKU")
                        Text("Add Pipe SKU", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Screen Header
            item {
                Column {
                    Text(
                        text = "MULTI-BRANCH INVENTORY & CATALOG",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Pipe Stock & Price Management",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Real-time stock across Kharagpur, Kolkata, Durgapur, and Siliguri Hubs",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search by Pipe name, SKU, diameter (e.g. 110mm, HDPE)...", color = Slate400, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FlameOrange) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_search_bar"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate800,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Category Chips Row
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) FlameOrange else Slate900)
                                .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(20.dp))
                                .clickable { viewModel.setSelectedCategory(cat) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.White else Slate400,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Branch Tab Selector
            item {
                ScrollableTabRow(
                    selectedTabIndex = branches.indexOf(selectedBranch).coerceAtLeast(0),
                    containerColor = Slate900,
                    contentColor = PrecisionCyan,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        val index = branches.indexOf(selectedBranch).coerceAtLeast(0)
                        if (index < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[index]),
                                color = PrecisionCyan,
                                height = 2.5.dp
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Slate800, RoundedCornerShape(10.dp))
                ) {
                    branches.forEach { b ->
                        Tab(
                            selected = selectedBranch == b,
                            onClick = { viewModel.setSelectedBranch(b) },
                            text = {
                                Text(
                                    text = if (b == "All Branches") "All Hubs" else b.substringBefore(" "),
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedBranch == b) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            // Product Cards List
            items(filteredProducts) { product ->
                PipeProductCard(
                    product = product,
                    selectedBranch = selectedBranch,
                    canManagePrices = canManageProducts,
                    canManageStock = canManageStock,
                    onEditPrice = { editingPriceProduct = product },
                    onEditStock = { editingStockProduct = product }
                )
            }
        }
    }

    // Edit Price Dialog
    editingPriceProduct?.let { p ->
        EditPriceDialog(
            product = p,
            onDismiss = { editingPriceProduct = null },
            onSave = { newPrice ->
                viewModel.updateProductPrice(p.id, newPrice)
                editingPriceProduct = null
            }
        )
    }

    // Edit Stock Dialog
    editingStockProduct?.let { p ->
        EditStockDialog(
            product = p,
            onDismiss = { editingStockProduct = null },
            onSave = { kharagpur, kolkata, basirhat, durgapur, siliguri ->
                viewModel.updateProductStock(p.id, kharagpur, kolkata, basirhat, durgapur, siliguri)
                editingStockProduct = null
            }
        )
    }

    // Add Product Dialog
    if (showAddProductDialog) {
        AddNewProductDialog(
            onDismiss = { showAddProductDialog = false },
            onSave = { product ->
                viewModel.createNewProduct(product)
                showAddProductDialog = false
            }
        )
    }
}

@Composable
fun PipeProductCard(
    product: PipeProduct,
    selectedBranch: String,
    canManagePrices: Boolean,
    canManageStock: Boolean,
    onEditPrice: () -> Unit,
    onEditStock: () -> Unit
) {
    val totalStock = product.totalStock
    val isLowStock = totalStock <= product.reorderThreshold

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(if (isLowStock) WarningAmber.copy(alpha = 0.5f) else Slate800)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Title and SKU Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "SKU: ${product.sku} • ${product.standardCode}",
                        color = Slate400,
                        fontSize = 11.sp
                    )
                }

                // Price Tag
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹ ${product.pricePerMeter}/m",
                        color = FlameOrange,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "₹ ${(product.pricePerMeter * product.standardLengthMeters).toInt()} per ${product.standardLengthMeters}m pc",
                        color = Slate400,
                        fontSize = 10.sp
                    )
                }
            }

            // Specs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Slate850)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Diameter: Ø${product.diameterMm} mm", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Pressure: ${product.pressureClass}", color = Color.White, fontSize = 11.sp)
                Text("Wall: ${product.wallThicknessMm} mm", color = Slate400, fontSize = 11.sp)
            }

            // Multi-Branch Stock Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate950)
                    .border(1.dp, Slate800, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "BRANCH STOCK DISTRIBUTION",
                    color = Slate400,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BranchStockItem("Kharagpur", product.stockKharagpurMain)
                    BranchStockItem("Kolkata", product.stockKolkataHub)
                    BranchStockItem("Basirhat", product.stockBasirhatHub)
                    BranchStockItem("Durgapur", product.stockDurgapurWarehouse)
                    BranchStockItem("Siliguri", product.stockSiliguriDepot)
                }

                Divider(color = Slate800, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total System Stock: $totalStock pcs (${(totalStock * product.standardLengthMeters).toInt()}m)",
                        color = if (isLowStock) WarningAmber else FactoryEmerald,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isLowStock) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(WarningAmber.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("REORDER LEVEL", color = WarningAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Admin Control Actions Row
            if (canManagePrices || canManageStock) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canManagePrices) {
                        OutlinedButton(
                            onClick = onEditPrice,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FlameOrange)
                        ) {
                            Icon(Icons.Default.CurrencyRupee, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Update Price", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (canManageStock) {
                        Button(
                            onClick = onEditStock,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Adjust Stock", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BranchStockItem(branch: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(branch.substringBefore(" "), color = Slate400, fontSize = 9.sp)
        Text("$count", color = if (count < 50) DangerCrimson else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EditPriceDialog(
    product: PipeProduct,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var priceInput by remember { mutableStateOf(product.pricePerMeter.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Update Base Price: ${product.name}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Current Price: ₹${product.pricePerMeter} / meter",
                    color = Slate400,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text("New Unit Price (₹ / meter)") },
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
                            val newPrice = priceInput.toDoubleOrNull() ?: product.pricePerMeter
                            onSave(newPrice)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply Price Change", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditStockDialog(
    product: PipeProduct,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int, Int) -> Unit
) {
    var kharagpurInput by remember { mutableStateOf(product.stockKharagpurMain.toString()) }
    var kolkataInput by remember { mutableStateOf(product.stockKolkataHub.toString()) }
    var basirhatInput by remember { mutableStateOf(product.stockBasirhatHub.toString()) }
    var durgapurInput by remember { mutableStateOf(product.stockDurgapurWarehouse.toString()) }
    var siliguriInput by remember { mutableStateOf(product.stockSiliguriDepot.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Adjust Multi-Branch Stock: ${product.name}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kharagpurInput,
                        onValueChange = { kharagpurInput = it },
                        label = { Text("Kharagpur") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = kolkataInput,
                        onValueChange = { kolkataInput = it },
                        label = { Text("Kolkata Hub") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basirhatInput,
                        onValueChange = { basirhatInput = it },
                        label = { Text("Basirhat Hub") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = durgapurInput,
                        onValueChange = { durgapurInput = it },
                        label = { Text("Durgapur Wh.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = siliguriInput,
                        onValueChange = { siliguriInput = it },
                        label = { Text("Siliguri Depot") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(0.5f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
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
                        onClick = {
                            val kh = kharagpurInput.toIntOrNull() ?: product.stockKharagpurMain
                            val ko = kolkataInput.toIntOrNull() ?: product.stockKolkataHub
                            val ba = basirhatInput.toIntOrNull() ?: product.stockBasirhatHub
                            val du = durgapurInput.toIntOrNull() ?: product.stockDurgapurWarehouse
                            val si = siliguriInput.toIntOrNull() ?: product.stockSiliguriDepot
                            onSave(kh, ko, ba, du, si)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Stocks", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddNewProductDialog(
    onDismiss: () -> Unit,
    onSave: (PipeProduct) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var skuInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("CPVC Plumbing") }
    var diameterInput by remember { mutableStateOf("25") }
    var pressureInput by remember { mutableStateOf("PN 16") }
    var standardInput by remember { mutableStateOf("IS 4984:2016") }
    var wallInput by remember { mutableStateOf("2.5") }
    var priceInput by remember { mutableStateOf("220.0") }
    var lengthInput by remember { mutableStateOf("3.0") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Add New Pipe SKU to Catalog",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Pipe Commercial Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = skuInput,
                        onValueChange = { skuInput = it },
                        label = { Text("SKU Code") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = categoryInput,
                        onValueChange = { categoryInput = it },
                        label = { Text("Category") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = diameterInput,
                        onValueChange = { diameterInput = it },
                        label = { Text("Ø Diameter (mm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Price (₹/m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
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
                        onClick = {
                            val id = "PIPE-${(100..999).random()}"
                            val dia = diameterInput.toIntOrNull() ?: 25
                            val price = priceInput.toDoubleOrNull() ?: 150.0
                            val wall = wallInput.toDoubleOrNull() ?: 2.5
                            val len = lengthInput.toDoubleOrNull() ?: 3.0
                            val product = PipeProduct(
                                id = id,
                                sku = skuInput.ifBlank { "KE-SKU-$dia" },
                                name = nameInput.ifBlank { "Karmakar Pipe $dia mm" },
                                category = categoryInput,
                                diameterMm = dia,
                                pressureClass = pressureInput,
                                standardCode = standardInput,
                                wallThicknessMm = wall,
                                pricePerMeter = price,
                                standardLengthMeters = len,
                                stockKharagpurMain = 500,
                                stockKolkataHub = 200,
                                stockBasirhatHub = 150,
                                stockDurgapurWarehouse = 150,
                                stockSiliguriDepot = 80,
                                reorderThreshold = 150,
                                rawResinBlend = "Polymer Formulation K-67",
                                description = "Industrial Grade Pipe"
                            )
                            onSave(product)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Create Pipe SKU", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
