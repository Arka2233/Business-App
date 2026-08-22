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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.model.CustomerOrder
import com.example.data.model.PipeProduct
import com.example.data.model.SalesInvoice
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.components.PaymentSuccessInvoiceDialog
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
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
fun CustomerStoreScreen(
    viewModel: KarmakarViewModel,
    onOrderPlaced: (CustomerOrder) -> Unit
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val cart by viewModel.customerCart.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showCartSheet by remember { mutableStateOf(false) }

    // Direct Buy Now and Payment states
    var directBuyProduct by remember { mutableStateOf<PipeProduct?>(null) }
    var directBuyQuantity by remember { mutableIntStateOf(10) }
    var directBuyLength by remember { mutableDoubleStateOf(6.0) }

    var showCartPaymentModal by remember { mutableStateOf(false) }
    var completedInvoiceForDialog by remember { mutableStateOf<SalesInvoice?>(null) }

    val categories = listOf("All", "CPVC Plumbing", "HDPE Industrial", "UPVC SWR", "PPR Industrial", "Corrugated Drainage")
    val filteredProducts = products.filter {
        (selectedCategory == "All" || it.category.contains(selectedCategory, ignoreCase = true)) &&
                (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery, ignoreCase = true))
    }

    val totalCartItemsCount = cart.sumOf { it.quantityPieces }
    val cartSubtotal = cart.sumOf { it.itemTotal }
    val taxGst = cartSubtotal * 0.18 // 18% GST for HSN 3917
    val freight = if (cart.isNotEmpty()) 6500.0 else 0.0 // Heavy commercial truck trailer transit
    val cartGrandTotal = if (cart.isNotEmpty()) cartSubtotal + taxGst + freight else 0.0

    Scaffold(
        containerColor = Slate950,
        bottomBar = {
            if (cart.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate900)
                        .border(1.dp, Slate800)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$totalCartItemsCount Pipes in Cart",
                                color = Slate400,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = "₹ ${String.format(Locale.getDefault(), "%,.0f", cartGrandTotal)}",
                                color = FactoryEmerald,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Button(
                            onClick = { showCartSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("view_cart_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                Text("Review & Checkout", fontWeight = FontWeight.Bold)
                            }
                        }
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
            contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "DIRECT FACTORY PROCUREMENT",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Industrial Pipe Store & Buy Now",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Instant 1-Click Buy Now with UPI/Cards/NetBanking & Automated PDF Invoice",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search pipe specifications (e.g. 200mm HDPE, PN 16)...", color = Slate400, fontSize = 12.5.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FlameOrange) },
                    modifier = Modifier.fillMaxWidth(),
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

            // Categories
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val isSel = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSel) FlameOrange else Slate900)
                                .border(1.dp, if (isSel) FlameOrange else Slate800, RoundedCornerShape(20.dp))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSel) Color.White else Slate400,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Product Cards with Buy Now & Add to Cart
            items(filteredProducts) { product ->
                StoreProductCard(
                    product = product,
                    onAddToCart = { qty, len ->
                        viewModel.addToCustomerCart(product, qty, len)
                        Toast.makeText(context, "Added $qty pcs to cart", Toast.LENGTH_SHORT).show()
                    },
                    onBuyNow = { qty, len ->
                        directBuyProduct = product
                        directBuyQuantity = qty
                        directBuyLength = len
                    }
                )
            }
        }
    }

    // Cart Bottom Sheet
    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            containerColor = Slate900,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Order Cart (${cart.size} SKUs)",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Clear All",
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            viewModel.clearCustomerCart()
                            showCartSheet = false
                        }
                    )
                }

                // Cart items list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cart.mapIndexed { idx, it -> Pair(idx, it) }) { (idx, item) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate850)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.product.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${item.quantityPieces} pcs x ${item.customLengthMeters}m @ ₹${item.product.pricePerMeter}/m", color = Slate400, fontSize = 10.5.sp)
                                Text("₹ ${String.format(Locale.getDefault(), "%,.0f", item.itemTotal)}", color = FlameOrange, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.updateCustomerCartQty(idx, item.quantityPieces - 1) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                                }
                                Text("${item.quantityPieces}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.updateCustomerCartQty(idx, item.quantityPieces + 1) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // Price Summary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate850)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaxLedgerRow("Pipes Subtotal", "₹ ${String.format(Locale.getDefault(), "%,.2f", cartSubtotal)}")
                    TaxLedgerRow("GST (18% - HSN 3917)", "₹ ${String.format(Locale.getDefault(), "%,.2f", taxGst)}", PrecisionCyan)
                    TaxLedgerRow("Heavy Flatbed Trailer Freight", "₹ ${String.format(Locale.getDefault(), "%,.2f", freight)}")
                    HorizontalDivider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Order Grand Total", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Text(
                            "₹ ${String.format(Locale.getDefault(), "%,.2f", cartGrandTotal)}",
                            color = FactoryEmerald,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Button(
                    onClick = {
                        showCartSheet = false
                        showCartPaymentModal = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black)
                        Text("Proceed to Secure Payment Gateway", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }

    // Direct Buy Now Payment Gateway Modal
    directBuyProduct?.let { product ->
        val rawSub = directBuyQuantity * directBuyLength * product.pricePerMeter
        val tax = rawSub * 0.18
        val freightVal = if (rawSub > 20000) 4500.0 else 2500.0
        val grand = rawSub + tax + freightVal

        PaymentGatewayDialog(
            title = "Instant Buy Now • ${product.name}",
            itemSummary = "$directBuyQuantity pcs x ${product.name} (${directBuyLength}m @ ₹${product.pricePerMeter}/m)",
            subtotal = rawSub,
            taxAmount = tax,
            freightAmount = freightVal,
            grandTotal = grand,
            initialCustomerName = currentUser?.fullName ?: "L&T Metro Infrastructure",
            initialCustomerEmail = currentUser?.email ?: "sarkararka8@gmail.com",
            initialCustomerPhone = "+91 98321 00412",
            initialCustomerGstin = "19AABCK9902J1ZX",
            initialDeliveryAddress = "Site Pier 142, Metro Line 6 Extension, Sector V, Salt Lake, Kolkata",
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
                ) { inv ->
                    directBuyProduct = null
                    completedInvoiceForDialog = inv
                }
            }
        )
    }

    // Cart Checkout Payment Gateway Modal
    if (showCartPaymentModal && cart.isNotEmpty()) {
        val summary = cart.joinToString(", ") { "${it.quantityPieces} pcs x ${it.product.name} (${it.customLengthMeters}m)" }
        PaymentGatewayDialog(
            title = "Direct Store Checkout • ${cart.size} SKUs",
            itemSummary = summary,
            subtotal = cartSubtotal,
            taxAmount = taxGst,
            freightAmount = freight,
            grandTotal = cartGrandTotal,
            initialCustomerName = currentUser?.fullName ?: "L&T Metro Infrastructure",
            initialCustomerEmail = currentUser?.email ?: "sarkararka8@gmail.com",
            initialCustomerPhone = "+91 98321 00412",
            initialCustomerGstin = "19AABCK9902J1ZX",
            initialDeliveryAddress = "Site Pier 142, Metro Line 6 Extension, Sector V, Salt Lake, Kolkata",
            onDismiss = { showCartPaymentModal = false },
            onPaymentConfirmed = { method, txnRef, name, email, phone, gstin, address ->
                viewModel.placeCustomerOrder(
                    paymentMethod = "$method (Txn: $txnRef)",
                    destinationAddress = address,
                    customerName = name,
                    phone = phone,
                    email = email
                ) { createdOrder ->
                    showCartPaymentModal = false
                    val generatedInv = SalesInvoice(
                        invoiceNumber = "INV-KE-2026-${(2000..9999).random()}",
                        orderId = createdOrder.orderId,
                        customerName = createdOrder.customerName,
                        customerGstin = gstin,
                        billingAddress = address,
                        branchName = "Kharagpur Main Extrusion Plant",
                        itemsJson = createdOrder.itemsSummary,
                        subtotal = createdOrder.subtotal,
                        cgstAmount = createdOrder.taxAmountGst / 2,
                        sgstAmount = createdOrder.taxAmountGst / 2,
                        igstAmount = 0.0,
                        totalTaxAmount = createdOrder.taxAmountGst,
                        freightAmount = createdOrder.freightCharges,
                        grandTotal = createdOrder.totalAmount,
                        paymentMode = "$method (Txn: $txnRef)",
                        issuedBy = "E-Commerce Gateway - Karmakar Enterprise",
                        qrVerificationCode = "KE-ONLINE-VERIFIED-GST"
                    )
                    completedInvoiceForDialog = generatedInv
                    onOrderPlaced(createdOrder)
                }
            }
        )
    }

    // Success Invoice Dialog with PDF & Email
    completedInvoiceForDialog?.let { invoice ->
        PaymentSuccessInvoiceDialog(
            invoice = invoice,
            onDismiss = { completedInvoiceForDialog = null },
            onDownloadPdf = { inv ->
                viewModel.exportInvoice(context, inv)
            },
            onSendEmail = { inv, email ->
                viewModel.emailInvoiceToCustomer(context, inv, email)
            },
            onViewInvoices = {
                completedInvoiceForDialog = null
            }
        )
    }
}

@Composable
fun StoreProductCard(
    product: PipeProduct,
    onAddToCart: (Int, Double) -> Unit,
    onBuyNow: (Int, Double) -> Unit
) {
    var quantity by remember { mutableIntStateOf(10) }
    var selectedLength by remember { mutableDoubleStateOf(product.standardLengthMeters) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Category: ${product.category} • ${product.standardCode}", color = Slate400, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("₹ ${product.pricePerMeter}/m", color = FlameOrange, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("In Stock: ${product.totalStock} pcs", color = FactoryEmerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Specs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Slate850)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Outer Ø: ${product.diameterMm} mm", color = PrecisionCyan, fontSize = 11.sp)
                Text("Pressure: ${product.pressureClass}", color = Color.White, fontSize = 11.sp)
                Text("Wall: ${product.wallThicknessMm} mm", color = Slate400, fontSize = 11.sp)
            }

            // Order Controls: Quantity + Add to Cart + Buy Now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate850)
                        .padding(horizontal = 4.dp)
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                    }
                    Text("$quantity pcs", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                    IconButton(onClick = { quantity++ }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Add to Cart Button
                    OutlinedButton(
                        onClick = { onAddToCart(quantity, selectedLength) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(PrecisionCyan))
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    // Buy Now Button
                    Button(
                        onClick = { onBuyNow(quantity, selectedLength) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("store_buy_now_btn_${product.id}")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Buy Now (₹${(quantity * selectedLength * product.pricePerMeter).toInt()})", fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
