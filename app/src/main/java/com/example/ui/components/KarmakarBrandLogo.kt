package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PrecisionCyan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

// Indian National Palette & Industrial Accents
val IndianSaffron = Color(0xFFFF7722)
val IndianSaffronLight = Color(0xFFFFA726)
val IndianEmerald = Color(0xFF10B981)
val IndianNavy = Color(0xFF0284C7)
val IndianGold = Color(0xFFF59E0B)

/**
 * Creative App Logo for Indian Customers representing Karmakar Enterprise:
 * - Concentric heavy-duty polymer pipe extrusion rings
 * - Indian Saffron & Emerald Green industrial gradient
 * - Bold 'K' pipe-fitting monogram
 * - Precision engineering bolt-flanges & BIS / Make In India quality indicators
 */
@Composable
fun KarmakarBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showIndianBadge: Boolean = false,
    animatedGlow: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_anim")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Slate900,
                        Slate950
                    )
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        IndianSaffron.copy(alpha = if (animatedGlow) pulseGlow else 0.8f),
                        IndianNavy.copy(alpha = 0.5f),
                        IndianEmerald.copy(alpha = if (animatedGlow) pulseGlow else 0.8f)
                    )
                ),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size * 0.84f)
        ) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = w * 0.44f

            // Outer Flange Ring (Saffron to Golden Orange)
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        IndianSaffron,
                        IndianGold,
                        Color.White.copy(alpha = 0.9f),
                        IndianEmerald,
                        IndianNavy,
                        IndianSaffron
                    )
                ),
                radius = radius,
                center = center,
                style = Stroke(width = w * 0.09f)
            )

            // Inner Polymer Bore Wall (Emerald to Navy)
            drawCircle(
                brush = Brush.linearGradient(
                    listOf(IndianNavy, IndianEmerald),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                radius = radius * 0.68f,
                center = center,
                style = Stroke(width = w * 0.06f)
            )

            // 4 Flange Bolts (Cardinal Points)
            val boltLength = w * 0.12f
            val boltWidth = w * 0.07f
            val boltColor = IndianGold

            // Top
            drawLine(boltColor, Offset(center.x, center.y - radius - boltLength / 2), Offset(center.x, center.y - radius + boltLength / 2), strokeWidth = boltWidth, cap = StrokeCap.Round)
            // Bottom
            drawLine(boltColor, Offset(center.x, center.y + radius - boltLength / 2), Offset(center.x, center.y + radius + boltLength / 2), strokeWidth = boltWidth, cap = StrokeCap.Round)
            // Left
            drawLine(boltColor, Offset(center.x - radius - boltLength / 2, center.y), Offset(center.x - radius + boltLength / 2, center.y), strokeWidth = boltWidth, cap = StrokeCap.Round)
            // Right
            drawLine(boltColor, Offset(center.x + radius - boltLength / 2, center.y), Offset(center.x + radius + boltLength / 2, center.y), strokeWidth = boltWidth, cap = StrokeCap.Round)

            // Stylized 'K' Monogram formed by heavy pipes
            val kStroke = w * 0.11f

            // Vertical Spine of 'K' (White with Metallic Highlight)
            val spineX = center.x - w * 0.14f
            val topY = center.y - h * 0.28f
            val botY = center.y + h * 0.28f
            val midY = center.y

            drawLine(
                color = Color.White,
                start = Offset(spineX, topY),
                end = Offset(spineX, botY),
                strokeWidth = kStroke,
                cap = StrokeCap.Round
            )

            // Upper Branch of 'K' (Indian Saffron)
            val upperBranchEndX = center.x + w * 0.24f
            val upperBranchEndY = center.y - h * 0.26f
            drawLine(
                color = IndianSaffronLight,
                start = Offset(spineX + w * 0.02f, midY),
                end = Offset(upperBranchEndX, upperBranchEndY),
                strokeWidth = kStroke,
                cap = StrokeCap.Round
            )

            // Lower Branch of 'K' (Indian Emerald Green)
            val lowerBranchEndX = center.x + w * 0.24f
            val lowerBranchEndY = center.y + h * 0.26f
            drawLine(
                color = IndianEmerald,
                start = Offset(spineX + w * 0.08f, midY - h * 0.05f),
                end = Offset(lowerBranchEndX, lowerBranchEndY),
                strokeWidth = kStroke,
                cap = StrokeCap.Round
            )

            // Central Core Jewel (Joint Fusion Bead)
            drawCircle(
                color = Color.White,
                radius = w * 0.045f,
                center = Offset(spineX + w * 0.03f, midY)
            )
        }
    }
}

/**
 * Full Brand Identity Header with Indian Industrial trust badges:
 * "Karmakar Enterprise • Make in India • BIS Certified"
 */
@Composable
fun KarmakarBrandHeader(
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Slate900)
            .border(1.dp, Slate800, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        KarmakarBrandLogo(size = if (isCompact) 42.dp else 52.dp, animatedGlow = true)

        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "KARMAKAR",
                color = Color.White,
                fontSize = if (isCompact) 16.sp else 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                lineHeight = if (isCompact) 18.sp else 20.sp
            )
            Text(
                text = "ENTERPRISE",
                color = IndianSaffron,
                fontSize = if (isCompact) 14.sp else 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                lineHeight = if (isCompact) 16.sp else 18.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Heavy Industrial Pipes • HDPE • CPVC • UPVC",
                color = Slate400,
                fontSize = if (isCompact) 10.sp else 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
