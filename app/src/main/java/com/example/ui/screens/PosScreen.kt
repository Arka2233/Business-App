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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
import com.example.data.model.PipeProduct
import com.example.data.model.SalesInvoice
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.components.PaymentSuccessInvoiceDialog
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IndianSaffron
import com.example.ui.theme.PrecisionCyan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.KarmakarViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: KarmakarViewModel,
    onViewInvoices: () -> Unit
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val cart by viewModel.posCart.collectAsState()
    val customerName by viewModel.posCustomerName.collectAsState()
    val customerGstin by viewModel.posCustomerGstin.collectAsState()
    val customerEmail by viewModel.posCustomerEmail.collectAsState()
    val customerPhone by viewModel.posCustomerPhone.collectAsState()
    val deliveryAddress by viewModel.posDeliveryAddress.collectAsState()
    val discountPercent by viewModel.posDiscountPercent.collectAsState()
    val posBranch by viewModel.posBranch.collectAsState()
    val bankingDetails by viewModel.enterpriseBankingDetails.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    // Direct Buy Now and Payment Gateway Dialog states
    var directBuyProduct by remember { mutableStateOf<PipeProduct?>(null) }
    var directBuyQuantity by remember { mutableIntStateOf(10) }
    var directBuyLength by remember { mutableDoubleStateOf(6.0) }

    var showCartPaymentGateway by remember { mutableStateOf(false) }
    var generatedInvoiceForSuccess by remember { mutableStateOf<SalesInvoice?>(null) }

    val categories = listOf("All", "CPVC", "HDPE", "UPVC", "PPR", "Corrugated")
    val filteredProducts = products.filter {
        (selectedCategory == "All" || it.category.contains(selectedCategory, ignoreCase = true)) &&
                (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery, ignoreCase = true))
    }

    // Calculations for Cart
    val rawSubtotal = cart.sumOf { it.itemTotal }
    val discountAmount = rawSubtotal * (discountPercent / 100.0)
    val taxableAmount = rawSubtotal - discountAmount
    val cgst = taxableAmount * 0.09 // 9%
    val sgst = taxableAmount * 0.09 // 9%
    val totalTax = cgst + sgst // 18% GST for HSN 3917
    val freight = if (cart.isNotEmpty()) 1500.0 else 0.0
    val grandTotal = if (cart.isNotEmpty()) taxableAmount + totalTax + freight else 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Main Left Column: Pipe Product Catalog Selector with Buy Now buttons
            LazyColumn(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "POINT OF SALE & INSTANT CHECKOUT",
                            color = FlameOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Sales Desk & Pipe Counter",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Branch: $posBranch • Direct Buy Now with Payment Gateway & Automated Invoicing",
                            color = Slate400,
                            fontSize = 11.5.sp
                        )
                    }
                }

                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filter pipes by name/SKU (e.g. 110mm CPVC, PN 16)...", color = Slate400, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FlameOrange) },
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
                }

                // Category Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            val isSel = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSel) FlameOrange else Slate900)
                                    .border(1.dp, if (isSel) FlameOrange else Slate800, RoundedCornerShape(16.dp))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSel) Color.White else Slate400,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Product Items List with Buy Now & Add options
                items(filteredProducts) { product ->
                    PosProductItem(
                        product = product,
                        onAddToCart = { qty, len ->
                            viewModel.addToPosCart(product, qty, len)
                            Toast.makeText(context, "Added $qty pcs of ${product.name} to Cart", Toast.LENGTH_SHORT).show()
                        },
                        onBuyNow = { qty, len ->
                            directBuyProduct = product
                            directBuyQuantity = qty
                            directBuyLength = len
                        }
                    )
                }
            }

            // Right Column: Cart & Tax Calculation Ledger & Payment Gateway trigger
            Card(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxSize()
                    .padding(end = 12.dp, top = 16.dp, bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Cart Header & Customer Inputs
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Current Bill (${cart.size} items)",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (cart.isNotEmpty()) {
                                Text(
                                    text = "Clear All",
                                    color = Color(0xFFEF4444),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { viewModel.clearPosCart() }
                                )
                            }
                        }

                        // Customer Details
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { viewModel.setPosCustomerDetails(it, customerGstin, customerEmail, customerPhone, deliveryAddress) },
                            label = { Text("Customer / Contractor Name", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrecisionCyan,
                                unfocusedBorderColor = Slate800,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = customerEmail,
                                onValueChange = { viewModel.setPosCustomerDetails(customerName, customerGstin, it, customerPhone, deliveryAddress) },
                                label = { Text("Email (for Invoice)", fontSize = 10.5.sp) },
                                modifier = Modifier.weight(1.2f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrecisionCyan,
                                    unfocusedBorderColor = Slate800,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = customerGstin,
                                onValueChange = { viewModel.setPosCustomerDetails(customerName, it, customerEmail, customerPhone, deliveryAddress) },
                                label = { Text("GSTIN", fontSize = 10.5.sp) },
                                modifier = Modifier.weight(0.8f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrecisionCyan,
                                    unfocusedBorderColor = Slate800,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        }

                        HorizontalDivider(color = Slate800, thickness = 1.dp)
                    }

                    // Cart Items Scroll Area
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (cart.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Slate700, modifier = Modifier.size(32.dp))
                                        Text(
                                            text = "Cart is empty.\nTap '+ Add' or '⚡ Buy Now' on any pipe on the left.",
                                            color = Slate400,
                                            fontSize = 11.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            items(cart.mapIndexed { i, c -> Pair(i, c) }) { (idx, item) ->
                                PosCartItemRow(
                                    item = item,
                                    onIncrease = { viewModel.updatePosCartItemQuantity(idx, item.quantityPieces + 1) },
                                    onDecrease = { viewModel.updatePosCartItemQuantity(idx, item.quantityPieces - 1) },
                                    onDelete = { viewModel.updatePosCartItemQuantity(idx, 0) }
                                )
                            }
                        }
                    }

                    // Automated GST & Tax Calculations Ledger
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Slate850)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TaxLedgerRow("Subtotal", "₹ ${String.format(Locale.getDefault(), "%,.1f", rawSubtotal)}")
                        if (discountPercent > 0) {
                            TaxLedgerRow("Discount ($discountPercent%)", "- ₹ ${String.format(Locale.getDefault(), "%,.1f", discountAmount)}", FlameOrange)
                        }
                        TaxLedgerRow("CGST (9% - HSN 3917)", "₹ ${String.format(Locale.getDefault(), "%,.1f", cgst)}", PrecisionCyan)
                        TaxLedgerRow("SGST (9% - HSN 3917)", "₹ ${String.format(Locale.getDefault(), "%,.1f", sgst)}", PrecisionCyan)
                        TaxLedgerRow("Local Freight", "₹ ${String.format(Locale.getDefault(), "%,.1f", freight)}", Slate400)

                        HorizontalDivider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grand Total", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = "₹ ${String.format(Locale.getDefault(), "%,.0f", grandTotal)}",
                                color = FactoryEmerald,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Complete Sale Button -> Triggers Payment Gateway
                        Button(
                            onClick = {
                                if (cart.isNotEmpty()) {
                                    showCartPaymentGateway = true
                                }
                            },
                            enabled = cart.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("complete_pos_sale_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FactoryEmerald,
                                disabledContainerColor = Slate800
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Text("Proceed to Payment Gateway", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Direct Single-Product "Buy Now" Payment Gateway Modal
    directBuyProduct?.let { product ->
        val itemRawSubtotal = directBuyQuantity * directBuyLength * product.pricePerMeter
        val itemTax = itemRawSubtotal * 0.18
        val itemFreight = if (itemRawSubtotal > 15000) 1500.0 else 800.0
        val itemGrandTotal = itemRawSubtotal + itemTax + itemFreight

        PaymentGatewayDialog(
            title = "Instant Buy Now • ${product.name}",
            itemSummary = "$directBuyQuantity pcs x ${product.name} (${directBuyLength}m length @ ₹${product.pricePerMeter}/m)",
            subtotal = itemRawSubtotal,
            taxAmount = itemTax,
            freightAmount = itemFreight,
            grandTotal = itemGrandTotal,
            initialCustomerName = customerName.ifBlank { "L&T Metro Infrastructure" },
            initialCustomerEmail = customerEmail.ifBlank { "sarkararka8@gmail.com" },
            initialCustomerPhone = customerPhone.ifBlank { "+91 98321 00412" },
            initialCustomerGstin = customerGstin.ifBlank { "19AABCK9902J1ZX" },
            initialDeliveryAddress = deliveryAddress,
            bankingDetails = bankingDetails,
            onDismiss = { directBuyProduct = null },
            onPaymentConfirmed = { method, txnRef, name, email, phone, gstin, address ->
                viewModel.processDirectBuyNow(
                    product = product,
                    pieces = directBuyQuantity,
                    lengthMeters = directBuyLength,
                    customerName = name,
                    customerGstin = gstin,
                    customerEmail = email,
                    customerPhone = phone,
                    deliveryAddress = address,
                    paymentMode = method,
                    transactionRef = txnRef
                ) { generatedInvoice ->
                    directBuyProduct = null
                    generatedInvoiceForSuccess = generatedInvoice
                }
            }
        )
    }

    // Cart Checkout Payment Gateway Modal
    if (showCartPaymentGateway && cart.isNotEmpty()) {
        val itemsSummary = cart.joinToString(", ") { "${it.quantityPieces} pcs x ${it.product.name} (${it.customLengthMeters}m)" }
        PaymentGatewayDialog(
            title = "POS Counter Checkout • ${cart.size} SKUs",
            itemSummary = itemsSummary,
            subtotal = taxableAmount,
            taxAmount = totalTax,
            freightAmount = freight,
            grandTotal = grandTotal,
            initialCustomerName = customerName.ifBlank { "Direct POS Customer" },
            initialCustomerEmail = customerEmail.ifBlank { "sarkararka8@gmail.com" },
            initialCustomerPhone = customerPhone.ifBlank { "+91 98321 00412" },
            initialCustomerGstin = customerGstin.ifBlank { "19AABCK9902J1ZX" },
            initialDeliveryAddress = deliveryAddress,
            bankingDetails = bankingDetails,
            onDismiss = { showCartPaymentGateway = false },
            onPaymentConfirmed = { method, txnRef, name, email, phone, gstin, address ->
                viewModel.checkoutPos(
                    paymentMode = method,
                    transactionRef = txnRef,
                    customerName = name,
                    customerGstin = gstin,
                    customerEmail = email,
                    customerPhone = phone,
                    deliveryAddress = address,
                    context = context
                ) { generatedInvoice ->
                    showCartPaymentGateway = false
                    generatedInvoiceForSuccess = generatedInvoice
                }
            }
        )
    }

    // Post-Payment Invoice Success Dialog with PDF Download and Email Dispatch
    generatedInvoiceForSuccess?.let { invoice ->
        PaymentSuccessInvoiceDialog(
            invoice = invoice,
            onDismiss = { generatedInvoiceForSuccess = null },
            onDownloadPdf = { inv ->
                viewModel.exportInvoice(context, inv)
            },
            onSendEmail = { inv, recipientEmail ->
                viewModel.emailInvoiceToCustomer(context, inv, recipientEmail)
            },
            onViewInvoices = {
                generatedInvoiceForSuccess = null
                onViewInvoices()
            }
        )
    }
}

@Composable
fun PosProductItem(
    product: PipeProduct,
    onAddToCart: (Int, Double) -> Unit,
    onBuyNow: (Int, Double) -> Unit
) {
    var quantity by remember { mutableIntStateOf(10) }
    var length by remember { mutableDoubleStateOf(product.standardLengthMeters) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text("Ø${product.diameterMm}mm • Class: ${product.pressureClass} • Wall: ${product.wallThicknessMm}mm", color = Slate400, fontSize = 10.5.sp)
                    Text("Stock: ${product.totalStock} pcs • ${product.category}", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("₹ ${product.pricePerMeter}/m", color = FlameOrange, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text("Std: ${product.standardLengthMeters}m", color = Slate400, fontSize = 10.sp)
                }
            }

            // Interactive Controls: Quantity stepper & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate850)
                        .padding(horizontal = 4.dp)
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = Slate400, modifier = Modifier.size(14.dp))
                    }
                    Text("$quantity pcs", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                    IconButton(onClick = { quantity++ }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                    }
                }

                // Action Buttons: "+ Add" and "⚡ Buy Now"
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onAddToCart(quantity, length) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(PrecisionCyan))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onBuyNow(quantity, length) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("pos_buy_now_btn_${product.id}")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Buy Now", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun PosCartItemRow(
    item: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Slate850)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Text("${item.quantityPieces} pcs x ${item.customLengthMeters}m @ ₹${item.product.pricePerMeter}/m", color = Slate400, fontSize = 10.sp)
            Text("Total: ₹ ${String.format(Locale.getDefault(), "%,.0f", item.itemTotal)}", color = FlameOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = Slate400, modifier = Modifier.size(14.dp))
            }
            Text("${item.quantityPieces}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
            IconButton(onClick = onIncrease, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun TaxLedgerRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Slate400, fontSize = 11.sp)
        Text(value, color = valueColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
