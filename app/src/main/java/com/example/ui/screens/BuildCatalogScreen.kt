package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import com.example.game.BuildingCategory
import com.example.game.BuildingType
import com.example.game.ColonyCatalog
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.LocalizedStrings
import com.example.ui.components.BuildingGlyph
import com.example.ui.components.YieldPill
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
fun BuildCatalogScreen(
    colony: ColonyState,
    selectedCategory: BuildingCategory,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onSelectCategory: (BuildingCategory) -> Unit,
    onSelectBuildingToPlace: (BuildingType) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = ColonyCatalog.buildableTypes.filter { it.category == selectedCategory }

    Column(modifier = modifier.fillMaxSize()) {
        // Category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuildingCategory.entries.forEach { cat ->
                FilterChip(
                    selected = cat == selectedCategory,
                    onClick = { onSelectCategory(cat) },
                    label = {
                        Text(
                            text = ColonyStrings.categoryLabel(cat, language),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MarsTerracotta,
                        selectedLabelColor = BasaltVoid,
                        containerColor = BasaltCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = cat == selectedCategory,
                        borderColor = BasaltOutlineSubtle,
                        selectedBorderColor = MarsTerracotta
                    ),
                    modifier = Modifier.testTag("build_cat_${cat.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.name }) { type ->
                val affordable = colony.ore >= type.oreCost && colony.credits >= type.creditCost
                val countBuilt = colony.tiles.count { it.building == type }

                Surface(
                    color = BasaltCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (affordable) type.accent.copy(alpha = 0.35f) else BasaltOutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BasaltVoid)
                                    .padding(6.dp)
                            ) {
                                BuildingGlyph(type = type, animPhase = 0.2f)
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = ColonyStrings.buildingName(type, language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (countBuilt > 0) {
                                        Text(
                                            text = "x$countBuilt",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = ColonyStrings.buildingDesc(type, language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                type.synergyTerrain?.let { syn ->
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "${strings.bonusPrefix} ${ColonyStrings.terrainLabel(syn, language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FoodEmerald
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fun f(v: Double, s: String): String {
                                val r = v.roundToInt()
                                return if (r > 0) "+$r $s" else "$r $s"
                            }
                            if (type.powerDelta != 0.0) YieldPill(f(type.powerDelta, "MW"), PowerAmber)
                            if (type.oxygenDelta != 0.0) YieldPill(f(type.oxygenDelta, "O₂"), OxygenCyan)
                            if (type.waterDelta != 0.0) YieldPill(f(type.waterDelta, "H₂O"), WaterTeal)
                            if (type.foodDelta != 0.0) YieldPill(f(type.foodDelta, strings.food.take(4)), FoodEmerald)
                            if (type.oreDelta != 0.0) YieldPill(f(type.oreDelta, strings.ore), OreSilver)
                            if (type.scienceDelta != 0.0) YieldPill(f(type.scienceDelta, strings.science), ScienceViolet)
                            if (type.creditsDelta != 0.0) YieldPill(f(type.creditsDelta, strings.credits), MarsCoral)
                            if (type.housingCapacity > 0) YieldPill("+${type.housingCapacity} ${strings.housingLabel}", OxygenCyan)
                            if (type.moraleBonus > 0) YieldPill("+${type.moraleBonus.roundToInt()}% ${strings.moraleLabel}", FoodEmerald)
                            if (type.powerStorageBonus > 0) YieldPill("+${type.powerStorageBonus.roundToInt()} ${strings.capLabel}", PowerAmber)
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "${type.oreCost} ${strings.ore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (colony.ore >= type.oreCost) OreSilver else AlertCrimson
                                )
                                Text(
                                    text = "${type.creditCost} ${strings.credits}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (colony.credits >= type.creditCost) MarsCoral else AlertCrimson
                                )
                            }

                            Button(
                                onClick = { onSelectBuildingToPlace(type) },
                                enabled = affordable,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MarsTerracotta,
                                    contentColor = BasaltVoid,
                                    disabledContainerColor = BasaltElevated,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("place_${type.name.lowercase()}")
                            ) {
                                Text(
                                    text = if (affordable) strings.placeOnGrid else strings.insufficient,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
