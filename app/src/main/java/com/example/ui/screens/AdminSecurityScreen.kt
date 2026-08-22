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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditLogEntry
import com.example.data.model.Permission
import com.example.data.model.SupplyAlert
import com.example.data.model.ThirdPartyApiStatus
import com.example.data.model.UserRole
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricIndigo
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminSecurityScreen(
    viewModel: KarmakarViewModel
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: RBAC Matrix, 1: Supply Chain Alerts, 2: Third-Party APIs, 3: Audit Trail
    val rolePermissions by viewModel.rolePermissions.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val thirdPartyApis by viewModel.thirdPartyApis.collectAsState()
    val supplyAlerts by viewModel.supplyAlerts.collectAsState()

    var selectedRoleToEdit by remember { mutableStateOf(UserRole.FACTORY_MANAGER) }
    var showSimulateAlertDialog by remember { mutableStateOf(false) }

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
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ENTERPRISE GOVERNANCE & CONTROL",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Security, Alerts & Connectors",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Role tuning, automated IoT supply chain alerts, and ERP/Tally integration sync",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Tab Selector
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Slate900,
                    contentColor = FlameOrange,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = FlameOrange,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("RBAC", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Alerts", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                if (supplyAlerts.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(DangerCrimson)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("${supplyAlerts.size}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("APIs", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Audit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    // RBAC Matrix
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Select Role to Configure Permissions:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                                // Role selector pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(UserRole.FACTORY_MANAGER, UserRole.SALES_STAFF, UserRole.PLANT_ENGINEER, UserRole.EMPLOYEE).forEach { role ->
                                        val isSel = selectedRoleToEdit == role
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) FlameOrange else Slate850)
                                                .clickable { selectedRoleToEdit = role }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                role.displayName.substringBefore(" "),
                                                color = if (isSel) Color.White else Slate400,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = Slate800, thickness = 1.dp)

                                Text(
                                    text = "Permissions granted to ${selectedRoleToEdit.displayName}:",
                                    color = PrecisionCyan,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                val activePerms = rolePermissions[selectedRoleToEdit] ?: emptySet()

                                Permission.values().forEach { permission ->
                                    val isChecked = activePerms.contains(permission)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Slate850)
                                            .clickable { viewModel.toggleRolePermission(selectedRoleToEdit, permission) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { viewModel.toggleRolePermission(selectedRoleToEdit, permission) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = FlameOrange,
                                                uncheckedColor = Slate700
                                            )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(permission.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(permission.description, color = Slate400, fontSize = 10.5.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Automated Supply Chain Alerts & IoT Section
                    item {
                        AdminSupplyChainAlertsSection(
                            alerts = supplyAlerts,
                            onResolveAlert = { alertId ->
                                viewModel.resolveSupplyAlert(alertId)
                                Toast.makeText(context, "Alert resolved", Toast.LENGTH_SHORT).show()
                            },
                            onDispatchSiloRefill = { alertId, silo, tonnage ->
                                viewModel.dispatchSiloRefill(alertId, silo, tonnage.toDouble())
                                Toast.makeText(context, "Dispatched +${tonnage}T polymer compound to $silo", Toast.LENGTH_LONG).show()
                            },
                            onScheduleMaintenance = { alertId, equip ->
                                viewModel.scheduleMaintenanceShift(alertId, equip)
                                Toast.makeText(context, "Maintenance scheduled for $equip", Toast.LENGTH_LONG).show()
                            },
                            onSimulateAlertClick = { showSimulateAlertDialog = true }
                        )
                    }
                }

                2 -> {
                    // Third-Party API Connectors
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Integrated Cloud APIs", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text("Bidirectional sync with SAP S/4HANA, Tally & EDI", color = Slate400, fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = { viewModel.triggerThirdPartySync() },
                                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("sync_third_party_apis_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Sync, contentDescription = null, tint = Slate950, modifier = Modifier.size(16.dp))
                                            Text("Sync All", color = Slate950, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    thirdPartyApis.forEach { api ->
                                        ThirdPartyApiRow(api = api)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Audit Trail Table
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("System Audit Trail (${auditLogs.size})", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("SHA-256 Verified", color = FactoryEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(auditLogs) { log ->
                        AuditLogRow(log = log)
                    }
                }
            }
        }
    }

    if (showSimulateAlertDialog) {
        SimulateAnomalyAlertDialog(
            onDismiss = { showSimulateAlertDialog = false },
            onSimulate = { title, desc, sev, line ->
                viewModel.createSimulationAlert(title, desc, sev, line)
                showSimulateAlertDialog = false
                Toast.makeText(context, "Simulated anomaly alert triggered!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun ThirdPartyApiRow(api: ThirdPartyApiStatus) {
    val statusColor = when (api.status) {
        "CONNECTED" -> FactoryEmerald
        "SYNCING" -> FlameOrange
        else -> DangerCrimson
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Slate850)
            .border(1.dp, Slate800, RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(api.serviceName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(api.protocol, color = Slate400, fontSize = 10.5.sp)
            Text("Last sync: ${api.lastSyncTime} • Latency: ${api.latencyMs}ms", color = PrecisionCyan, fontSize = 10.5.sp)
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(statusColor.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(api.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AuditLogRow(log: AuditLogEntry) {
    val formatter = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault())
    val formattedTime = formatter.format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(10.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(log.actorName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(FlameOrange.copy(alpha = 0.15f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(log.role, color = FlameOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(formattedTime, color = Slate400, fontSize = 9.5.sp)
            }

            Text(log.details, color = PrecisionCyan, fontSize = 11.5.sp)
        }
    }
}

@Composable
fun AdminSupplyChainAlertsSection(
    alerts: List<SupplyAlert>,
    onResolveAlert: (String) -> Unit,
    onDispatchSiloRefill: (String, String, Int) -> Unit,
    onScheduleMaintenance: (String, String) -> Unit,
    onSimulateAlertClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(Slate800))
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
                Column {
                    Text("Automated IoT & Supply Chain Alerts", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Real-time resin levels, temperature variance & anomaly triggers", color = Slate400, fontSize = 11.sp)
                }

                Button(
                    onClick = onSimulateAlertClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Slate950, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Simulate", color = Slate950, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No active supply chain alerts. All systems nominal.", color = FactoryEmerald, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                alerts.forEach { alert ->
                    val isCritical = alert.severity == "CRITICAL"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate850),
                        shape = RoundedCornerShape(10.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = SolidColor(if (isCritical) DangerCrimson else WarningAmber)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(alert.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                StatusBadge(status = alert.severity)
                            }
                            Text(alert.description, color = Slate400, fontSize = 11.5.sp)
                            Text("Target: ${alert.affectedLineOrSilo}", color = PrecisionCyan, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (alert.affectedLineOrSilo.contains("Silo", ignoreCase = true)) {
                                    Button(
                                        onClick = { onDispatchSiloRefill(alert.id, alert.affectedLineOrSilo, 25) },
                                        colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Refill Silo (+25T)", fontSize = 11.sp, color = Slate950, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = { onScheduleMaintenance(alert.id, alert.affectedLineOrSilo) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Schedule Fix", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onResolveAlert(alert.id) },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text("Dismiss", fontSize = 11.sp, color = Slate400)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
