package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.EmployeeExpenseClaim
import com.example.data.model.EmployeeLeaveRequest
import com.example.data.model.SalarySlip
import com.example.data.model.UserRole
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
import com.example.utils.PdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeePortalScreen(
    viewModel: KarmakarViewModel
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val salarySlips by viewModel.salarySlips.collectAsState()
    val leaveRequests by viewModel.leaveRequests.collectAsState()
    val expenseClaims by viewModel.expenseClaims.collectAsState()
    val shiftRoster by viewModel.employeeShiftRoster.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var filterAllSlips by remember { mutableStateOf(true) }
    var selectedSlipDetail by remember { mutableStateOf<SalarySlip?>(null) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showShiftDialog by remember { mutableStateOf(false) }

    val displayedSlips = remember(salarySlips, filterAllSlips, currentUser) {
        if (filterAllSlips || currentUser == null || currentUser?.role == UserRole.ADMIN) {
            salarySlips
        } else {
            val filtered = salarySlips.filter { it.employeeId == currentUser?.id || it.employeeName.equals(currentUser?.fullName, ignoreCase = true) }
            if (filtered.isEmpty()) salarySlips else filtered
        }
    }

    val tabs = listOf("Salary Slips", "Leave Desk", "Expense Claims", "Shift Roster", "EPF & Benefits")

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
            // Header with Quick Test Data Reseed
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EMPLOYEE SELF-HELP & HR DESK",
                            color = FlameOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Employee Portal",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Salary slips, leaves, expense claims & extrusion shifts",
                            color = Slate400,
                            fontSize = 11.5.sp
                        )
                    }

                    // Test Data Reseed Button
                    OutlinedButton(
                        onClick = {
                            viewModel.reseedTestData {
                                Toast.makeText(context, "Test data reloaded successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("reseed_test_data_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Test Data", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Employee Digital ID Card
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
                                    Text("Emp ID: ${currentUser?.id ?: "EMP-KE-205"} • ${currentUser?.role?.displayName ?: "Senior Extrusion Operator"}", color = Slate400, fontSize = 11.5.sp)
                                }
                            }
                            StatusBadge(status = "ACTIVE")
                        }

                        // Hub, Safety, Shift Stats
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Slate850)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Assigned Hub/Plant", color = Slate400, fontSize = 10.sp)
                                Text(currentUser?.branch ?: "Kharagpur Bay #2", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Safety Record", color = Slate400, fontSize = 10.sp)
                                Text("100% Zero-Loss", color = FactoryEmerald, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Current Shift", color = Slate400, fontSize = 10.sp)
                                Text(shiftRoster.take(7), color = PrecisionCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Tab Navigation
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Slate900,
                    contentColor = FlameOrange,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = FlameOrange
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) FlameOrange else Slate400
                                )
                            }
                        )
                    }
                }
            }

            // Tab 0: Salary Slips
            if (selectedTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Disbursed Salary Slips (${displayedSlips.size})",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = filterAllSlips,
                                onClick = { filterAllSlips = !filterAllSlips },
                                label = { Text(if (filterAllSlips) "Showing All Staff" else "My Slips Only", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FlameOrange.copy(alpha = 0.2f),
                                    selectedLabelColor = FlameOrange
                                )
                            )
                        }
                    }
                }

                if (displayedSlips.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Slate400, modifier = Modifier.size(36.dp))
                                Text("No salary slips found in database", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Click 'Reset Test Data' above or ask Administrator to disburse salaries.", color = Slate400, fontSize = 12.sp)
                                Button(
                                    onClick = { viewModel.reseedTestData() },
                                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Load Sample Salary Slips", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(displayedSlips) { slip ->
                        SalarySlipCard(
                            slip = slip,
                            onView = { selectedSlipDetail = slip },
                            onDownloadPdf = {
                                viewModel.exportSalarySlip(context, slip)
                                Toast.makeText(context, "Exporting ${slip.slipId} to PDF...", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Tab 1: Leave Application Desk
            if (selectedTab == 1) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Applied Leave History", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showLeaveDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("apply_leave_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Apply Leave", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                items(leaveRequests) { req ->
                    LeaveRequestCard(req = req)
                }
            }

            // Tab 2: Expense Claims
            if (selectedTab == 2) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Expense & Reimbursement Claims", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showExpenseDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("claim_expense_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Slate950)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Claim", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate950)
                        }
                    }
                }

                items(expenseClaims) { claim ->
                    ExpenseClaimCard(claim = claim)
                }
            }

            // Tab 3: Shift Roster & Swapping
            if (selectedTab == 3) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(14.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PrecisionCyan)
                                    Text("Active Extrusion Bay Assignment", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                StatusBadge(status = "ACTIVE")
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Slate850)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("CURRENT ALLOCATED SHIFT", color = FlameOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(shiftRoster, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                    Text("Branch: ${currentUser?.branch ?: "Kharagpur Main Extrusion Plant"} • Line #2 (HDPE)", color = Slate400, fontSize = 11.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ShiftOptionBadge("Shift A", "06:00 - 14:00", shiftRoster.contains("Shift A"))
                                ShiftOptionBadge("Shift B", "14:00 - 22:00", shiftRoster.contains("Shift B"))
                                ShiftOptionBadge("Shift C", "22:00 - 06:00", shiftRoster.contains("Shift C"))
                            }

                            OutlinedButton(
                                onClick = { showShiftDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan)
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Request Shift Swap / Adjustment", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Tab 4: Statutory Benefits
            if (selectedTab == 4) {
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
                            ComplianceDocRow(
                                icon = Icons.Default.Description,
                                title = "Income Tax Form 16 / TDS Certificate",
                                subtitle = "FY 2025-26 (Quarterly TDS Acknowledged)"
                            )
                        }
                    }
                }
            }
        }
    }

    // Leave Application Dialog
    if (showLeaveDialog) {
        var leaveType by remember { mutableStateOf("Privilege Leave") }
        var startDate by remember { mutableStateOf("01 Sep 2026") }
        var endDate by remember { mutableStateOf("03 Sep 2026") }
        var daysCount by remember { mutableStateOf("3") }
        var reason by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showLeaveDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Apply for Leave", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = leaveType,
                        onValueChange = { leaveType = it },
                        label = { Text("Leave Type") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700
                        )
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it },
                            label = { Text("Start Date") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = FlameOrange,
                                unfocusedBorderColor = Slate700
                            )
                        )
                        OutlinedTextField(
                            value = endDate,
                            onValueChange = { endDate = it },
                            label = { Text("End Date") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = FlameOrange,
                                unfocusedBorderColor = Slate700
                            )
                        )
                    }

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for Leave") },
                        placeholder = { Text("e.g., Family event, medical rest") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { showLeaveDialog = false }, shape = RoundedCornerShape(8.dp)) {
                            Text("Cancel", color = Slate400)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (reason.isNotBlank()) {
                                    val newReq = EmployeeLeaveRequest(
                                        id = "LV-${(1000..9999).random()}",
                                        employeeId = currentUser?.id ?: "EMP-KE-205",
                                        employeeName = currentUser?.fullName ?: "Rajesh Mondal",
                                        leaveType = leaveType,
                                        startDate = startDate,
                                        endDate = endDate,
                                        daysCount = daysCount.toIntOrNull() ?: 1,
                                        reason = reason,
                                        status = "APPROVED",
                                        appliedOn = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                                    )
                                    viewModel.submitLeaveRequest(newReq)
                                    showLeaveDialog = false
                                    Toast.makeText(context, "Leave application submitted & approved!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Submit Leave", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Expense Claim Dialog
    if (showExpenseDialog) {
        var claimType by remember { mutableStateOf("Plant Shift Travel") }
        var amountText by remember { mutableStateOf("1500") }
        var description by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showExpenseDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Submit Expense Claim", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = claimType,
                        onValueChange = { claimType = it },
                        label = { Text("Expense Category") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700
                        )
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount (₹ INR)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700
                        )
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Details / Bill Reference") },
                        placeholder = { Text("e.g., Emergency line #2 extruder spare part purchase") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrecisionCyan,
                            unfocusedBorderColor = Slate700
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { showExpenseDialog = false }, shape = RoundedCornerShape(8.dp)) {
                            Text("Cancel", color = Slate400)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amt = amountText.toDoubleOrNull() ?: 0.0
                                if (amt > 0 && description.isNotBlank()) {
                                    val newClaim = EmployeeExpenseClaim(
                                        id = "CLM-${(1000..9999).random()}",
                                        employeeId = currentUser?.id ?: "EMP-KE-205",
                                        employeeName = currentUser?.fullName ?: "Rajesh Mondal",
                                        claimType = claimType,
                                        amount = amt,
                                        billDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                                        description = description,
                                        status = "APPROVED & CREDITED",
                                        refNumber = "EXP-REF-${(10000..99999).random()}"
                                    )
                                    viewModel.submitExpenseClaim(newClaim)
                                    showExpenseDialog = false
                                    Toast.makeText(context, "Expense claim approved and credited to salary account!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Submit Claim", color = Slate950, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Shift Swap Dialog
    if (showShiftDialog) {
        val shifts = listOf(
            "Shift A (06:00 AM - 02:00 PM)",
            "Shift B (02:00 PM - 10:00 PM)",
            "Shift C (10:00 PM - 06:00 AM)"
        )
        Dialog(onDismissRequest = { showShiftDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Preferred Shift", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    shifts.forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (s == shiftRoster) FlameOrange.copy(alpha = 0.2f) else Slate850)
                                .clickable {
                                    viewModel.updateEmployeeShiftRoster(s)
                                    showShiftDialog = false
                                    Toast.makeText(context, "Shift updated to $s", Toast.LENGTH_SHORT).show()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (s == shiftRoster) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Button(
                        onClick = { showShiftDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }

    // Salary Slip Detail Dialog
    selectedSlipDetail?.let { slip ->
        SalarySlipDetailDialog(
            slip = slip,
            onDismiss = { selectedSlipDetail = null },
            onExportPdf = {
                viewModel.exportSalarySlip(context, slip)
                Toast.makeText(context, "Exporting ${slip.slipId} to PDF...", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SalarySlipCard(
    slip: SalarySlip,
    onView: () -> Unit,
    onDownloadPdf: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onView() },
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(FactoryEmerald.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Paid, contentDescription = null, tint = FactoryEmerald, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(slip.employeeName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${slip.designation} • ${slip.plantBranch}", color = Slate400, fontSize = 11.sp)
                    }
                }
                StatusBadge(status = "DISBURSED")
            }

            Divider(color = Slate800, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Month / Ref: ${slip.monthYear} (${slip.slipId})", color = Slate400, fontSize = 10.5.sp)
                    Text("Net Pay: ₹ ${String.format(Locale.getDefault(), "%,.0f", slip.netSalaryPayable)}", color = FactoryEmerald, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onDownloadPdf,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onView,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        modifier = Modifier.testTag("view_payslip_btn_${slip.slipId}")
                    ) {
                        Text("Breakdown", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveRequestCard(req: EmployeeLeaveRequest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${req.leaveType} (${req.daysCount} Days)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                StatusBadge(status = req.status)
            }
            Text("Duration: ${req.startDate} to ${req.endDate}", color = PrecisionCyan, fontSize = 11.5.sp)
            Text("Reason: ${req.reason}", color = Slate400, fontSize = 11.sp)
        }
    }
}

@Composable
fun ExpenseClaimCard(claim: EmployeeExpenseClaim) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(claim.claimType, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("₹ ${String.format(Locale.getDefault(), "%,.0f", claim.amount)}", color = FactoryEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(claim.description, color = Slate400, fontSize = 11.sp)
            Text("Ref: ${claim.refNumber} • ${claim.billDate} • ${claim.status}", color = PrecisionCyan, fontSize = 10.5.sp)
        }
    }
}

@Composable
fun ShiftOptionBadge(label: String, timing: String, isSelected: Boolean) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) FlameOrange.copy(alpha = 0.2f) else Slate850)
            .border(1.dp, if (isSelected) FlameOrange else Slate800, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = if (isSelected) FlameOrange else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(timing, color = Slate400, fontSize = 9.5.sp)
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
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit = {}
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "OFFICIAL SALARY DISBURSEMENT SLIP",
                            color = FlameOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${slip.employeeName} (${slip.monthYear})",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    StatusBadge(status = "DISBURSED")
                }

                Text("Plant/Branch: ${slip.plantBranch} • UTR: ${slip.paymentUtr}", color = PrecisionCyan, fontSize = 11.sp)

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
                    SalaryLedgerRow("Basic Pay", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.basicPay)}")
                    SalaryLedgerRow("Dearness Allowance (DA)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.dearnessAllowance)}")
                    SalaryLedgerRow("House Rent Allowance (HRA)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.hra)}")
                    SalaryLedgerRow("Overtime Shift Pay", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.overtimeBonus)}")
                    Divider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                    SalaryLedgerRow("Gross Earnings", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.grossSalary)}", FactoryEmerald)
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
                    SalaryLedgerRow("Provident Fund (EPF 12%)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.pfDeduction)}")
                    SalaryLedgerRow("ESI Contribution", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.esiDeduction)}")
                    SalaryLedgerRow("Professional Tax (PT)", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.professionalTax)}")
                    Divider(color = Slate700, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
                    SalaryLedgerRow("Total Deductions", "₹ ${String.format(Locale.getDefault(), "%,.0f", slip.totalDeductions)}", Color(0xFFEF4444))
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportPdf,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrecisionCyan)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export PDF", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SalaryLedgerRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Slate400, fontSize = 11.sp)
        Text(value, color = valueColor, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
