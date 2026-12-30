package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object ColonyEngine {

    fun createNewColony(
        seed: Long = System.currentTimeMillis(),
        difficulty: ColonyDifficulty = ColonyDifficulty.COMMANDER,
        colonyName: String = "Ares Prime"
    ): ColonyState {
        val rng = Random(seed)
        val total = ColonyCatalog.GRID_ROWS * ColonyCatalog.GRID_COLS

        // Distribute rich Martian terrain deposits organically
        val tiles = MutableList(total) { idx ->
            val r = idx / ColonyCatalog.GRID_COLS
            val c = idx % ColonyCatalog.GRID_COLS
            val roll = rng.nextFloat()
            val terrain = when {
                r == 2 && c == 2 -> TerrainType.REGOLITH
                (r == 1 && c == 1) || (r == 3 && c == 4) || (r == 5 && c == 1) -> TerrainType.ICE_VEIN
                (r == 0 && c == 3) || (r == 4 && c == 0) || (r == 4 && c == 3) -> TerrainType.ORE_DEPOSIT
                (r == 0 && c == 0) || (r == 2 && c == 4) || (r == 5 && c == 4) -> TerrainType.RIDGE
                roll < 0.14f -> TerrainType.ICE_VEIN
                roll < 0.28f -> TerrainType.ORE_DEPOSIT
                roll < 0.38f -> TerrainType.RIDGE
                else -> TerrainType.REGOLITH
            }
            ColonyTile(index = idx, row = r, col = c, terrain = terrain)
        }

        // Seed living starter outpost so frame 1 is immediately vibrant and playable
        fun place(row: Int, col: Int, type: BuildingType) {
            val idx = row * ColonyCatalog.GRID_COLS + col
            tiles[idx] = tiles[idx].copy(building = type, level = 1, health = 100.0)
        }
        place(2, 2, BuildingType.COMMAND_HUB)
        place(1, 2, BuildingType.SOLAR_ARRAY)
        place(2, 1, BuildingType.MOXIE_PLANT)
        place(1, 1, BuildingType.ICE_EXTRACTOR)
        place(3, 2, BuildingType.HYDROPONICS)

        val starterCrew = (1..4).map { ColonyCatalog.generateColonist(it, 1) }
        val bonus = difficulty.startingResourceBonus
        val startPower = (105.0 + bonus).coerceIn(55.0, 155.0)
        val startO2 = (92.0 + bonus * 0.5).coerceIn(58.0, 115.0)
        val startWater = (88.0 + bonus * 0.6).coerceIn(54.0, 130.0)
        val startFood = (84.0 + bonus * 0.6).coerceIn(50.0, 130.0)
        val startOre = (120.0 + bonus * 1.4).coerceAtLeast(65.0)
        val startCredits = (260.0 + bonus * 2.5).coerceAtLeast(150.0)

        val initialSnapshot = ResourceSnapshot(
            sol = 1,
            power = startPower.roundToInt(),
            oxygen = startO2.roundToInt(),
            water = startWater.roundToInt(),
            food = startFood.roundToInt(),
            population = starterCrew.size,
            morale = 84
        )

        val baseState = ColonyState(
            colonyName = colonyName.trim().ifBlank { "Ares Prime" },
            difficulty = difficulty,
            sol = 1,
            solProgress = 0.0f,
            speedMultiplier = 1,
            power = startPower,
            oxygen = startO2,
            water = startWater,
            food = startFood,
            ore = startOre,
            science = 20.0,
            credits = startCredits,
            morale = 84.0,
            weather = WeatherState.CLEAR,
            weatherSolsRemaining = if (difficulty == ColonyDifficulty.PIONEER) 2 else 4,
            tiles = tiles,
            colonists = starterCrew,
            history = listOf(initialSnapshot),
            logs = listOf(
                LogEntry(
                    id = 2,
                    sol = 1,
                    title = "Landing Confirmed",
                    message = "${colonyName.ifBlank { "Ares Prime" }} pressurized (${difficulty.name.lowercase().replaceFirstChar { it.uppercase() }} mode). Life-support online.",
                    category = LogCategory.MILESTONE
                ),
                LogEntry(
                    id = 1,
                    sol = 1,
                    title = "Mission Directive",
                    message = "Tap any empty sector to expand domes, balance O₂ & water, and research upgrades.",
                    category = LogCategory.INFO
                )
            ),
            seed = seed,
            nextLogId = 3L
        )
        return baseState.copy(score = calculateScore(baseState))
    }

    fun getUpgradeCostOre(building: BuildingType, currentLevel: Int): Int {
        return ((building.oreCost.coerceAtLeast(25)) * (0.85 * currentLevel)).roundToInt()
    }

    fun getUpgradeCostCredits(building: BuildingType, currentLevel: Int): Int {
        return ((building.creditCost.coerceAtLeast(45)) * (0.85 * currentLevel)).roundToInt()
    }

    fun getRepairCostOre(tile: ColonyTile): Int {
        val missing = (100.0 - tile.health).coerceAtLeast(0.0)
        return max(4, (missing * 0.25).roundToInt())
    }

    fun getTotalRepairCostOre(state: ColonyState): Int {
        return state.tiles.sumOf { t ->
            if (t.building != null && t.health < 99.0) getRepairCostOre(t) else 0
        }
    }

    fun getCrewBonusMultiplier(state: ColonyState, tileIndex: Int): Double {
        val tile = state.tiles.getOrNull(tileIndex) ?: return 1.0
        val b = tile.building ?: return 1.0
        val assigned = state.colonists.filter { it.assignedTileIndex == tileIndex }
        if (assigned.isEmpty()) return 1.0
        return if (assigned.any { b in it.role.preferredBuildings }) 1.30 else 1.15
    }

    fun computeRates(state: ColonyState): ResourceRates {
        val solarTech = if ("solar_concentration" in state.unlockedTechIds) 1.35 else 1.0
        val lifeTech = if ("closed_loop_life" in state.unlockedTechIds) 1.30 else 1.0
        val hydroTech = if ("hydro_leds" in state.unlockedTechIds) 1.40 else 1.0
        val mineTech = if ("deep_core_drills" in state.unlockedTechIds) 1.45 else 1.0
        val tradeTech = if ("orbital_trade" in state.unlockedTechIds) 1.60 else 1.0

        var powerNet = 0.0
        var powerCap = 120.0
        var oxygenNet = 0.0
        var waterNet = 0.0
        var foodNet = 0.0
        var oreNet = 0.0
        var scienceNet = 0.0
        var creditsNet = 0.0
        var housing = 0
        var moraleTarget = 66.0

        state.tiles.forEach { tile ->
            val b = tile.building ?: return@forEach
            val levelMult = 1.0 + (tile.level - 1) * 0.55
            // Storage and housing remain available even if toggled off
            powerCap += b.powerStorageBonus * levelMult
            housing += (b.housingCapacity * (1.0 + (tile.level - 1) * 0.5)).roundToInt()
            if (!tile.isPoweredOn && b != BuildingType.COMMAND_HUB) return@forEach

            val healthMult = (tile.health / 100.0).coerceIn(0.2, 1.0)
            val terrainMult = if (b.synergyTerrain == tile.terrain) 1.5 else 1.0
            val crewMult = getCrewBonusMultiplier(state, tile.index)
            val totalMult = levelMult * healthMult * terrainMult * crewMult

            // Power production vs consumption
            val pBase = b.powerDelta
            if (pBase > 0) {
                val weatherMult = when (b) {
                    BuildingType.SOLAR_ARRAY -> state.weather.solarMultiplier * solarTech
                    BuildingType.WIND_TURBINE -> state.weather.windMultiplier
                    else -> 1.0
                }
                powerNet += pBase * totalMult * weatherMult
            } else {
                powerNet += pBase * levelMult
            }

            oxygenNet += if (b.oxygenDelta > 0) {
                val tech = if (b == BuildingType.MOXIE_PLANT) lifeTech else 1.0
                b.oxygenDelta * totalMult * tech
            } else b.oxygenDelta * levelMult

            waterNet += if (b.waterDelta > 0) {
                val tech = if (b == BuildingType.ICE_EXTRACTOR) lifeTech else 1.0
                b.waterDelta * totalMult * tech
            } else b.waterDelta * levelMult

            foodNet += if (b.foodDelta > 0) {
                val tech = if (b == BuildingType.HYDROPONICS) hydroTech else 1.0
                b.foodDelta * totalMult * tech
            } else b.foodDelta * levelMult

            oreNet += if (b.oreDelta > 0) {
                val tech = if (b == BuildingType.REGOLITH_MINE) mineTech else 1.0
                b.oreDelta * totalMult * tech
            } else b.oreDelta * levelMult

            scienceNet += b.scienceDelta * totalMult
            creditsNet += if (b.creditsDelta > 0) b.creditsDelta * totalMult * tradeTech else b.creditsDelta
            moraleTarget += b.moraleBonus * crewMult * (if (tile.health > 40) 1.0 else 0.4)
        }

        // Colonist upkeep per Sol scaled by difficulty
        val pop = state.population.toDouble()
        val upkeepMult = state.difficulty.upkeepMultiplier
        oxygenNet -= pop * 1.45 * upkeepMult
        waterNet -= pop * 1.25 * upkeepMult
        foodNet -= pop * 1.35 * upkeepMult
        creditsNet += pop * 2.5 * (if (state.difficulty == ColonyDifficulty.EXPLORER) 1.25 else 1.0)

        // Scarcity morale penalties
        if (state.oxygen < 30) moraleTarget -= 22.0
        if (state.water < 30) moraleTarget -= 16.0
        if (state.food < 25) moraleTarget -= 18.0
        if (state.power < 15) moraleTarget -= 15.0
        if (state.population > housing) moraleTarget -= 14.0
        if (state.weather == WeatherState.DUST_STORM) moraleTarget -= 5.0

        return ResourceRates(
            powerNet = powerNet,
            powerCapacity = powerCap,
            oxygenNet = oxygenNet,
            waterNet = waterNet,
            foodNet = foodNet,
            oreNet = oreNet,
            scienceNet = scienceNet,
            creditsNet = creditsNet,
            maxPopulation = housing,
            targetMorale = moraleTarget.coerceIn(10.0, 100.0)
        )
    }

    fun tickSimulation(state: ColonyState, realDtSeconds: Float): ColonyState {
        if (state.isGameOver || state.speedMultiplier == 0 || state.activeEvent != null) {
            return state
        }

        val simDt = realDtSeconds * state.speedMultiplier
        val solFraction = simDt / ColonyCatalog.SOL_DURATION_SECONDS
        val rates = computeRates(state)

        // Advance continuous resources smoothly each frame
        val newPower = (state.power + rates.powerNet * solFraction).coerceIn(0.0, rates.powerCapacity)
        val newOxygen = (state.oxygen + rates.oxygenNet * solFraction).coerceIn(0.0, 120.0)
        val newWater = (state.water + rates.waterNet * solFraction).coerceIn(0.0, 220.0)
        val newFood = (state.food + rates.foodNet * solFraction).coerceIn(0.0, 220.0)
        val newOre = (state.ore + rates.oreNet * solFraction).coerceAtLeast(0.0)
        val newScience = (state.science + rates.scienceNet * solFraction).coerceAtLeast(0.0)
        val newCredits = (state.credits + rates.creditsNet * solFraction).coerceAtLeast(0.0)

        // Gradual weather wear scaled by difficulty
        val shielding = if ("reinforced_domes" in state.unlockedTechIds) 0.4 else 1.0
        val wear = state.weather.damagePerSol * shielding * state.difficulty.stormWearMultiplier * solFraction
        val updatedTiles = if (wear > 0.0) {
            state.tiles.map { t ->
                if (t.building != null && t.health > 20.0) {
                    t.copy(health = (t.health - wear).coerceAtLeast(20.0))
                } else t
            }
        } else state.tiles

        // Morale trends gently toward target
        val newMorale = (state.morale + (rates.targetMorale - state.morale) * solFraction * 0.45)
            .coerceIn(0.0, 100.0)

        val progress = state.solProgress + solFraction
        var next = state.copy(
            power = newPower,
            oxygen = newOxygen,
            water = newWater,
            food = newFood,
            ore = newOre,
            science = newScience,
            credits = newCredits,
            morale = newMorale,
            tiles = updatedTiles,
            solProgress = progress
        )

        if (progress >= 1.0f) {
            next = processNewSol(next.copy(sol = next.sol + 1, solProgress = progress - 1.0f))
        }

        // Check survival collapse condition
        if (next.oxygen <= 0.0 && next.sol >= 2) {
            next = next.copy(
                isGameOver = true,
                speedMultiplier = 0,
                gameOverReason = "Life-support oxygen reserves depleted. Construct MOXIE Plants early to sustain colonists."
            ).appendLog("Colony Evacuated", "Oxygen dropped to critical zero on Sol ${next.sol}.", LogCategory.ALERT)
        } else if (next.food <= 0.0 && next.water <= 0.0 && next.sol >= 3) {
            next = next.copy(
                isGameOver = true,
                speedMultiplier = 0,
                gameOverReason = "Water and food reserves exhausted simultaneously. Expand Hydroponics and Ice Extractors."
            ).appendLog("Colony Evacuated", "Critical ration failure on Sol ${next.sol}.", LogCategory.ALERT)
        }

        next = checkMissions(next)
        return next.copy(score = calculateScore(next))
    }

    private fun processNewSol(state: ColonyState): ColonyState {
        var next = state
        val rates = computeRates(next)

        // Cooldowns
        if (next.supplyPodCooldownSols > 0) {
            next = next.copy(supplyPodCooldownSols = next.supplyPodCooldownSols - 1)
        }

        // Weather progression scaled by difficulty
        val left = next.weatherSolsRemaining - 1
        if (left <= 0) {
            val roll = (next.sol * 17 + next.seed.toInt()) % 100
            val stormCut = next.difficulty.stormChancePercent
            val newWeather = when {
                next.weather != WeatherState.CLEAR -> WeatherState.CLEAR
                roll < stormCut -> WeatherState.DUST_STORM
                roll < stormCut + 14 -> WeatherState.SOLAR_FLARE
                roll < stormCut + 26 -> WeatherState.COLD_SNAP
                else -> WeatherState.CLEAR
            }
            val duration = if (newWeather == WeatherState.CLEAR) 3 + (next.sol % 3) else 2
            next = next.copy(weather = newWeather, weatherSolsRemaining = duration)
            if (newWeather != WeatherState.CLEAR) {
                next = next.appendLog(
                    title = "${newWeather.displayName} Active",
                    message = "Forecast estimates $duration Sol(s) duration. Adjust grid loads accordingly.",
                    category = LogCategory.ALERT
                )
            } else if (state.weather != WeatherState.CLEAR) {
                next = next.copy(stormsSurvived = next.stormsSurvived + 1).appendLog(
                    title = "Skies Clearing",
                    message = "Atmospheric visibility returning to nominal solar efficiency.",
                    category = LogCategory.INFO
                )
            }
        } else {
            next = next.copy(weatherSolsRemaining = left)
        }

        // Colonist immigration when housing & life-support are healthy
        if (next.population < rates.maxPopulation &&
            next.oxygen > 45 && next.water > 35 && next.food > 35 && next.morale >= 58
        ) {
            val newcomer = ColonyCatalog.generateColonist(next.population + 1, next.sol)
            next = next.copy(colonists = next.colonists + newcomer)
                .appendLog(
                    title = "Colonist Arrived",
                    message = "${newcomer.name} (${newcomer.role.title}) settled into the habitat ring.",
                    category = LogCategory.MILESTONE
                )
        }

        // Update individual colonist morale/health subtly
        val crew = next.colonists.map { c ->
            val targetM = next.morale.roundToInt().coerceIn(20, 100)
            val m = ((c.morale * 0.7) + (targetM * 0.3)).roundToInt().coerceIn(15, 100)
            val hDelta = if (next.oxygen < 25 || next.food < 20) -6 else if (c.health < 100) 2 else 0
            c.copy(morale = m, health = (c.health + hDelta).coerceIn(25, 100))
        }
        next = next.copy(colonists = crew)

        // Append resource history snapshot (last 24 Sols)
        val snap = ResourceSnapshot(
            sol = next.sol,
            power = next.power.roundToInt(),
            oxygen = next.oxygen.roundToInt(),
            water = next.water.roundToInt(),
            food = next.food.roundToInt(),
            population = next.population,
            morale = next.morale.roundToInt()
        )
        next = next.copy(history = (next.history + snap).takeLast(24))

        // Random colony event every ~4 Sols (starting Sol 3)
        if (next.activeEvent == null && next.sol >= 3 && (next.sol - next.lastEventSol) >= 4) {
            val ev = ColonyCatalog.eventDeck[(next.sol * 3 + next.totalBuilds) % ColonyCatalog.eventDeck.size]
            next = next.copy(activeEvent = ev, lastEventSol = next.sol)
        }

        return next
    }

    private fun checkMissions(state: ColonyState): ColonyState {
        var next = state
        ColonyCatalog.missionGoals.forEach { goal ->
            if (goal.id !in next.completedMissionIds && goal.isComplete(next)) {
                next = next.copy(
                    completedMissionIds = next.completedMissionIds + goal.id,
                    credits = next.credits + goal.rewardCredits,
                    ore = next.ore + goal.rewardOre
                ).appendLog(
                    title = "Milestone: ${goal.title}",
                    message = "Rewarded +${goal.rewardCredits} Cr and +${goal.rewardOre} Ore!",
                    category = LogCategory.MILESTONE
                )
                if (goal.id == "self_sustaining" && !next.isVictory) {
                    next = next.copy(isVictory = true)
                }
            }
        }
        ColonyCatalog.achievements.forEach { medal ->
            if (medal.id !in next.unlockedAchievementIds && medal.isUnlocked(next)) {
                next = next.copy(
                    unlockedAchievementIds = next.unlockedAchievementIds + medal.id
                ).appendLog(
                    title = "Medal Earned: ${medal.title}",
                    message = medal.description,
                    category = LogCategory.MILESTONE
                )
            }
        }
        return next
    }

    fun buildAt(state: ColonyState, tileIndex: Int, type: BuildingType): ColonyState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (tile.building != null) return state
        if (state.ore < type.oreCost || state.credits < type.creditCost) return state

        val updated = state.tiles.toMutableList()
        updated[tileIndex] = tile.copy(building = type, level = 1, health = 100.0)
        val synergy = if (type.synergyTerrain == tile.terrain) " (${tile.terrain.label} bonus!)" else ""
        return checkMissions(
            state.copy(
                tiles = updated,
                ore = state.ore - type.oreCost,
                credits = state.credits - type.creditCost,
                totalBuilds = state.totalBuilds + 1
            ).appendLog(
                title = "${type.displayName} Online",
                message = "Built at Sector [${tile.row + 1},${tile.col + 1}]$synergy.",
                category = LogCategory.BUILD
            )
        ).let { it.copy(score = calculateScore(it)) }
    }

    fun upgradeAt(state: ColonyState, tileIndex: Int): ColonyState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        val b = tile.building ?: return state
        if (tile.level >= 3) return state
        val oreCost = getUpgradeCostOre(b, tile.level)
        val crCost = getUpgradeCostCredits(b, tile.level)
        if (state.ore < oreCost || state.credits < crCost) return state

        val updated = state.tiles.toMutableList()
        updated[tileIndex] = tile.copy(level = tile.level + 1, health = 100.0)
        return state.copy(
            tiles = updated,
            ore = state.ore - oreCost,
            credits = state.credits - crCost
        ).appendLog(
            title = "Upgraded to Mk.${tile.level + 1}",
            message = "${b.displayName} boosted to Tier ${tile.level + 1} output.",
            category = LogCategory.BUILD
        ).let { it.copy(score = calculateScore(it)) }
    }

    fun repairAt(state: ColonyState, tileIndex: Int): ColonyState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        val b = tile.building ?: return state
        if (tile.health >= 99.5) return state
        val cost = getRepairCostOre(tile)
        if (state.ore < cost) return state

        val updated = state.tiles.toMutableList()
        updated[tileIndex] = tile.copy(health = 100.0)
        return state.copy(
            tiles = updated,
            ore = state.ore - cost
        ).appendLog(
            title = "Hull Repaired",
            message = "${b.displayName} restored to 100% integrity (-$cost Ore).",
            category = LogCategory.INFO
        )
    }

    fun repairAll(state: ColonyState): ColonyState {
        val totalCost = getTotalRepairCostOre(state)
        if (totalCost <= 0 || state.ore < totalCost) return state
        val updated = state.tiles.map { t ->
            if (t.building != null && t.health < 99.0) t.copy(health = 100.0) else t
        }
        val repairedCount = state.tiles.count { it.building != null && it.health < 99.0 }
        return state.copy(
            tiles = updated,
            ore = state.ore - totalCost
        ).appendLog(
            title = "Fleet Repairs Complete",
            message = "Restored $repairedCount structure(s) to 100% (-$totalCost Ore).",
            category = LogCategory.INFO
        )
    }

    fun toggleBuildingPower(state: ColonyState, tileIndex: Int): ColonyState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        val b = tile.building ?: return state
        if (b == BuildingType.COMMAND_HUB) return state
        val updated = state.tiles.toMutableList()
        val nextOn = !tile.isPoweredOn
        updated[tileIndex] = tile.copy(isPoweredOn = nextOn)
        return state.copy(tiles = updated).appendLog(
            title = if (nextOn) "${b.displayName} Online" else "${b.displayName} Powered Down",
            message = if (nextOn) "Resumed operations at Sector [${tile.row + 1},${tile.col + 1}]."
            else "Switched off to conserve power and resources.",
            category = LogCategory.INFO
        )
    }

    fun assignColonist(state: ColonyState, colonistId: Int, tileIndex: Int?): ColonyState {
        val colonist = state.colonists.find { it.id == colonistId } ?: return state
        val targetBuilding = tileIndex?.let { state.tiles.getOrNull(it)?.building }
        if (tileIndex != null && targetBuilding == null) return state

        val updatedCrew = state.colonists.map { c ->
            when {
                c.id == colonistId -> c.copy(assignedTileIndex = tileIndex)
                tileIndex != null && c.assignedTileIndex == tileIndex -> c.copy(assignedTileIndex = null)
                else -> c
            }
        }
        val note = if (tileIndex == null || targetBuilding == null) {
            "${colonist.name} returned to standby."
        } else {
            val match = targetBuilding in colonist.role.preferredBuildings
            val bonusLabel = if (match) "+30% specialty boost" else "+15% crew boost"
            "${colonist.name} assigned to ${targetBuilding.displayName} ($bonusLabel)."
        }
        return checkMissions(
            state.copy(colonists = updatedCrew).appendLog(
                title = "Crew Assignment",
                message = note,
                category = LogCategory.INFO
            )
        ).let { it.copy(score = calculateScore(it)) }
    }

    fun demolishAt(state: ColonyState, tileIndex: Int): ColonyState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        val b = tile.building ?: return state
        if (!b.salvageable) return state

        val refundOre = (b.oreCost * 0.65 * tile.level).roundToInt()
        val updated = state.tiles.toMutableList()
        updated[tileIndex] = tile.copy(building = null, level = 1, health = 100.0, isPoweredOn = true)
        val freedCrew = state.colonists.map { c ->
            if (c.assignedTileIndex == tileIndex) c.copy(assignedTileIndex = null) else c
        }
        return state.copy(
            tiles = updated,
            colonists = freedCrew,
            ore = state.ore + refundOre
        ).appendLog(
            title = "Structure Salvaged",
            message = "Recovered +$refundOre Ore from ${b.displayName}.",
            category = LogCategory.INFO
        )
    }

    fun unlockTech(state: ColonyState, techId: String): ColonyState {
        val tech = ColonyCatalog.techTree.find { it.id == techId } ?: return state
        if (techId in state.unlockedTechIds || state.science < tech.scienceCost) return state

        return checkMissions(
            state.copy(
                science = state.science - tech.scienceCost,
                unlockedTechIds = state.unlockedTechIds + techId
            ).appendLog(
                title = "Tech Unlocked: ${tech.name}",
                message = tech.effectLabel,
                category = LogCategory.TECH
            )
        ).let { it.copy(score = calculateScore(it)) }
    }

    fun callSupplyPod(state: ColonyState): ColonyState {
        val cost = if ("orbital_trade" in state.unlockedTechIds) 95.0 else 145.0
        if (state.supplyPodCooldownSols > 0 || state.credits < cost) return state

        return state.copy(
            credits = state.credits - cost,
            ore = state.ore + 55.0,
            water = (state.water + 35.0).coerceAtMost(220.0),
            food = (state.food + 35.0).coerceAtMost(220.0),
            supplyPodCooldownSols = 3
        ).appendLog(
            title = "Supply Pod Landed",
            message = "Received +55 Ore, +35 Water, +35 Food (-${cost.roundToInt()} Cr).",
            category = LogCategory.MILESTONE
        )
    }

    fun resolveEvent(state: ColonyState, choiceId: String): ColonyState {
        val event = state.activeEvent ?: return state
        val choice = event.choices.find { it.id == choiceId } ?: return state
        val rates = computeRates(state)

        val updatedTiles = state.tiles.map { t ->
            if (t.building == null) t else {
                var hp = t.health
                if (choice.damageAll > 0) hp = (hp - choice.damageAll).coerceAtLeast(20.0)
                if (choice.repairAll > 0) hp = (hp + choice.repairAll).coerceAtMost(100.0)
                t.copy(health = hp)
            }
        }

        return state.copy(
            ore = (state.ore + choice.oreDelta).coerceAtLeast(0.0),
            credits = (state.credits + choice.creditDelta).coerceAtLeast(0.0),
            water = (state.water + choice.waterDelta).coerceIn(0.0, 220.0),
            food = (state.food + choice.foodDelta).coerceIn(0.0, 220.0),
            oxygen = (state.oxygen + choice.oxygenDelta).coerceIn(0.0, 120.0),
            power = (state.power + choice.powerDelta).coerceIn(0.0, rates.powerCapacity),
            science = (state.science + choice.scienceDelta).coerceAtLeast(0.0),
            morale = (state.morale + choice.moraleDelta).coerceIn(10.0, 100.0),
            weather = choice.weatherOverride ?: state.weather,
            weatherSolsRemaining = if (choice.weatherOverride != null) 2 else state.weatherSolsRemaining,
            tiles = updatedTiles,
            activeEvent = null
        ).appendLog(
            title = event.title,
            message = choice.logNote,
            category = LogCategory.EVENT
        ).let { it.copy(score = calculateScore(it)) }
    }

    private fun calculateScore(state: ColonyState): Int {
        val buildingsScore = state.tiles.sumOf { t -> if (t.building != null) 120 * t.level else 0 }
        val base = (state.sol * 50) +
            (state.population * 150) +
            (state.unlockedTechIds.size * 350) +
            (state.completedMissionIds.size * 300) +
            buildingsScore +
            (state.morale * 4).roundToInt()
        return (base * state.difficulty.scoreMultiplier).roundToInt()
    }

    fun ColonyState.appendLog(title: String, message: String, category: LogCategory): ColonyState {
        val entry = LogEntry(
            id = nextLogId,
            sol = sol,
            title = title,
            message = message,
            category = category
        )
        return copy(
            logs = (listOf(entry) + logs).take(45),
            nextLogId = nextLogId + 1L
        )
    }
}
