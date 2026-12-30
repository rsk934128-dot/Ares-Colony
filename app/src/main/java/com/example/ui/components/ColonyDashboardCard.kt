package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.AppLanguage
import com.example.game.BuildingCategory
import com.example.game.ColonyEngine
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.LocalizedStrings
import com.example.game.ResourceRates
import com.example.game.ResourceType
import com.example.game.WeatherState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltOutline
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

/**
 * Storage cap constants aligned with ColonyEngine simulation limits.
 */
object ResourceCaps {
    const val OXYGEN_MAX = 120.0
    const val WATER_MAX = 220.0
    const val FOOD_MAX = 220.0
}

/**
 * Main colony dashboard panel showcasing the 4 vital life-support resource counters
 * (Power, Oxygen, Water, Food) with animated reserve meters, live per-Sol deltas,
 * low-reserve warning states, and secondary economy metrics (Ore, Science, Credits).
 */
@Composable
fun ColonyDashboardPanel(
    colony: ColonyState,
    rates: ResourceRates,
    isExpanded: Boolean,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onToggleExpanded: () -> Unit,
    onResourceTapped: (ResourceType) -> Unit,
    onRepairAll: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val powerWarning = colony.power < 20.0
    val oxygenWarning = colony.oxygen < 30.0
    val waterWarning = colony.water < 28.0
    val foodWarning = colony.food < 25.0
    val hasAnyAlert = powerWarning || oxygenWarning || waterWarning || foodWarning
    val repairTotalOre = ColonyEngine.getTotalRepairCostOre(colony)
    val damagedCount = colony.tiles.count { it.building != null && it.health < 99.0 }

    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasAnyAlert) AlertCrimson.copy(alpha = 0.65f) else BasaltOutlineSubtle
        ),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("colony_dashboard_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // Compact Dashboard Title + Expand/Collapse Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (hasAnyAlert) AlertCrimson else FoodEmerald)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hasAnyAlert) strings.dashboardAlert else strings.dashboardTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasAnyAlert) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.1.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${colony.score} ${strings.scorePts}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarsCoral,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onToggleExpanded,
                    modifier = Modifier.testTag("dashboard_expand_toggle")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse resource dashboard" else "Expand resource dashboard",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Row 1: Power & Oxygen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VitalResourceCounterCard(
                            label = strings.power,
                            unit = "MW",
                            current = colony.power,
                            capacity = rates.powerCapacity,
                            ratePerSol = rates.powerNet,
                            icon = Icons.Rounded.Bolt,
                            accent = PowerAmber,
                            isWarning = powerWarning,
                            lowLabel = strings.low,
                            testTag = "resource_counter_power",
                            onClick = { onResourceTapped(ResourceType.POWER) },
                            modifier = Modifier.weight(1f)
                        )
                        VitalResourceCounterCard(
                            label = strings.oxygen,
                            unit = "%",
                            current = colony.oxygen,
                            capacity = ResourceCaps.OXYGEN_MAX,
                            ratePerSol = rates.oxygenNet,
                            icon = Icons.Rounded.Air,
                            accent = OxygenCyan,
                            isWarning = oxygenWarning,
                            lowLabel = strings.low,
                            testTag = "resource_counter_oxygen",
                            onClick = { onResourceTapped(ResourceType.OXYGEN) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: Water & Food
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VitalResourceCounterCard(
                            label = strings.water,
                            unit = "kL",
                            current = colony.water,
                            capacity = ResourceCaps.WATER_MAX,
                            ratePerSol = rates.waterNet,
                            icon = Icons.Rounded.WaterDrop,
                            accent = WaterTeal,
                            isWarning = waterWarning,
                            lowLabel = strings.low,
                            testTag = "resource_counter_water",
                            onClick = { onResourceTapped(ResourceType.WATER) },
                            modifier = Modifier.weight(1f)
                        )
                        VitalResourceCounterCard(
                            label = strings.food,
                            unit = "kg",
                            current = colony.food,
                            capacity = ResourceCaps.FOOD_MAX,
                            ratePerSol = rates.foodNet,
                            icon = Icons.Rounded.Eco,
                            accent = FoodEmerald,
                            isWarning = foodWarning,
                            lowLabel = strings.low,
                            testTag = "resource_counter_food",
                            onClick = { onResourceTapped(ResourceType.FOOD) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    // Secondary Economy Bar (Ore | Science | Credits)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BasaltVoid.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SecondaryMetricItem(
                            icon = Icons.Rounded.Terrain,
                            label = strings.ore,
                            value = colony.ore.roundToInt(),
                            delta = rates.oreNet,
                            accent = OreSilver
                        )
                        SecondaryMetricItem(
                            icon = Icons.Rounded.Science,
                            label = strings.science,
                            value = colony.science.roundToInt(),
                            delta = rates.scienceNet,
                            accent = ScienceViolet
                        )
                        SecondaryMetricItem(
                            icon = Icons.Rounded.Toll,
                            label = strings.credits,
                            value = colony.credits.roundToInt(),
                            delta = rates.creditsNet,
                            accent = MarsCoral
                        )
                    }

                    // One-tap Repair All button shown only when structures need maintenance
                    if (repairTotalOre > 0) {
                        val canRepairAll = colony.ore >= repairTotalOre
                        Button(
                            onClick = onRepairAll,
                            enabled = canRepairAll,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PowerAmber.copy(alpha = 0.22f),
                                contentColor = PowerAmber,
                                disabledContainerColor = BasaltElevated,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = BorderStroke(1.dp, if (canRepairAll) PowerAmber.copy(alpha = 0.7f) else BasaltOutlineSubtle),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dashboard_repair_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = strings.repairAll,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${strings.repairAll} ($damagedCount) • $repairTotalOre ${strings.ore}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VitalResourceCounterCard(
    label: String,
    unit: String,
    current: Double,
    capacity: Double,
    ratePerSol: Double,
    icon: ImageVector,
    accent: Color,
    isWarning: Boolean,
    lowLabel: String = "LOW",
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeCap = capacity.coerceAtLeast(1.0)
    val targetFraction = (current / safeCap).toFloat().coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 350),
        label = "${label}_fill"
    )
    val activeAccent by animateColorAsState(
        targetValue = if (isWarning) AlertCrimson else accent,
        animationSpec = tween(durationMillis = 300),
        label = "${label}_accent"
    )

    val pulse = rememberInfiniteTransition(label = "${label}_pulse")
    val warnAlpha by pulse.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "${label}_warnAlpha"
    )

    val deltaInt = ratePerSol.roundToInt()
    val deltaLabel = if (deltaInt >= 0) "+$deltaInt" else "$deltaInt"
    val deltaColor = when {
        deltaInt > 0 -> FoodEmerald
        deltaInt < 0 -> AlertCrimson
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val currentInt = current.roundToInt()
    val capInt = capacity.roundToInt()
    val accessibleSummary = "$label: $currentInt of $capInt $unit, $deltaLabel per sol" +
        if (isWarning) ", low reserve warning" else ""

    Surface(
        onClick = onClick,
        color = if (isWarning) AlertCrimson.copy(alpha = 0.14f) else BasaltCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isWarning) 1.5.dp else 1.dp,
            color = if (isWarning) AlertCrimson.copy(alpha = warnAlpha) else accent.copy(alpha = 0.28f)
        ),
        modifier = modifier
            .semantics { contentDescription = accessibleSummary }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            // Icon + Resource Label + Delta Rate Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isWarning) Icons.Rounded.Warning else icon,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier
                            .size(16.dp)
                            .alpha(if (isWarning) warnAlpha else 1f)
                    )
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (deltaInt != 0) {
                        Icon(
                            imageVector = if (deltaInt > 0) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                            contentDescription = null,
                            tint = deltaColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = "$deltaLabel/s",
                        style = MaterialTheme.typography.labelSmall,
                        color = deltaColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Primary Numeric Counter + Capacity
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$currentInt",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 21.sp,
                            lineHeight = 23.sp
                        ),
                        color = if (isWarning) AlertCrimson else MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = if (isWarning) lowLabel else "/ $capInt",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isWarning) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isWarning) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Smooth Animated Reserve Progress Gauge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(BasaltVoid)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    activeAccent.copy(alpha = 0.72f),
                                    activeAccent
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun SecondaryMetricItem(
    icon: ImageVector,
    label: String,
    value: Int,
    delta: Double,
    accent: Color
) {
    val deltaInt = delta.roundToInt()
    val deltaText = if (deltaInt >= 0) "+$deltaInt" else "$deltaInt"
    val deltaColor = when {
        deltaInt > 0 -> FoodEmerald
        deltaInt < 0 -> AlertCrimson
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "$value",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp
        )
        Text(
            text = deltaText,
            style = MaterialTheme.typography.labelSmall,
            color = deltaColor,
            fontSize = 9.sp
        )
    }
}

/**
 * Interactive breakdown dialog shown when tapping any of the 4 vital resource counter cards.
 */
@Composable
fun ResourceDetailDialog(
    resource: ResourceType,
    colony: ColonyState,
    rates: ResourceRates,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onBuildCategory: (BuildingCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val current: Double
    val capacity: Double
    val net: Double
    val icon: ImageVector
    val accent: Color
    val targetCategory: BuildingCategory
    val actionLabel: String
    val tipText: String
    val resLabel = ColonyStrings.resourceLabel(resource, language)

    when (resource) {
        ResourceType.POWER -> {
            current = colony.power
            capacity = rates.powerCapacity
            net = rates.powerNet
            icon = Icons.Rounded.Bolt
            accent = PowerAmber
            targetCategory = BuildingCategory.ENERGY
            actionLabel = strings.buildEnergyAction
            tipText = if (language == AppLanguage.BENGALI) {
                when (colony.weather) {
                    WeatherState.DUST_STORM -> "ধূলিঝড়ে সোলার ৪২% কমে, কিন্তু উইন্ড টারবাইন +৬৫% বেশি বিদ্যুৎ দেয়।"
                    WeatherState.SOLAR_FLARE -> "সোলার সার্জে সোলার অ্যারে +৩৫% বেশি বিদ্যুৎ দেয়।"
                    else -> "ঝড়ে টিকে থাকতে সোলার, উইন্ড টারবাইন ও ব্যাটারি ব্যাংক একসাথে ব্যবহার করুন।"
                }
            } else {
                when (colony.weather) {
                    WeatherState.DUST_STORM -> "Dust Storm cuts Solar output to 42%, while Wind Turbines surge +65%."
                    WeatherState.SOLAR_FLARE -> "Solar Surge boosts Solar Arrays +35%."
                    else -> "Pair Solar Arrays with Wind Turbines on Basalt Ridges and Battery Banks for storm resilience."
                }
            }
        }
        ResourceType.OXYGEN -> {
            current = colony.oxygen
            capacity = ResourceCaps.OXYGEN_MAX
            net = rates.oxygenNet
            icon = Icons.Rounded.Air
            accent = OxygenCyan
            targetCategory = BuildingCategory.LIFE_SUPPORT
            actionLabel = strings.buildMoxieAction
            tipText = if (language == AppLanguage.BENGALI) {
                "প্রতিটি কলোনিস্ট নিয়মিত অক্সিজেন ব্যবহার করে। ভারসাম্য রাখতে মক্সি প্ল্যান্ট বা হাইড্রোপনিক্স যোগ করুন।"
            } else {
                "Each colonist consumes O₂ continuously. Add MOXIE Plants or Hydroponics to maintain a positive margin."
            }
        }
        ResourceType.WATER -> {
            current = colony.water
            capacity = ResourceCaps.WATER_MAX
            net = rates.waterNet
            icon = Icons.Rounded.WaterDrop
            accent = WaterTeal
            targetCategory = BuildingCategory.LIFE_SUPPORT
            actionLabel = strings.buildIceAction
            tipText = if (language == AppLanguage.BENGALI) {
                "বরফের স্তর (Ice Vein) টাইলসে আইস এক্সট্রাক্টর বসালে +৫০% বেশি পানি পাবেন।"
            } else {
                "Place Ice Extractors on glowing Ice Vein tiles for a +50% water extraction bonus."
            }
        }
        else -> {
            current = colony.food
            capacity = ResourceCaps.FOOD_MAX
            net = rates.foodNet
            icon = Icons.Rounded.Eco
            accent = FoodEmerald
            targetCategory = BuildingCategory.LIFE_SUPPORT
            actionLabel = strings.buildHydroAction
            tipText = if (language == AppLanguage.BENGALI) {
                "হাইড্রোপনিক্স ফার্ম তাজা ফসল, অতিরিক্ত অক্সিজেন এবং ক্রুদের মনোবল বাড়ায়।"
            } else {
                "Hydroponics farms grow fresh crops, generate bonus O₂, and raise overall crew morale."
            }
        }
    }

    val netInt = net.roundToInt()
    val netText = if (netInt >= 0) "+$netInt ${strings.perSolUnit}" else "$netInt ${strings.perSolUnit}"
    val fillPct = ((current / capacity.coerceAtLeast(1.0)) * 100.0).roundToInt().coerceIn(0, 100)

    // Gather per-structure summary contributing to this resource
    val contributors = colony.tiles.mapNotNull { tile ->
        val b = tile.building ?: return@mapNotNull null
        val raw = when (resource) {
            ResourceType.POWER -> b.powerDelta
            ResourceType.OXYGEN -> b.oxygenDelta
            ResourceType.WATER -> b.waterDelta
            ResourceType.FOOD -> b.foodDelta
            else -> 0.0
        }
        if (raw == 0.0) null else Triple(ColonyStrings.buildingName(b, language), tile.level, Pair(raw, tile.isPoweredOn || b == com.example.game.BuildingType.COMMAND_HUB))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = BasaltCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("resource_detail_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = resLabel,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$resLabel ${strings.reserveLabel}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${current.roundToInt()} / ${capacity.roundToInt()} ${resource.unit} ($fillPct%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                    Surface(
                        color = (if (netInt >= 0) FoodEmerald else AlertCrimson).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = netText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (netInt >= 0) FoodEmerald else AlertCrimson,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                ResourceTrendChart(
                    history = colony.history,
                    title = "${resLabel.uppercase()} ${strings.historySuffix}",
                    focusResource = resource
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = tipText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BasaltOutlineSubtle)
                Spacer(Modifier.height(10.dp))

                Text(
                    text = "${strings.activeStructures} (${contributors.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Spacer(Modifier.height(6.dp))

                if (contributors.isEmpty()) {
                    Text(
                        text = "${strings.noActiveStructures} $resLabel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        contributors.take(6).forEach { (name, level, rawPair) ->
                            val (raw, isOn) = rawPair
                            val sign = if (raw > 0) "+" else ""
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BasaltVoid.copy(alpha = 0.55f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$name (Mk.$level)" + if (!isOn) " • ${strings.poweredOffBadge}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isOn) MaterialTheme.colorScheme.onBackground else Color.Gray
                                )
                                Text(
                                    text = if (!isOn) strings.poweredOffBadge else "$sign${raw.roundToInt()} ${strings.baseLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!isOn) PowerAmber else if (raw > 0) FoodEmerald else AlertCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BasaltOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("resource_detail_close")
                    ) {
                        Text(strings.close, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onBuildCategory(targetCategory) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarsTerracotta,
                            contentColor = BasaltVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("resource_detail_build")
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
