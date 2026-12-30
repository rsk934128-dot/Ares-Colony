package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ColonyFeedback
import com.example.audio.SoundCue
import com.example.data.ColonyDatabase
import com.example.data.ColonyPrefs
import com.example.data.ColonyRepository
import com.example.data.SaveSummary
import com.example.game.AppLanguage
import com.example.game.BuildingCategory
import com.example.game.BuildingType
import com.example.game.ColonyDifficulty
import com.example.game.ColonyEngine
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.FloatingPopup
import com.example.game.HighScoreEntry
import com.example.game.LocalizedStrings
import com.example.game.ResourceRates
import com.example.game.ResourceType
import com.example.game.WeatherState
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.OreSilver
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.ScienceViolet
import com.example.ui.theme.WaterTeal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class ColonyTab {
    SECTOR,
    BUILD,
    TECH,
    CREW,
    LOG
}

data class ColonyUiState(
    val isTitleScreen: Boolean = true,
    val isLoading: Boolean = true,
    val saveSummary: SaveSummary? = null,
    val activeTab: ColonyTab = ColonyTab.SECTOR,
    val colony: ColonyState = ColonyEngine.createNewColony(42L),
    val rates: ResourceRates = ResourceRates(),
    val selectedTileIndex: Int? = null,
    val pendingBuildType: BuildingType? = null,
    val selectedBuildCategory: BuildingCategory = BuildingCategory.LIFE_SUPPORT,
    val isDashboardExpanded: Boolean = true,
    val selectedResourceDetail: ResourceType? = null,
    val feedbackMessage: String? = null,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highScores: List<HighScoreEntry> = emptyList(),
    val floatingPopups: List<FloatingPopup> = emptyList(),
    val showDifficultyDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showHighScoresDialog: Boolean = false,
    val onboardingStepIndex: Int? = null
) {
    val strings: LocalizedStrings get() = ColonyStrings.of(language)
}

class ColonyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ColonyRepository(ColonyDatabase.getInstance(application).colonyDao())
    private val prefs = ColonyPrefs(application)
    private val feedback = ColonyFeedback(application)

    private val _uiState = MutableStateFlow(
        ColonyUiState(
            rates = ColonyEngine.computeRates(ColonyEngine.createNewColony(42L)),
            language = prefs.language,
            soundEnabled = prefs.soundEnabled,
            hapticsEnabled = prefs.hapticsEnabled
        )
    )
    val uiState: StateFlow<ColonyUiState> = _uiState.asStateFlow()

    private var simJob: Job? = null
    private var lastSavedSol = 1
    private var nextPopupId = 1L
    private var pulseAccumSeconds = 0f
    private var recordedVictoryForSession = false
    private var recordedGameOverForSession = false

    init {
        feedback.soundEnabled = prefs.soundEnabled
        feedback.hapticsEnabled = prefs.hapticsEnabled

        viewModelScope.launch {
            repository.hasSaveSummary.collect { summary ->
                _uiState.update { it.copy(saveSummary = summary, isLoading = false) }
            }
        }
        viewModelScope.launch {
            repository.highScores.collect { scores ->
                _uiState.update { it.copy(highScores = scores) }
            }
        }
    }

    // --- Preferences & Modals ---

    fun setLanguage(language: AppLanguage) {
        prefs.language = language
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(language = language) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.soundEnabled = enabled
        feedback.soundEnabled = enabled
        if (enabled) feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.hapticsEnabled = enabled
        feedback.hapticsEnabled = enabled
        if (enabled) feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun openDifficultyDialog() {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(showDifficultyDialog = true) }
    }

    fun dismissDifficultyDialog() {
        _uiState.update { it.copy(showDifficultyDialog = false) }
    }

    fun openSettingsDialog() {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun dismissSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun openHighScoresDialog() {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(showSettingsDialog = false, showHighScoresDialog = true) }
    }

    fun dismissHighScoresDialog() {
        _uiState.update { it.copy(showHighScoresDialog = false) }
    }

    fun clearHighScores() {
        feedback.play(SoundCue.SALVAGE)
        viewModelScope.launch { repository.clearHighScores() }
    }

    fun startOnboarding() {
        feedback.play(SoundCue.TAP)
        _uiState.update {
            it.copy(
                showSettingsDialog = false,
                activeTab = ColonyTab.SECTOR,
                onboardingStepIndex = 0
            )
        }
    }

    fun advanceOnboarding() {
        feedback.play(SoundCue.TAP)
        val current = _uiState.value.onboardingStepIndex ?: return
        val maxIdx = _uiState.value.strings.onboardingSteps.lastIndex
        if (current >= maxIdx) {
            prefs.hasSeenOnboarding = true
            _uiState.update { it.copy(onboardingStepIndex = null) }
        } else {
            _uiState.update { it.copy(onboardingStepIndex = current + 1) }
        }
    }

    fun skipOnboarding() {
        prefs.hasSeenOnboarding = true
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(onboardingStepIndex = null) }
    }

    // --- Mission Lifecycle ---

    fun startNewColony(
        difficulty: ColonyDifficulty = ColonyDifficulty.COMMANDER,
        colonyName: String = "Ares Prime"
    ) {
        val fresh = ColonyEngine.createNewColony(
            seed = System.currentTimeMillis(),
            difficulty = difficulty,
            colonyName = colonyName
        )
        lastSavedSol = fresh.sol
        recordedVictoryForSession = false
        recordedGameOverForSession = false
        pulseAccumSeconds = 0f
        feedback.play(SoundCue.MILESTONE)
        val showGuide = !prefs.hasSeenOnboarding
        _uiState.update {
            it.copy(
                isTitleScreen = false,
                showDifficultyDialog = false,
                activeTab = ColonyTab.SECTOR,
                colony = fresh,
                rates = ColonyEngine.computeRates(fresh),
                selectedTileIndex = null,
                pendingBuildType = null,
                floatingPopups = emptyList(),
                onboardingStepIndex = if (showGuide) 0 else null,
                feedbackMessage = "${fresh.colonyName} • ${difficulty.name.lowercase().replaceFirstChar { c -> c.uppercase() }}"
            )
        }
        viewModelScope.launch { repository.saveColony(fresh) }
        startSimulationLoop()
    }

    fun resumeColony() {
        feedback.play(SoundCue.TAP)
        viewModelScope.launch {
            val loaded = repository.loadColony() ?: ColonyEngine.createNewColony(System.currentTimeMillis())
            lastSavedSol = loaded.sol
            recordedVictoryForSession = loaded.isVictory
            recordedGameOverForSession = loaded.isGameOver
            pulseAccumSeconds = 0f
            _uiState.update {
                it.copy(
                    isTitleScreen = false,
                    activeTab = ColonyTab.SECTOR,
                    colony = loaded,
                    rates = ColonyEngine.computeRates(loaded),
                    selectedTileIndex = null,
                    pendingBuildType = null,
                    floatingPopups = emptyList(),
                    feedbackMessage = "Resumed ${loaded.colonyName} • Sol ${loaded.sol}"
                )
            }
            startSimulationLoop()
        }
    }

    fun returnToTitle() {
        feedback.play(SoundCue.TAP)
        stopSimulationLoop()
        viewModelScope.launch { repository.saveColony(_uiState.value.colony) }
        _uiState.update { it.copy(isTitleScreen = true, pendingBuildType = null, selectedTileIndex = null) }
    }

    fun onPauseLifecycle() {
        stopSimulationLoop()
        if (!_uiState.value.isTitleScreen) {
            viewModelScope.launch { repository.saveColony(_uiState.value.colony) }
        }
    }

    fun onResumeLifecycle() {
        if (!_uiState.value.isTitleScreen) {
            startSimulationLoop()
        }
    }

    // --- Simulation Loop ---

    private fun startSimulationLoop() {
        if (simJob?.isActive == true) return
        simJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                delay(140L)
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0f, 0.5f)
                lastTime = now

                val current = _uiState.value
                val nowMs = System.currentTimeMillis()
                val prunedPopups = current.floatingPopups.filter { nowMs - it.createdAtMs < 1850L }

                if (!current.isTitleScreen && current.onboardingStepIndex == null) {
                    val prev = current.colony
                    val updated = ColonyEngine.tickSimulation(prev, dt)
                    var popups = prunedPopups

                    // Weather / Milestone / Achievement / End-Game audio cues
                    if (updated.weather != prev.weather && updated.weather != WeatherState.CLEAR) {
                        feedback.play(SoundCue.ALERT)
                    } else if (updated.unlockedAchievementIds.size > prev.unlockedAchievementIds.size) {
                        val newId = (updated.unlockedAchievementIds - prev.unlockedAchievementIds).firstOrNull()
                        val medal = com.example.game.ColonyCatalog.achievements.find { it.id == newId }
                        feedback.play(SoundCue.MILESTONE)
                        if (medal != null) {
                            val title = ColonyStrings.achievementTitle(medal, current.language)
                            showToast("🏅 $title")
                        }
                    } else if (updated.completedMissionIds.size > prev.completedMissionIds.size) {
                        feedback.play(SoundCue.MILESTONE)
                    }

                    // Periodic subtle floating production popups over active producer buildings
                    if (updated.speedMultiplier > 0 && updated.activeEvent == null && !updated.isGameOver) {
                        pulseAccumSeconds += dt * updated.speedMultiplier
                        if (pulseAccumSeconds >= 3.2f) {
                            pulseAccumSeconds = 0f
                            val producers = updated.tiles.filter { t ->
                                val b = t.building ?: return@filter false
                                if (!t.isPoweredOn && b != BuildingType.COMMAND_HUB) return@filter false
                                b.powerDelta > 0 || b.oxygenDelta > 0 || b.waterDelta > 0 || b.foodDelta > 0 || b.oreDelta > 0 || b.scienceDelta > 0
                            }
                            if (producers.isNotEmpty()) {
                                val pick = producers[(updated.sol + nextPopupId.toInt()) % producers.size]
                                val b = pick.building!!
                                val crewMult = ColonyEngine.getCrewBonusMultiplier(updated, pick.index)
                                val (text, color) = formatPrimaryYield(b, pick.level, crewMult)
                                popups = (popups + FloatingPopup(nextPopupId++, pick.index, text, color, nowMs)).takeLast(8)
                            }
                        }
                    }

                    // Record local high score on victory or evacuation
                    if (updated.isVictory && !recordedVictoryForSession) {
                        recordedVictoryForSession = true
                        feedback.play(SoundCue.TECH_UNLOCK)
                        viewModelScope.launch { repository.recordHighScore(updated, isVictory = true) }
                    } else if (updated.isGameOver && !recordedGameOverForSession) {
                        recordedGameOverForSession = true
                        feedback.play(SoundCue.ALERT)
                        viewModelScope.launch { repository.recordHighScore(updated, isVictory = false) }
                    }

                    if (updated !== prev || popups.size != current.floatingPopups.size) {
                        _uiState.update {
                            it.copy(
                                colony = updated,
                                rates = ColonyEngine.computeRates(updated),
                                floatingPopups = popups
                            )
                        }
                        if (updated.sol != lastSavedSol) {
                            lastSavedSol = updated.sol
                            repository.saveColony(updated)
                        }
                    }
                } else if (prunedPopups.size != current.floatingPopups.size) {
                    _uiState.update { it.copy(floatingPopups = prunedPopups) }
                }
            }
        }
    }

    private fun formatPrimaryYield(b: BuildingType, level: Int, crewMult: Double = 1.0): Pair<String, Color> {
        val mult = (1.0 + (level - 1) * 0.55) * crewMult
        return when {
            b.oxygenDelta > 0 && b != BuildingType.COMMAND_HUB -> "+${(b.oxygenDelta * mult).roundToInt()} O₂" to OxygenCyan
            b.waterDelta > 0 && b != BuildingType.COMMAND_HUB -> "+${(b.waterDelta * mult).roundToInt()} H₂O" to WaterTeal
            b.foodDelta > 0 && b != BuildingType.COMMAND_HUB -> "+${(b.foodDelta * mult).roundToInt()} Food" to FoodEmerald
            b.scienceDelta > 0 && b != BuildingType.COMMAND_HUB -> "+${(b.scienceDelta * mult).roundToInt()} Sci" to ScienceViolet
            b.oreDelta > 0 -> "+${(b.oreDelta * mult).roundToInt()} Ore" to OreSilver
            b.creditsDelta > 0 -> "+${(b.creditsDelta * mult).roundToInt()} Cr" to MarsCoral
            else -> "+${(b.powerDelta * mult).roundToInt()} MW" to PowerAmber
        }
    }

    private fun stopSimulationLoop() {
        simJob?.cancel()
        simJob = null
    }

    // --- Navigation & Controls ---

    fun selectTab(tab: ColonyTab) {
        feedback.play(SoundCue.TAP)
        _uiState.update {
            it.copy(
                activeTab = tab,
                selectedTileIndex = if (tab != ColonyTab.SECTOR) null else it.selectedTileIndex
            )
        }
    }

    fun selectBuildCategory(category: BuildingCategory) {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(selectedBuildCategory = category) }
    }

    fun toggleDashboardExpanded() {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(isDashboardExpanded = !it.isDashboardExpanded) }
    }

    fun openResourceDetail(resource: ResourceType) {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(selectedResourceDetail = resource) }
    }

    fun dismissResourceDetail() {
        _uiState.update { it.copy(selectedResourceDetail = null) }
    }

    fun jumpToBuildCategory(category: BuildingCategory) {
        feedback.play(SoundCue.TAP)
        _uiState.update {
            it.copy(
                selectedResourceDetail = null,
                selectedTileIndex = null,
                selectedBuildCategory = category,
                activeTab = ColonyTab.BUILD
            )
        }
    }

    fun selectSpeed(speed: Int) {
        feedback.play(SoundCue.TAP)
        _uiState.update {
            val next = it.colony.copy(speedMultiplier = speed)
            it.copy(colony = next)
        }
    }

    fun cycleSpeed() {
        val current = _uiState.value.colony.speedMultiplier
        val next = when (current) {
            0 -> 1
            1 -> 2
            2 -> 4
            else -> 1
        }
        selectSpeed(next)
    }

    fun togglePause() {
        val current = _uiState.value.colony.speedMultiplier
        selectSpeed(if (current == 0) 1 else 0)
    }

    fun armBuildPlacement(type: BuildingType) {
        val colony = _uiState.value.colony
        if (colony.ore < type.oreCost || colony.credits < type.creditCost) {
            feedback.play(SoundCue.ERROR)
            showToast("Need ${type.oreCost} Ore & ${type.creditCost} Cr")
            return
        }
        feedback.play(SoundCue.TAP)
        _uiState.update {
            it.copy(
                pendingBuildType = type,
                selectedTileIndex = null,
                activeTab = ColonyTab.SECTOR,
                feedbackMessage = "Tap an empty sector to build ${type.displayName}"
            )
        }
    }

    fun cancelBuildPlacement() {
        feedback.play(SoundCue.TAP)
        _uiState.update { it.copy(pendingBuildType = null) }
    }

    fun onTileTapped(index: Int) {
        val current = _uiState.value
        val tile = current.colony.tiles.getOrNull(index) ?: return
        val pending = current.pendingBuildType

        if (pending != null) {
            if (tile.building != null) {
                feedback.play(SoundCue.ERROR)
                showToast("Sector occupied — pick an empty tile")
                return
            }
            feedback.play(SoundCue.BUILD)
            val synText = if (pending.synergyTerrain == tile.terrain) "+50%!" else "BUILT!"
            addPopup(index, synText, if (pending.synergyTerrain == tile.terrain) FoodEmerald else pending.accent)
            applyColonyAction { ColonyEngine.buildAt(it, index, pending) }
            _uiState.update {
                it.copy(
                    pendingBuildType = null,
                    selectedTileIndex = index,
                    feedbackMessage = "${pending.displayName} constructed!"
                )
            }
        } else {
            feedback.play(SoundCue.TAP)
            _uiState.update { it.copy(selectedTileIndex = index) }
        }
    }

    fun buildDirectlyOnSelected(type: BuildingType) {
        val index = _uiState.value.selectedTileIndex ?: return
        val colony = _uiState.value.colony
        if (colony.ore < type.oreCost || colony.credits < type.creditCost) {
            feedback.play(SoundCue.ERROR)
            showToast("Need ${type.oreCost} Ore & ${type.creditCost} Cr")
            return
        }
        val tile = colony.tiles.getOrNull(index)
        feedback.play(SoundCue.BUILD)
        val synText = if (tile != null && type.synergyTerrain == tile.terrain) "+50%!" else "BUILT!"
        addPopup(index, synText, if (tile != null && type.synergyTerrain == tile.terrain) FoodEmerald else type.accent)
        applyColonyAction { ColonyEngine.buildAt(it, index, type) }
        _uiState.update {
            it.copy(
                selectedTileIndex = index,
                feedbackMessage = "${type.displayName} constructed!"
            )
        }
    }

    fun dismissTileInspector() {
        _uiState.update { it.copy(selectedTileIndex = null) }
    }

    fun upgradeSelectedTile() {
        val idx = _uiState.value.selectedTileIndex ?: return
        val prev = _uiState.value.colony
        val next = ColonyEngine.upgradeAt(prev, idx)
        if (next === prev) {
            feedback.play(SoundCue.ERROR)
            showToast("Insufficient Ore or Credits to upgrade")
            return
        }
        val newLevel = next.tiles.getOrNull(idx)?.level ?: 2
        feedback.play(SoundCue.UPGRADE)
        addPopup(idx, "Mk.$newLevel!", PowerAmber)
        commitState(next, "Structure upgraded!")
    }

    fun repairSelectedTile() {
        val idx = _uiState.value.selectedTileIndex ?: return
        val prev = _uiState.value.colony
        val next = ColonyEngine.repairAt(prev, idx)
        if (next === prev) {
            feedback.play(SoundCue.ERROR)
            showToast(if (_uiState.value.language == AppLanguage.BENGALI) "মেরামতের জন্য পর্যাপ্ত আকরিক নেই" else "Not enough Ore for repairs")
            return
        }
        feedback.play(SoundCue.BUILD)
        addPopup(idx, "100%", FoodEmerald)
        commitState(next, if (_uiState.value.language == AppLanguage.BENGALI) "মেরামত সম্পন্ন হয়েছে!" else "Repairs completed!")
    }

    fun repairAll() {
        val prev = _uiState.value.colony
        val totalCost = ColonyEngine.getTotalRepairCostOre(prev)
        if (totalCost <= 0) return
        val next = ColonyEngine.repairAll(prev)
        if (next === prev) {
            feedback.play(SoundCue.ERROR)
            showToast(
                if (_uiState.value.language == AppLanguage.BENGALI)
                    "সব সারাতে $totalCost আকরিক প্রয়োজন"
                else
                    "Need $totalCost Ore to repair all"
            )
            return
        }
        feedback.play(SoundCue.BUILD)
        prev.tiles.filter { it.building != null && it.health < 99.0 }.take(5).forEach { t ->
            addPopup(t.index, "100%", FoodEmerald)
        }
        commitState(
            next,
            if (_uiState.value.language == AppLanguage.BENGALI)
                "সব স্থাপনা মেরামত সম্পন্ন!"
            else
                "All structures restored to 100%!"
        )
    }

    fun togglePowerOnSelected() {
        val idx = _uiState.value.selectedTileIndex ?: return
        val prev = _uiState.value.colony
        val next = ColonyEngine.toggleBuildingPower(prev, idx)
        if (next === prev) return
        val isOn = next.tiles.getOrNull(idx)?.isPoweredOn ?: true
        val strings = _uiState.value.strings
        feedback.play(if (isOn) SoundCue.TAP else SoundCue.SALVAGE)
        addPopup(idx, if (isOn) "ON" else strings.poweredOffBadge, if (isOn) FoodEmerald else PowerAmber)
        val bName = next.tiles.getOrNull(idx)?.building?.let { ColonyStrings.buildingName(it, _uiState.value.language) } ?: ""
        commitState(next, "$bName • ${if (isOn) strings.powerOn else strings.poweredOffBadge}")
    }

    fun assignColonist(colonistId: Int, tileIndex: Int?) {
        val prev = _uiState.value.colony
        val colonist = prev.colonists.find { it.id == colonistId } ?: return
        val next = ColonyEngine.assignColonist(prev, colonistId, tileIndex)
        if (next === prev) return
        val strings = _uiState.value.strings
        val lang = _uiState.value.language
        if (tileIndex == null) {
            feedback.play(SoundCue.TAP)
            commitState(next, "${colonist.name} • ${strings.standbyLabel}")
        } else {
            val building = next.tiles.getOrNull(tileIndex)?.building
            val match = building != null && building in colonist.role.preferredBuildings
            feedback.play(if (match) SoundCue.UPGRADE else SoundCue.BUILD)
            val label = if (match) strings.specialtyBoostLabel else strings.crewBoostLabel
            addPopup(tileIndex, label, if (match) FoodEmerald else OxygenCyan)
            val msg = if (next.unlockedAchievementIds.size > prev.unlockedAchievementIds.size) {
                val newId = (next.unlockedAchievementIds - prev.unlockedAchievementIds).firstOrNull()
                val medal = com.example.game.ColonyCatalog.achievements.find { it.id == newId }
                if (medal != null) "🏅 ${ColonyStrings.achievementTitle(medal, lang)}" else "${colonist.name} ($label)"
            } else {
                "${colonist.name} ($label)"
            }
            commitState(next, msg)
        }
    }

    fun demolishSelectedTile() {
        val idx = _uiState.value.selectedTileIndex ?: return
        val prev = _uiState.value.colony
        val next = ColonyEngine.demolishAt(prev, idx)
        if (next !== prev) {
            feedback.play(SoundCue.SALVAGE)
            addPopup(idx, "+ORE", OreSilver)
            commitState(next, if (_uiState.value.language == AppLanguage.BENGALI) "স্থাপনা ভেঙে আকরিক সংগ্রহ করা হয়েছে" else "Structure salvaged for Ore")
            _uiState.update { it.copy(selectedTileIndex = null) }
        }
    }

    fun unlockTech(techId: String) {
        val prev = _uiState.value.colony
        val next = ColonyEngine.unlockTech(prev, techId)
        if (next === prev) {
            feedback.play(SoundCue.ERROR)
            showToast("Need more Science points")
            return
        }
        feedback.play(SoundCue.TECH_UNLOCK)
        commitState(next, "Breakthrough unlocked!")
    }

    fun callSupplyPod() {
        val prev = _uiState.value.colony
        val next = ColonyEngine.callSupplyPod(prev)
        if (next === prev) {
            feedback.play(SoundCue.ERROR)
            val msg = if (prev.supplyPodCooldownSols > 0) {
                "Supply Pod ready in ${prev.supplyPodCooldownSols} Sol(s)"
            } else {
                "Not enough Credits for Supply Pod"
            }
            showToast(msg)
            return
        }
        feedback.play(SoundCue.SUPPLY_POD)
        addPopup(12, "+SUPPLY!", MarsCoral)
        commitState(next, "Supply Pod arrived in orbit!")
    }

    fun resolveActiveEvent(choiceId: String) {
        feedback.play(SoundCue.TAP)
        applyColonyAction { ColonyEngine.resolveEvent(it, choiceId) }
        showToast("Directive issued")
    }

    fun acknowledgeVictory() {
        feedback.play(SoundCue.TAP)
        commitState(_uiState.value.colony.copy(victoryAcknowledged = true))
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun addPopup(tileIndex: Int, text: String, color: Color) {
        val popup = FloatingPopup(nextPopupId++, tileIndex, text, color, System.currentTimeMillis())
        _uiState.update { it.copy(floatingPopups = (it.floatingPopups + popup).takeLast(10)) }
    }

    private fun applyColonyAction(transform: (ColonyState) -> ColonyState) {
        val next = transform(_uiState.value.colony)
        commitState(next)
    }

    private fun commitState(next: ColonyState, message: String? = null) {
        _uiState.update {
            it.copy(
                colony = next,
                rates = ColonyEngine.computeRates(next),
                feedbackMessage = message ?: it.feedbackMessage
            )
        }
        viewModelScope.launch { repository.saveColony(next) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    override fun onCleared() {
        stopSimulationLoop()
        super.onCleared()
    }
}
