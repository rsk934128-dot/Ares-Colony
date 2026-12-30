package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "colony_save")
data class ColonySaveEntity(
    @PrimaryKey val id: Int = 1,
    val colonyName: String,
    val difficultyName: String = "COMMANDER",
    val sol: Int,
    val solProgress: Float,
    val power: Double,
    val oxygen: Double,
    val water: Double,
    val food: Double,
    val ore: Double,
    val science: Double,
    val credits: Double,
    val morale: Double,
    val weatherName: String,
    val weatherSolsRemaining: Int,
    val unlockedTechCsv: String,
    val completedMissionsCsv: String,
    val unlockedAchievementsCsv: String = "",
    val stormsSurvived: Int = 0,
    val supplyPodCooldownSols: Int,
    val totalBuilds: Int,
    val score: Int,
    val isGameOver: Boolean,
    val gameOverReason: String?,
    val isVictory: Boolean,
    val victoryAcknowledged: Boolean,
    val lastEventSol: Int,
    val seed: Long,
    val nextLogId: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "colony_tiles")
data class ColonyTileEntity(
    @PrimaryKey val index: Int,
    val row: Int,
    val col: Int,
    val terrainName: String,
    val buildingName: String?,
    val level: Int,
    val health: Double,
    val isPoweredOn: Boolean = true
)

@Entity(tableName = "colony_colonists")
data class ColonistEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val roleName: String,
    val morale: Int,
    val health: Int,
    val arrivedSol: Int,
    val assignedTileIndex: Int? = null
)

@Entity(tableName = "colony_logs")
data class LogEntryEntity(
    @PrimaryKey val id: Long,
    val sol: Int,
    val title: String,
    val message: String,
    val categoryName: String
)

@Entity(tableName = "colony_history")
data class ColonyHistoryEntity(
    @PrimaryKey val sol: Int,
    val power: Int,
    val oxygen: Int,
    val water: Int,
    val food: Int,
    val population: Int,
    val morale: Int
)

@Entity(tableName = "high_scores")
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val colonyName: String,
    val difficultyName: String,
    val score: Int,
    val sol: Int,
    val population: Int,
    val techsUnlocked: Int,
    val isVictory: Boolean,
    val recordedAtMs: Long
)

@Dao
interface ColonyDao {
    @Query("SELECT * FROM colony_save WHERE id = 1")
    fun observeSave(): Flow<ColonySaveEntity?>

    @Query("SELECT * FROM colony_save WHERE id = 1")
    suspend fun getSave(): ColonySaveEntity?

    @Query("SELECT * FROM colony_tiles ORDER BY `index` ASC")
    suspend fun getTiles(): List<ColonyTileEntity>

    @Query("SELECT * FROM colony_colonists ORDER BY id ASC")
    suspend fun getColonists(): List<ColonistEntity>

    @Query("SELECT * FROM colony_logs ORDER BY id DESC LIMIT 45")
    suspend fun getLogs(): List<LogEntryEntity>

    @Query("SELECT * FROM colony_history ORDER BY sol ASC")
    suspend fun getHistory(): List<ColonyHistoryEntity>

    @Query("SELECT * FROM high_scores ORDER BY score DESC LIMIT 20")
    fun observeHighScores(): Flow<List<HighScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(save: ColonySaveEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTiles(tiles: List<ColonyTileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertColonists(colonists: List<ColonistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<LogEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(history: List<ColonyHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighScore(entry: HighScoreEntity)

    @Query("DELETE FROM high_scores")
    suspend fun clearHighScores()

    @Query("DELETE FROM colony_save")
    suspend fun clearSave()

    @Query("DELETE FROM colony_tiles")
    suspend fun clearTiles()

    @Query("DELETE FROM colony_colonists")
    suspend fun clearColonists()

    @Query("DELETE FROM colony_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM colony_history")
    suspend fun clearHistory()
}

@Database(
    entities = [
        ColonySaveEntity::class,
        ColonyTileEntity::class,
        ColonistEntity::class,
        LogEntryEntity::class,
        ColonyHistoryEntity::class,
        HighScoreEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class ColonyDatabase : RoomDatabase() {
    abstract fun colonyDao(): ColonyDao

    companion object {
        @Volatile
        private var INSTANCE: ColonyDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE colony_save ADD COLUMN difficultyName TEXT NOT NULL DEFAULT 'COMMANDER'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS colony_history (
                        sol INTEGER NOT NULL PRIMARY KEY,
                        power INTEGER NOT NULL,
                        oxygen INTEGER NOT NULL,
                        water INTEGER NOT NULL,
                        food INTEGER NOT NULL,
                        population INTEGER NOT NULL,
                        morale INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS high_scores (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        colonyName TEXT NOT NULL,
                        difficultyName TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        sol INTEGER NOT NULL,
                        population INTEGER NOT NULL,
                        techsUnlocked INTEGER NOT NULL,
                        isVictory INTEGER NOT NULL,
                        recordedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE colony_save ADD COLUMN unlockedAchievementsCsv TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE colony_save ADD COLUMN stormsSurvived INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE colony_tiles ADD COLUMN isPoweredOn INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE colony_colonists ADD COLUMN assignedTileIndex INTEGER"
                )
            }
        }

        fun getInstance(context: Context): ColonyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ColonyDatabase::class.java,
                    "ares_colony.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
