package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.EnterpriseBankingDetails
import com.example.data.model.SalesInvoice
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IndianEmerald
import com.example.ui.theme.IndianSaffron
import com.example.ui.theme.PrecisionCyan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.utils.CurrencyUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PaymentCategory(val label: String, val iconName: String) {
    UPI_QR("UPI / QR App", "qr"),
    CARD("Cards (Debit/Credit)", "card"),
    NET_BANKING("NetBanking", "bank"),
    NEFT_IMPS("NEFT / RTGS", "transfer"),
    CREDIT_COD("30-Day B2B Credit", "cash")
}

@Composable
fun PaymentGatewayDialog(
    title: String = "Karmakar Secure Payment Gateway",
    itemSummary: String,
    subtotal: Double,
    taxAmount: Double,
    freightAmount: Double,
    grandTotal: Double,
    initialCustomerName: String = "L&T Metro Infrastructure",
    initialCustomerEmail: String = "sarkararka8@gmail.com",
    initialCustomerPhone: String = "+91 98321 00412",
    initialCustomerGstin: String = "19AABCK9902J1ZX",
    initialDeliveryAddress: String = "Site Pier 142, Metro Line 6 Extension, Sector V, Salt Lake, Kolkata",
    bankingDetails: EnterpriseBankingDetails? = null,
    onDismiss: () -> Unit,
    onPaymentConfirmed: (
        method: String,
        txnRef: String,
        name: String,
        email: String,
        phone: String,
        gstin: String,
        address: String
    ) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val bankInfo = bankingDetails ?: EnterpriseBankingDetails()

    var selectedTab by remember { mutableStateOf(PaymentCategory.UPI_QR) }
    var customerName by remember { mutableStateOf(initialCustomerName) }
    var customerEmail by remember { mutableStateOf(initialCustomerEmail) }
    var customerPhone by remember { mutableStateOf(initialCustomerPhone) }
    var customerGstin by remember { mutableStateOf(initialCustomerGstin) }
    var deliveryAddress by remember { mutableStateOf(initialDeliveryAddress) }

    // UPI States
    var selectedUpiApp by remember { mutableStateOf("Google Pay (GPay)") }
    var upiUtrRef by remember { mutableStateOf("UTR-${(100000000000L..999999999999L).random()}") }

    // Card States
    var cardNumber by remember { mutableStateOf("4532 8901 2289 4012") }
    var cardExpiry by remember { mutableStateOf("09/29") }
    var cardCvv by remember { mutableStateOf("884") }
    var cardHolder by remember { mutableStateOf(initialCustomerName.ifBlank { "ARKA SARKAR" }) }
    var selectedCardType by remember { mutableStateOf("RuPay Corporate") }

    // NetBanking State
    var selectedBank by remember { mutableStateOf("State Bank of India (Corporate)") }
    var netBankingUserId by remember { mutableStateOf("CORP-LNT-7821") }

    // Processing State
    var isProcessing by remember { mutableStateOf(false) }
    var processingStepText by remember { mutableStateOf("Initiating Bank Authorization...") }

    Dialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 730.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, Slate700, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Slate900)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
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
                                .background(FlameOrange.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = FlameOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "KARMAKAR ENTERPRISE",
                                    color = IndianSaffron,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "• FULL PAYMENT GATEWAY",
                                    color = FactoryEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    IconButton(
                        onClick = { if (!isProcessing) onDismiss() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate400)
                    }
                }

                if (isProcessing) {
                    // Animated Processing Screen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate950)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = FlameOrange,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(60.dp)
                            )

                            Text(
                                text = processingStepText,
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Grand Total Payable: ₹ ${String.format(Locale.getDefault(), "%,.2f", grandTotal)}\nPlease do not close or navigate away while payment is verifying.",
                                color = Slate400,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "256-Bit SSL Encrypted • RBI & NPCI Compliant Gateway",
                                    color = FactoryEmerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    // Main Payment Form
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Order Breakdown Header Box
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Slate950),
                                shape = RoundedCornerShape(12.dp),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Procurement Items Summary",
                                            color = Slate400,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "HSN 3917 (18% GST)",
                                            color = PrecisionCyan,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Text(
                                        text = itemSummary,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2
                                    )

                                    HorizontalDivider(color = Slate800, modifier = Modifier.padding(vertical = 4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Taxable Subtotal: ₹ ${String.format(Locale.getDefault(), "%,.1f", subtotal)}", color = Slate400, fontSize = 11.sp)
                                        Text("GST (18%): ₹ ${String.format(Locale.getDefault(), "%,.1f", taxAmount)}", color = Slate400, fontSize = 11.sp)
                                        Text("Transit Freight: ₹ ${String.format(Locale.getDefault(), "%,.0f", freightAmount)}", color = Slate400, fontSize = 11.sp)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Grand Total Amount:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "₹ ${String.format(Locale.getDefault(), "%,.2f", grandTotal)}",
                                            color = FactoryEmerald,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }

                        // Customer Details Section
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "CUSTOMER & INVOICE DETAILS",
                                    color = FlameOrange,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customerName,
                                        onValueChange = { customerName = it },
                                        label = { Text("Customer / Contractor Name", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = FlameOrange,
                                            unfocusedBorderColor = Slate700,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = customerPhone,
                                        onValueChange = { customerPhone = it },
                                        label = { Text("Mobile (+91)", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = FlameOrange,
                                            unfocusedBorderColor = Slate700,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customerEmail,
                                        onValueChange = { customerEmail = it },
                                        label = { Text("Email (for PDF Tax Invoice)", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1.3f),
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(16.dp)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrecisionCyan,
                                            unfocusedBorderColor = Slate700,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = customerGstin,
                                        onValueChange = { customerGstin = it },
                                        label = { Text("GSTIN", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrecisionCyan,
                                            unfocusedBorderColor = Slate700,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                }
                            }
                        }

                        // Payment Methods Selector Tabs
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "SELECT FULL PAYMENT MODE",
                                    color = FlameOrange,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(PaymentCategory.values()) { tab ->
                                        val isSel = selectedTab == tab
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSel) FlameOrange else Slate950)
                                                .border(1.dp, if (isSel) FlameOrange else Slate800, RoundedCornerShape(10.dp))
                                                .clickable { selectedTab = tab }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                when (tab) {
                                                    PaymentCategory.UPI_QR -> Icon(Icons.Default.QrCode2, contentDescription = null, tint = if (isSel) Color.White else PrecisionCyan, modifier = Modifier.size(16.dp))
                                                    PaymentCategory.CARD -> Icon(Icons.Default.CreditCard, contentDescription = null, tint = if (isSel) Color.White else PrecisionCyan, modifier = Modifier.size(16.dp))
                                                    PaymentCategory.NET_BANKING -> Icon(Icons.Default.AccountBalance, contentDescription = null, tint = if (isSel) Color.White else PrecisionCyan, modifier = Modifier.size(16.dp))
                                                    PaymentCategory.NEFT_IMPS -> Icon(Icons.Default.Receipt, contentDescription = null, tint = if (isSel) Color.White else PrecisionCyan, modifier = Modifier.size(16.dp))
                                                    PaymentCategory.CREDIT_COD -> Icon(Icons.Default.LocalAtm, contentDescription = null, tint = if (isSel) Color.White else PrecisionCyan, modifier = Modifier.size(16.dp))
                                                }
                                                Text(
                                                    text = tab.label,
                                                    color = if (isSel) Color.White else Slate400,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Payment Details by Tab
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Slate950),
                                shape = RoundedCornerShape(14.dp),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    when (selectedTab) {
                                        PaymentCategory.UPI_QR -> {
                                            // Dynamic QR code preview and 1-click apps
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "UPI & Dynamic Instant QR Code",
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "Instant 1-Click Pay with Google Pay, PhonePe, Paytm or BHIM",
                                                        color = Slate400,
                                                        fontSize = 11.sp
                                                    )

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    // UPI ID Copy
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Slate900)
                                                            .clickable {
                                                                clipboardManager.setText(AnnotatedString(bankInfo.upiId))
                                                                Toast.makeText(context, "UPI ID copied: ${bankInfo.upiId}", Toast.LENGTH_SHORT).show()
                                                            }
                                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text("UPI ID: ${bankInfo.upiId}", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Slate400, modifier = Modifier.size(12.dp))
                                                    }
                                                }

                                                // Dynamic QR Simulation
                                                Box(
                                                    modifier = Modifier
                                                        .size(88.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White)
                                                        .padding(6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Canvas(modifier = Modifier.size(76.dp)) {
                                                        val step = size.width / 9f
                                                        // Corners
                                                        drawRect(Color.Black, Offset(0f, 0f), Size(step * 3, step * 3))
                                                        drawRect(Color.White, Offset(step, step), Size(step, step))
                                                        drawRect(Color.Black, Offset(size.width - step * 3, 0f), Size(step * 3, step * 3))
                                                        drawRect(Color.White, Offset(size.width - step * 2, step), Size(step, step))
                                                        drawRect(Color.Black, Offset(0f, size.height - step * 3), Size(step * 3, step * 3))
                                                        drawRect(Color.White, Offset(step, size.height - step * 2), Size(step, step))
                                                        // Center matrix dots
                                                        drawRect(Color(0xFFEA580C), Offset(step * 4, step * 4), Size(step * 1.2f, step * 1.2f))
                                                        drawRect(Color.Black, Offset(step * 3, step * 1), Size(step, step))
                                                        drawRect(Color.Black, Offset(step * 5, step * 2), Size(step, step))
                                                        drawRect(Color.Black, Offset(step * 4, step * 6), Size(step, step))
                                                        drawRect(Color.Black, Offset(step * 6, step * 5), Size(step, step))
                                                    }
                                                }
                                            }

                                            // Quick 1-click apps
                                            Text("QUICK PAY WITH INSTANT UPI APP:", color = Slate400, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf("GPay", "PhonePe", "Paytm", "BHIM", "Cred").forEach { app ->
                                                    val isSelected = selectedUpiApp.contains(app)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isSelected) Slate800 else Slate900)
                                                            .border(1.dp, if (isSelected) PrecisionCyan else Slate800, RoundedCornerShape(8.dp))
                                                            .clickable { selectedUpiApp = app }
                                                            .padding(vertical = 6.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(app, color = if (isSelected) Color.White else Slate400, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            OutlinedTextField(
                                                value = upiUtrRef,
                                                onValueChange = { upiUtrRef = it },
                                                label = { Text("Bank UTR / UPI Reference No.", fontSize = 11.sp) },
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
                                        }

                                        PaymentCategory.CARD -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Credit / Debit / Corporate RuPay Card",
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    listOf("RuPay", "Visa", "Mastercard").forEach { net ->
                                                        Text(
                                                            text = net,
                                                            color = if (selectedCardType.contains(net)) FlameOrange else Slate400,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(Slate900)
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            OutlinedTextField(
                                                value = cardNumber,
                                                onValueChange = { cardNumber = it },
                                                label = { Text("Card Number (16 Digits)", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = FlameOrange) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = FlameOrange,
                                                    unfocusedBorderColor = Slate800,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                singleLine = true
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = cardExpiry,
                                                    onValueChange = { cardExpiry = it },
                                                    label = { Text("Valid Thru (MM/YY)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = FlameOrange,
                                                        unfocusedBorderColor = Slate800,
                                                        focusedTextColor = Color.White,
                                                        unfocusedTextColor = Color.White
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    singleLine = true
                                                )

                                                OutlinedTextField(
                                                    value = cardCvv,
                                                    onValueChange = { cardCvv = it },
                                                    label = { Text("CVV", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = FlameOrange,
                                                        unfocusedBorderColor = Slate800,
                                                        focusedTextColor = Color.White,
                                                        unfocusedTextColor = Color.White
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    singleLine = true
                                                )
                                            }

                                            OutlinedTextField(
                                                value = cardHolder,
                                                onValueChange = { cardHolder = it },
                                                label = { Text("Cardholder Name (as on card)", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = FlameOrange,
                                                    unfocusedBorderColor = Slate800,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                singleLine = true
                                            )
                                        }

                                        PaymentCategory.NET_BANKING -> {
                                            Text(
                                                text = "Corporate & Retail NetBanking Gateway",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            val banks = listOf(
                                                "State Bank of India (Corporate)",
                                                "HDFC Bank Corporate",
                                                "ICICI Bank Direct",
                                                "Axis Bank Corporate",
                                                "Punjab National Bank",
                                                "Bank of Baroda",
                                                "Kotak Mahindra Bank"
                                            )

                                            banks.forEach { bank ->
                                                val isBankSel = selectedBank == bank
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isBankSel) Slate850 else Slate900)
                                                        .clickable { selectedBank = bank }
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    RadioButton(
                                                        selected = isBankSel,
                                                        onClick = { selectedBank = bank },
                                                        colors = RadioButtonDefaults.colors(selectedColor = FlameOrange)
                                                    )
                                                    Text(bank, color = if (isBankSel) Color.White else Slate400, fontSize = 12.sp)
                                                }
                                            }

                                            OutlinedTextField(
                                                value = netBankingUserId,
                                                onValueChange = { netBankingUserId = it },
                                                label = { Text("NetBanking User / Customer ID", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = FlameOrange,
                                                    unfocusedBorderColor = Slate800,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                singleLine = true
                                            )
                                        }

                                        PaymentCategory.NEFT_IMPS -> {
                                            Text(
                                                text = "Direct Industrial NEFT / RTGS / IMPS",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Slate900)
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text("Beneficiary: ${bankInfo.beneficiaryName}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Account No: ${bankInfo.accountNumber} (${bankInfo.accountType})", color = PrecisionCyan, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace)
                                                Text("IFSC Code: ${bankInfo.ifscCode}", color = Slate400, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                                Text("Bank: ${bankInfo.bankName}, ${bankInfo.branchName}", color = Slate400, fontSize = 11.sp)
                                            }

                                            OutlinedTextField(
                                                value = upiUtrRef,
                                                onValueChange = { upiUtrRef = it },
                                                label = { Text("Enter 16-Digit RTGS/NEFT Transaction UTR", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = FlameOrange,
                                                    unfocusedBorderColor = Slate800,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                singleLine = true
                                            )
                                        }

                                        PaymentCategory.CREDIT_COD -> {
                                            Text(
                                                text = "30-Day Industrial B2B Credit Ledger",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                text = "An official Tax Invoice with 30-day payment term will be generated immediately. Authorized billing ledger settlement will be recorded against Customer GSTIN #$customerGstin.",
                                                color = Slate400,
                                                fontSize = 11.5.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("Cancel", color = Slate400, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (customerName.isBlank()) {
                                    Toast.makeText(context, "Please enter customer/contractor name", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                isProcessing = true
                                coroutineScope.launch {
                                    processingStepText = "Connecting to ${selectedTab.label} Gateway Switch..."
                                    delay(600)
                                    processingStepText = "Authorizing ₹ ${String.format(Locale.getDefault(), "%,.0f", grandTotal)} with Banking Switch..."
                                    delay(700)
                                    processingStepText = "Payment Verified! Generating Tax Invoice..."
                                    delay(400)
                                    isProcessing = false

                                    val finalMethod = when (selectedTab) {
                                        PaymentCategory.UPI_QR -> "UPI ($selectedUpiApp)"
                                        PaymentCategory.CARD -> "Card (Ending ${cardNumber.takeLast(4)})"
                                        PaymentCategory.NET_BANKING -> "NetBanking ($selectedBank)"
                                        PaymentCategory.NEFT_IMPS -> "NEFT/RTGS Transfer"
                                        PaymentCategory.CREDIT_COD -> "30-Day B2B Credit"
                                    }

                                    onPaymentConfirmed(
                                        finalMethod,
                                        upiUtrRef,
                                        customerName,
                                        customerEmail.ifBlank { "sarkararka8@gmail.com" },
                                        customerPhone,
                                        customerGstin,
                                        deliveryAddress
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(46.dp)
                                .testTag("authorize_payment_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Pay ₹ ${String.format(Locale.getDefault(), "%,.0f", grandTotal)}",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * High-Polish In-App GST Tax Invoice Viewer Dialog:
 * Shows the full formatted tax invoice with plant details, HSN 3917 tax breakdown,
 * customer data, payment receipt, and clear actions to decide whether to download PDF or send via Email.
 */
@Composable
fun CustomerTaxInvoiceViewerDialog(
    invoice: SalesInvoice,
    onDismiss: () -> Unit,
    onDownloadPdf: (SalesInvoice) -> Unit,
    onSendEmail: (SalesInvoice, String) -> Unit,
    onTrackDelivery: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var emailInput by remember { mutableStateOf("sarkararka8@gmail.com") }
    var emailSentSuccess by remember { mutableStateOf(false) }
    val formattedDate = remember(invoice.timestamp) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 730.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, FactoryEmerald.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Slate900)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Header with Close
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
                                .background(FactoryEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Receipt,
                                contentDescription = null,
                                tint = FactoryEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "TAX INVOICE PREVIEW",
                                color = FlameOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = invoice.invoiceNumber,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate400)
                    }
                }

                // Scrollable Invoice Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate950)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Enterprise Supplier Header
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate900)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "KARMAKAR ENTERPRISE",
                                    color = IndianSaffron,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = "ORIGINAL FOR RECIPIENT",
                                    color = FactoryEmerald,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "High Precision Industrial Polymer Pipe Manufacturers",
                                color = Slate400,
                                fontSize = 10.5.sp
                            )
                            Text(
                                text = "Main Plant: NH-6 Kharagpur Industrial Zone, Paschim Medinipur, WB - 721301",
                                color = Slate400,
                                fontSize = 10.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("GSTIN: 19AABCK9902J1ZX", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("•", color = Slate700)
                                Text("HSN: 3917", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("•", color = Slate700)
                                Text("ISO 9001:2015", color = FactoryEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Invoice Metadata & Customer Bill-To
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Left: Customer details
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Slate900)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("BILLED TO / SHIP TO:", color = FlameOrange, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                Text(invoice.customerName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (invoice.customerGstin.isNotBlank()) {
                                    Text("GSTIN: ${invoice.customerGstin}", color = PrecisionCyan, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                                }
                                Text("Site: ${invoice.billingAddress}", color = Slate400, fontSize = 10.sp, maxLines = 2)
                            }

                            // Right: Order Metadata
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Slate900)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("INVOICE METADATA:", color = FlameOrange, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                Text("Date: $formattedDate", color = Slate400, fontSize = 10.sp)
                                Text("Order Ref: ${invoice.orderId}", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                Text("Payment: ${invoice.paymentMode}", color = FactoryEmerald, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                Text("Issuing Branch: ${invoice.branchName}", color = Slate400, fontSize = 10.sp)
                            }
                        }
                    }

                    // Items Description Box
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate900)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("ITEMIZED SUPPLY PARTICULARS (HSN 3917):", color = Slate400, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = invoice.itemsJson,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Complete GST Tax Ledger Table
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate900)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TaxLedgerRow("Taxable Subtotal Value", CurrencyUtils.formatInr(invoice.subtotal))
                            TaxLedgerRow("Central GST (CGST @ 9%)", CurrencyUtils.formatInr(invoice.cgstAmount), PrecisionCyan)
                            TaxLedgerRow("State GST (SGST @ 9%)", CurrencyUtils.formatInr(invoice.sgstAmount), PrecisionCyan)
                            if (invoice.freightAmount > 0) {
                                TaxLedgerRow("Commercial Heavy Flatbed Freight", CurrencyUtils.formatInr(invoice.freightAmount))
                            }
                            HorizontalDivider(color = Slate800, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Grand Total Payable (INR):", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                Text(
                                    CurrencyUtils.formatInr(invoice.grandTotal),
                                    color = FactoryEmerald,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    // Digital Verification Code & Authenticity Stamp
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate900)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Digitally Verified by Karmakar GST Server Engine",
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Auth Hash: ${invoice.qrVerificationCode} • Issued by: ${invoice.issuedBy}",
                                    color = Slate400,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Decision Section: Download PDF or Send via Email
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate950)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CUSTOMER DECISION: DOWNLOAD OR EMAIL INVOICE",
                        color = FlameOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )

                    // Email input and send button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            placeholder = { Text("Enter client email address...", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(15.dp)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrecisionCyan,
                                unfocusedBorderColor = Slate800,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (emailInput.isNotBlank()) {
                                    onSendEmail(invoice, emailInput.trim())
                                    emailSentSuccess = true
                                    Toast.makeText(context, "Tax invoice emailed to $emailInput", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("email_invoice_decision_btn")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send Email", color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (emailSentSuccess) {
                        Text(
                            text = "✓ Tax invoice PDF dispatched to $emailInput",
                            color = FactoryEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Primary Download PDF Button
                    Button(
                        onClick = { onDownloadPdf(invoice) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("download_invoice_decision_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Download & Open PDF Tax Invoice",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Secondary action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareText = "Karmakar Enterprise GST Tax Invoice #${invoice.invoiceNumber}\nCustomer: ${invoice.customerName}\nGrand Total: ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.grandTotal)}\nDate: $formattedDate\nAuth Code: ${invoice.qrVerificationCode}"
                                clipboardManager.setText(AnnotatedString(shareText))
                                Toast.makeText(context, "Invoice summary copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate400),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Info", fontSize = 11.sp)
                        }

                        if (onTrackDelivery != null) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onTrackDelivery()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Track Delivery", fontSize = 11.sp, color = Color.White)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate400),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Done", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Backward compatibility alias for PaymentSuccessInvoiceDialog to map to CustomerTaxInvoiceViewerDialog
 */
@Composable
fun PaymentSuccessInvoiceDialog(
    invoice: SalesInvoice,
    onDismiss: () -> Unit,
    onDownloadPdf: (SalesInvoice) -> Unit,
    onSendEmail: (SalesInvoice, String) -> Unit,
    onViewInvoices: () -> Unit
) {
    CustomerTaxInvoiceViewerDialog(
        invoice = invoice,
        onDismiss = onDismiss,
        onDownloadPdf = onDownloadPdf,
        onSendEmail = onSendEmail,
        onTrackDelivery = onViewInvoices
    )
}

@Composable
fun TaxLedgerRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Slate400, fontSize = 11.sp)
        Text(text = value, color = valueColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
