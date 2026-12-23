package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrisisCategory
import com.example.model.MeterDelta
import com.example.model.WorldMeters
import com.example.ui.theme.BriefingSky
import com.example.ui.theme.CrisisCoral
import com.example.ui.theme.DiplomacyViolet
import com.example.ui.theme.EnergyLime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun categoryAccent(category: CrisisCategory): Color = when (category) {
    CrisisCategory.CLIMATE_WATER -> ResolutionTeal
    CrisisCategory.ENERGY_GRID -> EnergyLime
    CrisisCategory.CYBER_AI -> BriefingSky
    CrisisCategory.TRADE_ECONOMY -> SignalAmber
    CrisisCategory.GLOBAL_HEALTH -> CrisisCoral
    CrisisCategory.DIPLOMACY_SECURITY -> DiplomacyViolet
}

fun categoryIcon(category: CrisisCategory): ImageVector = when (category) {
    CrisisCategory.CLIMATE_WATER -> Icons.Rounded.WaterDrop
    CrisisCategory.ENERGY_GRID -> Icons.Rounded.Bolt
    CrisisCategory.CYBER_AI -> Icons.Rounded.Security
    CrisisCategory.TRADE_ECONOMY -> Icons.Rounded.ShowChart
    CrisisCategory.GLOBAL_HEALTH -> Icons.Rounded.HealthAndSafety
    CrisisCategory.DIPLOMACY_SECURITY -> Icons.Rounded.Public
}

/**
 * Subtle situation-room tactical grid backdrop for screens.
 */
@Composable
fun SituationGridBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val bg = MaterialTheme.colorScheme.background
    val lineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
    val glowColor = SignalAmber.copy(alpha = 0.06f)

    Box(modifier = modifier.fillMaxSize().background(bg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = lineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f,
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                )
                y += step
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.1f),
                    radius = size.width * 0.7f,
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.85f, size.height * 0.1f),
            )
        }
        content()
    }
}

/**
 * Animated radar hotspot overlay layered on top of the hero world map banner.
 */
@Composable
fun RadarHotspotsOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )
    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse2",
    )

    Canvas(modifier = modifier) {
        val hotspots = listOf(
            Triple(0.29f, 0.38f, BriefingSky),   // North America / Cyber
            Triple(0.49f, 0.34f, DiplomacyViolet), // Europe / Diplomacy
            Triple(0.58f, 0.45f, SignalAmber),   // Red Sea / Trade
            Triple(0.76f, 0.56f, ResolutionTeal),// SE Asia / Malacca
            Triple(0.29f, 0.61f, EnergyLime),    // Americas / Climate
        )
        hotspots.forEachIndexed { idx, (fx, fy, color) ->
            val p = if (idx % 2 == 0) pulse else ((pulse2 + idx * 0.17f) % 1f)
            val center = Offset(size.width * fx, size.height * fy)
            drawCircle(
                color = color.copy(alpha = (1f - p) * 0.55f),
                radius = 4.dp.toPx() + p * 18.dp.toPx(),
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )
            drawCircle(
                color = color,
                radius = 3.2.dp.toPx(),
                center = center,
            )
        }
    }
}

@Composable
fun MonoTagChip(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun StabilityGaugeBar(
    stability: Int,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    val animatedFraction by animateFloatAsState(
        targetValue = (stability.coerceIn(0, 100) / 100f),
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "stability",
    )
    val barColor by animateColorAsState(
        targetValue = when {
            stability >= 65 -> worldColors.success
            stability >= 38 -> worldColors.warning
            else -> worldColors.danger
        },
        label = "stabilityColor",
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "GLOBAL STABILITY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "$stability%",
                style = MaterialTheme.typography.labelMedium,
                color = barColor,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(barColor),
            )
        }
    }
}

@Composable
fun TimerRing(
    secondsRemaining: Int,
    totalSeconds: Int,
    timerEnabled: Boolean,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    val fraction by animateFloatAsState(
        targetValue = if (!timerEnabled) 1f else (secondsRemaining.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "timer",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            !timerEnabled -> worldColors.info
            secondsRemaining <= 6 -> worldColors.danger
            secondsRemaining <= 12 -> worldColors.warning
            else -> worldColors.info
        },
        label = "timerColor",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 4.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Text(
            text = if (timerEnabled) "${secondsRemaining}s" else "∞",
            style = MaterialTheme.typography.labelMedium,
            color = ringColor,
            fontWeight = FontWeight.Bold,
            fontSize = if (timerEnabled) 11.sp else 16.sp,
        )
    }
}

@Composable
fun WorldMetersStrip(
    meters: WorldMeters,
    delta: MeterDelta? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MiniMeterCell("STAB", meters.stability, delta?.stability ?: 0, ResolutionTeal, Modifier.weight(1f))
        MiniMeterCell("ECON", meters.economy, delta?.economy ?: 0, SignalAmber, Modifier.weight(1f))
        MiniMeterCell("TRST", meters.trust, delta?.trust ?: 0, BriefingSky, Modifier.weight(1f))
        MiniMeterCell("RESL", meters.resilience, delta?.resilience ?: 0, EnergyLime, Modifier.weight(1f))
    }
}

@Composable
private fun MiniMeterCell(
    label: String,
    value: Int,
    delta: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    val animatedFrac by animateFloatAsState(
        targetValue = (value.coerceIn(0, 100) / 100f),
        animationSpec = tween(420),
        label = label,
    )
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                )
                Text(
                    text = if (delta != 0) {
                        if (delta > 0) "+$delta" else "$delta"
                    } else "$value",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        delta > 0 -> worldColors.success
                        delta < 0 -> worldColors.danger
                        else -> accent
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                )
            }
            Spacer(Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFrac)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
        }
    }
}
