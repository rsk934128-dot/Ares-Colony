package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.OreSilver
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.ScienceViolet
import com.example.ui.theme.WaterTeal

enum class ResourceType(val label: String, val unit: String, val accent: Color) {
    POWER("Power", "MW", PowerAmber),
    OXYGEN("O₂", "%", OxygenCyan),
    WATER("Water", "kL", WaterTeal),
    FOOD("Food", "kg", FoodEmerald),
    ORE("Ore", "t", OreSilver),
    SCIENCE("Sci", "RP", ScienceViolet),
    CREDITS("Credits", "Cr", MarsCoral)
}

enum class ColonyDifficulty(
    val scoreMultiplier: Double,
    val stormWearMultiplier: Double,
    val upkeepMultiplier: Double,
    val startingResourceBonus: Double,
    val stormChancePercent: Int,
    val accent: Color
) {
    EXPLORER(
        scoreMultiplier = 0.85,
        stormWearMultiplier = 0.55,
        upkeepMultiplier = 0.85,
        startingResourceBonus = 30.0,
        stormChancePercent = 20,
        accent = FoodEmerald
    ),
    COMMANDER(
        scoreMultiplier = 1.0,
        stormWearMultiplier = 1.0,
        upkeepMultiplier = 1.0,
        startingResourceBonus = 0.0,
        stormChancePercent = 30,
        accent = PowerAmber
    ),
    PIONEER(
        scoreMultiplier = 1.4,
        stormWearMultiplier = 1.5,
        upkeepMultiplier = 1.18,
        startingResourceBonus = -22.0,
        stormChancePercent = 42,
        accent = AlertCrimson
    )
}

data class ResourceSnapshot(
    val sol: Int,
    val power: Int,
    val oxygen: Int,
    val water: Int,
    val food: Int,
    val population: Int,
    val morale: Int
)

data class FloatingPopup(
    val id: Long,
    val tileIndex: Int,
    val text: String,
    val color: Color,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class HighScoreEntry(
    val id: Long,
    val colonyName: String,
    val difficulty: ColonyDifficulty,
    val score: Int,
    val sol: Int,
    val population: Int,
    val techsUnlocked: Int,
    val isVictory: Boolean,
    val recordedAtMs: Long
)

enum class TerrainType(val label: String, val bonusHint: String) {
    REGOLITH("Regolith", "Standard ground"),
    ICE_VEIN("Ice Vein", "+50% Ice Extractor"),
    ORE_DEPOSIT("Ore Deposit", "+50% Regolith Mine"),
    RIDGE("Basalt Ridge", "+50% Wind Turbine")
}

enum class BuildingCategory(val label: String) {
    LIFE_SUPPORT("Life Support"),
    ENERGY("Energy"),
    INDUSTRY("Industry"),
    HABITAT("Habitat")
}

enum class BuildingType(
    val displayName: String,
    val shortName: String,
    val category: BuildingCategory,
    val description: String,
    val oreCost: Int,
    val creditCost: Int,
    val powerDelta: Double = 0.0,
    val oxygenDelta: Double = 0.0,
    val waterDelta: Double = 0.0,
    val foodDelta: Double = 0.0,
    val oreDelta: Double = 0.0,
    val scienceDelta: Double = 0.0,
    val creditsDelta: Double = 0.0,
    val housingCapacity: Int = 0,
    val moraleBonus: Double = 0.0,
    val powerStorageBonus: Double = 0.0,
    val synergyTerrain: TerrainType? = null,
    val salvageable: Boolean = true,
    val accent: Color
) {
    COMMAND_HUB(
        displayName = "Command Hub",
        shortName = "HUB",
        category = BuildingCategory.HABITAT,
        description = "Central life-support core and mission relay.",
        oreCost = 0,
        creditCost = 0,
        powerDelta = 12.0,
        oxygenDelta = 10.0,
        waterDelta = 6.0,
        foodDelta = 4.0,
        scienceDelta = 2.0,
        housingCapacity = 4,
        powerStorageBonus = 60.0,
        salvageable = false,
        accent = MarsCoral
    ),
    SOLAR_ARRAY(
        displayName = "Solar Array",
        shortName = "SOLAR",
        category = BuildingCategory.ENERGY,
        description = "High-efficiency photovoltaic wings. Reduced output in dust storms.",
        oreCost = 22,
        creditCost = 40,
        powerDelta = 16.0,
        accent = PowerAmber
    ),
    WIND_TURBINE(
        displayName = "Wind Turbine",
        shortName = "WIND",
        category = BuildingCategory.ENERGY,
        description = "Storm-hardened vertical turbine. Surges during dust storms!",
        oreCost = 28,
        creditCost = 55,
        powerDelta = 11.0,
        synergyTerrain = TerrainType.RIDGE,
        accent = PowerAmber
    ),
    BATTERY_BANK(
        displayName = "Battery Bank",
        shortName = "CELL",
        category = BuildingCategory.ENERGY,
        description = "Solid-state capacitor bank adding +120 MW grid storage & reserve.",
        oreCost = 24,
        creditCost = 50,
        powerDelta = 4.0,
        powerStorageBonus = 120.0,
        accent = PowerAmber
    ),
    MOXIE_PLANT(
        displayName = "MOXIE Plant",
        shortName = "MOXIE",
        category = BuildingCategory.LIFE_SUPPORT,
        description = "Splits Martian CO₂ into breathable oxygen.",
        oreCost = 30,
        creditCost = 60,
        powerDelta = -7.0,
        oxygenDelta = 18.0,
        accent = OxygenCyan
    ),
    ICE_EXTRACTOR(
        displayName = "Ice Extractor",
        shortName = "DRILL",
        category = BuildingCategory.LIFE_SUPPORT,
        description = "Thermal subsurface drill extracting purified water.",
        oreCost = 34,
        creditCost = 65,
        powerDelta = -8.0,
        waterDelta = 18.0,
        synergyTerrain = TerrainType.ICE_VEIN,
        accent = WaterTeal
    ),
    HYDROPONICS(
        displayName = "Hydroponics",
        shortName = "FARM",
        category = BuildingCategory.LIFE_SUPPORT,
        description = "LED greenhouse cultivating fresh crops for colonists.",
        oreCost = 32,
        creditCost = 70,
        powerDelta = -6.0,
        waterDelta = -5.0,
        foodDelta = 18.0,
        oxygenDelta = 4.0,
        moraleBonus = 2.0,
        accent = FoodEmerald
    ),
    REGOLITH_MINE(
        displayName = "Regolith Mine",
        shortName = "MINE",
        category = BuildingCategory.INDUSTRY,
        description = "Excavates Martian iron ore for construction and export.",
        oreCost = 30,
        creditCost = 50,
        powerDelta = -9.0,
        oreDelta = 16.0,
        synergyTerrain = TerrainType.ORE_DEPOSIT,
        accent = OreSilver
    ),
    RESEARCH_LAB(
        displayName = "Research Lab",
        shortName = "LAB",
        category = BuildingCategory.INDUSTRY,
        description = "Generates Science points to unlock colony breakthroughs.",
        oreCost = 42,
        creditCost = 95,
        powerDelta = -9.0,
        scienceDelta = 12.0,
        accent = ScienceViolet
    ),
    LAUNCH_PAD(
        displayName = "Launch Pad",
        shortName = "PAD",
        category = BuildingCategory.INDUSTRY,
        description = "Exports ore for Credits and enables orbital trade ships.",
        oreCost = 55,
        creditCost = 120,
        powerDelta = -6.0,
        oreDelta = -4.0,
        creditsDelta = 38.0,
        accent = MarsCoral
    ),
    HAB_DOME(
        displayName = "Habitat Dome",
        shortName = "HAB",
        category = BuildingCategory.HABITAT,
        description = "Pressurized geodesic quarters supporting +8 colonists.",
        oreCost = 45,
        creditCost = 90,
        powerDelta = -6.0,
        oxygenDelta = -4.0,
        waterDelta = -3.0,
        housingCapacity = 8,
        moraleBonus = 3.0,
        accent = OxygenCyan
    ),
    REC_DOME(
        displayName = "Biosphere Park",
        shortName = "PARK",
        category = BuildingCategory.HABITAT,
        description = "Botanical commons that dramatically boosts crew morale.",
        oreCost = 40,
        creditCost = 85,
        powerDelta = -5.0,
        waterDelta = -3.0,
        oxygenDelta = 6.0,
        moraleBonus = 14.0,
        accent = FoodEmerald
    )
}

enum class WeatherState(
    val displayName: String,
    val solarMultiplier: Double,
    val windMultiplier: Double,
    val damagePerSol: Double,
    val accent: Color
) {
    CLEAR("Clear Skies", 1.0, 1.0, 0.0, PowerAmber),
    DUST_STORM("Dust Storm", 0.42, 1.65, 2.8, MarsCoral),
    SOLAR_FLARE("Solar Surge", 1.35, 1.0, 1.8, AlertCrimson),
    COLD_SNAP("Deep Freeze", 0.88, 1.2, 1.4, OxygenCyan)
}

enum class ColonistRole(
    val title: String,
    val accent: Color,
    val preferredBuildings: Set<BuildingType>
) {
    ENGINEER(
        "Engineer",
        PowerAmber,
        setOf(BuildingType.SOLAR_ARRAY, BuildingType.WIND_TURBINE, BuildingType.BATTERY_BANK, BuildingType.COMMAND_HUB)
    ),
    BOTANIST(
        "Botanist",
        FoodEmerald,
        setOf(BuildingType.HYDROPONICS, BuildingType.REC_DOME)
    ),
    SCIENTIST(
        "Scientist",
        ScienceViolet,
        setOf(BuildingType.RESEARCH_LAB, BuildingType.MOXIE_PLANT)
    ),
    GEOLOGIST(
        "Geologist",
        OreSilver,
        setOf(BuildingType.REGOLITH_MINE, BuildingType.ICE_EXTRACTOR, BuildingType.LAUNCH_PAD)
    ),
    MEDIC(
        "Medic",
        OxygenCyan,
        setOf(BuildingType.HAB_DOME, BuildingType.REC_DOME, BuildingType.COMMAND_HUB)
    )
}

data class Colonist(
    val id: Int,
    val name: String,
    val role: ColonistRole,
    val morale: Int,
    val health: Int,
    val arrivedSol: Int,
    val assignedTileIndex: Int? = null
)

data class ColonyTile(
    val index: Int,
    val row: Int,
    val col: Int,
    val terrain: TerrainType,
    val building: BuildingType? = null,
    val level: Int = 1,
    val health: Double = 100.0,
    val isPoweredOn: Boolean = true
)

data class AchievementMedal(
    val id: String,
    val title: String,
    val description: String,
    val accent: Color,
    val isUnlocked: (ColonyState) -> Boolean
)

data class TechUpgrade(
    val id: String,
    val name: String,
    val description: String,
    val scienceCost: Int,
    val effectLabel: String
)

data class MissionGoal(
    val id: String,
    val title: String,
    val description: String,
    val rewardCredits: Int,
    val rewardOre: Int,
    val isComplete: (ColonyState) -> Boolean
)

data class EventChoice(
    val id: String,
    val label: String,
    val summary: String,
    val oreDelta: Double = 0.0,
    val creditDelta: Double = 0.0,
    val waterDelta: Double = 0.0,
    val foodDelta: Double = 0.0,
    val oxygenDelta: Double = 0.0,
    val powerDelta: Double = 0.0,
    val scienceDelta: Double = 0.0,
    val moraleDelta: Double = 0.0,
    val weatherOverride: WeatherState? = null,
    val damageAll: Double = 0.0,
    val repairAll: Double = 0.0,
    val logNote: String
)

data class ActiveColonyEvent(
    val id: String,
    val title: String,
    val description: String,
    val severity: String,
    val choices: List<EventChoice>
)

enum class LogCategory(val accent: Color) {
    INFO(OxygenCyan),
    BUILD(MarsCoral),
    EVENT(PowerAmber),
    ALERT(AlertCrimson),
    MILESTONE(FoodEmerald),
    TECH(ScienceViolet)
}

data class LogEntry(
    val id: Long,
    val sol: Int,
    val title: String,
    val message: String,
    val category: LogCategory
)

data class ResourceRates(
    val powerNet: Double = 0.0,
    val powerCapacity: Double = 160.0,
    val oxygenNet: Double = 0.0,
    val waterNet: Double = 0.0,
    val foodNet: Double = 0.0,
    val oreNet: Double = 0.0,
    val scienceNet: Double = 0.0,
    val creditsNet: Double = 0.0,
    val maxPopulation: Int = 4,
    val targetMorale: Double = 75.0
)

data class ColonyState(
    val colonyName: String = "Ares Prime",
    val difficulty: ColonyDifficulty = ColonyDifficulty.COMMANDER,
    val sol: Int = 1,
    val solProgress: Float = 0f,
    val speedMultiplier: Int = 1, // 0 = paused, 1, 2, 4
    val power: Double = 95.0,
    val oxygen: Double = 92.0,
    val water: Double = 88.0,
    val food: Double = 82.0,
    val ore: Double = 110.0,
    val science: Double = 18.0,
    val credits: Double = 240.0,
    val morale: Double = 82.0,
    val weather: WeatherState = WeatherState.CLEAR,
    val weatherSolsRemaining: Int = 4,
    val tiles: List<ColonyTile> = emptyList(),
    val colonists: List<Colonist> = emptyList(),
    val unlockedTechIds: Set<String> = emptySet(),
    val completedMissionIds: Set<String> = emptySet(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val stormsSurvived: Int = 0,
    val logs: List<LogEntry> = emptyList(),
    val history: List<ResourceSnapshot> = emptyList(),
    val activeEvent: ActiveColonyEvent? = null,
    val supplyPodCooldownSols: Int = 0,
    val totalBuilds: Int = 0,
    val score: Int = 0,
    val isGameOver: Boolean = false,
    val gameOverReason: String? = null,
    val isVictory: Boolean = false,
    val victoryAcknowledged: Boolean = false,
    val lastEventSol: Int = 0,
    val seed: Long = 42L,
    val nextLogId: Long = 10L
) {
    val population: Int get() = colonists.size
}
