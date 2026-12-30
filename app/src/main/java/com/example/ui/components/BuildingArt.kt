package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.BuildingType
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsTerracotta
import com.example.ui.theme.OreSilver
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.ScienceViolet
import com.example.ui.theme.WaterTeal
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom procedural isometric-feel Martian structure illustrations drawn on Compose Canvas.
 * Continuous phase (0..1) drives subtle live animations (spinning turbines, pulsing beacons, shimmering solar wings).
 */
@Composable
fun BuildingGlyph(
    type: BuildingType,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val u = minOf(w, h)

        // Ground contact shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(cx - u * 0.36f, cy + u * 0.12f),
            size = Size(u * 0.72f, u * 0.24f)
        )

        when (type) {
            BuildingType.COMMAND_HUB -> drawCommandHub(cx, cy, u, animPhase)
            BuildingType.SOLAR_ARRAY -> drawSolarArray(cx, cy, u, animPhase)
            BuildingType.WIND_TURBINE -> drawWindTurbine(cx, cy, u, animPhase)
            BuildingType.BATTERY_BANK -> drawBatteryBank(cx, cy, u, animPhase)
            BuildingType.MOXIE_PLANT -> drawMoxiePlant(cx, cy, u, animPhase)
            BuildingType.ICE_EXTRACTOR -> drawIceExtractor(cx, cy, u, animPhase)
            BuildingType.HYDROPONICS -> drawHydroponics(cx, cy, u, animPhase)
            BuildingType.REGOLITH_MINE -> drawRegolithMine(cx, cy, u, animPhase)
            BuildingType.RESEARCH_LAB -> drawResearchLab(cx, cy, u, animPhase)
            BuildingType.LAUNCH_PAD -> drawLaunchPad(cx, cy, u, animPhase)
            BuildingType.HAB_DOME -> drawHabDome(cx, cy, u, animPhase)
            BuildingType.REC_DOME -> drawRecDome(cx, cy, u, animPhase)
        }
    }
}

private fun DrawScope.drawCommandHub(cx: Float, cy: Float, u: Float, phase: Float) {
    val pulse = (sin(phase * 6.283f) * 0.5f + 0.5f)
    // Metallic base ring
    drawOval(
        color = Color(0xFFCFD8E3),
        topLeft = Offset(cx - u * 0.35f, cy - u * 0.12f),
        size = Size(u * 0.70f, u * 0.38f)
    )
    // Geodesic main core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD0B5), MarsTerracotta, Color(0xFF6B2412)),
            center = Offset(cx - u * 0.06f, cy - u * 0.12f),
            radius = u * 0.32f
        ),
        radius = u * 0.25f,
        center = Offset(cx, cy - u * 0.02f)
    )
    // Geodesic strut lines
    drawCircle(
        color = BasaltVoid.copy(alpha = 0.55f),
        radius = u * 0.25f,
        center = Offset(cx, cy - u * 0.02f),
        style = Stroke(width = u * 0.028f)
    )
    // Antenna mast + pulsing beacon
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(cx, cy - u * 0.25f),
        end = Offset(cx, cy - u * 0.42f),
        strokeWidth = u * 0.032f
    )
    drawCircle(
        color = OxygenCyan.copy(alpha = 0.28f + pulse * 0.45f),
        radius = u * (0.09f + pulse * 0.04f),
        center = Offset(cx, cy - u * 0.42f)
    )
    drawCircle(
        color = OxygenCyan,
        radius = u * 0.045f,
        center = Offset(cx, cy - u * 0.42f)
    )
}

private fun DrawScope.drawSolarArray(cx: Float, cy: Float, u: Float, phase: Float) {
    val glint = sin(phase * 6.283f) * 0.5f + 0.5f
    // Two angled photovoltaic wings
    for (offsetX in listOf(-u * 0.18f, u * 0.12f)) {
        val path = Path().apply {
            moveTo(cx + offsetX - u * 0.14f, cy + u * 0.02f)
            lineTo(cx + offsetX - u * 0.05f, cy - u * 0.22f)
            lineTo(cx + offsetX + u * 0.20f, cy - u * 0.15f)
            lineTo(cx + offsetX + u * 0.11f, cy + u * 0.09f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF1E3A8A),
                    Color(0xFF2563EB).copy(alpha = 0.78f + glint * 0.22f),
                    Color(0xFF0EA5E9)
                ),
                start = Offset(cx - u * 0.3f, cy - u * 0.25f),
                end = Offset(cx + u * 0.3f, cy + u * 0.2f)
            )
        )
        drawPath(path, color = PowerAmber.copy(alpha = 0.7f), style = Stroke(width = u * 0.025f))
    }
    // Support struts
    drawLine(Color(0xFF94A3B8), Offset(cx - u * 0.16f, cy + u * 0.06f), Offset(cx - u * 0.16f, cy + u * 0.22f), strokeWidth = u * 0.04f)
    drawLine(Color(0xFF94A3B8), Offset(cx + u * 0.14f, cy + u * 0.06f), Offset(cx + u * 0.14f, cy + u * 0.22f), strokeWidth = u * 0.04f)
}

private fun DrawScope.drawWindTurbine(cx: Float, cy: Float, u: Float, phase: Float) {
    // Tower pole
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(cx, cy + u * 0.24f),
        end = Offset(cx, cy - u * 0.16f),
        strokeWidth = u * 0.055f
    )
    // Base pad
    drawOval(
        color = BasaltElevated,
        topLeft = Offset(cx - u * 0.16f, cy + u * 0.16f),
        size = Size(u * 0.32f, u * 0.12f)
    )
    // Spinning blades
    val hub = Offset(cx, cy - u * 0.16f)
    rotate(degrees = phase * 360f, pivot = hub) {
        for (angle in listOf(0f, 120f, 240f)) {
            rotate(degrees = angle, pivot = hub) {
                drawRoundRect(
                    color = Color(0xFFF8FAFC),
                    topLeft = Offset(cx - u * 0.028f, cy - u * 0.44f),
                    size = Size(u * 0.056f, u * 0.28f),
                    cornerRadius = CornerRadius(u * 0.03f, u * 0.03f)
                )
            }
        }
    }
    drawCircle(color = PowerAmber, radius = u * 0.065f, center = hub)
}

private fun DrawScope.drawBatteryBank(cx: Float, cy: Float, u: Float, phase: Float) {
    val glow = 0.5f + 0.5f * sin(phase * 6.283f)
    for (i in -1..1) {
        val x = cx + i * u * 0.21f
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(x - u * 0.08f, cy - u * 0.20f),
            size = Size(u * 0.16f, u * 0.42f),
            cornerRadius = CornerRadius(u * 0.04f, u * 0.04f)
        )
        drawRoundRect(
            color = PowerAmber.copy(alpha = 0.55f + glow * 0.45f),
            topLeft = Offset(x - u * 0.05f, cy - u * 0.06f),
            size = Size(u * 0.10f, u * 0.24f),
            cornerRadius = CornerRadius(u * 0.02f, u * 0.02f)
        )
        drawRoundRect(
            color = Color(0xFF64748B),
            topLeft = Offset(x - u * 0.08f, cy - u * 0.20f),
            size = Size(u * 0.16f, u * 0.42f),
            cornerRadius = CornerRadius(u * 0.04f, u * 0.04f),
            style = Stroke(width = u * 0.02f)
        )
    }
}

private fun DrawScope.drawMoxiePlant(cx: Float, cy: Float, u: Float, phase: Float) {
    val pulse = 0.5f + 0.5f * sin(phase * 6.283f)
    // Two pressurized O2 cylinders
    drawRoundRect(
        color = Color(0xFFCBD5E1),
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.16f),
        size = Size(u * 0.24f, u * 0.36f),
        cornerRadius = CornerRadius(u * 0.12f, u * 0.12f)
    )
    drawRoundRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(cx + u * 0.02f, cy - u * 0.22f),
        size = Size(u * 0.26f, u * 0.42f),
        cornerRadius = CornerRadius(u * 0.12f, u * 0.12f)
    )
    // Glowing cyan scrubber strips
    drawRoundRect(
        color = OxygenCyan.copy(alpha = 0.6f + pulse * 0.4f),
        topLeft = Offset(cx - u * 0.22f, cy - u * 0.02f),
        size = Size(u * 0.12f, u * 0.14f),
        cornerRadius = CornerRadius(u * 0.04f, u * 0.04f)
    )
    drawRoundRect(
        color = OxygenCyan.copy(alpha = 0.6f + pulse * 0.4f),
        topLeft = Offset(cx + u * 0.08f, cy - u * 0.08f),
        size = Size(u * 0.14f, u * 0.18f),
        cornerRadius = CornerRadius(u * 0.04f, u * 0.04f)
    )
}

private fun DrawScope.drawIceExtractor(cx: Float, cy: Float, u: Float, phase: Float) {
    val bob = sin(phase * 6.283f) * u * 0.03f
    // Glowing subsurface bore pit
    drawOval(
        color = WaterTeal.copy(alpha = 0.45f),
        topLeft = Offset(cx - u * 0.26f, cy + u * 0.08f),
        size = Size(u * 0.52f, u * 0.18f)
    )
    // Rig frame
    drawLine(Color(0xFFCBD5E1), Offset(cx - u * 0.22f, cy + u * 0.14f), Offset(cx, cy - u * 0.30f), strokeWidth = u * 0.048f)
    drawLine(Color(0xFFCBD5E1), Offset(cx + u * 0.22f, cy + u * 0.14f), Offset(cx, cy - u * 0.30f), strokeWidth = u * 0.048f)
    // Animated drill shaft
    drawLine(WaterTeal, Offset(cx, cy - u * 0.26f + bob), Offset(cx, cy + u * 0.18f + bob), strokeWidth = u * 0.065f)
    drawCircle(WaterTeal, radius = u * 0.07f, center = Offset(cx, cy - u * 0.28f))
}

private fun DrawScope.drawHydroponics(cx: Float, cy: Float, u: Float, phase: Float) {
    val glow = 0.5f + 0.5f * sin(phase * 6.283f)
    // Greenhouse glass arch
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(FoodEmerald.copy(alpha = 0.85f), Color(0xFF065F46))
        ),
        topLeft = Offset(cx - u * 0.32f, cy - u * 0.14f),
        size = Size(u * 0.64f, u * 0.34f),
        cornerRadius = CornerRadius(u * 0.17f, u * 0.17f)
    )
    // Inner glowing crop rows
    for (row in 0..1) {
        drawRoundRect(
            color = Color(0xFF6EE7B7).copy(alpha = 0.55f + glow * 0.35f),
            topLeft = Offset(cx - u * 0.22f, cy - u * 0.04f + row * u * 0.11f),
            size = Size(u * 0.44f, u * 0.06f),
            cornerRadius = CornerRadius(u * 0.03f, u * 0.03f)
        )
    }
    // White dome ribs
    for (rx in listOf(-u * 0.14f, 0f, u * 0.14f)) {
        drawLine(Color.White.copy(alpha = 0.65f), Offset(cx + rx, cy - u * 0.14f), Offset(cx + rx, cy + u * 0.20f), strokeWidth = u * 0.022f)
    }
}

private fun DrawScope.drawRegolithMine(cx: Float, cy: Float, u: Float, phase: Float) {
    val blink = 0.4f + 0.6f * sin(phase * 6.283f)
    // Industrial chassis
    drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(cx - u * 0.30f, cy - u * 0.10f),
        size = Size(u * 0.60f, u * 0.30f),
        cornerRadius = CornerRadius(u * 0.05f, u * 0.05f)
    )
    // Conveyor arm
    drawLine(OreSilver, Offset(cx - u * 0.20f, cy + u * 0.02f), Offset(cx + u * 0.24f, cy - u * 0.24f), strokeWidth = u * 0.07f)
    // Warning beacon
    drawCircle(PowerAmber.copy(alpha = blink), radius = u * 0.06f, center = Offset(cx + u * 0.24f, cy - u * 0.26f))
    // Ore pile
    drawCircle(Color(0xFF94A3B8), radius = u * 0.11f, center = Offset(cx - u * 0.18f, cy + u * 0.14f))
    drawCircle(Color(0xFFCBD5E1), radius = u * 0.07f, center = Offset(cx - u * 0.06f, cy + u * 0.17f))
}

private fun DrawScope.drawResearchLab(cx: Float, cy: Float, u: Float, phase: Float) {
    val pulse = 0.5f + 0.5f * sin(phase * 6.283f)
    // Lab dome module
    drawRoundRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.08f),
        size = Size(u * 0.56f, u * 0.28f),
        cornerRadius = CornerRadius(u * 0.10f, u * 0.10f)
    )
    // Glowing violet observatory cap
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFDDD6FE), ScienceViolet, Color(0xFF4C1D95))
        ),
        radius = u * 0.18f,
        center = Offset(cx, cy - u * 0.14f)
    )
    // Telemetry ring
    drawCircle(
        color = ScienceViolet.copy(alpha = 0.35f + pulse * 0.4f),
        radius = u * (0.20f + pulse * 0.08f),
        center = Offset(cx, cy - u * 0.14f),
        style = Stroke(width = u * 0.025f)
    )
}

private fun DrawScope.drawLaunchPad(cx: Float, cy: Float, u: Float, phase: Float) {
    // Octagonal pad slab
    drawOval(
        color = Color(0xFF334155),
        topLeft = Offset(cx - u * 0.36f, cy - u * 0.10f),
        size = Size(u * 0.72f, u * 0.36f)
    )
    drawOval(
        color = MarsCoral.copy(alpha = 0.75f),
        topLeft = Offset(cx - u * 0.26f, cy - u * 0.04f),
        size = Size(u * 0.52f, u * 0.24f),
        style = Stroke(width = u * 0.03f)
    )
    // Rocket silhouette on pad
    val path = Path().apply {
        moveTo(cx, cy - u * 0.42f)
        lineTo(cx + u * 0.09f, cy - u * 0.18f)
        lineTo(cx + u * 0.09f, cy + u * 0.08f)
        lineTo(cx - u * 0.09f, cy + u * 0.08f)
        lineTo(cx - u * 0.09f, cy - u * 0.18f)
        close()
    }
    drawPath(path, color = Color(0xFFF8FAFC))
    drawCircle(MarsTerracotta, radius = u * 0.035f, center = Offset(cx, cy - u * 0.18f))
    // Thruster glow tick
    val flicker = 0.4f + 0.6f * sin(phase * 12.566f)
    drawCircle(PowerAmber.copy(alpha = flicker), radius = u * 0.06f, center = Offset(cx, cy + u * 0.10f))
}

private fun DrawScope.drawHabDome(cx: Float, cy: Float, u: Float, phase: Float) {
    val warm = 0.7f + 0.3f * sin(phase * 6.283f)
    // Outer translucent dome shell
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF0C4A6E)),
            center = Offset(cx - u * 0.08f, cy - u * 0.12f),
            radius = u * 0.34f
        ),
        radius = u * 0.28f,
        center = Offset(cx, cy + u * 0.02f)
    )
    // Warm interior living quarters windows
    drawRoundRect(
        color = PowerAmber.copy(alpha = warm),
        topLeft = Offset(cx - u * 0.16f, cy + u * 0.02f),
        size = Size(u * 0.12f, u * 0.09f),
        cornerRadius = CornerRadius(u * 0.02f, u * 0.02f)
    )
    drawRoundRect(
        color = PowerAmber.copy(alpha = warm * 0.85f),
        topLeft = Offset(cx + u * 0.04f, cy + u * 0.02f),
        size = Size(u * 0.12f, u * 0.09f),
        cornerRadius = CornerRadius(u * 0.02f, u * 0.02f)
    )
    // White collar base
    drawOval(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(cx - u * 0.30f, cy + u * 0.14f),
        size = Size(u * 0.60f, u * 0.14f),
        style = Stroke(width = u * 0.04f)
    )
}

private fun DrawScope.drawRecDome(cx: Float, cy: Float, u: Float, phase: Float) {
    // Glass sphere enclosing vibrant emerald trees
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFD1FAE5), Color(0xFF059669), Color(0xFF064E3B))
        ),
        radius = u * 0.27f,
        center = Offset(cx, cy + u * 0.01f)
    )
    // Stylized park canopy puffs inside
    drawCircle(Color(0xFF34D399), radius = u * 0.11f, center = Offset(cx - u * 0.08f, cy + u * 0.03f))
    drawCircle(Color(0xFF6EE7B7), radius = u * 0.09f, center = Offset(cx + u * 0.09f, cy + u * 0.05f))
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = u * 0.27f,
        center = Offset(cx, cy + u * 0.01f),
        style = Stroke(width = u * 0.03f)
    )
}

fun terrainBadgeColor(type: com.example.game.TerrainType): Color = when (type) {
    com.example.game.TerrainType.ICE_VEIN -> WaterTeal
    com.example.game.TerrainType.ORE_DEPOSIT -> OreSilver
    com.example.game.TerrainType.RIDGE -> MarsCoral
    com.example.game.TerrainType.REGOLITH -> BasaltCard
}

// Compute quick angle helper if needed elsewhere
fun angleVec(phase: Float): Offset = Offset(cos(phase * 6.283f), sin(phase * 6.283f))
