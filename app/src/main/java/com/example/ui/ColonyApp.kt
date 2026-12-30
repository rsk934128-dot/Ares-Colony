package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ColonyDashboardPanel
import com.example.ui.components.ResourceDetailDialog
import com.example.ui.components.SectorCanvas
import com.example.ui.components.TelemetryHeader
import com.example.ui.components.TileInspectorPanel
import com.example.ui.screens.BuildCatalogScreen
import com.example.ui.screens.ColonyEventDialog
import com.example.ui.screens.CrewScreen
import com.example.ui.screens.DifficultySelectDialog
import com.example.ui.screens.EndGameOverlay
import com.example.ui.screens.HighScoreBoardDialog
import com.example.ui.screens.LogScreen
import com.example.ui.screens.OnboardingWalkthroughDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TechScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsEmberContainer
import kotlinx.coroutines.delay

private data class NavItem(
    val tab: ColonyTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(ColonyTab.SECTOR, R.string.nav_sector, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_sector"),
    NavItem(ColonyTab.BUILD, R.string.nav_build, Icons.Rounded.Construction, Icons.Outlined.Construction, "nav_build"),
    NavItem(ColonyTab.TECH, R.string.nav_tech, Icons.Rounded.Science, Icons.Outlined.Science, "nav_tech"),
    NavItem(ColonyTab.CREW, R.string.nav_crew, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_crew"),
    NavItem(ColonyTab.LOG, R.string.nav_log, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_log")
)

@Composable
fun ColonyApp(
    uiState: ColonyUiState,
    viewModel: ColonyViewModel
) {
    // Auto-clear brief feedback toast pill
    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(2400L)
            viewModel.clearFeedback()
        }
    }

    val strings = uiState.strings

    if (uiState.isTitleScreen) {
        TitleScreen(
            saveSummary = uiState.saveSummary,
            strings = strings,
            language = uiState.language,
            onToggleLanguage = viewModel::setLanguage,
            onOpenHighScores = viewModel::openHighScoresDialog,
            onOpenSettings = viewModel::openSettingsDialog,
            onResumeColony = viewModel::resumeColony,
            onNewColony = viewModel::openDifficultyDialog
        )
        if (uiState.showDifficultyDialog) {
            DifficultySelectDialog(
                strings = strings,
                onLaunch = viewModel::startNewColony,
                onDismiss = viewModel::dismissDifficultyDialog
            )
        }
        if (uiState.showSettingsDialog) {
            SettingsDialog(
                strings = strings,
                language = uiState.language,
                soundEnabled = uiState.soundEnabled,
                hapticsEnabled = uiState.hapticsEnabled,
                onSelectLanguage = viewModel::setLanguage,
                onToggleSound = viewModel::setSoundEnabled,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onReplayTutorial = {
                    viewModel.dismissSettingsDialog()
                    viewModel.resumeColony()
                    viewModel.startOnboarding()
                },
                onOpenHighScores = viewModel::openHighScoresDialog,
                onDismiss = viewModel::dismissSettingsDialog
            )
        }
        if (uiState.showHighScoresDialog) {
            HighScoreBoardDialog(
                strings = strings,
                scores = uiState.highScores,
                onClearScores = viewModel::clearHighScores,
                onDismiss = viewModel::dismissHighScoresDialog
            )
        }
        return
    }

    // Back handling for secondary tabs / active inspector / placement mode
    BackHandler(enabled = uiState.pendingBuildType != null) {
        viewModel.cancelBuildPlacement()
    }
    BackHandler(enabled = uiState.pendingBuildType == null && uiState.selectedTileIndex != null) {
        viewModel.dismissTileInspector()
    }
    BackHandler(enabled = uiState.pendingBuildType == null && uiState.selectedTileIndex == null && uiState.activeTab != ColonyTab.SECTOR) {
        viewModel.selectTab(ColonyTab.SECTOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = BasaltVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TelemetryHeader(
                    colony = uiState.colony,
                    rates = uiState.rates,
                    onTogglePause = viewModel::togglePause,
                    onCycleSpeed = viewModel::cycleSpeed,
                    onReturnHome = viewModel::returnToTitle,
                    onOpenSettings = viewModel::openSettingsDialog,
                    showCompactResources = uiState.activeTab != ColonyTab.SECTOR,
                    language = uiState.language
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = BasaltSurface,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val label = when (item.tab) {
                                ColonyTab.SECTOR -> strings.navSector
                                ColonyTab.BUILD -> strings.navBuild
                                ColonyTab.TECH -> strings.navTech
                                ColonyTab.CREW -> strings.navCrew
                                ColonyTab.LOG -> strings.navLog
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MarsCoral,
                                    selectedTextColor = MarsCoral,
                                    indicatorColor = MarsEmberContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = BasaltSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(1f))
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val label = when (item.tab) {
                                ColonyTab.SECTOR -> strings.navSector
                                ColonyTab.BUILD -> strings.navBuild
                                ColonyTab.TECH -> strings.navTech
                                ColonyTab.CREW -> strings.navCrew
                                ColonyTab.LOG -> strings.navLog
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MarsCoral,
                                    selectedTextColor = MarsCoral,
                                    indicatorColor = MarsEmberContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.activeTab) {
                        ColonyTab.SECTOR -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                ColonyDashboardPanel(
                                    colony = uiState.colony,
                                    rates = uiState.rates,
                                    isExpanded = uiState.isDashboardExpanded,
                                    strings = strings,
                                    language = uiState.language,
                                    onToggleExpanded = viewModel::toggleDashboardExpanded,
                                    onResourceTapped = viewModel::openResourceDetail,
                                    onRepairAll = viewModel::repairAll
                                )

                                SectorCanvas(
                                    colony = uiState.colony,
                                    selectedTileIndex = uiState.selectedTileIndex,
                                    pendingBuildType = uiState.pendingBuildType,
                                    popups = uiState.floatingPopups,
                                    strings = strings,
                                    language = uiState.language,
                                    onTileTapped = viewModel::onTileTapped,
                                    onCancelPendingBuild = viewModel::cancelBuildPlacement,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )

                                val selectedTile = uiState.selectedTileIndex?.let {
                                    uiState.colony.tiles.getOrNull(it)
                                }
                                AnimatedVisibility(
                                    visible = selectedTile != null && uiState.pendingBuildType == null,
                                    enter = slideInVertically { it } + fadeIn(),
                                    exit = slideOutVertically { it } + fadeOut()
                                ) {
                                    selectedTile?.let { tile ->
                                        TileInspectorPanel(
                                            tile = tile,
                                            colony = uiState.colony,
                                            strings = strings,
                                            language = uiState.language,
                                            onBuildHere = viewModel::buildDirectlyOnSelected,
                                            onUpgrade = viewModel::upgradeSelectedTile,
                                            onRepair = viewModel::repairSelectedTile,
                                            onTogglePower = viewModel::togglePowerOnSelected,
                                            onAssignColonist = viewModel::assignColonist,
                                            onSalvage = viewModel::demolishSelectedTile,
                                            onDismiss = viewModel::dismissTileInspector
                                        )
                                    }
                                }
                            }
                        }
                        ColonyTab.BUILD -> {
                            BuildCatalogScreen(
                                colony = uiState.colony,
                                selectedCategory = uiState.selectedBuildCategory,
                                strings = strings,
                                language = uiState.language,
                                onSelectCategory = viewModel::selectBuildCategory,
                                onSelectBuildingToPlace = viewModel::armBuildPlacement
                            )
                        }
                        ColonyTab.TECH -> {
                            TechScreen(
                                colony = uiState.colony,
                                rates = uiState.rates,
                                strings = strings,
                                language = uiState.language,
                                onUnlockTech = viewModel::unlockTech
                            )
                        }
                        ColonyTab.CREW -> {
                            CrewScreen(
                                colony = uiState.colony,
                                rates = uiState.rates,
                                strings = strings,
                                language = uiState.language,
                                onCallSupplyPod = viewModel::callSupplyPod,
                                onRepairAll = viewModel::repairAll,
                                onAssignColonist = viewModel::assignColonist
                            )
                        }
                        ColonyTab.LOG -> {
                            LogScreen(colony = uiState.colony, strings = strings)
                        }
                    }

                    // Floating concise feedback toast pill
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.feedbackMessage != null,
                        enter = fadeIn() + slideInVertically { -it },
                        exit = fadeOut() + slideOutVertically { -it },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                    ) {
                        uiState.feedbackMessage?.let { msg ->
                            Surface(
                                color = BasaltCard.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50.dp),
                                border = BorderStroke(1.dp, MarsCoral.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Settings, High Scores & Onboarding Overlays
    if (uiState.showSettingsDialog) {
        SettingsDialog(
            strings = strings,
            language = uiState.language,
            soundEnabled = uiState.soundEnabled,
            hapticsEnabled = uiState.hapticsEnabled,
            onSelectLanguage = viewModel::setLanguage,
            onToggleSound = viewModel::setSoundEnabled,
            onToggleHaptics = viewModel::setHapticsEnabled,
            onReplayTutorial = viewModel::startOnboarding,
            onOpenHighScores = viewModel::openHighScoresDialog,
            onDismiss = viewModel::dismissSettingsDialog
        )
    }

    if (uiState.showHighScoresDialog) {
        HighScoreBoardDialog(
            strings = strings,
            scores = uiState.highScores,
            onClearScores = viewModel::clearHighScores,
            onDismiss = viewModel::dismissHighScoresDialog
        )
    }

    uiState.onboardingStepIndex?.let { step ->
        OnboardingWalkthroughDialog(
            strings = strings,
            stepIndex = step,
            onNext = viewModel::advanceOnboarding,
            onSkip = viewModel::skipOnboarding
        )
    }

    // Resource Counter Detail Breakdown Modal
    uiState.selectedResourceDetail?.let { res ->
        ResourceDetailDialog(
            resource = res,
            colony = uiState.colony,
            rates = uiState.rates,
            strings = strings,
            language = uiState.language,
            onBuildCategory = viewModel::jumpToBuildCategory,
            onDismiss = viewModel::dismissResourceDetail
        )
    }

    // Blocking Event Decision Modal
    uiState.colony.activeEvent?.let { ev ->
        ColonyEventDialog(
            event = ev,
            strings = strings,
            language = uiState.language,
            onChoose = viewModel::resolveActiveEvent
        )
    }

    // Victory / Collapse Overlay
    if (uiState.colony.isGameOver || (uiState.colony.isVictory && !uiState.colony.victoryAcknowledged)) {
        EndGameOverlay(
            colony = uiState.colony,
            strings = strings,
            language = uiState.language,
            onContinueEndless = viewModel::acknowledgeVictory,
            onRestart = viewModel::openDifficultyDialog
        )
    }
    if (uiState.showDifficultyDialog) {
        DifficultySelectDialog(
            strings = strings,
            onLaunch = viewModel::startNewColony,
            onDismiss = viewModel::dismissDifficultyDialog
        )
    }
}
