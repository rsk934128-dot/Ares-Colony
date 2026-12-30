package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AppLanguage
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.ResourceRates
import com.example.game.WeatherState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltOutlineSubtle
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsTerracotta
import com.example.ui.theme.OreSilver
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.ScienceViolet
import com.example.ui.theme.WaterTeal
import kotlin.math.roundToInt

@Composable
fun TelemetryHeader(
    colony: ColonyState,
    rates: ResourceRates,
    onTogglePause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onReturnHome: () -> Unit,
    onOpenSettings: () -> Unit = {},
    showCompactResources: Boolean = true,
    language: AppLanguage = AppLanguage.ENGLISH,
    modifier: Modifier = Modifier
) {
    val weatherIcon = when (colony.weather) {
        WeatherState.CLEAR -> Icons.Rounded.WbSunny
        WeatherState.DUST_STORM -> Icons.Rounded.Air
        WeatherState.SOLAR_FLARE -> Icons.Rounded.Warning
        WeatherState.COLD_SNAP -> Icons.Rounded.AcUnit
    }
    val weatherColor by animateColorAsState(
        targetValue = colony.weather.accent,
        animationSpec = tween(400),
        label = "weatherColor"
    )
    val pulse = rememberInfiniteTransition(label = "alertPulse")
    val stormAlpha by pulse.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "stormAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(BasaltVoid, BasaltSurface)
                )
            )
            .padding(top = 4.dp, bottom = 6.dp)
    ) {
        // Top Command Row: Home | Sol Ring | Weather Pill | Pause/Speed
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onReturnHome,
                modifier = Modifier.testTag("home_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Return to title screen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Sol progress dial + number
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(36.dp)) {
                    drawArc(
                        color = BasaltOutlineSubtle,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 3.5.dp.toPx())
                    )
                    drawArc(
                        color = MarsTerracotta,
                        startAngle = -90f,
                        sweepAngle = colony.solProgress.coerceIn(0f, 1f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${colony.sol}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SOL ${colony.sol}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarsCoral,
                    letterSpacing = 1.2.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.alpha(if (colony.weather == WeatherState.CLEAR) 1f else stormAlpha)
                ) {
                    val wLabel = ColonyStrings.weatherLabel(colony.weather, language)
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = wLabel,
                        tint = weatherColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = wLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = weatherColor,
                        maxLines = 1
                    )
                }
            }

            // Population / Morale quick pill
            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BasaltOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = "Colonists",
                        tint = OxygenCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${colony.population}/${rates.maxPopulation}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = if (colony.morale >= 50) Icons.Rounded.SentimentSatisfied else Icons.Rounded.SentimentVeryDissatisfied,
                        contentDescription = "Morale",
                        tint = if (colony.morale >= 65) FoodEmerald else if (colony.morale >= 45) PowerAmber else AlertCrimson,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${colony.morale.roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (colony.morale >= 65) FoodEmerald else if (colony.morale >= 45) PowerAmber else AlertCrimson
                    )
                }
            }

            // Pause button (48dp touch target)
            IconButton(
                onClick = onTogglePause,
                modifier = Modifier.testTag("pause_toggle_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (colony.speedMultiplier == 0) MarsTerracotta else BasaltCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (colony.speedMultiplier == 0) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (colony.speedMultiplier == 0) {
                            stringResource(R.string.action_play)
                        } else {
                            stringResource(R.string.action_pause)
                        },
                        tint = if (colony.speedMultiplier == 0) BasaltVoid else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Speed cycle button (48dp touch target)
            Surface(
                onClick = onCycleSpeed,
                color = BasaltCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (colony.speedMultiplier > 1) MarsTerracotta else BasaltOutlineSubtle),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("speed_cycle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = stringResource(R.string.action_speed_toggle),
                        tint = if (colony.speedMultiplier > 1) MarsCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${if (colony.speedMultiplier == 0) 1 else colony.speedMultiplier}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (colony.speedMultiplier > 1) MarsCoral else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showCompactResources) {
            Spacer(Modifier.height(4.dp))

            // Scrollable live telemetry resource strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ResourceChip(
                    icon = Icons.Rounded.Bolt,
                    label = "PWR",
                    value = colony.power.roundToInt(),
                    delta = rates.powerNet,
                    accent = PowerAmber,
                    isWarning = colony.power < 20
                )
                ResourceChip(
                    icon = Icons.Rounded.Air,
                    label = "O₂",
                    value = colony.oxygen.roundToInt(),
                    delta = rates.oxygenNet,
                    accent = OxygenCyan,
                    isWarning = colony.oxygen < 30
                )
                ResourceChip(
                    icon = Icons.Rounded.WaterDrop,
                    label = "H₂O",
                    value = colony.water.roundToInt(),
                    delta = rates.waterNet,
                    accent = WaterTeal,
                    isWarning = colony.water < 28
                )
                ResourceChip(
                    icon = Icons.Rounded.Eco,
                    label = "FOOD",
                    value = colony.food.roundToInt(),
                    delta = rates.foodNet,
                    accent = FoodEmerald,
                    isWarning = colony.food < 25
                )
                ResourceChip(
                    icon = Icons.Rounded.Terrain,
                    label = "ORE",
                    value = colony.ore.roundToInt(),
                    delta = rates.oreNet,
                    accent = OreSilver,
                    isWarning = false
                )
                ResourceChip(
                    icon = Icons.Rounded.Science,
                    label = "SCI",
                    value = colony.science.roundToInt(),
                    delta = rates.scienceNet,
                    accent = ScienceViolet,
                    isWarning = false
                )
                ResourceChip(
                    icon = Icons.Rounded.Toll,
                    label = "CR",
                    value = colony.credits.roundToInt(),
                    delta = rates.creditsNet,
                    accent = MarsCoral,
                    isWarning = false
                )
            }
        }
    }
}

@Composable
private fun ResourceChip(
    icon: ImageVector,
    label: String,
    value: Int,
    delta: Double,
    accent: Color,
    isWarning: Boolean
) {
    val border = if (isWarning) AlertCrimson.copy(alpha = 0.8f) else BasaltOutlineSubtle
    val deltaInt = delta.roundToInt()
    val deltaText = if (deltaInt >= 0) "+$deltaInt" else "$deltaInt"
    val deltaColor = when {
        deltaInt > 0 -> FoodEmerald
        deltaInt < 0 -> AlertCrimson
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = if (isWarning) AlertCrimson.copy(alpha = 0.14f) else BasaltCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isWarning) AlertCrimson else accent,
                modifier = Modifier.size(14.dp)
            )
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$value",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isWarning) AlertCrimson else MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelSmall,
                        color = deltaColor
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
    }
}
