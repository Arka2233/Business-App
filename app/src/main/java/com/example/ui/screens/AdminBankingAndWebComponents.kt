package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.model.PipeProduct
import com.example.data.model.SupplyAlert
import com.example.ui.components.StatusBadge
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
import com.example.ui.theme.WarningAmber
import com.example.utils.CurrencyUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// -------------------------------------------------------------
// Admin Banking & Payment Rails Section
// -------------------------------------------------------------
@Composable
fun AdminBankingSection(
    bankingDetails: EnterpriseBankingDetails,
    onEditClicked: () -> Unit,
    onSwitchFutureAccount: () -> Unit,
    onTestPennyDrop: (isFuture: Boolean, acNum: String, ifsc: String, bank: String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Remittance & Settlement Account Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("active_banking_card"),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(PrecisionCyan.copy(alpha = 0.5f), Slate800)))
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
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(PrecisionCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("ACTIVE SETTLEMENT ACCOUNT", color = PrecisionCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            Text(bankingDetails.bankName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onEditClicked,
                            colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("edit_banking_btn")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Banking", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Account Key Specifications Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate950)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BankingDetailRow("Beneficiary Name", bankingDetails.beneficiaryName, isBold = true, canCopy = true) {
                        clipboardManager.setText(AnnotatedString(bankingDetails.beneficiaryName))
                        Toast.makeText(context, "Beneficiary name copied", Toast.LENGTH_SHORT).show()
                    }
                    BankingDetailRow("Account Number", bankingDetails.accountNumber, isMono = true, canCopy = true) {
                        clipboardManager.setText(AnnotatedString(bankingDetails.accountNumber))
                        Toast.makeText(context, "A/C Number copied", Toast.LENGTH_SHORT).show()
                    }
                    BankingDetailRow("Account Type", bankingDetails.accountType)
                    BankingDetailRow("IFSC Code", bankingDetails.ifscCode, isMono = true, canCopy = true) {
                        clipboardManager.setText(AnnotatedString(bankingDetails.ifscCode))
                        Toast.makeText(context, "IFSC copied", Toast.LENGTH_SHORT).show()
                    }
                    BankingDetailRow("Branch Name", bankingDetails.branchName)
                    BankingDetailRow("GSTIN Reg.", bankingDetails.gstin, isMono = true)
                    BankingDetailRow("Enterprise UPI ID", bankingDetails.upiId, isBold = true, canCopy = true) {
                        clipboardManager.setText(AnnotatedString(bankingDetails.upiId))
                        Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                    }
                    BankingDetailRow("Payment Gateway Rails", "${bankingDetails.paymentGatewayProvider} (Live API)")
                    BankingDetailRow("Merchant Key ID", bankingDetails.merchantKey, isMono = true)
                }

                // Active Payment Channels Tags
                Text("ACTIVE CHECKOUT CHANNELS & REMITTANCES", color = Slate400, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentChannelTag("UPI / QR", bankingDetails.allowUpi, Modifier.weight(1f))
                    PaymentChannelTag("CARDS", bankingDetails.allowCard, Modifier.weight(1f))
                    PaymentChannelTag("NETBANKING", bankingDetails.allowNetBanking, Modifier.weight(1f))
                    PaymentChannelTag("NEFT/RTGS", bankingDetails.allowNeftRtgs, Modifier.weight(1f))
                    PaymentChannelTag("B2B CREDIT", bankingDetails.allowB2bCredit, Modifier.weight(1f))
                }

                // Action Bar: Test Live Payment / Penny Drop & Settlement
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onTestPennyDrop(false, bankingDetails.accountNumber, bankingDetails.ifscCode, bankingDetails.bankName)
                        },
                        modifier = Modifier.weight(1f).testTag("test_active_penny_drop_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Live Payment (₹1 Penny Drop)", color = Slate950, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Footer with Last Update info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto-Sweep: Above ₹${String.format(Locale.getDefault(), "%,.0f", bankingDetails.autoSweepThresholdInr)} Daily", color = Slate400, fontSize = 10.sp)
                    Text("Updated by: ${bankingDetails.updatedBy}", color = Slate400, fontSize = 10.sp)
                }
            }
        }

        // Future Scheduled Settlement Account Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("future_banking_card"),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(WarningAmber.copy(alpha = 0.6f), Slate800))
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(WarningAmber.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("FUTURE SCHEDULED SETTLEMENT ACCOUNT", color = WarningAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            Text(bankingDetails.futureBankName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    StatusBadge(status = if (bankingDetails.futureSettlementAccountScheduled) "SCHEDULED" else "INACTIVE")
                }

                Text(
                    text = "Scheduled corporate treasury account transition. Once activated or verified, all POS QR codes, invoice remittance footers, and online gateway sweeps will automatically route to this destination.",
                    color = Slate400,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )

                // Target Account Specifications
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate950)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BankingDetailRow(label = "Target Bank", value = bankingDetails.futureBankName, isBold = true)
                    BankingDetailRow(label = "Target Account Number", value = bankingDetails.futureAccountNumber, isMono = true)
                    BankingDetailRow(label = "Target IFSC Code", value = bankingDetails.futureIfscCode, isMono = true)
                    BankingDetailRow(label = "Branch Location", value = bankingDetails.futureBranchName)
                    BankingDetailRow(label = "Scheduled Effective Date", value = bankingDetails.futureEffectiveDate, isBold = true)
                }

                // Dual Action: Test Future Account Payment & Switch Primary Bank Now
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onTestPennyDrop(true, bankingDetails.futureAccountNumber, bankingDetails.futureIfscCode, bankingDetails.futureBankName)
                        },
                        modifier = Modifier.weight(1f).testTag("test_future_penny_drop_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Future Bank Rail", color = WarningAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onSwitchFutureAccount,
                        modifier = Modifier.weight(1.2f).testTag("switch_future_bank_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Switch to Future Bank Now",
                            color = Slate950,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Automated Supply Chain Alerts Section in Administration
// -------------------------------------------------------------
@Composable
fun AdminSupplyChainAlertsSection(
    alerts: List<SupplyAlert>,
    onResolveAlert: (String) -> Unit,
    onDispatchSiloRefill: (String, String, Double) -> Unit,
    onScheduleMaintenance: (String, String) -> Unit,
    onSimulateAlert: (String, String, String, String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showSimulateDialog by remember { mutableStateOf(false) }

    val filteredAlerts = when (selectedFilter) {
        "CRITICAL" -> alerts.filter { it.severity == "CRITICAL" }
        "WARNING" -> alerts.filter { it.severity == "WARNING" }
        "SILO" -> alerts.filter { it.affectedLineOrSilo.contains("Silo", ignoreCase = true) }
        "LINES" -> alerts.filter { it.affectedLineOrSilo.contains("Line", ignoreCase = true) }
        else -> alerts
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Telemetry Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(FlameOrange.copy(alpha = 0.5f), Slate800)))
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
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(FlameOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("PLANT IOT & LOGISTICS TELEMETRY", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            Text("Automated Supply Chain Alerts", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    Button(
                        onClick = { showSimulateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simulate Sensor", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Plant Status Quick Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricChip(
                        title = "Critical",
                        count = alerts.count { it.severity == "CRITICAL" },
                        color = DangerCrimson,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        title = "Warnings",
                        count = alerts.count { it.severity == "WARNING" },
                        color = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        title = "Info/Sensors",
                        count = alerts.count { it.severity == "INFO" },
                        color = PrecisionCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        title = "Total Active",
                        count = alerts.size,
                        color = FactoryEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live Silo Resin & Extrusion Line Status
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate950)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("LIVE SILO & EXTRUDER MONITORING:", color = Slate400, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Silo #1 (UPVC): 88% (12.4T)", color = FactoryEmerald, fontSize = 11.sp)
                        Text("Silo #2 (CPVC): 14% (1.8T) [LOW]", color = DangerCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Line #1 (HDPE): 96% OEE", color = FactoryEmerald, fontSize = 11.sp)
                        Text("Line #2 (UPVC): 91% OEE", color = FactoryEmerald, fontSize = 11.sp)
                        Text("Line #3 (CPVC): 82% OEE [Blade Wear]", color = WarningAmber, fontSize = 11.sp)
                    }
                }
            }
        }

        // Filter Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("ALL" to "All (${alerts.size})", "CRITICAL" to "Critical", "WARNING" to "Warnings", "SILO" to "Silos", "LINES" to "Lines").forEach { (key, label) ->
                val isSelected = selectedFilter == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) FlameOrange else Slate900)
                        .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(8.dp))
                        .clickable { selectedFilter = key }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Slate950 else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Alerts List
        if (filteredAlerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate900)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(32.dp))
                    Text("All Supply Chain & Plant Sensors Normal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Zero active anomalies under current filter", color = Slate400, fontSize = 11.sp)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredAlerts.forEach { alert ->
                    AdminSupplyAlertCard(
                        alert = alert,
                        onResolve = { onResolveAlert(alert.id) },
                        onDispatchRefill = {
                            onDispatchSiloRefill(alert.id, alert.affectedLineOrSilo, 5.0)
                        },
                        onScheduleMaintenance = {
                            onScheduleMaintenance(alert.id, alert.affectedLineOrSilo)
                        }
                    )
                }
            }
        }
    }

    if (showSimulateDialog) {
        SimulateSensorAlertDialog(
            onDismiss = { showSimulateDialog = false },
            onTrigger = { title, desc, sev, line ->
                onSimulateAlert(title, desc, sev, line)
                showSimulateDialog = false
            }
        )
    }
}

@Composable
fun MetricChip(title: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Slate950)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, color = Slate400, fontSize = 9.5.sp)
        Text(text = "$count", color = color, fontSize = 15.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun AdminSupplyAlertCard(
    alert: SupplyAlert,
    onResolve: () -> Unit,
    onDispatchRefill: () -> Unit,
    onScheduleMaintenance: () -> Unit
) {
    val severityColor = when (alert.severity) {
        "CRITICAL" -> DangerCrimson
        "WARNING" -> WarningAmber
        else -> PrecisionCyan
    }

    val isSiloAlert = alert.affectedLineOrSilo.contains("Silo", ignoreCase = true)
    val isLineAlert = alert.affectedLineOrSilo.contains("Line", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(severityColor.copy(alpha = 0.4f)))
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(severityColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(alert.severity, color = severityColor, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Text(alert.id, color = Slate400, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Slate800)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(alert.affectedLineOrSilo, color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(alert.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Text(alert.description, color = Slate400, fontSize = 11.5.sp, lineHeight = 16.sp)
            }

            HorizontalDivider(color = Slate800)

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSiloAlert) {
                    Button(
                        onClick = onDispatchRefill,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Slate950, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dispatch +5T Refill", color = Slate950, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                } else if (isLineAlert) {
                    Button(
                        onClick = onScheduleMaintenance,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = Slate950, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Schedule Crew", color = Slate950, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                OutlinedButton(
                    onClick = onResolve,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Resolve & Clear", color = FactoryEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Penny Drop Payment Verification Dialog
// -------------------------------------------------------------
@Composable
fun PennyDropVerificationDialog(
    isFutureAccount: Boolean,
    bankName: String,
    accountNumber: String,
    ifscCode: String,
    onDismiss: () -> Unit,
    onVerifyConfirmed: () -> Unit
) {
    var state by remember { mutableStateOf("READY") } // READY, PROCESSING, SUCCESS
    var generatedUtr by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(18.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(PrecisionCyan))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = PrecisionCyan)
                        Text(
                            text = if (isFutureAccount) "Verify Future Bank Rail" else "Penny Drop Rail Verification",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Close", tint = Slate400)
                    }
                }

                HorizontalDivider(color = Slate800)

                if (state == "READY") {
                    Text(
                        text = "Execute an instant ₹1.00 Penny Drop authorization via NPCI / IMPS rail to verify account holder name, IFSC routing, and live credit settlement before deploying updates.",
                        color = Slate400,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Slate950)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Target Bank: $bankName", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Account Number: $accountNumber", color = PrecisionCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("IFSC Code: $ifscCode", color = PrecisionCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("Verification Amount: ₹1.00 (NPCI Live Test)", color = FactoryEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                            Text("Cancel", color = Slate400)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                state = "PROCESSING"
                                coroutineScope.launch {
                                    delay(1500)
                                    generatedUtr = "UTR${System.currentTimeMillis().toString().takeLast(8)}92"
                                    state = "SUCCESS"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Authorize ₹1.00 Penny Drop", color = Slate950, fontWeight = FontWeight.Black)
                        }
                    }
                } else if (state == "PROCESSING") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = PrecisionCyan, modifier = Modifier.size(36.dp))
                        Text("Initiating NPCI IMPS ₹1.00 Remittance...", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Validating beneficiary name against $bankName core database...", color = Slate400, fontSize = 11.sp)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(FactoryEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(30.dp))
                        }
                        Text("PENNY DROP VERIFICATION SUCCESSFUL!", color = FactoryEmerald, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Text("Beneficiary Name Verified: KARMAKAR ENTERPRISE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Bank: $bankName • IFSC: $ifscCode", color = Slate400, fontSize = 11.sp)
                        Text("NPCI UTR: $generatedUtr", color = PrecisionCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                        Button(
                            onClick = {
                                onVerifyConfirmed()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Complete & Confirm Rail Verification", color = Slate950, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Edit Banking Details Dialog with Integrated Payment Test
// -------------------------------------------------------------
@Composable
fun EditBankingDetailsDialog(
    currentDetails: EnterpriseBankingDetails,
    onDismiss: () -> Unit,
    onSave: (EnterpriseBankingDetails) -> Unit
) {
    var beneficiary by remember { mutableStateOf(currentDetails.beneficiaryName) }
    var bankName by remember { mutableStateOf(currentDetails.bankName) }
    var acNum by remember { mutableStateOf(currentDetails.accountNumber) }
    var acType by remember { mutableStateOf(currentDetails.accountType) }
    var ifsc by remember { mutableStateOf(currentDetails.ifscCode) }
    var branch by remember { mutableStateOf(currentDetails.branchName) }
    var upiId by remember { mutableStateOf(currentDetails.upiId) }
    var gstin by remember { mutableStateOf(currentDetails.gstin) }
    var merchantKey by remember { mutableStateOf(currentDetails.merchantKey) }
    var gatewayProvider by remember { mutableStateOf(currentDetails.paymentGatewayProvider) }

    // Future account fields
    var futureBank by remember { mutableStateOf(currentDetails.futureBankName) }
    var futureAcNum by remember { mutableStateOf(currentDetails.futureAccountNumber) }
    var futureIfsc by remember { mutableStateOf(currentDetails.futureIfscCode) }
    var futureBranch by remember { mutableStateOf(currentDetails.futureBranchName) }
    var futureDate by remember { mutableStateOf(currentDetails.futureEffectiveDate) }

    var showPennyDropTest by remember { mutableStateOf(false) }
    var isFutureTest by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ADMIN TREASURY CONTROL", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("Configure Enterprise Banking & Payment Rails", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Close", tint = Slate400)
                    }
                }

                HorizontalDivider(color = Slate800)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PRIMARY ACTIVE SETTLEMENT ACCOUNT", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            isFutureTest = false
                            showPennyDropTest = true
                        },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Active Rail (₹1)", color = FactoryEmerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AdminTextField("Beneficiary Organization Name", beneficiary) { beneficiary = it }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("Bank Name", bankName) { bankName = it }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("Account Type", acType) { acType = it }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1.2f)) {
                        AdminTextField("Account Number", acNum) { acNum = it }
                    }
                    Box(modifier = Modifier.weight(0.8f)) {
                        AdminTextField("IFSC Code", ifsc) { ifsc = it }
                    }
                }

                AdminTextField("Branch Name & Location", branch) { branch = it }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("Enterprise UPI ID", upiId) { upiId = it }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("GSTIN Number", gstin) { gstin = it }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("Gateway Provider", gatewayProvider) { gatewayProvider = it }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        AdminTextField("Merchant API Key", merchantKey) { merchantKey = it }
                    }
                }

                HorizontalDivider(color = Slate800)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SCHEDULED FUTURE TRANSITION ACCOUNT", color = WarningAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            isFutureTest = true
                            showPennyDropTest = true
                        },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Future Rail (₹1)", color = WarningAmber, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AdminTextField("Future Target Bank", futureBank) { futureBank = it }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1.2f)) {
                        AdminTextField("Future A/C Number", futureAcNum) { futureAcNum = it }
                    }
                    Box(modifier = Modifier.weight(0.8f)) {
                        AdminTextField("Future IFSC", futureIfsc) { futureIfsc = it }
                    }
                }
                AdminTextField("Future Branch Location", futureBranch) { futureBranch = it }
                AdminTextField("Effective Transition Date", futureDate) { futureDate = it }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val updated = currentDetails.copy(
                                beneficiaryName = beneficiary,
                                bankName = bankName,
                                accountNumber = acNum,
                                accountType = acType,
                                ifscCode = ifsc,
                                branchName = branch,
                                upiId = upiId,
                                gstin = gstin,
                                paymentGatewayProvider = gatewayProvider,
                                merchantKey = merchantKey,
                                futureBankName = futureBank,
                                futureAccountNumber = futureAcNum,
                                futureIfscCode = futureIfsc,
                                futureBranchName = futureBranch,
                                futureEffectiveDate = futureDate,
                                lastUpdatedTimestamp = System.currentTimeMillis()
                            )
                            onSave(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save & Apply Immediately", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showPennyDropTest) {
        PennyDropVerificationDialog(
            isFutureAccount = isFutureTest,
            bankName = if (isFutureTest) futureBank else bankName,
            accountNumber = if (isFutureTest) futureAcNum else acNum,
            ifscCode = if (isFutureTest) futureIfsc else ifsc,
            onDismiss = { showPennyDropTest = false },
            onVerifyConfirmed = {
                showPennyDropTest = false
            }
        )
    }
}

@Composable
fun SimulateSensorAlertDialog(
    onDismiss: () -> Unit,
    onTrigger: (title: String, desc: String, severity: String, lineOrSilo: String) -> Unit
) {
    var title by remember { mutableStateOf("Extruder Die Pressure Spiked +12 Bar") }
    var desc by remember { mutableStateOf("Melt pressure sensor detected resistance fluctuation on Line #2 filter screen.") }
    var severity by remember { mutableStateOf("WARNING") }
    var target by remember { mutableStateOf("Extrusion Line #2") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Simulate Factory IoT Sensor Anomaly", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                AdminTextField("Alert Title", title) { title = it }
                AdminTextField("Description", desc) { desc = it }
                AdminTextField("Affected Silo / Line", target) { target = it }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CRITICAL", "WARNING", "INFO").forEach { s ->
                        val isSelected = severity == s
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) FlameOrange else Slate800)
                                .clickable { severity = s }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(s, color = if (isSelected) Slate950 else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                        Text("Cancel", color = Slate400)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onTrigger(title, desc, severity, target) },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Trigger Sensor Alert", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = Modifier.fillMaxWidth(),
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

@Composable
fun PaymentChannelTag(name: String, enabled: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (enabled) FactoryEmerald.copy(alpha = 0.12f) else Slate800)
            .border(1.dp, if (enabled) FactoryEmerald.copy(alpha = 0.4f) else Slate700, RoundedCornerShape(6.dp))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = if (enabled) FactoryEmerald else Slate400,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun BankingDetailRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    isMono: Boolean = false,
    canCopy: Boolean = false,
    onCopy: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Slate400, fontSize = 11.5.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                color = if (isBold) Color.White else PrecisionCyan,
                fontSize = 11.5.sp,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
                fontFamily = if (isMono) FontFamily.Monospace else FontFamily.Default
            )
            if (canCopy) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = Slate400,
                    modifier = Modifier.size(12.dp).clickable { onCopy() }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Official B2B Website & Online Portal Section
// -------------------------------------------------------------
@Composable
fun WebsiteShowcaseDialog(
    products: List<PipeProduct>,
    bankingDetails: EnterpriseBankingDetails,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Slate950),
            shape = RoundedCornerShape(18.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.verticalGradient(listOf(FlameOrange, PrecisionCyan)))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Web Browser Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate900)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(DangerCrimson))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(WarningAmber))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(FactoryEmerald))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "https://www.karmakarenterprise.com",
                            color = Slate400,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Close", tint = Slate400)
                    }
                }

                // Official Web Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("KARMAKAR ENTERPRISE", color = FlameOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("India's Premier Industrial & Agricultural Pipe Manufacturer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Text("ISO 9001:2015 & BIS Certified Extrusion Plants • Kharagpur, West Bengal", color = Slate400, fontSize = 11.sp)
                    }
                }

                // Online B2B Catalog Highlight
                Text("LIVE B2B PRODUCT CATALOG (INSTANT DISPATCH)", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    products.take(4).forEach { prod ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("SKU: ${prod.sku} • Ø ${prod.diameterMm}mm • ${prod.pressureClass}", color = Slate400, fontSize = 10.5.sp)
                                    Text("₹ ${prod.pricePerMeter} / meter (Std: ${prod.standardLengthMeters}m)", color = PrecisionCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Banking Rails Preview on Web
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("DIRECT B2B PAYMENT & TREASURY ROUTING", color = FactoryEmerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        Text("Primary Settlement: ${bankingDetails.bankName} (A/C: ${bankingDetails.accountNumber})", color = Color.White, fontSize = 11.sp)
                        Text("UPI ID: ${bankingDetails.upiId} • GSTIN: ${bankingDetails.gstin}", color = Slate400, fontSize = 10.5.sp)
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close Website Showcase", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
