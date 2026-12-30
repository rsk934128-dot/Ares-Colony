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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.ActiveColonyEvent
import com.example.game.AppLanguage
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.LocalizedStrings
import com.example.ui.components.ResourceTrendChart
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltOutline
import com.example.ui.theme.BasaltOutlineSubtle
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsTerracotta
import com.example.ui.theme.PowerAmber

@Composable
fun LogScreen(
    colony: ColonyState,
    strings: LocalizedStrings = ColonyStrings.english,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ResourceTrendChart(
                history = colony.history,
                title = strings.trendsTitle
            )
        }
        item {
            Text(
                text = strings.telemetryLog,
                style = MaterialTheme.typography.labelSmall,
                color = MarsCoral,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
            )
        }
        items(colony.logs, key = { it.id }) { log ->
            Surface(
                color = BasaltCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BasaltOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(log.category.accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = log.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "SOL ${log.sol}",
                                style = MaterialTheme.typography.labelSmall,
                                color = log.category.accent
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = log.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ColonyEventDialog(
    event: ActiveColonyEvent,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onChoose: (String) -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            color = BasaltCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, PowerAmber.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    color = PowerAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${ColonyStrings.eventSeverity(event.severity, language)} ${strings.alertSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PowerAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = ColonyStrings.eventTitle(event, language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = ColonyStrings.eventDesc(event, language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                event.choices.forEachIndexed { idx, choice ->
                    Surface(
                        onClick = { onChoose(choice.id) },
                        color = if (idx == 0) MarsTerracotta.copy(alpha = 0.18f) else BasaltElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (idx == 0) MarsTerracotta else BasaltOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("event_choice_${choice.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = ColonyStrings.eventChoiceLabel(choice, language),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = ColonyStrings.eventChoiceSummary(choice, language),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (idx == 0) MarsCoral else FoodEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EndGameOverlay(
    colony: ColonyState,
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onContinueEndless: () -> Unit,
    onRestart: () -> Unit
) {
    val isVictory = colony.isVictory && !colony.isGameOver
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            color = BasaltCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, if (isVictory) FoodEmerald else AlertCrimson),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (isVictory) Icons.Rounded.Celebration else Icons.Rounded.ReportProblem,
                    contentDescription = null,
                    tint = if (isVictory) FoodEmerald else AlertCrimson,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (isVictory) strings.victoryTitle else strings.evacuatedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isVictory) {
                        if (language == AppLanguage.BENGALI) {
                            "আপনার বসতি ${colony.population} জন বাসিন্দা ও ${colony.unlockedTechIds.size}টি প্রযুক্তি নিয়ে সফল! স্কোর: ${colony.score}।"
                        } else {
                            "Your settlement thrived past ${colony.population} settlers with ${colony.unlockedTechIds.size} technologies unlocked. Final Score: ${colony.score}."
                        }
                    } else {
                        colony.gameOverReason ?: if (language == AppLanguage.BENGALI) {
                            "সোল ${colony.sol}-এ মিশন সমাপ্ত হয়েছে।"
                        } else {
                            "Mission terminated on Sol ${colony.sol}."
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))

                if (isVictory) {
                    Button(
                        onClick = onContinueEndless,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoodEmerald,
                            contentColor = BasaltVoid
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("continue_endless_button")
                    ) {
                        Text(strings.continueExpanding, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRestart,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(strings.startNewColony)
                    }
                } else {
                    Button(
                        onClick = onRestart,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarsTerracotta,
                            contentColor = BasaltVoid
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("restart_colony_button")
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.launchNewColony, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
