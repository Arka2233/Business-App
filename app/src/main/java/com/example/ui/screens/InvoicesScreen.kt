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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.SalesInvoice
import com.example.ui.components.StatusBadge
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
import com.example.utils.CurrencyUtils
import java.util.Locale

@Composable
fun InvoicesScreen(
    viewModel: KarmakarViewModel
) {
    val context = LocalContext.current
    val invoices by viewModel.invoices.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedInvoiceDetail by remember { mutableStateOf<SalesInvoice?>(null) }
    var invoiceToEmail by remember { mutableStateOf<SalesInvoice?>(null) }

    val filteredInvoices = invoices.filter {
        searchQuery.isBlank() ||
                it.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                it.customerName.contains(searchQuery, ignoreCase = true) ||
                it.customerGstin.contains(searchQuery, ignoreCase = true) ||
                it.orderId.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "TAX INVOICES & BILLING LEDGER",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "GST Invoices & Customer Mail",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Automated CGST/SGST/IGST tax calculation (HSN 3917), PDF Export & Email Delivery",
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
                    placeholder = { Text("Search by Invoice #, Customer Name, or GSTIN...", color = Slate400, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FlameOrange) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invoices_search_bar"),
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

            // Invoices List
            items(filteredInvoices) { invoice ->
                InvoiceListItemCard(
                    invoice = invoice,
                    onClick = { selectedInvoiceDetail = invoice },
                    onExportPdf = { viewModel.exportInvoice(context, invoice) },
                    onEmailInvoice = { invoiceToEmail = invoice }
                )
            }
        }
    }

    // Invoice Detail Dialog
    selectedInvoiceDetail?.let { inv ->
        InvoiceDetailDialog(
            invoice = inv,
            onDismiss = { selectedInvoiceDetail = null },
            onExportPdf = { viewModel.exportInvoice(context, inv) },
            onEmailInvoice = {
                selectedInvoiceDetail = null
                invoiceToEmail = inv
            }
        )
    }

    // Email Invoice to Customer Dialog
    invoiceToEmail?.let { inv ->
        EmailInvoiceDialog(
            invoice = inv,
            onDismiss = { invoiceToEmail = null },
            onSend = { email ->
                viewModel.emailInvoiceToCustomer(context, inv, email)
                invoiceToEmail = null
            }
        )
    }
}

@Composable
fun InvoiceListItemCard(
    invoice: SalesInvoice,
    onClick: () -> Unit,
    onExportPdf: () -> Unit,
    onEmailInvoice: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(FactoryEmerald.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(invoice.invoiceNumber, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Order Ref: ${invoice.orderId}", color = Slate400, fontSize = 10.5.sp)
                    }
                }

                StatusBadge(status = "PAID_VERIFIED")
            }

            Column {
                Text(invoice.customerName, color = PrecisionCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (invoice.customerGstin.isNotBlank()) {
                    Text("GSTIN: ${invoice.customerGstin}", color = Slate400, fontSize = 11.sp)
                }
                Text(invoice.itemsJson, color = Slate400, fontSize = 11.sp, maxLines = 1)
            }

            Divider(color = Slate800, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Grand Total (inc. 18% GST)", color = Slate400, fontSize = 10.sp)
                    Text(CurrencyUtils.formatInr(invoice.grandTotal), color = FactoryEmerald, fontSize = 15.sp, fontWeight = FontWeight.Black)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEmailInvoice,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onExportPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceDetailDialog(
    invoice: SalesInvoice,
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit,
    onEmailInvoice: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(18.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TAX INVOICE DETAIL", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(invoice.invoiceNumber, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate400)
                    }
                }

                // Billing info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate850)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Billed To: ${invoice.customerName}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (invoice.customerGstin.isNotBlank()) {
                        Text("GSTIN: ${invoice.customerGstin}", color = PrecisionCyan, fontSize = 11.sp)
                    }
                    Text("Address: ${invoice.billingAddress}", color = Slate400, fontSize = 10.5.sp)
                    Text("Issuing Hub: ${invoice.branchName}", color = Slate400, fontSize = 10.5.sp)
                    Text("Items: ${invoice.itemsJson}", color = Color.White, fontSize = 11.sp)
                }

                // Tax breakdown table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate950)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaxLedgerRow("HSN Classification Code", "3917 - Polymer Pipes & Fittings", PrecisionCyan)
                    TaxLedgerRow("Subtotal (Taxable Value)", CurrencyUtils.formatInr(invoice.subtotal))
                    TaxLedgerRow("Central GST (CGST @ 9%)", CurrencyUtils.formatInr(invoice.cgstAmount))
                    TaxLedgerRow("State GST (SGST @ 9%)", CurrencyUtils.formatInr(invoice.sgstAmount))
                    if (invoice.freightAmount > 0) {
                        TaxLedgerRow("Freight & Transport Charge", CurrencyUtils.formatInr(invoice.freightAmount))
                    }
                    Divider(color = Slate800, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text(
                            CurrencyUtils.formatInr(invoice.grandTotal),
                            color = FactoryEmerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // QR Auth Note
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate850)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(24.dp))
                    Text(
                        text = "Digitally signed by Karmakar Enterprise GST Portal • Auth Code: ${invoice.qrVerificationCode}",
                        color = Slate400,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEmailInvoice,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email to Client", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }

                    Button(
                        onClick = onExportPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Download PDF", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EmailInvoiceDialog(
    invoice: SalesInvoice,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var recipientEmail by remember { mutableStateOf("sarkararka8@gmail.com") }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Email Tax Invoice to Customer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Slate400)
                    }
                }

                Text(
                    text = "Dispatch official HSN 3917 PDF invoice #${invoice.invoiceNumber} with GST breakdown and QR authentication directly to the customer's mailbox.",
                    color = Slate400,
                    fontSize = 11.5.sp
                )

                OutlinedTextField(
                    value = recipientEmail,
                    onValueChange = { recipientEmail = it },
                    label = { Text("Customer Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = FlameOrange) },
                    modifier = Modifier.fillMaxWidth().testTag("recipient_email_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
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
                            if (recipientEmail.isNotBlank()) {
                                onSend(recipientEmail.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("send_email_invoice_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Invoice Email", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
