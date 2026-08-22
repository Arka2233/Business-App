package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BottleneckStage
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.data.model.SupplyAlert
import com.example.data.model.UserRole
import com.example.ui.components.KarmakarBrandHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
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
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: KarmakarViewModel,
    onNavigateToBatches: () -> Unit,
    onNavigateToPos: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToDelivery: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val products by viewModel.products.collectAsState()
    val batches by viewModel.batches.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val bottlenecks by viewModel.bottleneckStages.collectAsState()
    val alerts by viewModel.supplyAlerts.collectAsState()

    val totalRevenue = orders.sumOf { it.totalAmount }
    val totalOrdersCount = orders.size
    val totalProducedMeters = batches.sumOf { it.producedMeters }
    val activeBatches = batches.filter { it.status == "RUNNING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Karmakar Enterprise Brand Identity Header
        item {
            KarmakarBrandHeader()
        }

        // Welcome & PDF Export Hero Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(18.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(Slate800)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Karmakar Enterprise Portal",
                                color = FlameOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Executive & Factory Overview",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Branch: ${currentUser?.branch ?: "Kharagpur Central Plant"}",
                                color = Slate400,
                                fontSize = 11.5.sp
                            )
                        }

                        // Live Plant Badge
                        StatusBadge(status = "RUNNING")
                    }

                    // Quick Summary Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Slate850)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickMetric(label = "Extrusion OEE", value = "88.4%", color = FactoryEmerald)
                        Divider(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp),
                            color = Slate700
                        )
                        QuickMetric(label = "Hourly Run Rate", value = "4,820 m/h", color = PrecisionCyan)
                        Divider(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp),
                            color = Slate700
                        )
                        QuickMetric(label = "Scrap Loss", value = "1.24%", color = WarningAmber)
                    }
                }
            }
        }

        // Primary KPI Metrics Grid
        item {
            Text(
                text = "COMMERCIAL & FINANCIAL METRICS",
                color = Slate400,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMetricCard(
                    title = "Total Gross Revenue",
                    value = "₹ ${String.format(Locale.getDefault(), "%,.0f", totalRevenue)}",
                    subtitle = "$totalOrdersCount Industrial Orders",
                    icon = Icons.Default.MonetizationOn,
                    accentColor = FactoryEmerald,
                    trend = "+18.4%",
                    modifier = Modifier.weight(1f)
                )

                StatMetricCard(
                    title = "Net Operating Profit",
                    value = "₹ ${String.format(Locale.getDefault(), "%,.0f", totalRevenue * 0.284)}",
                    subtitle = "28.4% Net Margin",
                    icon = Icons.Default.TrendingUp,
                    accentColor = FlameOrange,
                    trend = "+4.2%",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Production Throughput & Machine Utilization
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMetricCard(
                    title = "Produced Output",
                    value = "${String.format(Locale.getDefault(), "%,.0f", totalProducedMeters)} m",
                    subtitle = "${activeBatches.size} Lines Extruding Now",
                    icon = Icons.Default.PrecisionManufacturing,
                    accentColor = PrecisionCyan,
                    modifier = Modifier.weight(1f)
                )

                StatMetricCard(
                    title = "Resource Utilization",
                    value = "92.6 %",
                    subtitle = "4 Twin-Screw Extruders",
                    icon = Icons.Default.ElectricBolt,
                    accentColor = ElectricIndigo,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Manufacturing Bottlenecks Visualizer
        item {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Manufacturing Bottleneck Analyzer",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Real-time throughput (m/h) vs nominal line capacity",
                                color = Slate400,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrecisionCyan.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "8 Extrusion Stages",
                                color = PrecisionCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bottleneck stage rows
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        bottlenecks.forEach { stage ->
                            BottleneckStageRow(stage = stage)
                        }
                    }
                }
            }
        }

        // Automated Supply Chain & Downtime Alerts
        item {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = FlameOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Automated Supply Chain Alerts",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(DangerCrimson.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${alerts.size} Active",
                                color = DangerCrimson,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        alerts.forEach { alert ->
                            SupplyAlertItem(alert = alert)
                        }
                    }
                }
            }
        }

        // Active Extrusion Batches Live Preview
        item {
            SectionHeader(
                title = "Active Extrusion Batches",
                actionText = "View All Lines",
                onActionClick = onNavigateToBatches
            )
        }

        items(batches.take(2)) { batch ->
            ExtrusionBatchCompactCard(batch = batch, onClick = onNavigateToBatches)
        }

        // Quick POS / Order Actions Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToPos,
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.PointOfSale, contentDescription = null)
                        Text("Open POS Counter", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = onNavigateToInventory,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Inventory, contentDescription = null, tint = PrecisionCyan)
                        Text("Branch Stock", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Slate400, fontSize = 10.5.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BottleneckStageRow(stage: BottleneckStage) {
    val progress = (stage.currentThroughputMPerHour / stage.nominalCapacityMPerHour).toFloat().coerceIn(0f, 1f)
    val progressColor = when (stage.status) {
        "BOTTLENECK" -> DangerCrimson
        "CONGESTED" -> WarningAmber
        else -> FactoryEmerald
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Slate850)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stage.stageName,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            StatusBadge(status = stage.status)
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = progressColor,
            trackColor = Slate800
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Rate: ${stage.currentThroughputMPerHour.toInt()} / ${stage.nominalCapacityMPerHour.toInt()} m/h",
                color = Slate400,
                fontSize = 10.5.sp
            )
            Text(
                text = "Cycle: ${stage.cycleTimeSeconds}s • Op: ${stage.activeOperator}",
                color = Slate400,
                fontSize = 10.5.sp
            )
        }
    }
}

@Composable
fun SupplyAlertItem(alert: SupplyAlert) {
    val (iconColor, borderColor) = when (alert.severity) {
        "CRITICAL" -> Pair(DangerCrimson, DangerCrimson.copy(alpha = 0.4f))
        "WARNING" -> Pair(WarningAmber, WarningAmber.copy(alpha = 0.4f))
        else -> Pair(PrecisionCyan, PrecisionCyan.copy(alpha = 0.4f))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Slate900)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconColor.copy(alpha = 0.15f))
                .border(1.dp, iconColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = alert.title,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(iconColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = alert.affectedLineOrSilo,
                        color = iconColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = alert.description,
                color = Slate400,
                fontSize = 12.sp,
                lineHeight = 16.5.sp
            )
        }
    }
}

@Composable
fun ExtrusionBatchCompactCard(
    batch: ExtrusionBatch,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(Slate800)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(FlameOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = FlameOrange,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = batch.batchId,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = batch.lineId,
                            color = Slate400,
                            fontSize = 10.5.sp
                        )
                    }
                }
                StatusBadge(status = batch.status)
            }

            Text(
                text = batch.productName,
                color = PrecisionCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            val progress = (batch.producedMeters / batch.targetMeters).toFloat().coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = FlameOrange,
                trackColor = Slate800
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${batch.producedMeters.toInt()} / ${batch.targetMeters.toInt()} meters (${(progress * 100).toInt()}%)",
                    color = Slate400,
                    fontSize = 11.sp
                )
                Text(
                    text = "Melt: ${batch.meltTempCelsius}°C • Scrap: ${batch.scrapKg}kg",
                    color = Slate400,
                    fontSize = 11.sp
                )
            }
        }
    }
}
