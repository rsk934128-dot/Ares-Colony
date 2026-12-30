package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.AppLanguage
import com.example.game.ColonyCatalog
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.LocalizedStrings
import com.example.game.ResourceRates
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltOutlineSubtle
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.ScienceViolet
import kotlin.math.roundToInt

@Composable
fun TechScreen(
    colony: ColonyState,
    rates: ResourceRates,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onUnlockTech: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Hero Lab Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mars_outpost),
                    contentDescription = stringResource(R.string.cd_mars_outpost),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(BasaltVoid.copy(alpha = 0.88f), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Science,
                            contentDescription = null,
                            tint = ScienceViolet,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.researchDivision,
                            style = MaterialTheme.typography.labelSmall,
                            color = ScienceViolet
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${colony.science.roundToInt()} RP",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "+${rates.scienceNet.roundToInt()} RP ${strings.perSolUnit} • ${colony.unlockedTechIds.size}/${ColonyCatalog.techTree.size} ${strings.unlockedLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(ColonyCatalog.techTree, key = { it.id }) { tech ->
            val unlocked = tech.id in colony.unlockedTechIds
            val affordable = colony.science >= tech.scienceCost
            val progress = (colony.science / tech.scienceCost).toFloat().coerceIn(0f, 1f)

            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        unlocked -> FoodEmerald.copy(alpha = 0.55f)
                        affordable -> ScienceViolet.copy(alpha = 0.65f)
                        else -> BasaltOutlineSubtle
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ColonyStrings.techName(tech, language),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = ColonyStrings.techEffect(tech, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) FoodEmerald else ScienceViolet
                            )
                        }

                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.unlockedLabel,
                                tint = FoodEmerald,
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Button(
                                onClick = { onUnlockTech(tech.id) },
                                enabled = affordable,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScienceViolet,
                                    contentColor = BasaltVoid,
                                    disabledContainerColor = BasaltElevated,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("research_${tech.id}")
                            ) {
                                Text(
                                    text = "${tech.scienceCost} RP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = ColonyStrings.techDesc(tech, language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!unlocked) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (affordable) FoodEmerald else ScienceViolet,
                            trackColor = BasaltVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
}
