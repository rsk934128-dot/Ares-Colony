package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.AppLanguage
import com.example.game.ColonyCatalog
import com.example.game.ColonyEngine
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.LocalizedStrings
import com.example.game.ResourceRates
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltOutlineSubtle
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsTerracotta
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import kotlin.math.roundToInt

@Composable
fun CrewScreen(
    colony: ColonyState,
    rates: ResourceRates,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onCallSupplyPod: () -> Unit,
    onRepairAll: () -> Unit = {},
    onAssignColonist: (Int, Int?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val podCost = if ("orbital_trade" in colony.unlockedTechIds) 95 else 145
    val canOrderPod = colony.supplyPodCooldownSols == 0 && colony.credits >= podCost
    val repairTotalOre = ColonyEngine.getTotalRepairCostOre(colony)
    val damagedCount = colony.tiles.count { it.building != null && it.health < 99.0 }
    val earnedMedals = colony.unlockedAchievementIds.size
    val totalMedals = ColonyCatalog.achievements.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Colony Status, Repair All & Orbital Supply Card
        item {
            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BasaltOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.colonyStatusTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = OxygenCyan
                            )
                            Text(
                                text = "${colony.population} / ${rates.maxPopulation} ${strings.settlersLabel}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${strings.moraleLabel} ${colony.morale.roundToInt()}% • ${strings.scoreLabel} ${colony.score}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = OxygenCyan,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (colony.population.toFloat() / rates.maxPopulation.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = OxygenCyan,
                        trackColor = BasaltVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onCallSupplyPod,
                        enabled = canOrderPod,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarsTerracotta,
                            contentColor = BasaltVoid,
                            disabledContainerColor = BasaltElevated,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("call_supply_pod_button")
                    ) {
                        Icon(Icons.Rounded.Inventory2, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        val text = if (colony.supplyPodCooldownSols > 0) {
                            "${strings.supplyPodReadyIn} ${colony.supplyPodCooldownSols} ${strings.arrivedSolPrefix}"
                        } else {
                            "${strings.orderSupplyPod} ($podCost ${strings.credits})"
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    if (repairTotalOre > 0) {
                        Spacer(Modifier.height(8.dp))
                        val canRepairAll = colony.ore >= repairTotalOre
                        OutlinedButton(
                            onClick = onRepairAll,
                            enabled = canRepairAll,
                            border = BorderStroke(1.dp, if (canRepairAll) PowerAmber else BasaltOutlineSubtle),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("crew_repair_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = strings.repairAll,
                                tint = if (canRepairAll) PowerAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.repairAll} ($damagedCount) • $repairTotalOre ${strings.ore}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canRepairAll) PowerAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Achievement Medals Progress Tracker
        item {
            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PowerAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = strings.achievementsTitle,
                                tint = PowerAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.achievementsTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = PowerAmber
                            )
                        }
                        Text(
                            text = "$earnedMedals / $totalMedals ${strings.medalsEarnedLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = FoodEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (earnedMedals.toFloat() / totalMedals.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = PowerAmber,
                        trackColor = BasaltVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(Modifier.height(10.dp))

                    // 2-column medal grid
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColonyCatalog.achievements.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { medal ->
                                    val unlocked = medal.id in colony.unlockedAchievementIds
                                    Surface(
                                        color = if (unlocked) medal.accent.copy(alpha = 0.14f) else BasaltVoid.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (unlocked) medal.accent.copy(alpha = 0.55f) else BasaltOutlineSubtle
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (unlocked) Icons.Rounded.Star else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (unlocked) medal.accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = ColonyStrings.achievementTitle(medal, language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (unlocked) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = ColonyStrings.achievementDesc(medal, language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mission Milestones
        item {
            Text(
                text = strings.missionObjectives,
                style = MaterialTheme.typography.labelSmall,
                color = MarsCoral,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        items(ColonyCatalog.missionGoals, key = { it.id }) { goal ->
            val done = goal.id in colony.completedMissionIds
            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (done) FoodEmerald.copy(alpha = 0.5f) else BasaltOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (done) strings.doneLabel else strings.standbyLabel,
                        tint = if (done) FoodEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ColonyStrings.missionTitle(goal, language),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = ColonyStrings.missionDesc(goal, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (done) strings.doneLabel else "+${goal.rewardCredits}C",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (done) FoodEmerald else PowerAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Colonist Roster with quick assign/unassign chip
        item {
            Text(
                text = "${strings.colonistRoster} (${colony.population})",
                style = MaterialTheme.typography.labelSmall,
                color = OxygenCyan,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )
        }

        items(colony.colonists, key = { it.id }) { c ->
            val assignedTile = c.assignedTileIndex?.let { colony.tiles.getOrNull(it) }
            val assignedBuilding = assignedTile?.building
            val isSpecialtyMatch = assignedBuilding != null && assignedBuilding in c.role.preferredBuildings

            // Best candidate building to quick-assign if currently on standby
            val builtTiles = colony.tiles.filter { it.building != null }
            val occupiedIds = colony.colonists.mapNotNull { it.assignedTileIndex }.toSet()
            val bestCandidate = builtTiles
                .sortedWith(
                    compareByDescending<com.example.game.ColonyTile> { it.building in c.role.preferredBuildings }
                        .thenByDescending { it.index !in occupiedIds }
                )
                .firstOrNull()

            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isSpecialtyMatch) FoodEmerald.copy(alpha = 0.5f) else BasaltOutlineSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(c.role.accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = c.name.take(2).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = c.role.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${ColonyStrings.roleTitle(c.role, language)} • ${strings.arrivedSolPrefix} ${c.arrivedSol}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.role.accent
                        )
                        Text(
                            text = "${strings.hpLabel} ${c.health}% • ${strings.mrlLabel} ${c.morale}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (c.health > 65) MaterialTheme.colorScheme.onSurfaceVariant else AlertCrimson
                        )
                    }
                    Surface(
                        onClick = {
                            if (assignedBuilding != null) {
                                onAssignColonist(c.id, null)
                            } else if (bestCandidate != null) {
                                onAssignColonist(c.id, bestCandidate.index)
                            }
                        },
                        color = if (assignedBuilding != null) {
                            (if (isSpecialtyMatch) FoodEmerald else OxygenCyan).copy(alpha = 0.16f)
                        } else BasaltElevated,
                        border = BorderStroke(
                            1.dp,
                            if (assignedBuilding != null) {
                                (if (isSpecialtyMatch) FoodEmerald else OxygenCyan).copy(alpha = 0.6f)
                            } else BasaltOutlineSubtle
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roster_assign_${c.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = assignedBuilding?.let { ColonyStrings.buildingName(it, language) } ?: strings.standbyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (assignedBuilding != null) {
                                    if (isSpecialtyMatch) FoodEmerald else OxygenCyan
                                } else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = if (assignedBuilding != null) {
                                    if (isSpecialtyMatch) strings.specialtyBoostLabel else strings.crewBoostLabel
                                } else "+${strings.assignCrewTitle.take(6)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpecialtyMatch) FoodEmerald else PowerAmber,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
