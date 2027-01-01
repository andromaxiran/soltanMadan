package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_profile")
data class GameProfileEntity(
    @PrimaryKey val id: Int = 1,
    val money: Long = 8_500_000_000L,
    val coins: Int = 50,
    val lifetimeRevenue: Long = 0L,
    val xp: Int = 0,
    val stageLevel: Int = 1,
    val totalExtractedTons: Double = 0.0,
    val trucksLoaded: Int = 0,
    val repairsDone: Int = 0,
    val benchesUnlocked: Int = 1,
    val processedTotalTons: Double = 0.0,
    val dayNumber: Int = 1,
    val timeOfDay: Float = 0.38f, // 0..1 (0.25 sunrise, 0.5 noon, 0.75 sunset, 0/1 night)
    val weatherMode: String = "CLEAR",
    val fuelReserve: Double = 100.0,
    val maxFuel: Double = 100.0,
    val dayNightEnabled: Boolean = true,
    val weatherEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val boostEndTimestamp: Long = 0L,
    val boostCooldownEndTimestamp: Long = 0L,
    val bonusCrateReadyAt: Long = 0L,
    val lastSavedAt: Long = System.currentTimeMillis(),
    val dailyRevenue: Long = 0L,
    val dailyExpense: Long = 0L,
    val dailyExtracted: Double = 0.0,
    val activeContractId: String = "c_limestone_1",
    val activeContractProgress: Double = 0.0,
    val workerMorale: Int = 82,
    val crusherLevel: Int = 1,
    val officeLevel: Int = 1,
    val warehouseLevel: Int = 1,
    val garageLevel: Int = 1,
    val parkingLevel: Int = 1,
    val goldenRigOwned: Boolean = false,
    val vipManagementOwned: Boolean = false,
    val premiumFuelTankOwned: Boolean = false,
    val autoProcessEnabled: Boolean = true,
    val autoSellEnabled: Boolean = false,
)

@Entity(tableName = "machines")
data class MachineEntity(
    @PrimaryKey val typeName: String,
    val ownedCount: Int,
    val upgradeLevel: Int = 1,
    val condition: Float = 100f,
)

@Entity(tableName = "ore_stock")
data class OreStockEntity(
    @PrimaryKey val oreName: String,
    val rawTons: Double = 0.0,
    val processedTons: Double = 0.0,
    val totalExtractedTons: Double = 0.0,
    val marketMultiplier: Double = 1.0,
    val previousMultiplier: Double = 1.0,
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val missionType: String,
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val rewardMoney: Long,
    val rewardXp: Int,
    val isClaimed: Boolean = false,
    val orderIndex: Int,
)

@Entity(tableName = "ledger_entries")
data class LedgerEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val titleFa: String,
    val categoryFa: String,
    val amount: Long,
    val isIncome: Boolean,
)

@Entity(tableName = "quarry_blocks")
data class QuarryBlockEntity(
    @PrimaryKey val id: Int,
    val row: Int,
    val col: Int,
    val benchLevel: Int,
    val oreName: String,
    val maxHp: Int,
    val currentHp: Int,
    val gradePercent: Int,
    val isUnlocked: Boolean,
    val isCleared: Boolean = false,
)

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey val roleName: String,
    val count: Int,
    val trainingLevel: Int = 1,
)

@Entity(tableName = "exploration_sites")
data class ExplorationSiteEntity(
    @PrimaryKey val zoneId: String,
    val geologyDone: Boolean = false,
    val roadDone: Boolean = false,
    val trenchDone: Boolean = false,
    val drillingDone: Boolean = false,
    val assayDone: Boolean = false,
    val discoveredGradePercent: Int = 0,
    val coreSamplesCollected: Int = 0,
    val bonusClaimed: Boolean = false,
) {
    fun completedStepsCount(): Int = listOf(
        geologyDone,
        roadDone,
        trenchDone,
        drillingDone,
        assayDone,
    ).count { it }
}
