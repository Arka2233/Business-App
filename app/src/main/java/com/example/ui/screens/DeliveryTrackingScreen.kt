package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomerOrder
import com.example.ui.components.StatusBadge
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryTrackingScreen(
    viewModel: KarmakarViewModel
) {
    val orders by viewModel.orders.collectAsState()
    val activeTrackingOrder by viewModel.activeTrackingOrder.collectAsState()

    var expandedOrderDropdown by remember { mutableStateOf(false) }

    val currentOrder = activeTrackingOrder ?: orders.firstOrNull()

    // Pulse animation for live vehicle on map
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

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
            // Screen Header
            item {
                Column {
                    Text(
                        text = "FLEET LOGISTICS & TELEMETRY",
                        color = FlameOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Live Delivery Tracking",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Heavy Pipe Transport Fleet with Live GPS & Highway Route Telemetry",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }

            // Order Selector Dropdown
            if (orders.isNotEmpty()) {
                item {
                    ExposedDropdownMenuBox(
                        expanded = expandedOrderDropdown,
                        onExpandedChange = { expandedOrderDropdown = !expandedOrderDropdown }
                    ) {
                        OutlinedTextField(
                            value = currentOrder?.let { "${it.orderId} - ${it.customerName}" } ?: "Select Order",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Consignment / Order ID to Track") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOrderDropdown) },
                            leadingIcon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = FlameOrange) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("select_order_tracking_dropdown"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FlameOrange,
                                unfocusedBorderColor = Slate800,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedOrderDropdown,
                            onDismissRequest = { expandedOrderDropdown = false },
                            modifier = Modifier.background(Slate900)
                        ) {
                            orders.forEach { o ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("${o.orderId} • ${o.customerName}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Status: ${o.orderStatus} • ₹${String.format(Locale.getDefault(), "%,.0f", o.totalAmount)}", color = Slate400, fontSize = 11.sp)
                                        }
                                    },
                                    onClick = {
                                        viewModel.setActiveTrackingOrder(o)
                                        expandedOrderDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (currentOrder != null) {
                // Interactive Route Map Canvas Card
                item {
                    LiveFleetMapCard(
                        order = currentOrder,
                        pulseScale = pulseScale
                    )
                }

                // Driver & Telemetry Card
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(PrecisionCyan.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = PrecisionCyan)
                                    }
                                    Column {
                                        Text(currentOrder.driverName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("Heavy Transport Pilot • ${currentOrder.driverPhone}", color = Slate400, fontSize = 11.sp)
                                    }
                                }

                                StatusBadge(status = currentOrder.orderStatus)
                            }

                            // Telemetry Stats Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Slate850)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Vehicle Plate", color = Slate400, fontSize = 10.sp)
                                    Text(currentOrder.vehicleNumber.substringBefore(" "), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("GPS Velocity", color = Slate400, fontSize = 10.sp)
                                    Text("54 km/h", color = FactoryEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Slate700)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Est. Arrival", color = Slate400, fontSize = 10.sp)
                                    Text("${currentOrder.etaMinutes} mins", color = FlameOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Delivery Milestone Timeline
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(16.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Consignment Milestones",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            TimelineStep(
                                stepNumber = "1",
                                title = "Order Placed & Payment Cleared",
                                subtitle = "Payment mode: ${currentOrder.paymentMethod} • Status: ${currentOrder.paymentStatus}",
                                isDone = true,
                                isCurrent = false
                            )

                            TimelineStep(
                                stepNumber = "2",
                                title = "Extrusion & Quality Burst Testing (IS 4984)",
                                subtitle = "Twin-screw extrusion lines passed 24 Bar hydrostatic test",
                                isDone = true,
                                isCurrent = false
                            )

                            TimelineStep(
                                stepNumber = "3",
                                title = "Bundled & Staged at Bay #4 (Kharagpur Plant)",
                                subtitle = "${currentOrder.totalMeters.toInt()} meters pipe loaded on flatbed trailer",
                                isDone = true,
                                isCurrent = false
                            )

                            TimelineStep(
                                stepNumber = "4",
                                title = "In-Transit on NH-16 (Kolaghat Express Corridor)",
                                subtitle = "En route to ${currentOrder.deliveryDestination} • ETA: ${currentOrder.etaMinutes} min",
                                isDone = currentOrder.orderStatus == "DELIVERED",
                                isCurrent = currentOrder.orderStatus == "IN_TRANSIT"
                            )

                            TimelineStep(
                                stepNumber = "5",
                                title = "Destination Arrival & Digital Gate Pass Signing",
                                subtitle = "Site contractor inspection & QR proof-of-delivery handover",
                                isDone = currentOrder.orderStatus == "DELIVERED",
                                isCurrent = false,
                                isLast = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveFleetMapCard(
    order: CustomerOrder,
    pulseScale: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        shape = RoundedCornerShape(16.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(FactoryEmerald)
                    )
                    Text("LIVE SATELLITE GPS TELEMETRY", color = Slate400, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text("NH-16 Corridor", color = PrecisionCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            // Custom Styled Map Canvas showing Route from Plant to Destination
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate950)
                    .border(1.dp, Slate800, RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid lines for high-tech telemetry look
                    for (i in 0..10) {
                        val x = (w / 10) * i
                        drawLine(
                            color = Color(0xFF1E293B),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1f
                        )
                    }
                    for (i in 0..6) {
                        val y = (h / 6) * i
                        drawLine(
                            color = Color(0xFF1E293B),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }

                    // Highway Route Path from Kharagpur to Kolkata Site
                    val path = Path().apply {
                        moveTo(w * 0.12f, h * 0.75f) // Kharagpur Plant
                        cubicTo(
                            w * 0.35f, h * 0.70f, // Debra
                            w * 0.50f, h * 0.45f, // Kolaghat Toll
                            w * 0.65f, h * 0.50f  // Uluberia
                        )
                        cubicTo(
                            w * 0.75f, h * 0.55f, // Vidyasagar Setu
                            w * 0.85f, h * 0.25f, // Salt Lake Bypass
                            w * 0.90f, h * 0.20f  // Destination Site
                        )
                    }

                    // Draw route shadow & main line
                    drawPath(
                        path = path,
                        color = PrecisionCyan.copy(alpha = 0.3f),
                        style = Stroke(width = 8f)
                    )
                    drawPath(
                        path = path,
                        color = PrecisionCyan,
                        style = Stroke(width = 3.5f)
                    )

                    // Origin Node (Kharagpur Plant)
                    drawCircle(
                        color = FlameOrange,
                        radius = 8f,
                        center = Offset(w * 0.12f, h * 0.75f)
                    )

                    // Destination Node (Kolkata Site)
                    drawCircle(
                        color = FactoryEmerald,
                        radius = 8f,
                        center = Offset(w * 0.90f, h * 0.20f)
                    )

                    // Live Moving Truck Position
                    val truckX = w * 0.58f
                    val truckY = h * 0.48f

                    // Pulsing radar ripple
                    drawCircle(
                        color = FlameOrange.copy(alpha = 0.25f),
                        radius = 16f * pulseScale,
                        center = Offset(truckX, truckY)
                    )

                    drawCircle(
                        color = FlameOrange,
                        radius = 9f,
                        center = Offset(truckX, truckY)
                    )
                }

                // Map Legend Overlay Elements
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Slate900.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "● Origin: Kharagpur Plant Bay #4",
                        color = FlameOrange,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Slate900.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "● Dest: Salt Lake Pier 142 Site",
                        color = FactoryEmerald,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Origin / Dest text info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Dispatched: ${order.branchDispatchedFrom}",
                    color = Slate400,
                    fontSize = 11.sp
                )
                Text(
                    text = "Consignment: ${order.itemsSummary}",
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TimelineStep(
    stepNumber: String,
    title: String,
    subtitle: String,
    isDone: Boolean,
    isCurrent: Boolean,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> FactoryEmerald
                            isCurrent -> FlameOrange
                            else -> Slate800
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                } else {
                    Text(stepNumber, color = if (isCurrent) Color.White else Slate400, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .background(if (isDone) FactoryEmerald else Slate800)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isCurrent) FlameOrange else Color.White,
                fontSize = 12.5.sp,
                fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = Slate400,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )
        }
    }
}
