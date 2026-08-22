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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.ui.components.SectionHeader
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
fun ManufacturingScreen(
    viewModel: KarmakarViewModel
) {
    val batches by viewModel.batches.collectAsState()
    val products by viewModel.products.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var showNewBatchDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Slate950,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0.dp),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewBatchDialog = true },
                containerColor = FlameOrange,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("create_new_batch_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Batch")
                    Text("New Batch", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "EXTRUSION & BATCH CONTROL",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Pipe Manufacturing Floor",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Live telemetry from 4 Extrusion Lines & Quality Burst Testing Lab",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Extrusion Lines Status Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExtruderLinePill(line = "Line 1 (HDPE)", status = "ACTIVE", speed = "4.2 m/m", temp = "214°C", modifier = Modifier.weight(1f))
                    ExtruderLinePill(line = "Line 2 (CPVC)", status = "ACTIVE", speed = "9.8 m/m", temp = "198°C", modifier = Modifier.weight(1f))
                    ExtruderLinePill(line = "Line 3 (DWC)", status = "PAUSED", speed = "0.0 m/m", temp = "160°C", modifier = Modifier.weight(1f))
                    ExtruderLinePill(line = "Line 4 (UPVC)", status = "READY", speed = "Standby", temp = "180°C", modifier = Modifier.weight(1f))
                }
            }

            // Batches List
            item {
                SectionHeader(title = "Extrusion Batches (${batches.size})")
            }

            items(batches) { batch ->
                ExtrusionBatchDetailCard(
                    batch = batch,
                    onStatusChange = { newStatus ->
                        viewModel.updateBatchStatus(batch.batchId, newStatus)
                    },
                    onAddOutput = { addedMeters, addedScrap ->
                        viewModel.logBatchScrapAndOutput(
                            batchId = batch.batchId,
                            produced = batch.producedMeters + addedMeters,
                            scrap = batch.scrapKg + addedScrap
                        )
                    }
                )
            }
        }
    }

    if (showNewBatchDialog && products.isNotEmpty()) {
        NewBatchDialog(
            products = products,
            onDismiss = { showNewBatchDialog = false },
            onCreate = { batch ->
                viewModel.createBatch(batch)
                showNewBatchDialog = false
            }
        )
    }
}

@Composable
fun ExtruderLinePill(
    line: String,
    status: String,
    speed: String,
    temp: String,
    modifier: Modifier = Modifier
) {
    val statusColor = when (status) {
        "ACTIVE" -> FactoryEmerald
        "PAUSED" -> WarningAmber
        else -> PrecisionCyan
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Slate900)
            .border(1.dp, Slate800, RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(line, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(statusColor.copy(alpha = 0.2f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(status, color = statusColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        }
        Text(speed, color = Slate400, fontSize = 9.sp)
        Text(temp, color = FlameOrange, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ExtrusionBatchDetailCard(
    batch: ExtrusionBatch,
    onStatusChange: (String) -> Unit,
    onAddOutput: (Double, Double) -> Unit
) {
    var showAddOutputModal by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(Slate800)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = batch.batchId,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${batch.lineId} • ${batch.shift}",
                        color = Slate400,
                        fontSize = 11.sp
                    )
                }
                StatusBadge(status = batch.status)
            }

            // Pipe Product Name
            Text(
                text = batch.productName,
                color = PrecisionCyan,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )

            // Progress Bar
            val progress = (batch.producedMeters / batch.targetMeters).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (batch.status == "QA_PASSED") FactoryEmerald else FlameOrange,
                    trackColor = Slate800
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Output: ${batch.producedMeters.toInt()}m of ${batch.targetMeters.toInt()}m target (${(progress * 100).toInt()}%)",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Scrap: ${batch.scrapKg} kg",
                        color = if (batch.scrapKg > 25) DangerCrimson else WarningAmber,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Machine Telemetry Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate850)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BatchTelemetryItem(icon = Icons.Default.Thermostat, label = "Melt Temp", value = "${batch.meltTempCelsius}°C", color = FlameOrange)
                BatchTelemetryItem(icon = Icons.Default.Speed, label = "Line Speed", value = "${batch.extrusionSpeedMPerMin} m/m", color = PrecisionCyan)
                BatchTelemetryItem(icon = Icons.Default.Science, label = "Hydro Burst", value = "${batch.hydroPressureBar} Bar", color = FactoryEmerald)
                BatchTelemetryItem(icon = Icons.Default.Engineering, label = "Wall Sample", value = "${batch.wallThicknessSampleMm} mm", color = Color.White)
            }

            if (batch.notes.isNotBlank()) {
                Text(
                    text = "QA Notes: ${batch.notes}",
                    color = Slate400,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }

            // Quick Operator Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (batch.status == "RUNNING") {
                    OutlinedButton(
                        onClick = { onStatusChange("PAUSED") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pause", fontSize = 11.5.sp)
                    }

                    Button(
                        onClick = { showAddOutputModal = true },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("+ Log Output", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    Button(
                        onClick = { onStatusChange("QA_PASSED") },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = FactoryEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("QA Pass", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (batch.status == "PAUSED") {
                    Button(
                        onClick = { onStatusChange("RUNNING") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Resume Line", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (batch.status == "QA_PASSED") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(FactoryEmerald.copy(alpha = 0.15f))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓ Quality Certificate Issued • Staged for Multi-Branch Transit",
                            color = FactoryEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showAddOutputModal) {
        AddOutputModal(
            batch = batch,
            onDismiss = { showAddOutputModal = false },
            onConfirm = { m, s ->
                onAddOutput(m, s)
                showAddOutputModal = false
            }
        )
    }
}

@Composable
fun BatchTelemetryItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(label, color = Slate400, fontSize = 9.sp)
        Text(value, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBatchDialog(
    products: List<PipeProduct>,
    onDismiss: () -> Unit,
    onCreate: (ExtrusionBatch) -> Unit
) {
    var selectedProduct by remember { mutableStateOf(products.first()) }
    var selectedLine by remember { mutableStateOf("Extrusion Line #1 (Twin Screw)") }
    var targetMetersInput by remember { mutableStateOf("2000") }
    var operatorNameInput by remember { mutableStateOf("R. Karmakar") }
    var shiftInput by remember { mutableStateOf("Shift A (Morning)") }
    var meltTempInput by remember { mutableStateOf("210.0") }
    var speedInput by remember { mutableStateOf("4.5") }
    var expandedProductDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(18.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Commission New Extrusion Batch",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                // Product Selector Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedProductDropdown,
                    onExpandedChange = { expandedProductDropdown = !expandedProductDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedProduct.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Pipe SKU / Grade") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProductDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedProductDropdown,
                        onDismissRequest = { expandedProductDropdown = false },
                        modifier = Modifier.background(Slate900)
                    ) {
                        products.forEach { p ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(p.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${p.category} • Ø${p.diameterMm}mm • ${p.pressureClass}", color = Slate400, fontSize = 11.sp)
                                    }
                                },
                                onClick = {
                                    selectedProduct = p
                                    expandedProductDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = targetMetersInput,
                    onValueChange = { targetMetersInput = it },
                    label = { Text("Target Extrusion Length (Meters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = meltTempInput,
                        onValueChange = { meltTempInput = it },
                        label = { Text("Melt Temp (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = speedInput,
                        onValueChange = { speedInput = it },
                        label = { Text("Speed (m/min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FlameOrange,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                OutlinedTextField(
                    value = operatorNameInput,
                    onValueChange = { operatorNameInput = it },
                    label = { Text("Lead Extrusion Technician / Operator") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FlameOrange,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate400)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val targetM = targetMetersInput.toDoubleOrNull() ?: 2000.0
                            val temp = meltTempInput.toDoubleOrNull() ?: 210.0
                            val speed = speedInput.toDoubleOrNull() ?: 4.5
                            val batch = ExtrusionBatch(
                                batchId = "KE-BCH-2026-0${(90..99).random()}",
                                lineId = selectedLine,
                                productId = selectedProduct.id,
                                productName = selectedProduct.name,
                                targetMeters = targetM,
                                producedMeters = 0.0,
                                scrapKg = 0.0,
                                meltTempCelsius = temp,
                                extrusionSpeedMPerMin = speed,
                                status = "RUNNING",
                                hydroPressureBar = 24.0,
                                wallThicknessSampleMm = selectedProduct.wallThicknessMm,
                                operatorName = operatorNameInput.ifBlank { "Operator" },
                                shift = shiftInput,
                                notes = "Raw blend: ${selectedProduct.rawResinBlend}"
                            )
                            onCreate(batch)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Commission Batch", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddOutputModal(
    batch: ExtrusionBatch,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    var metersInput by remember { mutableStateOf("250") }
    var scrapInput by remember { mutableStateOf("2.5") }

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
                    text = "Log Shift Output: ${batch.batchId}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = metersInput,
                    onValueChange = { metersInput = it },
                    label = { Text("Meters Produced in this run") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrecisionCyan,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = scrapInput,
                    onValueChange = { scrapInput = it },
                    label = { Text("Scrap Generated (Kg)") },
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
                            val m = metersInput.toDoubleOrNull() ?: 0.0
                            val s = scrapInput.toDoubleOrNull() ?: 0.0
                            onConfirm(m, s)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrecisionCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Output", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
