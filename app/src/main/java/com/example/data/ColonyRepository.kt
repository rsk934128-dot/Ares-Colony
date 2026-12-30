package com.example.data

import com.example.game.BuildingType
import com.example.game.Colonist
import com.example.game.ColonistRole
import com.example.game.ColonyDifficulty
import com.example.game.ColonyState
import com.example.game.ColonyTile
import com.example.game.HighScoreEntry
import com.example.game.LogCategory
import com.example.game.LogEntry
import com.example.game.ResourceSnapshot
import com.example.game.TerrainType
import com.example.game.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class SaveSummary(
    val colonyName: String,
    val difficulty: ColonyDifficulty,
    val sol: Int,
    val score: Int
)

class ColonyRepository(private val dao: ColonyDao) {

    val hasSaveSummary: Flow<SaveSummary?> = dao.observeSave().map { entity ->
        entity?.let {
            SaveSummary(
                colonyName = it.colonyName,
                difficulty = runCatching { ColonyDifficulty.valueOf(it.difficultyName) }
                    .getOrDefault(ColonyDifficulty.COMMANDER),
                sol = it.sol,
                score = it.score
            )
        }
    }

    val highScores: Flow<List<HighScoreEntry>> = dao.observeHighScores().map { rows ->
        rows.map {
            HighScoreEntry(
                id = it.id,
                colonyName = it.colonyName,
                difficulty = runCatching { ColonyDifficulty.valueOf(it.difficultyName) }
                    .getOrDefault(ColonyDifficulty.COMMANDER),
                score = it.score,
                sol = it.sol,
                population = it.population,
                techsUnlocked = it.techsUnlocked,
                isVictory = it.isVictory,
                recordedAtMs = it.recordedAtMs
            )
        }
    }

    suspend fun loadColony(): ColonyState? = withContext(Dispatchers.IO) {
        val save = dao.getSave() ?: return@withContext null
        val tiles = dao.getTiles().map {
            ColonyTile(
                index = it.index,
                row = it.row,
                col = it.col,
                terrain = runCatching { TerrainType.valueOf(it.terrainName) }.getOrDefault(TerrainType.REGOLITH),
                building = it.buildingName?.let { name -> runCatching { BuildingType.valueOf(name) }.getOrNull() },
                level = it.level,
                health = it.health,
                isPoweredOn = it.isPoweredOn
            )
        }
        if (tiles.isEmpty()) return@withContext null

        val colonists = dao.getColonists().map {
            Colonist(
                id = it.id,
                name = it.name,
                role = runCatching { ColonistRole.valueOf(it.roleName) }.getOrDefault(ColonistRole.ENGINEER),
                morale = it.morale,
                health = it.health,
                arrivedSol = it.arrivedSol,
                assignedTileIndex = it.assignedTileIndex
            )
        }
        val logs = dao.getLogs().map {
            LogEntry(
                id = it.id,
                sol = it.sol,
                title = it.title,
                message = it.message,
                category = runCatching { LogCategory.valueOf(it.categoryName) }.getOrDefault(LogCategory.INFO)
            )
        }
        val loadedHistory = dao.getHistory().map {
            ResourceSnapshot(
                sol = it.sol,
                power = it.power,
                oxygen = it.oxygen,
                water = it.water,
                food = it.food,
                population = it.population,
                morale = it.morale
            )
        }
        val history = loadedHistory.ifEmpty {
            listOf(
                ResourceSnapshot(
                    sol = save.sol,
                    power = save.power.roundToInt(),
                    oxygen = save.oxygen.roundToInt(),
                    water = save.water.roundToInt(),
                    food = save.food.roundToInt(),
                    population = colonists.size,
                    morale = save.morale.roundToInt()
                )
            )
        }

        ColonyState(
            colonyName = save.colonyName,
            difficulty = runCatching { ColonyDifficulty.valueOf(save.difficultyName) }
                .getOrDefault(ColonyDifficulty.COMMANDER),
            sol = save.sol,
            solProgress = save.solProgress,
            speedMultiplier = 1,
            power = save.power,
            oxygen = save.oxygen,
            water = save.water,
            food = save.food,
            ore = save.ore,
            science = save.science,
            credits = save.credits,
            morale = save.morale,
            weather = runCatching { WeatherState.valueOf(save.weatherName) }.getOrDefault(WeatherState.CLEAR),
            weatherSolsRemaining = save.weatherSolsRemaining,
            tiles = tiles,
            colonists = colonists,
            unlockedTechIds = save.unlockedTechCsv.split(",").filter { it.isNotBlank() }.toSet(),
            completedMissionIds = save.completedMissionsCsv.split(",").filter { it.isNotBlank() }.toSet(),
            unlockedAchievementIds = save.unlockedAchievementsCsv.split(",").filter { it.isNotBlank() }.toSet(),
            stormsSurvived = save.stormsSurvived,
            logs = logs,
            history = history,
            activeEvent = null,
            supplyPodCooldownSols = save.supplyPodCooldownSols,
            totalBuilds = save.totalBuilds,
            score = save.score,
            isGameOver = save.isGameOver,
            gameOverReason = save.gameOverReason,
            isVictory = save.isVictory,
            victoryAcknowledged = save.victoryAcknowledged,
            lastEventSol = save.lastEventSol,
            seed = save.seed,
            nextLogId = save.nextLogId
        )
    }

    suspend fun saveColony(state: ColonyState) = withContext(Dispatchers.IO) {
        val saveEntity = ColonySaveEntity(
            id = 1,
            colonyName = state.colonyName,
            difficultyName = state.difficulty.name,
            sol = state.sol,
            solProgress = state.solProgress,
            power = state.power,
            oxygen = state.oxygen,
            water = state.water,
            food = state.food,
            ore = state.ore,
            science = state.science,
            credits = state.credits,
            morale = state.morale,
            weatherName = state.weather.name,
            weatherSolsRemaining = state.weatherSolsRemaining,
            unlockedTechCsv = state.unlockedTechIds.joinToString(","),
            completedMissionsCsv = state.completedMissionIds.joinToString(","),
            unlockedAchievementsCsv = state.unlockedAchievementIds.joinToString(","),
            stormsSurvived = state.stormsSurvived,
            supplyPodCooldownSols = state.supplyPodCooldownSols,
            totalBuilds = state.totalBuilds,
            score = state.score,
            isGameOver = state.isGameOver,
            gameOverReason = state.gameOverReason,
            isVictory = state.isVictory,
            victoryAcknowledged = state.victoryAcknowledged,
            lastEventSol = state.lastEventSol,
            seed = state.seed,
            nextLogId = state.nextLogId,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertSave(saveEntity)
        dao.upsertTiles(
            state.tiles.map {
                ColonyTileEntity(
                    index = it.index,
                    row = it.row,
                    col = it.col,
                    terrainName = it.terrain.name,
                    buildingName = it.building?.name,
                    level = it.level,
                    health = it.health,
                    isPoweredOn = it.isPoweredOn
                )
            }
        )
        dao.clearColonists()
        dao.upsertColonists(
            state.colonists.map {
                ColonistEntity(
                    id = it.id,
                    name = it.name,
                    roleName = it.role.name,
                    morale = it.morale,
                    health = it.health,
                    arrivedSol = it.arrivedSol,
                    assignedTileIndex = it.assignedTileIndex
                )
            }
        )
        dao.clearLogs()
        dao.upsertLogs(
            state.logs.map {
                LogEntryEntity(
                    id = it.id,
                    sol = it.sol,
                    title = it.title,
                    message = it.message,
                    categoryName = it.category.name
                )
            }
        )
        dao.clearHistory()
        dao.upsertHistory(
            state.history.takeLast(24).map {
                ColonyHistoryEntity(
                    sol = it.sol,
                    power = it.power,
                    oxygen = it.oxygen,
                    water = it.water,
                    food = it.food,
                    population = it.population,
                    morale = it.morale
                )
            }
        )
    }

    suspend fun recordHighScore(state: ColonyState, isVictory: Boolean) = withContext(Dispatchers.IO) {
        dao.insertHighScore(
            HighScoreEntity(
                colonyName = state.colonyName,
                difficultyName = state.difficulty.name,
                score = state.score,
                sol = state.sol,
                population = state.population,
                techsUnlocked = state.unlockedTechIds.size,
                isVictory = isVictory,
                recordedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearHighScores() = withContext(Dispatchers.IO) {
        dao.clearHighScores()
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearHistory()
        dao.clearLogs()
        dao.clearColonists()
        dao.clearTiles()
        dao.clearSave()
    }
}
