package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.AppLanguage
import com.example.game.BuildingType
import com.example.game.Colonist
import com.example.game.ColonyCatalog
import com.example.game.ColonyEngine
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.ColonyTile
import com.example.game.LocalizedStrings
import com.example.game.TerrainType
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltOutlineSubtle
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
fun TileInspectorPanel(
    tile: ColonyTile,
    colony: ColonyState,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onBuildHere: (BuildingType) -> Unit,
    onUpgrade: () -> Unit,
    onRepair: () -> Unit,
    onTogglePower: () -> Unit = {},
    onAssignColonist: (Int, Int?) -> Unit = { _, _ -> },
    onSalvage: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BasaltCard,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, BasaltOutlineSubtle),
        tonalElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            if (tile.building == null) {
                // Empty Sector: quick-build bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.sectorLabel} [${tile.row + 1},${tile.col + 1}] • ${ColonyStrings.terrainLabel(tile.terrain, language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = ColonyStrings.terrainHint(tile.terrain, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tile.terrain == TerrainType.REGOLITH) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else FoodEmerald
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_inspector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Prioritize buildings with terrain synergy first
                val ordered = ColonyCatalog.buildableTypes.sortedByDescending {
                    if (it.synergyTerrain == tile.terrain) 2
                    else if (colony.ore >= it.oreCost && colony.credits >= it.creditCost) 1
                    else 0
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ordered.forEach { b ->
                        val affordable = colony.ore >= b.oreCost && colony.credits >= b.creditCost
                        val synergy = b.synergyTerrain == tile.terrain
                        QuickBuildChip(
                            type = b,
                            affordable = affordable,
                            synergy = synergy,
                            language = language,
                            onClick = { onBuildHere(b) }
                        )
                    }
                }
            } else {
                // Built Structure Inspector
                val b = tile.building
                val canTogglePower = b != BuildingType.COMMAND_HUB
                val isPoweredOff = canTogglePower && !tile.isPoweredOn
                val canUpgrade = tile.level < 3
                val upOre = ColonyEngine.getUpgradeCostOre(b, tile.level)
                val upCr = ColonyEngine.getUpgradeCostCredits(b, tile.level)
                val affordUpgrade = canUpgrade && colony.ore >= upOre && colony.credits >= upCr
                val needsRepair = tile.health < 99.0
                val repairOre = ColonyEngine.getRepairCostOre(tile)
                val crewMult = ColonyEngine.getCrewBonusMultiplier(colony, tile.index)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BasaltVoid)
                            .padding(4.dp)
                    ) {
                        BuildingGlyph(
                            type = b,
                            animPhase = if (isPoweredOff) 0f else 0.25f,
                            modifier = Modifier.alpha(if (isPoweredOff) 0.4f else 1f)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = ColonyStrings.buildingName(b, language),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                            Surface(
                                color = PowerAmber.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Mk.${tile.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PowerAmber,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                            if (isPoweredOff) {
                                Surface(
                                    color = AlertCrimson.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = strings.poweredOffBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PowerAmber,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (crewMult > 1.0) {
                                Surface(
                                    color = (if (crewMult >= 1.29) FoodEmerald else OxygenCyan).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (crewMult >= 1.29) strings.specialtyBoostLabel else strings.crewBoostLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (crewMult >= 1.29) FoodEmerald else OxygenCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${strings.integrityLabel} ${tile.health.roundToInt()}% • ${ColonyStrings.terrainLabel(tile.terrain, language)}" +
                                if (!canTogglePower) " • ${strings.alwaysOnLabel}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tile.health < 60) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Output badges (reflecting terrain synergy, crew boost, and power state)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val mult = 1.0 + (tile.level - 1) * 0.55
                    val syn = if (b.synergyTerrain == tile.terrain) 1.5 else 1.0
                    val activeMult = if (isPoweredOff) 0.0 else crewMult
                    fun fmt(v: Double, s: String): String {
                        val r = (v * mult * (if (v > 0) syn * activeMult else if (isPoweredOff) 0.0 else 1.0)).roundToInt()
                        return if (r >= 0) "+$r $s" else "$r $s"
                    }
                    if (b.powerDelta != 0.0) YieldPill(fmt(b.powerDelta, "MW"), if (isPoweredOff) Color.Gray else PowerAmber)
                    if (b.oxygenDelta != 0.0) YieldPill(fmt(b.oxygenDelta, "O₂"), if (isPoweredOff) Color.Gray else OxygenCyan)
                    if (b.waterDelta != 0.0) YieldPill(fmt(b.waterDelta, "H₂O"), if (isPoweredOff) Color.Gray else WaterTeal)
                    if (b.foodDelta != 0.0) YieldPill(fmt(b.foodDelta, strings.food.take(4)), if (isPoweredOff) Color.Gray else FoodEmerald)
                    if (b.oreDelta != 0.0) YieldPill(fmt(b.oreDelta, "Ore"), if (isPoweredOff) Color.Gray else OreSilver)
                    if (b.scienceDelta != 0.0) YieldPill(fmt(b.scienceDelta, "Sci"), if (isPoweredOff) Color.Gray else ScienceViolet)
                    if (b.creditsDelta != 0.0) YieldPill(fmt(b.creditsDelta, "Cr"), if (isPoweredOff) Color.Gray else MarsCoral)
                    if (b.housingCapacity > 0) YieldPill("+${(b.housingCapacity * (1.0 + (tile.level - 1) * 0.5)).roundToInt()} ${strings.housingLabel}", OxygenCyan)
                    if (b.moraleBonus > 0 && !isPoweredOff) YieldPill("+${(b.moraleBonus * crewMult).roundToInt()}% ${strings.moraleLabel}", FoodEmerald)
                }

                // Crew Assignment Quick-Strip
                if (colony.colonists.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${strings.assignCrewTitle} • ${strings.tapToAssignHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OxygenCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    val sortedCrew = colony.colonists.sortedWith(
                        compareByDescending<Colonist> { it.assignedTileIndex == tile.index }
                            .thenByDescending { b in it.role.preferredBuildings }
                            .thenByDescending { it.assignedTileIndex == null }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sortedCrew.forEach { crew ->
                            val isAssignedHere = crew.assignedTileIndex == tile.index
                            val isMatch = b in crew.role.preferredBuildings
                            val chipAccent = when {
                                isAssignedHere && isMatch -> FoodEmerald
                                isAssignedHere -> OxygenCyan
                                isMatch -> FoodEmerald.copy(alpha = 0.75f)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                onClick = {
                                    onAssignColonist(crew.id, if (isAssignedHere) null else tile.index)
                                },
                                color = if (isAssignedHere) chipAccent.copy(alpha = 0.22f) else BasaltElevated,
                                border = BorderStroke(
                                    width = if (isAssignedHere) 1.5.dp else 1.dp,
                                    color = if (isAssignedHere) chipAccent else if (isMatch) FoodEmerald.copy(alpha = 0.45f) else BasaltOutlineSubtle
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("assign_crew_${crew.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(crew.role.accent.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isAssignedHere) Icons.Rounded.Star else Icons.Rounded.Person,
                                            contentDescription = crew.name,
                                            tint = if (isAssignedHere) chipAccent else crew.role.accent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = crew.name.substringBefore(" "),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = if (isAssignedHere) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (isAssignedHere) {
                                                "${ColonyStrings.roleTitle(crew.role, language)} • ${if (isMatch) strings.specialtyBoostLabel else strings.crewBoostLabel}"
                                            } else if (isMatch) {
                                                "${ColonyStrings.roleTitle(crew.role, language)} ${strings.specialtyBoostLabel}"
                                            } else {
                                                ColonyStrings.roleTitle(crew.role, language)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = chipAccent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Actions row: Upgrade | Power Toggle | Repair | Salvage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (canUpgrade) {
                        Button(
                            onClick = onUpgrade,
                            enabled = affordUpgrade,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MarsTerracotta,
                                contentColor = BasaltVoid,
                                disabledContainerColor = BasaltElevated,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("upgrade_tile_button")
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Mk.${tile.level + 1} (${upOre}O/${upCr}C)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (canTogglePower) {
                        val toggleColor = if (tile.isPoweredOn) FoodEmerald else PowerAmber
                        OutlinedButton(
                            onClick = onTogglePower,
                            border = BorderStroke(1.dp, toggleColor.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                                .testTag("toggle_power_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = if (tile.isPoweredOn) strings.powerOff else strings.powerOn,
                                tint = toggleColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (tile.isPoweredOn) strings.poweredOffBadge else "ON",
                                style = MaterialTheme.typography.labelMedium,
                                color = toggleColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (needsRepair) {
                        OutlinedButton(
                            onClick = onRepair,
                            enabled = colony.ore >= repairOre,
                            border = BorderStroke(1.dp, PowerAmber.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("repair_tile_button")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = strings.repairOne, tint = PowerAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${repairOre}O",
                                style = MaterialTheme.typography.labelMedium,
                                color = PowerAmber
                            )
                        }
                    }

                    if (b.salvageable) {
                        OutlinedButton(
                            onClick = onSalvage,
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("salvage_tile_button")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = strings.salvageLabel,
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickBuildChip(
    type: BuildingType,
    affordable: Boolean,
    synergy: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = affordable,
        color = if (synergy) FoodEmerald.copy(alpha = 0.14f) else BasaltElevated,
        border = BorderStroke(
            width = if (synergy) 1.5.dp else 1.dp,
            color = if (synergy) FoodEmerald else if (affordable) type.accent.copy(alpha = 0.45f) else BasaltOutlineSubtle
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(106.dp)
            .testTag("quick_build_${type.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(34.dp)) {
                BuildingGlyph(type = type, animPhase = 0.1f)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = if (language == AppLanguage.ENGLISH) type.shortName else ColonyStrings.buildingName(type, language),
                style = MaterialTheme.typography.labelMedium,
                color = if (affordable) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = "${type.oreCost}O • ${type.creditCost}C",
                style = MaterialTheme.typography.labelSmall,
                color = if (affordable) MarsCoral else AlertCrimson,
                maxLines = 1
            )
            if (synergy) {
                Text(
                    text = "+50%",
                    style = MaterialTheme.typography.labelSmall,
                    color = FoodEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun YieldPill(text: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
