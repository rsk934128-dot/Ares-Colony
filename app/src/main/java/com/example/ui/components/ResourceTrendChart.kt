package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ResourceSnapshot
import com.example.game.ResourceType
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltOutlineSubtle
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.WaterTeal

/**
 * Custom Jetpack Compose Canvas multi-line historical chart showing per-Sol trends
 * for Power, Oxygen, Water, and Food (or zoomed to a single resource inside the detail dialog).
 */
@Composable
fun ResourceTrendChart(
    history: List<ResourceSnapshot>,
    title: String,
    focusResource: ResourceType? = null,
    modifier: Modifier = Modifier
) {
    val series: List<Triple<String, Color, (ResourceSnapshot) -> Float>> = when (focusResource) {
        ResourceType.POWER -> listOf(Triple("Power", PowerAmber) { it.power.toFloat() })
        ResourceType.OXYGEN -> listOf(Triple("O₂", OxygenCyan) { it.oxygen.toFloat() })
        ResourceType.WATER -> listOf(Triple("Water", WaterTeal) { it.water.toFloat() })
        ResourceType.FOOD -> listOf(Triple("Food", FoodEmerald) { it.food.toFloat() })
        else -> listOf(
            Triple("PWR", PowerAmber) { it.power.toFloat() },
            Triple("O₂", OxygenCyan) { it.oxygen.toFloat() },
            Triple("H₂O", WaterTeal) { it.water.toFloat() },
            Triple("FOOD", FoodEmerald) { it.food.toFloat() }
        )
    }

    val safeData = if (history.size >= 2) history else {
        val seed = history.firstOrNull() ?: ResourceSnapshot(1, 95, 90, 86, 82, 4, 82)
        listOf(seed, seed.copy(sol = seed.sol + 1))
    }

    val maxValue = safeData.flatMap { snap -> series.map { it.third(snap) } }
        .maxOrNull()?.coerceAtLeast(100f) ?: 160f

    Surface(
        color = BasaltCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BasaltOutlineSubtle),
        modifier = modifier
            .fillMaxWidth()
            .testTag("resource_trend_chart")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Sol ${safeData.first().sol}–${safeData.last().sol}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (focusResource != null) 96.dp else 118.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BasaltVoid.copy(alpha = 0.65f))
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
                val w = size.width
                val h = size.height

                // Subtle horizontal guide lines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = BasaltOutlineSubtle.copy(alpha = 0.6f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                val stepX = if (safeData.size > 1) w / (safeData.size - 1) else w

                series.forEach { (_, color, extractor) ->
                    val path = Path()
                    val fillPath = Path()
                    safeData.forEachIndexed { idx, snap ->
                        val x = idx * stepX
                        val norm = (extractor(snap) / maxValue).coerceIn(0f, 1f)
                        val y = h - (norm * h)
                        if (idx == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        if (idx == safeData.lastIndex) {
                            fillPath.lineTo(x, h)
                            fillPath.close()
                        }
                    }

                    // Soft vertical fill gradient for single-resource view
                    if (series.size == 1) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(color.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                    }

                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(
                            width = if (series.size == 1) 4f else 2.8f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // End-point highlight dot
                    val last = safeData.last()
                    val lastNorm = (extractor(last) / maxValue).coerceIn(0f, 1f)
                    val endPt = Offset(w, h - lastNorm * h)
                    drawCircle(color = color, radius = 4.5f, center = endPt)
                }
            }

            if (series.size > 1) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    series.forEach { (label, color, _) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
