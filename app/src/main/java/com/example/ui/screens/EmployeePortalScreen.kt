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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.SalarySlip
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
import java.util.Locale

@Composable
fun EmployeePortalScreen(
    viewModel: KarmakarViewModel
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val salarySlips by viewModel.salarySlips.collectAsState()

    var selectedSlipDetail by remember { mutableStateOf<SalarySlip?>(null) }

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
                        text = "HUMAN RESOURCES & EMPLOYEE DESK",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Employee Self-Service Portal",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Salary Slips, Extrusion Shift Rosters, PF/ESI Details & Safety Records",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Employee ID Badge Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    shape = RoundedCornerShape(16.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(FlameOrange.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(26.dp))
                                }
                                Column {
                                    Text(currentUser?.fullName ?: "Rajesh Mondal", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("Emp ID: ${currentUser?.id ?: "EMP-2024-88"} • Plant Operations", color = Slate400, fontSize = 11.5.sp)
                                }
                            }
                            StatusBadge(status = "OPTIMAL")
                        }

                        // Badges Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Slate850)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Assigned Plant", color = Slate400, fontSize = 10.sp)
                                Text("Kharagpur Bay #2", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Safety Rating", color = Slate400, fontSize = 10.sp)
                                Text("100% (Zero Incidents)", color = FactoryEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Shift Roster", color = Slate400, fontSize = 10.sp)
                                Text("Shift A (Morning)", color = PrecisionCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Salary Slips Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Salary Slips (${salarySlips.size})",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Direct Bank Credit (HDFC)",
                        color = FactoryEmerald,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(salarySlips) { slip ->
                SalarySlipCard(
                    slip = slip,
                    onClick = { selectedSlipDetail = slip }
                )
            }

            // Compliance & Statutory Benefits Card
            item {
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
                        Text("Statutory Compliance & Documentation", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                        ComplianceDocRow(
                            icon = Icons.Default.HealthAndSafety,
                            title = "Group Mediclaim Insurance Card",
                            subtitle = "Policy #TPA-KE-9821 • Sum Insured: ₹5,00,000"
                        )
                        ComplianceDocRow(
                            icon = Icons.Default.VerifiedUser,
                            title = "Provident Fund (EPFO UAN)",
                            subtitle = "UAN #100982347101 • EPFO Kolkata Regional"
                        )
                        ComplianceDocRow(
                            icon = Icons.Default.Engineering,
                            title = "Extrusion Safety & OSHA Certification",
                            subtitle = "Certified Twin Screw Operator (Level 3)"
                        )
                    }
                }
            }
        }
    }

    // Salary Slip Detail Dialog
    selectedSlipDetail?.let { slip ->
        SalarySlipDetailDialog(
            slip = slip,
            onDismiss = { selectedSlipDetail = null }
        )
    }
}

@Composable
fun SalarySlipCard(
    slip: SalarySlip,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(slip.monthYear, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Designation: ${slip.designation} • ${slip.department}", color = Slate400, fontSize = 11.sp)
                Text("Net Credited: ₹ ${String.format(Locale.getDefault(), "%,.0f", slip.netSalaryPayable)}", color = FactoryEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan),
                modifier = Modifier.testTag("view_payslip_btn_${slip.slipId}")
            ) {
                Text("View Details", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ComplianceDocRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Slate850)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrecisionCyan, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Slate400, fontSize = 10.5.sp)
        }
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun SalarySlipDetailDialog(
    slip: SalarySlip,
    onDismiss: () -> Unit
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
                Text(
                    text = "SALARY DISBURSEMENT SLIP",
                    color = FlameOrange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${slip.employeeName} (${slip.monthYear})",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )

                // Earnings & Deductions Breakdown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate850)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("EARNINGS & ALLOWANCES", color = FactoryEmerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    TaxLedgerRow("Basic Pay", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.basicPay)}")
                    TaxLedgerRow("Dearness Allowance (DA)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.dearnessAllowance)}")
                    TaxLedgerRow("House Rent Allowance (HRA)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.hra)}")
                    TaxLedgerRow("Overtime Shift Pay", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.overtimeBonus)}")
                    Divider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                    TaxLedgerRow("Gross Earnings", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.grossSalary)}", FactoryEmerald)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate850)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("STATUTORY DEDUCTIONS", color = Color(0xFFEF4444), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    TaxLedgerRow("Provident Fund (EPF 12%)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.pfDeduction)}")
                    TaxLedgerRow("ESI Contribution", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.esiDeduction)}")
                    TaxLedgerRow("Professional Tax (PT)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.professionalTax)}")
                    Divider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                    TaxLedgerRow("Total Deductions", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.totalDeductions)}", Color(0xFFEF4444))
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
                    Text("Net Disbursed Take-Home", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("₹ ${String.format(Locale.getDefault(), "%,.0f", slip.netSalaryPayable)}", color = FactoryEmerald, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
